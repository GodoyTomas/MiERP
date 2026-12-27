package com.godoytomas.mierp.core.tenant;

import com.godoytomas.mierp.core.security.AntiFraudeService;
import com.godoytomas.mierp.core.security.JwtTokenService;
import com.godoytomas.mierp.core.security.Rol;
import com.godoytomas.mierp.core.security.RolRepository;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.security.Usuario;
import com.godoytomas.mierp.core.security.UsuarioRepository;
import com.godoytomas.mierp.modules.inventory.Deposito;
import com.godoytomas.mierp.modules.inventory.DepositoRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {

    private final EmpresaRepository empresaRepository;
    private final SucursalRepository sucursalRepository;
    private final DepositoRepository depositoRepository;
    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final ConfiguradorModulosService configuradorModulosService;
    private final ValidadorModuloAspect validadorModuloAspect;
    private final AntiFraudeService antiFraudeService;

    public EmpresaController(EmpresaRepository empresaRepository,
                             SucursalRepository sucursalRepository,
                             DepositoRepository depositoRepository,
                             RolRepository rolRepository,
                             UsuarioRepository usuarioRepository,
                             PasswordEncoder passwordEncoder,
                             JwtTokenService jwtTokenService,
                             ConfiguradorModulosService configuradorModulosService,
                             ValidadorModuloAspect validadorModuloAspect,
                             AntiFraudeService antiFraudeService) {
        this.empresaRepository = empresaRepository;
        this.sucursalRepository = sucursalRepository;
        this.depositoRepository = depositoRepository;
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.configuradorModulosService = configuradorModulosService;
        this.validadorModuloAspect = validadorModuloAspect;
        this.antiFraudeService = antiFraudeService;
    }

    @PostMapping("/onboarding")
    @Transactional
    public ResponseEntity<Map<String, Object>> registrarEmpresa(
            @RequestBody OnboardingRequest req,
            HttpServletRequest httpRequest) {
        if (req.getRazonSocial() == null || req.getRazonSocial().isBlank()) {
            throw new IllegalArgumentException("La razón social es obligatoria.");
        }
        if (req.getCuit() == null || req.getCuit().isBlank()) {
            throw new IllegalArgumentException("El CUIT es obligatorio.");
        }
        String cuitNorm = req.getCuit().trim();
        if (!antiFraudeService.esCuitValidoModulo11(cuitNorm)) {
            throw new IllegalArgumentException("El CUIT ingresado no cumple el dígito verificador oficial ARCA (Módulo 11).");
        }
        if (empresaRepository.findByCuit(cuitNorm).isPresent()) {
            throw new IllegalStateException("Ya existe una empresa registrada con el CUIT: " + cuitNorm);
        }

        Empresa nuevaEmpresa = Empresa.builder()
                .razonSocial(req.getRazonSocial().trim())
                .nombreFantasia(req.getNombreFantasia() != null && !req.getNombreFantasia().isBlank()
                        ? req.getNombreFantasia().trim() : req.getRazonSocial().trim())
                .cuit(cuitNorm)
                .condicionIva(req.getCondicionIva() != null ? req.getCondicionIva() : Empresa.CondicionIva.RESPONSABLE_INSCRIPTO)
                .tamano(req.getTamano() != null ? req.getTamano() : Empresa.TamanoEmpresa.PYME)
                .vertical(req.getVertical() != null ? req.getVertical() : Empresa.VerticalEmpresa.COMERCIO_RETAIL)
                .planComercial(req.getPlanComercial() != null ? req.getPlanComercial() : Empresa.PlanComercial.PRO)
                .manejaStock(req.isManejaStock())
                .tienePuntoDeVenta(req.isTienePuntoDeVenta())
                .realizaManufactura(req.isRealizaManufactura())
                .tieneEmpleados(req.isTieneEmpleados())
                .tieneFlotaPropia(req.isTieneFlotaPropia())
                .requiereContabilidadFormal(req.isRequiereContabilidadFormal())
                .fechaAlta(LocalDateTime.now())
                .build();

        configuradorModulosService.autoconfigurarModulos(nuevaEmpresa);
        Empresa guardada = empresaRepository.save(nuevaEmpresa);
        validadorModuloAspect.invalidarCache(guardada.getId());

        // Casa Central y Depósito Principal listos para operar desde el minuto cero
        Sucursal casaCentral = sucursalRepository.save(Sucursal.builder()
                .empresa(guardada)
                .codigo("SUC-001")
                .nombre("Casa Central")
                .puntoVentaArca(1)
                .esCasaMatriz(true)
                .activa(true)
                .build());

        depositoRepository.save(Deposito.builder()
                .empresa(guardada)
                .sucursal(casaCentral)
                .codigo("DEP-01")
                .nombre("Depósito Central")
                .activo(true)
                .build());

        // Crear Rol ADMIN y Usuario Administrador inicial con JWT firmado
        Rol rolAdmin = rolRepository.save(Rol.builder()
                .empresa(guardada)
                .nombre("ADMIN")
                .descripcion("Administrador General de " + guardada.getRazonSocial())
                .modulosPermitidos(new HashSet<>(guardada.getModulosActivos()))
                .activo(true)
                .build());

        String adminEmail = (req.getAdminEmail() != null && req.getAdminEmail().contains("@"))
                ? req.getAdminEmail().trim().toLowerCase()
                : "admin@" + cuitNorm.replace("-", "") + ".mierp.local";
        String adminPass = (req.getAdminPassword() != null && req.getAdminPassword().length() >= 8)
                ? req.getAdminPassword()
                : "MiERP2026!";

        Usuario adminUser = usuarioRepository.save(Usuario.builder()
                .empresa(guardada)
                .nombreCompleto("Administrador " + guardada.getNombreFantasia())
                .email(adminEmail)
                .passwordHash(passwordEncoder.encode(adminPass))
                .roles(Set.of(rolAdmin))
                .activo(true)
                .build());

        String ip = httpRequest != null ? httpRequest.getRemoteAddr() : "local";
        String fp = jwtTokenService.calcularDeviceFingerprint(
                httpRequest != null ? httpRequest.getHeader("User-Agent") : null, ip);
        String token = jwtTokenService.generarToken(adminUser, List.of("ADMIN"), fp);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("empresa", guardada);
        resp.put("id", guardada.getId());
        resp.put("razonSocial", guardada.getRazonSocial());
        resp.put("modulosActivos", guardada.getModulosActivos());
        resp.put("adminEmail", adminEmail);
        resp.put("token", token);
        resp.put("roles", List.of("ADMIN"));
        return ResponseEntity.ok(resp);
    }

    /**
     * Aislamiento estricto Multi-Tenant: solo devuelve la empresa del JWT autenticado.
     */
    @GetMapping
    public ResponseEntity<List<Empresa>> listarEmpresas() {
        Long empresaId = TenantContext.getEmpresaId();
        if (empresaId == null) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(empresaRepository.findById(empresaId).map(List::of).orElse(List.of()));
    }

    @GetMapping("/actual")
    public ResponseEntity<Empresa> obtenerEmpresaActual() {
        Long empresaId = TenantContext.getEmpresaId();
        Empresa emp = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        return ResponseEntity.ok(emp);
    }

    @Data
    public static class OnboardingRequest {
        private String razonSocial;
        private String nombreFantasia;
        private String cuit;
        private Empresa.CondicionIva condicionIva;
        private Empresa.TamanoEmpresa tamano;
        private Empresa.VerticalEmpresa vertical;
        private Empresa.PlanComercial planComercial;
        private boolean manejaStock;
        private boolean tienePuntoDeVenta;
        private boolean realizaManufactura;
        private boolean tieneEmpleados;
        private boolean tieneFlotaPropia;
        private boolean requiereContabilidadFormal;
        private String adminEmail;
        private String adminPassword;
    }
}
