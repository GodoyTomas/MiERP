package com.godoytomas.mierp.core.security;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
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

    public AuthController(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          EmpresaRepository empresaRepository,
                          PasswordEncoder passwordEncoder,
                          JwtTokenService jwtTokenService,
                          TotpMfaService totpMfaService,
                          SecurityThreatMonitorService threatMonitorService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.empresaRepository = empresaRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.totpMfaService = totpMfaService;
        this.threatMonitorService = threatMonitorService;
    }

    @PostMapping("/register")
    @Auditable(modulo = "M03_USUARIOS_PERMISOS", accion = "ALTA_USUARIO")
    public ResponseEntity<Map<String, Object>> registrarUsuario(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestBody RegisterRequest req) {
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

        String nombreRol = (req.getRol() != null && !req.getRol().isBlank()) ? req.getRol().trim().toUpperCase() : "ADMIN";
        Rol rol = rolRepository.findByEmpresaIdAndNombre(empresaId, nombreRol)
                .orElseGet(() -> rolRepository.save(Rol.builder()
                        .empresa(empresa)
                        .nombre(nombreRol)
                        .descripcion("Rol corporativo " + nombreRol)
                        .modulosPermitidos(new HashSet<>(empresa.getModulosActivos()))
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
        String token = jwtTokenService.generarToken(usuario, rolesNombres);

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
        String ip = httpRequest != null ? httpRequest.getRemoteAddr() : "LOCAL";
        String lockKey = emailNorm + "|" + ip;

        if (threatMonitorService.estaBloqueadoPorFuerzaBruta(lockKey)) {
            throw new IllegalStateException("Cuenta bloqueada temporalmente (5 min) por múltiples intentos fallidos de acceso.");
        }

        Usuario usuario = (empresaId != null)
                ? usuarioRepository.findByEmpresaIdAndEmail(empresaId, emailNorm).orElse(null)
                : usuarioRepository.findByEmail(emailNorm).orElse(null);

        if (usuario == null || !usuario.isActivo() || !passwordEncoder.matches(req.getPassword(), usuario.getPasswordHash())) {
            threatMonitorService.registrarLoginFallido(lockKey, ip);
            throw new IllegalArgumentException("Credenciales inválidas.");
        }

        if (usuario.isMfaHabilitado()) {
            if (req.getCodigoTotp() == null || !totpMfaService.verificarCodigo(usuario.getMfaSecret(), req.getCodigoTotp())) {
                threatMonitorService.registrarLoginFallido(lockKey, ip);
                throw new IllegalStateException("Se requiere un código 2FA (TOTP) válido de 6 dígitos.");
            }
        }

        threatMonitorService.limpiarLoginFallido(lockKey);

        List<String> rolesNombres = usuario.getRoles().stream().map(Rol::getNombre).toList();
        String token = jwtTokenService.generarToken(usuario, rolesNombres);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("token", token);
        resp.put("tipo", "Bearer");
        resp.put("usuarioId", usuario.getId());
        resp.put("email", usuario.getEmail());
        resp.put("nombreCompleto", usuario.getNombreCompleto());
        resp.put("empresaId", usuario.getEmpresa().getId());
        resp.put("roles", rolesNombres);
        resp.put("mfaHabilitado", usuario.isMfaHabilitado());
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/mfa/setup")
    @RequiereModulo(CodigoModulo.M59_SEGURIDAD_AVANZADA)
    public ResponseEntity<Map<String, Object>> configurarMfa(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestParam String email) {
        Usuario usuario = usuarioRepository.findByEmpresaIdAndEmail(empresaId, email.trim().toLowerCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + email));

        String secreto = totpMfaService.generarSecretoBase32();
        usuario.setMfaSecret(secreto);
        usuarioRepository.save(usuario);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("email", usuario.getEmail());
        resp.put("secretBase32", secreto);
        resp.put("otpAuthUri", totpMfaService.construirOtpAuthUri("MiERP", usuario.getEmail(), secreto));
        resp.put("codigoPruebaActual", totpMfaService.generarCodigoActual(secreto));
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/mfa/activar")
    @RequiereModulo(CodigoModulo.M59_SEGURIDAD_AVANZADA)
    @Auditable(modulo = "M59_SEGURIDAD_AVANZADA", accion = "ACTIVAR_MFA_2FA")
    public ResponseEntity<Map<String, Object>> activarMfa(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestParam String email,
            @RequestParam String codigoTotp) {
        Usuario usuario = usuarioRepository.findByEmpresaIdAndEmail(empresaId, email.trim().toLowerCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + email));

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
    public ResponseEntity<List<Rol>> listarRoles(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(rolRepository.findByEmpresaIdAndActivoTrue(empresaId));
    }

    @PostMapping("/roles")
    @RequiereModulo(CodigoModulo.M03_USUARIOS_PERMISOS)
    @Auditable(modulo = "M03_USUARIOS_PERMISOS", accion = "CREAR_ROL_RBAC")
    public ResponseEntity<Rol> crearRol(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestBody Rol rol) {
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        rol.setEmpresa(empresa);
        rol.setActivo(true);
        return ResponseEntity.ok(rolRepository.save(rol));
    }

    @GetMapping("/usuarios")
    @RequiereModulo(CodigoModulo.M03_USUARIOS_PERMISOS)
    public ResponseEntity<List<Usuario>> listarUsuarios(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(usuarioRepository.findByEmpresaIdAndActivoTrue(empresaId));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> perfilActual() {
        return ResponseEntity.ok(Map.of(
                "usuario", TenantContext.getUsuarioActual(),
                "empresaId", TenantContext.getEmpresaId() != null ? TenantContext.getEmpresaId() : 0L
        ));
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
