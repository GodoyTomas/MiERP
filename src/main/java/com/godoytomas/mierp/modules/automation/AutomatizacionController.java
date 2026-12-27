package com.godoytomas.mierp.modules.automation;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.security.AntiFraudeService;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/automatizacion")
public class AutomatizacionController {

    private final ReglaWorkflowRepository workflowRepository;
    private final WebhookSubscripcionRepository webhookRepository;
    private final EventoOutboxRepository outboxRepository;
    private final AutomatizacionService automatizacionService;
    private final EmpresaRepository empresaRepository;
    private final AntiFraudeService antiFraudeService;

    public AutomatizacionController(ReglaWorkflowRepository workflowRepository,
                                    WebhookSubscripcionRepository webhookRepository,
                                    EventoOutboxRepository outboxRepository,
                                    AutomatizacionService automatizacionService,
                                    EmpresaRepository empresaRepository,
                                    AntiFraudeService antiFraudeService) {
        this.workflowRepository = workflowRepository;
        this.webhookRepository = webhookRepository;
        this.outboxRepository = outboxRepository;
        this.automatizacionService = automatizacionService;
        this.empresaRepository = empresaRepository;
        this.antiFraudeService = antiFraudeService;
    }

    @GetMapping("/workflows")
    @RequiereModulo(CodigoModulo.M53_AUTOMATIZACION_PROCESOS)
    public ResponseEntity<List<ReglaWorkflow>> listarWorkflows() {
        return ResponseEntity.ok(workflowRepository.findByEmpresaIdOrderByIdDesc(TenantContext.getEmpresaId()));
    }

    @PostMapping("/workflows")
    @RequiereModulo(CodigoModulo.M53_AUTOMATIZACION_PROCESOS)
    @Auditable(modulo = "M53_AUTOMATIZACION_PROCESOS", accion = "CREAR_WORKFLOW_NOCODE")
    public ResponseEntity<ReglaWorkflow> crearWorkflow(@RequestBody ReglaWorkflow regla) {
        Long empresaId = TenantContext.getEmpresaId();
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        if (regla.getNombre() == null || regla.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la regla de workflow es obligatorio.");
        }
        regla.setId(null); // Prevenir Mass Assignment
        regla.setEmpresa(empresa);
        if (regla.getDisparador() == null) regla.setDisparador(ReglaWorkflow.TipoDisparador.VENTA_ALTO_MONTO);
        if (regla.getAccion() == null) regla.setAccion(ReglaWorkflow.TipoAccion.NOTIFICAR_GERENCIA);
        if (regla.getMontoUmbral() == null) regla.setMontoUmbral(BigDecimal.ZERO);
        regla.setActiva(true);
        return ResponseEntity.ok(workflowRepository.save(regla));
    }

    @GetMapping("/webhooks")
    @RequiereModulo(CodigoModulo.M61_API_INTEGRACIONES)
    public ResponseEntity<List<WebhookSubscripcion>> listarWebhooks() {
        return ResponseEntity.ok(webhookRepository.findByEmpresaIdAndActivoTrue(TenantContext.getEmpresaId()));
    }

    @PostMapping("/webhooks")
    @RequiereModulo(CodigoModulo.M61_API_INTEGRACIONES)
    @Auditable(modulo = "M61_API_INTEGRACIONES", accion = "REGISTRAR_WEBHOOK")
    public ResponseEntity<WebhookSubscripcion> registrarWebhook(@RequestBody WebhookSubscripcion webhook) {
        Long empresaId = TenantContext.getEmpresaId();
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        antiFraudeService.validarUrlWebhookSegura(empresaId, webhook.getUrlDestino());
        webhook.setId(null); // Prevenir Mass Assignment
        webhook.setEmpresa(empresa);
        if (webhook.getNombreIntegracion() == null || webhook.getNombreIntegracion().isBlank()) {
            webhook.setNombreIntegracion("Integración Externa");
        }
        if (webhook.getEventoSuscripto() == null || webhook.getEventoSuscripto().isBlank()) {
            webhook.setEventoSuscripto("TODOS");
        }
        if (webhook.getSecretoHmac() == null || webhook.getSecretoHmac().isBlank()) {
            webhook.setSecretoHmac("whsec_" + UUID.randomUUID().toString().replace("-", ""));
        }
        webhook.setActivo(true);
        return ResponseEntity.ok(webhookRepository.save(webhook));
    }

    @GetMapping("/outbox")
    @RequiereModulo(CodigoModulo.M61_API_INTEGRACIONES)
    public ResponseEntity<List<EventoOutbox>> listarOutbox() {
        return ResponseEntity.ok(outboxRepository.findByEmpresaIdOrderByIdDesc(TenantContext.getEmpresaId()));
    }

    @PostMapping("/outbox/procesar")
    @RequiereModulo(CodigoModulo.M61_API_INTEGRACIONES)
    public ResponseEntity<Map<String, Object>> procesarOutbox() {
        return ResponseEntity.ok(automatizacionService.procesarOutboxPendiente(TenantContext.getEmpresaId()));
    }

    @PostMapping("/ecommerce/sync")
    @RequiereModulo(CodigoModulo.M66_ECOMMERCE)
    @Auditable(modulo = "M66_ECOMMERCE", accion = "SYNC_ECOMMERCE")
    public ResponseEntity<Map<String, Object>> sincronizarEcommerce(@RequestParam(defaultValue = "TIENDANUBE") String canal) {
        Long empresaId = TenantContext.getEmpresaId();
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        return ResponseEntity.ok(automatizacionService.sincronizarCatalogoEcommerce(empresa, canal));
    }
}
