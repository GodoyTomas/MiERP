package com.godoytomas.mierp.core.security;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.ModuloNoHabilitadoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/boveda")
public class BovedaSeguridadController {

    private final BovedaCriptograficaService bovedaService;
    private final SelloCriptograficoRepository selloRepository;
    private final AprobacionProcesoCriticoRepository aprobacionRepository;
    private final SecurityThreatMonitorService threatMonitorService;

    public BovedaSeguridadController(BovedaCriptograficaService bovedaService,
                                     SelloCriptograficoRepository selloRepository,
                                     AprobacionProcesoCriticoRepository aprobacionRepository,
                                     SecurityThreatMonitorService threatMonitorService) {
        this.bovedaService = bovedaService;
        this.selloRepository = selloRepository;
        this.aprobacionRepository = aprobacionRepository;
        this.threatMonitorService = threatMonitorService;
    }

    /**
     * VERIFICADOR PÚBLICO QR Ed25519: accesible sin login para clientes, proveedores y auditores externos.
     */
    @GetMapping("/verificar-publico/{empresaId}/{selloId}")
    public ResponseEntity<Map<String, Object>> verificarPublico(
            @PathVariable Long empresaId,
            @PathVariable Long selloId) {
        return ResponseEntity.ok(bovedaService.verificarSelloPublico(empresaId, selloId));
    }

    @GetMapping("/certificado-publico")
    @RequiereModulo(CodigoModulo.M58_AUDITORIA_SISTEMA)
    public ResponseEntity<Map<String, Object>> obtenerCertificado() {
        return ResponseEntity.ok(bovedaService.obtenerCertificadoPublico(TenantContext.getEmpresaId()));
    }

    @GetMapping("/sellos")
    @RequiereModulo(CodigoModulo.M58_AUDITORIA_SISTEMA)
    public ResponseEntity<List<SelloCriptografico>> listarSellos() {
        return ResponseEntity.ok(selloRepository.findByEmpresaIdOrderByIdDesc(TenantContext.getEmpresaId()));
    }

    @PostMapping("/sellar-pendientes")
    @RequiereModulo(CodigoModulo.M58_AUDITORIA_SISTEMA)
    @Auditable(modulo = "M58_AUDITORIA_SISTEMA", accion = "SELLADO_MASIVO_ED25519")
    public ResponseEntity<Map<String, Object>> sellarPendientes() {
        return ResponseEntity.ok(bovedaService.sellarTodosPendientes(TenantContext.getEmpresaId()));
    }

    @GetMapping("/verificar-todo")
    @RequiereModulo(CodigoModulo.M58_AUDITORIA_SISTEMA)
    public ResponseEntity<Map<String, Object>> auditarIntegridadTotal() {
        return ResponseEntity.ok(bovedaService.auditarIntegridadTotal(TenantContext.getEmpresaId()));
    }

    @PostMapping("/modo-bunker")
    @RequiereModulo(CodigoModulo.M59_SEGURIDAD_AVANZADA)
    @Auditable(modulo = "M59_SEGURIDAD_AVANZADA", accion = "TOGGLE_MODO_BUNKER")
    public ResponseEntity<Map<String, Object>> toggleModoBunker(@RequestParam boolean activar) {
        if (!TenantContext.esAdmin()) {
            throw new ModuloNoHabilitadoException("Solo un usuario con rol ADMIN puede activar o desactivar el Modo Búnker.");
        }
        Long empresaId = TenantContext.getEmpresaId();
        threatMonitorService.establecerModoBunker(empresaId, activar, TenantContext.getUsuarioActual());
        return ResponseEntity.ok(Map.of(
                "empresaId", empresaId,
                "modoBunkerActivo", activar,
                "mensaje", activar
                        ? "🚨 MODO BÚNKER ACTIVADO: Todas las escrituras (POST/PUT/PATCH/DELETE) quedan congeladas por seguridad."
                        : "✅ MODO BÚNKER DESACTIVADO: Operaciones de escritura restablecidas normalmente."
        ));
    }

    // --- CONTROL DE PROCESOS CRÍTICOS "CUATRO OJOS" ---
    @GetMapping("/procesos-criticos")
    @RequiereModulo(CodigoModulo.M58_AUDITORIA_SISTEMA)
    public ResponseEntity<List<AprobacionProcesoCritico>> listarProcesos() {
        return ResponseEntity.ok(aprobacionRepository.findByEmpresaIdOrderByIdDesc(TenantContext.getEmpresaId()));
    }

    @PostMapping("/procesos-criticos")
    @RequiereModulo(CodigoModulo.M58_AUDITORIA_SISTEMA)
    @Auditable(modulo = "M58_AUDITORIA_SISTEMA", accion = "SOLICITAR_PROCESO_CUATRO_OJOS")
    public ResponseEntity<AprobacionProcesoCritico> crearSolicitudProceso(@RequestBody SolicitudProcesoRequest req) {
        // El solicitante SIEMPRE es el usuario autenticado en el JWT (inmune a suplantación)
        return ResponseEntity.ok(bovedaService.solicitarProcesoCritico(
                TenantContext.getEmpresaId(),
                req.getTipoProceso(),
                req.getDescripcion(),
                req.getMontoInvolucrado(),
                TenantContext.getUsuarioActual()));
    }

    @PostMapping("/procesos-criticos/{id}/decidir")
    @RequiereModulo(CodigoModulo.M58_AUDITORIA_SISTEMA)
    @Auditable(modulo = "M58_AUDITORIA_SISTEMA", accion = "DECISION_PROCESO_CUATRO_OJOS")
    public ResponseEntity<AprobacionProcesoCritico> decidirProceso(
            @PathVariable Long id,
            @RequestParam(required = false) String aprobador,
            @RequestParam(required = false) String passwordAprobador,
            @RequestParam(defaultValue = "true") boolean aprobar,
            @RequestParam(defaultValue = "Aprobado bajo control de Cuatro Ojos") String observacion) {
        return ResponseEntity.ok(bovedaService.decidirProcesoCuatroOjos(
                TenantContext.getEmpresaId(), id, aprobador, passwordAprobador, aprobar, observacion));
    }

    @Data
    public static class SolicitudProcesoRequest {
        private String tipoProceso;
        private String descripcion;
        private BigDecimal montoInvolucrado;
    }
}
