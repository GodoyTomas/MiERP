package com.godoytomas.mierp.modules.tracking;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * API REST de MiERP GeoTrack Multimodal (v4.7):
 * Camión Propio, Camión Contratado (Terceros), Correo, Avión (AWB), Barco (B/L) y Multimodal.
 */
@RestController
@RequestMapping("/api/seguimiento")
public class SeguimientoEnvioController {

    private final SeguimientoEnvioService seguimientoService;

    public SeguimientoEnvioController(SeguimientoEnvioService seguimientoService) {
        this.seguimientoService = seguimientoService;
    }

    @GetMapping("/envios")
    @RequiereModulo(CodigoModulo.M01_DASHBOARD_PRINCIPAL)
    public ResponseEntity<List<Map<String, Object>>> listarEnvios(
            @RequestParam(defaultValue = "TODOS") String tipo,
            @RequestParam(defaultValue = "TODOS") String modo,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(seguimientoService.listarEnvios(TenantContext.getEmpresaId(), tipo, modo, q));
    }

    @GetMapping("/buscar")
    @RequiereModulo(CodigoModulo.M01_DASHBOARD_PRINCIPAL)
    public ResponseEntity<Map<String, Object>> buscarPorCodigo(@RequestParam String codigo) {
        return ResponseEntity.ok(seguimientoService.buscarPorCodigo(TenantContext.getEmpresaId(), codigo));
    }

    @GetMapping("/hubs")
    @RequiereModulo(CodigoModulo.M01_DASHBOARD_PRINCIPAL)
    public ResponseEntity<List<SeguimientoEnvioService.HubGeografico>> listarHubs() {
        return ResponseEntity.ok(seguimientoService.listarHubsGeograficos());
    }

    @GetMapping("/recomendar-transporte")
    @RequiereModulo(CodigoModulo.M01_DASHBOARD_PRINCIPAL)
    public ResponseEntity<Map<String, Object>> recomendarTransporte(
            @RequestParam(defaultValue = "VENTA") String tipoOperacion,
            @RequestParam(required = false) Double pesoKg,
            @RequestParam(defaultValue = "false") boolean urgente,
            @RequestParam(required = false) String origenCiudad,
            @RequestParam(required = false) String destinoCiudad) {
        return ResponseEntity.ok(seguimientoService.recomendarTransporte(
                tipoOperacion, pesoKg, urgente, origenCiudad, destinoCiudad));
    }

    @PostMapping("/envios")
    @RequiereModulo(CodigoModulo.M01_DASHBOARD_PRINCIPAL)
    @Auditable(modulo = "SEGUIMIENTO_GEOTRACK", accion = "CREAR_SEGUIMIENTO_MULTIMODAL")
    public ResponseEntity<Map<String, Object>> crearSeguimiento(
            @RequestBody SeguimientoEnvioService.CrearEnvioRequest request) {
        return ResponseEntity.ok(seguimientoService.crearSeguimiento(TenantContext.getEmpresaId(), request));
    }

    @PostMapping("/envios/{id}/hitos")
    @RequiereModulo(CodigoModulo.M01_DASHBOARD_PRINCIPAL)
    @Auditable(modulo = "SEGUIMIENTO_GEOTRACK", accion = "REGISTRAR_HITO_GPS")
    public ResponseEntity<Map<String, Object>> registrarHito(
            @PathVariable Long id,
            @RequestBody SeguimientoEnvioService.RegistrarHitoRequest request) {
        return ResponseEntity.ok(seguimientoService.registrarHitoUbicacion(TenantContext.getEmpresaId(), id, request));
    }

    @GetMapping("/publico/{codigoInterno}")
    public ResponseEntity<Map<String, Object>> consultarPublico(
            @PathVariable String codigoInterno,
            @RequestParam String token) {
        return ResponseEntity.ok(seguimientoService.consultarPublicoVerificado(codigoInterno, token));
    }
}
