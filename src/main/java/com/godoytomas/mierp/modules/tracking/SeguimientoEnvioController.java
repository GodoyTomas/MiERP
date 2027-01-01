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

    // --- TELEMETRÍA EN VIVO, MODO CHOFER MÓVIL & WEBHOOKS DE OPERADORES (v4.8) ---
    @GetMapping("/integracion-config")
    @RequiereModulo(CodigoModulo.M01_DASHBOARD_PRINCIPAL)
    public ResponseEntity<Map<String, Object>> obtenerConfigIntegracion() {
        return ResponseEntity.ok(seguimientoService.obtenerConfigIntegracionTelemetria(TenantContext.getEmpresaId()));
    }

    @PostMapping("/envios/{id}/sincronizar-externo")
    @RequiereModulo(CodigoModulo.M01_DASHBOARD_PRINCIPAL)
    @Auditable(modulo = "SEGUIMIENTO_GEOTRACK", accion = "SINCRONIZAR_API_EXTERNA")
    public ResponseEntity<Map<String, Object>> sincronizarExterno(@PathVariable Long id) {
        return ResponseEntity.ok(seguimientoService.sincronizarConApiExterna(TenantContext.getEmpresaId(), id));
    }

    @GetMapping("/chofer/{codigoInterno}")
    public ResponseEntity<Map<String, Object>> consultarViajeChofer(
            @PathVariable String codigoInterno,
            @RequestParam String token) {
        return ResponseEntity.ok(seguimientoService.consultarViajeChofer(codigoInterno, token));
    }

    @PostMapping("/chofer/{codigoInterno}/gps")
    public ResponseEntity<Map<String, Object>> recibirPingChofer(
            @PathVariable String codigoInterno,
            @RequestParam String token,
            @RequestBody SeguimientoEnvioService.TelemetriaGpsRequest request) {
        return ResponseEntity.ok(seguimientoService.recibirPingChofer(codigoInterno, token, request));
    }

    /**
     * Receptor universal compatible con apps/rastreadores Traccar Client y OsmAnd (GET o POST por query params).
     */
    @GetMapping("/telemetria-gps")
    public ResponseEntity<Map<String, Object>> recibirTelemetriaOsmAnd(
            @RequestParam(required = false) Long empresaId,
            @RequestParam String id,
            @RequestParam Double lat,
            @RequestParam Double lon,
            @RequestParam(required = false) Double speed,
            @RequestParam(required = false) Integer batt,
            @RequestParam(required = false) Double accuracy,
            @RequestParam(required = false) String ubicacion,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String token,
            @RequestHeader(value = "X-GeoTrack-Key", required = false) String headerKey) {
        String clave = (headerKey != null && !headerKey.isBlank()) ? headerKey : token;
        return ResponseEntity.ok(seguimientoService.recibirTelemetriaGps(
                empresaId, id, lat, lon, speed, batt, accuracy, ubicacion, estado, null, clave));
    }

    /**
     * Receptor JSON de telemetría GPS satelital para camiones propios/terceros y dispositivos IoT.
     */
    @PostMapping("/telemetria-gps")
    public ResponseEntity<Map<String, Object>> recibirTelemetriaJson(
            @RequestBody SeguimientoEnvioService.TelemetriaGpsRequest req,
            @RequestParam(required = false) String token,
            @RequestHeader(value = "X-GeoTrack-Key", required = false) String headerKey) {
        String clave = (headerKey != null && !headerKey.isBlank()) ? headerKey : token;
        return ResponseEntity.ok(seguimientoService.recibirTelemetriaGps(
                req.empresaId(), req.id(), req.lat(), req.lng(),
                req.velocidadKmh(), req.bateriaPct(), req.precisionGpsM(),
                req.ubicacion(), req.estado(), req.descripcion(), clave));
    }

    /**
     * Webhook entrante para operadores externos (Correo Argentino, Andreani, OCA, 17TRACK, AfterShip, AWB, AIS).
     */
    @PostMapping("/webhook-operador/{empresaId}")
    public ResponseEntity<Map<String, Object>> recibirWebhookOperador(
            @PathVariable Long empresaId,
            @RequestHeader(value = "X-GeoTrack-Key", required = false) String headerKey,
            @RequestParam(required = false) String token,
            @RequestBody SeguimientoEnvioService.WebhookOperadorRequest req) {
        return ResponseEntity.ok(seguimientoService.recibirWebhookOperadorExterno(empresaId, headerKey, token, req));
    }
}
