package com.godoytomas.mierp.modules.ai;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * API REST del Consultor Experto en Ciencias Empresariales + Radar de Vencimientos/Stock/Novedades
 * + Exportador Multi-Formato (DOC, XLS, PPS) + MiERP Vision Studio / Motor MQL (v4.5).
 */
@RestController
@RequestMapping("/api/consultor")
@RequiereModulo(CodigoModulo.M01_DASHBOARD_PRINCIPAL)
public class ConsultorEmpresarialController {

    private final ConsultorEmpresarialService consultorService;
    private final MqlVisionStudioService visionStudioService;
    private final InformeExportService exportService;
    private final TenantBiSnapshotService snapshotService;

    public ConsultorEmpresarialController(ConsultorEmpresarialService consultorService,
                                          MqlVisionStudioService visionStudioService,
                                          InformeExportService exportService,
                                          TenantBiSnapshotService snapshotService) {
        this.consultorService = consultorService;
        this.visionStudioService = visionStudioService;
        this.exportService = exportService;
        this.snapshotService = snapshotService;
    }

    @PostMapping("/analizar")
    public ResponseEntity<Map<String, Object>> analizarYGenerarGraficos(
            @RequestBody(required = false) ConsultorEmpresarialService.ConsultaConsultorRequest request) {
        return ResponseEntity.ok(consultorService.analizarYGenerarGraficos(TenantContext.getEmpresaId(), request));
    }

    @GetMapping("/radar-novedades")
    public ResponseEntity<Map<String, Object>> obtenerRadarNovedades() {
        return ResponseEntity.ok(consultorService.obtenerRadarNovedadesYVencimientos(TenantContext.getEmpresaId()));
    }

    @GetMapping("/demos/{codigo}")
    public ResponseEntity<Map<String, Object>> obtenerInformeDemo(@PathVariable String codigo) {
        return ResponseEntity.ok(consultorService.generarInformeDemo(TenantContext.getEmpresaId(), codigo));
    }

    @GetMapping("/datasets")
    public ResponseEntity<List<Map<String, Object>>> listarDatasetsDisponibles() {
        return ResponseEntity.ok(consultorService.listarDatasetsDisponibles(TenantContext.getEmpresaId()));
    }

    @GetMapping("/pool-estado")
    public ResponseEntity<Map<String, Object>> obtenerEstadoPoolClaves() {
        return ResponseEntity.ok(consultorService.obtenerEstadoPool());
    }

    @PostMapping("/exportar-informe")
    @Auditable(modulo = "VISION_STUDIO", accion = "EXPORTAR_INFORME_EJECUTIVO")
    public ResponseEntity<byte[]> exportarInformeMultiFormato(
            @RequestParam(defaultValue = "DOC") String formato,
            @RequestBody Map<String, Object> informePayload) {
        Long empresaId = TenantContext.getEmpresaId();
        String razonSocialReal = snapshotService.obtenerSnapshot(empresaId, false).dashboard().getRazonSocialEmpresa();
        Map<String, Object> radar = consultorService.obtenerRadarNovedadesYVencimientos(empresaId);
        InformeExportService.ExportedReport file = exportService.generarArchivo(formato, razonSocialReal, informePayload, radar);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.filename() + "\"")
                .contentType(MediaType.parseMediaType(file.contentType()))
                .body(file.bytes());
    }

    // === MIERP VISION STUDIO: LABORATORIO MANUAL, RELACIONES, MATRIZ 2D & FÓRMULAS MQL ===

    @GetMapping("/modelo-relacional")
    public ResponseEntity<Map<String, Object>> obtenerModeloRelacional(
            @RequestParam(defaultValue = "false") boolean refrescar) {
        return ResponseEntity.ok(visionStudioService.obtenerModeloRelacional(TenantContext.getEmpresaId(), refrescar));
    }

    @PostMapping("/relaciones")
    @Auditable(modulo = "VISION_STUDIO", accion = "CREAR_RELACION_MODELO")
    public ResponseEntity<Map<String, Object>> crearRelacionPersonalizada(
            @RequestBody MqlVisionStudioService.RelacionRequest request) {
        return ResponseEntity.ok(visionStudioService.crearRelacionPersonalizada(TenantContext.getEmpresaId(), request));
    }

    @DeleteMapping("/relaciones/{id}")
    @Auditable(modulo = "VISION_STUDIO", accion = "ELIMINAR_RELACION_MODELO")
    public ResponseEntity<Map<String, Object>> eliminarRelacionPersonalizada(@PathVariable String id) {
        return ResponseEntity.ok(visionStudioService.eliminarRelacionPersonalizada(TenantContext.getEmpresaId(), id));
    }

    @PostMapping("/manual-query")
    public ResponseEntity<Map<String, Object>> ejecutarConsultaManual(
            @RequestBody MqlVisionStudioService.ManualVisionQueryRequest request) {
        return ResponseEntity.ok(visionStudioService.ejecutarConsultaManual(TenantContext.getEmpresaId(), request));
    }

    @PostMapping("/matriz-pivote")
    public ResponseEntity<Map<String, Object>> ejecutarMatrizPivote(
            @RequestBody MqlVisionStudioService.MatrizPivoteRequest request) {
        return ResponseEntity.ok(visionStudioService.ejecutarMatrizPivote(TenantContext.getEmpresaId(), request));
    }

    @PostMapping("/mql/evaluar")
    public ResponseEntity<Map<String, Object>> evaluarFormulaMql(
            @RequestBody MqlVisionStudioService.MqlEvalRequest request) {
        return ResponseEntity.ok(visionStudioService.evaluarFormulaMql(TenantContext.getEmpresaId(), request));
    }
}
