package com.godoytomas.mierp.core.security;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.ModuloNoHabilitadoException;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final EmpresaRepository empresaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final TotpMfaService totpMfaService;
    private final SecurityThreatMonitorService threatMonitorService;
    private final boolean exposeDemoMfaCode;

    public AuthController(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          EmpresaRepository empresaRepository,
                          PasswordEncoder passwordEncoder,
                          JwtTokenService jwtTokenService,
                          TotpMfaService totpMfaService,
                          SecurityThreatMonitorService threatMonitorService,
                          @Value("${mierp.security.mfa-expose-demo-code:false}") boolean exposeDemoMfaCode) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.empresaRepository = empresaRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.totpMfaService = totpMfaService;
        this.threatMonitorService = threatMonitorService;
        this.exposeDemoMfaCode = exposeDemoMfaCode;
    }

    @PostMapping("/register")
    @RequiereModulo(CodigoModulo.M03_USUARIOS_PERMISOS)
    @Auditable(modulo = "M03_USUARIOS_PERMISOS", accion = "ALTA_USUARIO")
    public ResponseEntity<Map<String, Object>> registrarUsuario(
            @RequestBody RegisterRequest req,
            HttpServletRequest httpRequest) {
        if (!TenantContext.esAdmin()) {
            throw new ModuloNoHabilitadoException("Solo un usuario con rol ADMIN puede dar de alta nuevos usuarios en la empresa.");
        }
        Long empresaId = TenantContext.getEmpresaId();
        if (empresaId == null) {
            throw new ModuloNoHabilitadoException("Sesión autenticada requerida.");
        }

        if (req.getEmail() == null || !req.getEmail().contains("@") || req.getPassword() == null || req.getPassword().length() < 8) {
            throw new IllegalArgumentException("Email válido y contraseña segura (mínimo 8 caracteres) son obligatorios.");
        }
        if (!req.getPassword().matches(".*[A-Z].*") || !req.getPassword().matches(".*[0-9].*")) {
            throw new IllegalArgumentException("Política de seguridad: la contraseña debe incluir al menos una mayúscula y un número.");
        }
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        String emailNorm = req.getEmail().trim().toLowerCase();
        if (usuarioRepository.findByEmpresaIdAndEmail(empresaId, emailNorm).isPresent()) {
            throw new IllegalStateException("Ya existe un usuario registrado con el email: " + emailNorm);
        }

        // Principio de mínimo privilegio: rol por defecto OPERADOR (nunca ADMIN por omisión)
        String nombreRol = (req.getRol() != null && !req.getRol().isBlank()) ? req.getRol().trim().toUpperCase() : "OPERADOR";
        Rol rol = rolRepository.findByEmpresaIdAndNombre(empresaId, nombreRol)
                .orElseGet(() -> rolRepository.save(Rol.builder()
                        .empresa(empresa)
                        .nombre(nombreRol)
                        .descripcion("Rol corporativo " + nombreRol)
                        .modulosPermitidos("ADMIN".equals(nombreRol)
                                ? new HashSet<>(empresa.getModulosActivos())
                                : new HashSet<>(Set.of(CodigoModulo.M01_DASHBOARD_PRINCIPAL, CodigoModulo.M06_VENTAS)))
                        .activo(true)
                        .build()));

        Usuario usuario = usuarioRepository.save(Usuario.builder()
                .empresa(empresa)
                .nombreCompleto(req.getNombreCompleto() != null && !req.getNombreCompleto().isBlank()
                        ? req.getNombreCompleto().trim() : emailNorm)
                .email(emailNorm)
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .roles(Set.of(rol))
                .activo(true)
                .build());

        List<String> rolesNombres = usuario.getRoles().stream().map(Rol::getNombre).toList();
        String ip = httpRequest != null ? httpRequest.getRemoteAddr() : "local";
        String fp = jwtTokenService.calcularDeviceFingerprint(httpRequest != null ? httpRequest.getHeader("User-Agent") : null, ip);
        String token = jwtTokenService.generarToken(usuario, rolesNombres, fp);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("token", token);
        resp.put("tipo", "Bearer");
        resp.put("usuarioId", usuario.getId());
        resp.put("email", usuario.getEmail());
        resp.put("nombreCompleto", usuario.getNombreCompleto());
        resp.put("empresaId", empresa.getId());
        resp.put("roles", rolesNombres);
        resp.put("mfaHabilitado", usuario.isMfaHabilitado());
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/login")
    @Auditable(modulo = "M03_USUARIOS_PERMISOS", accion = "LOGIN_JWT")
    public ResponseEntity<Map<String, Object>> login(
            @RequestHeader(value = "X-Empresa-Id", required = false) Long empresaId,
            @RequestBody LoginRequest req,
            HttpServletRequest httpRequest) {
        if (req.getEmail() == null || req.getPassword() == null) {
            throw new IllegalArgumentException("Email y contraseña obligatorios.");
        }
        String emailNorm = req.getEmail().trim().toLowerCase();
        String ip = extraerIpConfiable(httpRequest);
        String lockKey = emailNorm + "|" + ip;

        if (threatMonitorService.estaBloqueadoPorFuerzaBruta(lockKey)) {
            throw new IllegalStateException("Cuenta bloqueada temporalmente (5 min) por múltiples intentos fallidos de acceso.");
        }

        Usuario usuario = null;
        if (empresaId != null) {
            usuario = usuarioRepository.findByEmpresaIdAndEmail(empresaId, emailNorm).orElse(null);
        }
        // Fallback automático: si el navegador envió un X-Empresa-Id de otra empresa anterior, buscar por email+clave en todas las empresas
        if (usuario == null) {
            List<Usuario> candidatos = usuarioRepository.findAllByEmail(emailNorm);
            for (Usuario c : candidatos) {
                if (c.isActivo() && passwordEncoder.matches(req.getPassword(), c.getPasswordHash())) {
                    usuario = c;
                    break;
                }
            }
        }

        if (usuario == null || !usuario.isActivo() || !passwordEncoder.matches(req.getPassword(), usuario.getPasswordHash())) {
            threatMonitorService.registrarLoginFallido(empresaId, lockKey, ip);
            throw new IllegalArgumentException("Credenciales inválidas.");
        }

        if (usuario.isMfaHabilitado()) {
            if (req.getCodigoTotp() == null || !totpMfaService.verificarCodigo(usuario.getMfaSecret(), req.getCodigoTotp())) {
                threatMonitorService.registrarLoginFallido(usuario.getEmpresa().getId(), lockKey, ip);
                throw new IllegalStateException("Se requiere un código 2FA (TOTP) válido de 6 dígitos.");
            }
        }

        threatMonitorService.limpiarLoginFallido(lockKey);

        List<String> rolesNombres = usuario.getRoles().stream().map(Rol::getNombre).toList();
        boolean esAdmin = rolesNombres.contains("ADMIN") || rolesNombres.contains("SUPERADMIN");
        List<String> modulosPermitidos = esAdmin
                ? List.of("*")
                : usuario.getRoles().stream()
                        .filter(Rol::isActivo)
                        .filter(r -> r.getModulosPermitidos() != null)
                        .flatMap(r -> r.getModulosPermitidos().stream())
                        .map(CodigoModulo::name)
                        .distinct()
                        .toList();

        String deviceFp = jwtTokenService.calcularDeviceFingerprint(
                httpRequest != null ? httpRequest.getHeader("User-Agent") : null, ip);
        String token = jwtTokenService.generarToken(usuario, rolesNombres, deviceFp);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("token", token);
        resp.put("tipo", "Bearer");
        resp.put("usuarioId", usuario.getId());
        resp.put("email", usuario.getEmail());
        resp.put("nombreCompleto", usuario.getNombreCompleto());
        resp.put("empresaId", usuario.getEmpresa().getId());
        resp.put("empresaNombre", usuario.getEmpresa().getRazonSocial());
        resp.put("roles", rolesNombres);
        resp.put("esAdmin", esAdmin);
        resp.put("modulosPermitidos", modulosPermitidos);
        resp.put("mfaHabilitado", usuario.isMfaHabilitado());
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/mfa/setup")
    @RequiereModulo(CodigoModulo.M59_SEGURIDAD_AVANZADA)
    public ResponseEntity<Map<String, Object>> configurarMfa() {
        Long empresaId = TenantContext.getEmpresaId();
        String emailAutenticado = TenantContext.getUsuarioActual();
        Usuario usuario = usuarioRepository.findByEmpresaIdAndEmail(empresaId, emailAutenticado.trim().toLowerCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario autenticado no encontrado: " + emailAutenticado));

        String secreto = totpMfaService.generarSecretoBase32();
        usuario.setMfaSecret(secreto);
        usuarioRepository.save(usuario);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("email", usuario.getEmail());
        resp.put("secretBase32", secreto);
        resp.put("otpAuthUri", totpMfaService.construirOtpAuthUri("MiERP", usuario.getEmail(), secreto));
        if (exposeDemoMfaCode) {
            resp.put("codigoPruebaActual", totpMfaService.generarCodigoActual(secreto));
        }
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/mfa/activar")
    @RequiereModulo(CodigoModulo.M59_SEGURIDAD_AVANZADA)
    @Auditable(modulo = "M59_SEGURIDAD_AVANZADA", accion = "ACTIVAR_MFA_2FA")
    public ResponseEntity<Map<String, Object>> activarMfa(@RequestParam String codigoTotp) {
        Long empresaId = TenantContext.getEmpresaId();
        String emailAutenticado = TenantContext.getUsuarioActual();
        Usuario usuario = usuarioRepository.findByEmpresaIdAndEmail(empresaId, emailAutenticado.trim().toLowerCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario autenticado no encontrado: " + emailAutenticado));

        if (usuario.getMfaSecret() == null || usuario.getMfaSecret().isBlank()) {
            throw new IllegalStateException("Primero debés generar el secreto 2FA en /api/auth/mfa/setup.");
        }
        if (!totpMfaService.verificarCodigo(usuario.getMfaSecret(), codigoTotp)) {
            throw new IllegalArgumentException("El código TOTP de 6 dígitos es inválido o expiró.");
        }
        usuario.setMfaHabilitado(true);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(Map.of(
                "email", usuario.getEmail(),
                "mfaHabilitado", true,
                "mensaje", "Autenticación en dos pasos (2FA TOTP) activada correctamente."
        ));
    }

    @GetMapping("/roles")
    @RequiereModulo(CodigoModulo.M03_USUARIOS_PERMISOS)
    public ResponseEntity<List<Rol>> listarRoles() {
        return ResponseEntity.ok(rolRepository.findByEmpresaIdAndActivoTrue(TenantContext.getEmpresaId()));
    }

    @PostMapping("/roles")
    @RequiereModulo(CodigoModulo.M03_USUARIOS_PERMISOS)
    @Auditable(modulo = "M03_USUARIOS_PERMISOS", accion = "CREAR_ROL_RBAC")
    public ResponseEntity<Rol> crearRol(@RequestBody Rol rol) {
        if (!TenantContext.esAdmin()) {
            throw new ModuloNoHabilitadoException("Solo un usuario con rol ADMIN puede crear roles RBAC.");
        }
        Long empresaId = TenantContext.getEmpresaId();
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        rol.setId(null); // Prevenir Mass Assignment / Cross-tenant overwrite
        rol.setEmpresa(empresa);
        rol.setActivo(true);
        return ResponseEntity.ok(rolRepository.save(rol));
    }

    @GetMapping("/usuarios")
    @RequiereModulo(CodigoModulo.M03_USUARIOS_PERMISOS)
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        return ResponseEntity.ok(usuarioRepository.findByEmpresaIdAndActivoTrue(TenantContext.getEmpresaId()));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> perfilActual() {
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("usuario", TenantContext.getUsuarioActual());
        resp.put("empresaId", TenantContext.getEmpresaId() != null ? TenantContext.getEmpresaId() : 0L);
        resp.put("roles", TenantContext.getRoles());
        resp.put("esAdmin", TenantContext.esAdmin());
        return ResponseEntity.ok(resp);
    }

    private String extraerIpConfiable(HttpServletRequest request) {
        if (request == null) return "local";
        String remote = request.getRemoteAddr();
        if ("127.0.0.1".equals(remote) || "::1".equals(remote) || "0:0:0:0:0:0:0:1".equals(remote)) {
            String xff = request.getHeader("X-Forwarded-For");
            if (xff != null && !xff.isBlank()) {
                return xff.split(",")[0].trim();
            }
        }
        return remote != null ? remote : "local";
    }

    @Data
    public static class RegisterRequest {
        private String nombreCompleto;
        private String email;
        private String password;
        private String rol;
    }

    @Data
    public static class LoginRequest {
        private String email;
        private String password;
        private String codigoTotp;
    }
}
