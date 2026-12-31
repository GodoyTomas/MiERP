package com.godoytomas.mierp.modules.decision;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * API REST del Decision Intelligence OS (v4.0):
 * Accesible para todos los perfiles autenticados (Jefes/Directores y Empleados operativos) bajo aislamiento multi-tenant.
 */
@RestController
@RequestMapping("/api/decisiones")
@RequiereModulo(CodigoModulo.M01_DASHBOARD_PRINCIPAL)
public class DecisionController {

    private final DecisionIntelligenceService decisionService;

    public DecisionController(DecisionIntelligenceService decisionService) {
        this.decisionService = decisionService;
    }

    @GetMapping("/briefing")
    public ResponseEntity<Map<String, Object>> obtenerBriefingDual(
            @RequestParam(defaultValue = "AUTO") String modo) {
        return ResponseEntity.ok(decisionService.generarBriefingDual(TenantContext.getEmpresaId(), modo));
    }

    @PostMapping("/deal-advisor")
    public ResponseEntity<Map<String, Object>> evaluarDeal(
            @RequestBody DecisionIntelligenceService.DealAdvisorRequest request) {
        return ResponseEntity.ok(decisionService.evaluarNegociacionDeal(TenantContext.getEmpresaId(), request));
    }

    @PostMapping("/deal-advisor/escalar")
    @Auditable(modulo = "DECISION_OS", accion = "ESCALAR_DEAL_CUATRO_OJOS")
    public ResponseEntity<Map<String, Object>> escalarDealCuatroOjos(
            @RequestBody DecisionIntelligenceService.DealAdvisorRequest request) {
        return ResponseEntity.ok(decisionService.escalarNegociacionCuatroOjos(TenantContext.getEmpresaId(), request));
    }

    @PostMapping("/monte-carlo")
    public ResponseEntity<Map<String, Object>> simularMonteCarlo(
            @RequestBody(required = false) DecisionIntelligenceService.MonteCarloRequest request) {
        return ResponseEntity.ok(decisionService.simularMonteCarlo(TenantContext.getEmpresaId(), request));
    }

    @GetMapping("/diario")
    public ResponseEntity<List<DecisionEstrategica>> listarDecisiones() {
        return ResponseEntity.ok(decisionService.listarDecisiones(TenantContext.getEmpresaId()));
    }

    @PostMapping("/diario")
    @Auditable(modulo = "DECISION_OS", accion = "REGISTRAR_DECISION_ESTRATEGICA")
    public ResponseEntity<DecisionEstrategica> registrarDecision(
            @RequestBody DecisionIntelligenceService.DecisionRequest request) {
        return ResponseEntity.ok(decisionService.registrarDecision(TenantContext.getEmpresaId(), request));
    }

    @PostMapping("/diario/{id}/post-mortem")
    @Auditable(modulo = "DECISION_OS", accion = "EVALUAR_POST_MORTEM_DECISION")
    public ResponseEntity<DecisionEstrategica> evaluarPostMortem(@PathVariable Long id) {
        return ResponseEntity.ok(decisionService.evaluarPostMortem(TenantContext.getEmpresaId(), id));
    }

    @PostMapping("/boardroom")
    public ResponseEntity<Map<String, Object>> debatirSalaDirectorio(
            @RequestBody DecisionIntelligenceService.BoardroomRequest request) {
        String dilema = request != null ? request.dilema() : null;
        return ResponseEntity.ok(decisionService.debatirSalaDirectorio(TenantContext.getEmpresaId(), dilema));
    }
}
