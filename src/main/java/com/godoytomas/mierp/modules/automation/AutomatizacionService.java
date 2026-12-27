package com.godoytomas.mierp.modules.automation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.godoytomas.mierp.core.security.AntiFraudeService;
import com.godoytomas.mierp.core.security.AprobacionProcesoCritico;
import com.godoytomas.mierp.core.security.AprobacionProcesoCriticoRepository;
import com.godoytomas.mierp.core.security.SecurityThreatMonitorService;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.modules.inventory.Producto;
import com.godoytomas.mierp.modules.inventory.ProductoRepository;
import com.godoytomas.mierp.modules.purchases.MercaderiaRecibidaEvent;
import com.godoytomas.mierp.modules.purchases.OrdenCompra;
import com.godoytomas.mierp.modules.sales.ComprobanteVenta;
import com.godoytomas.mierp.modules.sales.VentaConfirmadaEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Motor Autopilot ERP (M53 + M61 + M66):
 * - Ejecuta acciones reales en Workflows No-Code (Cuatro Ojos, Webhooks, Alertas, Reposición)
 * - Procesa Outbox SIN retener conexiones JDBC/HikariCP durante llamadas HTTP externas (vital para pool=2)
 */
@Service
public class AutomatizacionService {

    private final ReglaWorkflowRepository workflowRepository;
    private final WebhookSubscripcionRepository webhookRepository;
    private final EventoOutboxRepository outboxRepository;
    private final ProductoRepository productoRepository;
    private final AprobacionProcesoCriticoRepository aprobacionRepository;
    private final SecurityThreatMonitorService threatMonitorService;
    private final ObjectMapper objectMapper;
    private final AntiFraudeService antiFraudeService;

    public AutomatizacionService(ReglaWorkflowRepository workflowRepository,
                                 WebhookSubscripcionRepository webhookRepository,
                                 EventoOutboxRepository outboxRepository,
                                 ProductoRepository productoRepository,
                                 AprobacionProcesoCriticoRepository aprobacionRepository,
                                 SecurityThreatMonitorService threatMonitorService,
                                 ObjectMapper objectMapper,
                                 AntiFraudeService antiFraudeService) {
        this.workflowRepository = workflowRepository;
        this.webhookRepository = webhookRepository;
        this.outboxRepository = outboxRepository;
        this.productoRepository = productoRepository;
        this.aprobacionRepository = aprobacionRepository;
        this.threatMonitorService = threatMonitorService;
        this.objectMapper = objectMapper;
        this.antiFraudeService = antiFraudeService;
    }

    @EventListener
    public void alConfirmarVenta(VentaConfirmadaEvent event) {
        ComprobanteVenta comp = event.getComprobante();
        Empresa empresa = comp.getEmpresa();
        if (empresa == null) return;

        String ref = comp.getTipo() + " " + comp.getPuntoVenta() + "-" + comp.getNumeroComprobante();
        if (empresa.getModulosActivos().contains(CodigoModulo.M53_AUTOMATIZACION_PROCESOS)) {
            evaluarYEjecutarWorkflows(empresa, ReglaWorkflow.TipoDisparador.VENTA_CONFIRMADA, comp.getTotalFinal(), ref);
            evaluarYEjecutarWorkflows(empresa, ReglaWorkflow.TipoDisparador.VENTA_ALTO_MONTO, comp.getTotalFinal(), ref);
        }

        if (empresa.getModulosActivos().contains(CodigoModulo.M61_API_INTEGRACIONES)
                || empresa.getModulosActivos().contains(CodigoModulo.M66_ECOMMERCE)) {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("comprobanteId", comp.getId());
            payload.put("tipo", comp.getTipo().name());
            payload.put("numero", comp.getNumeroComprobante());
            payload.put("total", comp.getTotalFinal());
            payload.put("cae", comp.getCaeArca());
            encolarOutbox(empresa, "VENTA_CONFIRMADA", String.valueOf(comp.getId()), payload);
        }
    }

    @EventListener
    public void alRecibirMercaderia(MercaderiaRecibidaEvent event) {
        OrdenCompra orden = event.getOrdenCompra();
        Empresa empresa = orden.getEmpresa();
        if (empresa == null) return;

        if (empresa.getModulosActivos().contains(CodigoModulo.M53_AUTOMATIZACION_PROCESOS)) {
            evaluarYEjecutarWorkflows(empresa, ReglaWorkflow.TipoDisparador.MERCADERIA_RECIBIDA,
                    orden.getTotalEstimado(), orden.getNumeroOrden());
        }
        if (empresa.getModulosActivos().contains(CodigoModulo.M61_API_INTEGRACIONES)
                || empresa.getModulosActivos().contains(CodigoModulo.M66_ECOMMERCE)) {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("ordenCompraId", orden.getId());
            payload.put("numeroOrden", orden.getNumeroOrden());
            payload.put("totalEstimado", orden.getTotalEstimado());
            encolarOutbox(empresa, "COMPRA_RECIBIDA", String.valueOf(orden.getId()), payload);
        }
    }

    /**
     * Autopilot Real: además de contabilizar la ejecución, ejecuta efectivamente la acción configurada.
     */
    private void evaluarYEjecutarWorkflows(Empresa empresa, ReglaWorkflow.TipoDisparador disparador, BigDecimal monto, String referencia) {
        List<ReglaWorkflow> reglas = workflowRepository.findByEmpresaIdAndDisparadorAndActivaTrue(empresa.getId(), disparador);
        BigDecimal valor = monto != null ? monto : BigDecimal.ZERO;
        for (ReglaWorkflow regla : reglas) {
            BigDecimal umbral = regla.getMontoUmbral() != null ? regla.getMontoUmbral() : BigDecimal.ZERO;
            if (valor.compareTo(umbral) >= 0) {
                regla.setVecesEjecutada((regla.getVecesEjecutada() != null ? regla.getVecesEjecutada() : 0) + 1);
                workflowRepository.save(regla);

                switch (regla.getAccion()) {
                    case SOLICITAR_APROBACION -> aprobacionRepository.save(AprobacionProcesoCritico.builder()
                            .empresa(empresa)
                            .tipoProceso("WORKFLOW_" + disparador.name())
                            .descripcion("[Autopilot: " + regla.getNombre() + "] Revisión automática de " + referencia)
                            .montoInvolucrado(valor)
                            .usuarioSolicitante(TenantContext.getUsuarioActual().toLowerCase())
                            .estado(AprobacionProcesoCritico.EstadoAprobacion.PENDIENTE_SEGUNDA_FIRMA)
                            .build());
                    case DISPARAR_WEBHOOK -> encolarOutbox(empresa, "WORKFLOW_" + disparador.name(), referencia, Map.of(
                            "regla", regla.getNombre(),
                            "referencia", referencia,
                            "monto", valor,
                            "timestamp", LocalDateTime.now().toString()
                    ));
                    case NOTIFICAR_GERENCIA -> threatMonitorService.registrarIncidente(empresa.getId(), "MEDIA",
                            "AUTOPILOT_NOTIFICACION", regla.getNombre(),
                            "Regla '" + regla.getNombre() + "' disparada por " + referencia + " ($" + valor + ").");
                    case CREAR_OC_BORRADOR -> encolarOutbox(empresa, "AUTOPILOT_REPOSICION", referencia, Map.of(
                            "regla", regla.getNombre(),
                            "origen", referencia,
                            "accion", "SUGERIR_OC_REPOSICION"
                    ));
                }
            }
        }
    }

    public EventoOutbox encolarOutbox(Empresa empresa, String tipoEvento, String agregadoId, Map<String, Object> payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            return outboxRepository.save(EventoOutbox.builder()
                    .empresa(empresa)
                    .tipoEvento(tipoEvento)
                    .agregadoId(agregadoId)
                    .payloadJson(json)
                    .estado(EventoOutbox.EstadoOutbox.PENDIENTE)
                    .build());
        } catch (Exception ex) {
            throw new IllegalStateException("Error serializando evento Outbox.", ex);
        }
    }

    /**
     * SIN @Transactional global: realiza las llamadas HTTP externas FUERA de la transacción de BD
     * para jamás bloquear el pool de conexiones de Filess.io (pool=2).
     */
    public Map<String, Object> procesarOutboxPendiente(Long empresaId) {
        List<EventoOutbox> pendientes = outboxRepository.findByEmpresaIdAndEstado(empresaId, EventoOutbox.EstadoOutbox.PENDIENTE);
        List<WebhookSubscripcion> webhooks = webhookRepository.findByEmpresaIdAndActivoTrue(empresaId);

        int entregados = 0;
        int errores = 0;
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();

        for (EventoOutbox evento : pendientes) {
            List<WebhookSubscripcion> destinos = webhooks.stream()
                    .filter(w -> "TODOS".equalsIgnoreCase(w.getEventoSuscripto())
                            || w.getEventoSuscripto().equalsIgnoreCase(evento.getTipoEvento()))
                    .toList();

            if (destinos.isEmpty()) {
                evento.setEstado(EventoOutbox.EstadoOutbox.ENTREGADO);
                evento.setUltimoResultado("Procesado internamente (sin webhooks externos suscriptos).");
                evento.setFechaProcesamiento(LocalDateTime.now());
                outboxRepository.save(evento);
                entregados++;
                continue;
            }

            boolean okTodos = true;
            StringBuilder log = new StringBuilder();
            for (WebhookSubscripcion wh : destinos) {
                try {
                    antiFraudeService.validarUrlWebhookSegura(empresaId, wh.getUrlDestino());
                    String firma = firmarHmac(evento.getPayloadJson(), wh.getSecretoHmac());
                    HttpRequest req = HttpRequest.newBuilder()
                            .uri(URI.create(wh.getUrlDestino()))
                            .header("Content-Type", "application/json")
                            .header("X-MiERP-Event", evento.getTipoEvento())
                            .header("X-MiERP-Signature-256", "sha256=" + firma)
                            .timeout(Duration.ofSeconds(4))
                            .POST(HttpRequest.BodyPublishers.ofString(evento.getPayloadJson()))
                            .build();
                    HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
                    if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                        log.append(wh.getNombreIntegracion()).append(":HTTP ").append(resp.statusCode()).append("; ");
                    } else {
                        okTodos = false;
                        log.append(wh.getNombreIntegracion()).append(":HTTP ").append(resp.statusCode()).append("; ");
                    }
                } catch (Exception ex) {
                    okTodos = false;
                    log.append(wh.getNombreIntegracion()).append(":ERROR(").append(ex.getMessage()).append("); ");
                }
            }

            evento.setReintentos((evento.getReintentos() != null ? evento.getReintentos() : 0) + 1);
            evento.setFechaProcesamiento(LocalDateTime.now());
            String resText = log.toString();
            evento.setUltimoResultado(resText.length() > 290 ? resText.substring(0, 290) : resText);
            if (okTodos) {
                evento.setEstado(EventoOutbox.EstadoOutbox.ENTREGADO);
                entregados++;
            } else {
                evento.setEstado(EventoOutbox.EstadoOutbox.ERROR);
                errores++;
            }
            outboxRepository.save(evento);
        }

        Map<String, Object> resumen = new LinkedHashMap<>();
        resumen.put("procesados", pendientes.size());
        resumen.put("entregados", entregados);
        resumen.put("errores", errores);
        return resumen;
    }

    @Transactional
    public Map<String, Object> sincronizarCatalogoEcommerce(Empresa empresa, String canal) {
        List<Producto> activos = productoRepository.findByEmpresaIdAndActivoTrue(empresa.getId());
        String canalNorm = (canal != null && !canal.isBlank()) ? canal.trim().toUpperCase() : "TIENDANUBE";

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("canal", canalNorm);
        payload.put("cantidadArticulos", activos.size());
        payload.put("skus", activos.stream().map(Producto::getSku).toList());
        payload.put("timestamp", LocalDateTime.now().toString());

        EventoOutbox ev = encolarOutbox(empresa, "ECOMMERCE_CATALOG_SYNC", canalNorm, payload);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("canal", canalNorm);
        resp.put("productosSincronizados", activos.size());
        resp.put("outboxEventId", ev.getId());
        resp.put("estado", "ENCOLADO_EN_OUTBOX");
        resp.put("mensaje", "Catálogo sincronizado para " + canalNorm + " (" + activos.size() + " artículos).");
        return resp;
    }

    private String firmarHmac(String payload, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
    }
}
