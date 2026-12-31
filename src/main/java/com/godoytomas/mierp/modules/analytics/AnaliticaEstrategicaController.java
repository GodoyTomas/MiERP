package com.godoytomas.mierp.modules.analytics;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/analitica")
@RequiereModulo(CodigoModulo.M49_INDICADORES_KPI)
public class AnaliticaEstrategicaController {

    private final AnaliticaEstrategicaService analiticaService;
    private final ObjetivoEstrategicoOKRRepository okrRepository;
    private final EmpresaRepository empresaRepository;

    public AnaliticaEstrategicaController(AnaliticaEstrategicaService analiticaService,
                                          ObjetivoEstrategicoOKRRepository okrRepository,
                                          EmpresaRepository empresaRepository) {
        this.analiticaService = analiticaService;
        this.okrRepository = okrRepository;
        this.empresaRepository = empresaRepository;
    }

    @GetMapping("/panel-360")
    public ResponseEntity<Map<String, Object>> obtenerPanel360() {
        return ResponseEntity.ok(analiticaService.construirPanel360(TenantContext.getEmpresaId()));
    }

    @GetMapping("/vision-studio")
    public ResponseEntity<Map<String, Object>> obtenerCuboVisionStudio(
            @RequestParam(defaultValue = "TODOS") String ejercicio,
            @RequestParam(defaultValue = "TODOS") String tipoProducto,
            @RequestParam(defaultValue = "TODOS") String condicionIva) {
        return ResponseEntity.ok(analiticaService.construirCuboVisionStudio(
                TenantContext.getEmpresaId(), ejercicio, tipoProducto, condicionIva));
    }

    @PostMapping("/gemelo-digital")
    public ResponseEntity<Map<String, Object>> simularGemeloDigital(
            @RequestBody AnaliticaEstrategicaService.GemeloDigitalRequest request) {
        return ResponseEntity.ok(analiticaService.simularGemeloDigital(TenantContext.getEmpresaId(), request));
    }

    /**
     * FUNCIÓN FUTURISTA: Dynamic Pricing IA + Protección Inflacionaria por SKU.
     */
    @PostMapping("/dynamic-pricing")
    public ResponseEntity<Map<String, Object>> calcularDynamicPricing(
            @RequestParam(defaultValue = "10") BigDecimal variacionDolarPct,
            @RequestParam(defaultValue = "35") BigDecimal margenObjetivoPct) {
        return ResponseEntity.ok(analiticaService.calcularDynamicPricingIa(
                TenantContext.getEmpresaId(), variacionDolarPct, margenObjetivoPct));
    }

    @PostMapping("/evolucion/snapshot-mes")
    @Auditable(modulo = "M49_INDICADORES_KPI", accion = "CAPTURAR_SNAPSHOT_EVOLUCION")
    public ResponseEntity<MetricaEvolucionMensual> capturarSnapshotMes() {
        return ResponseEntity.ok(analiticaService.capturarSnapshotMesActual(TenantContext.getEmpresaId()));
    }

    @PostMapping("/okrs")
    @Auditable(modulo = "M49_INDICADORES_KPI", accion = "CREAR_OBJETIVO_OKR")
    public ResponseEntity<ObjetivoEstrategicoOKR> crearOkr(@RequestBody ObjetivoEstrategicoOKR okr) {
        Long empresaId = TenantContext.getEmpresaId();
        if (okr.getTitulo() == null || okr.getTitulo().isBlank()) {
            throw new IllegalArgumentException("El título del objetivo OKR es obligatorio.");
        }
        if (okr.getValorMeta() == null || okr.getValorMeta().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La meta del OKR debe ser mayor a cero.");
        }
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        okr.setId(null); // Prevenir Mass Assignment
        okr.setEmpresa(empresa);
        if (okr.getArea() == null) okr.setArea(ObjetivoEstrategicoOKR.AreaEstrategica.VENTAS);
        if (okr.getTrimestre() == null || okr.getTrimestre().isBlank()) okr.setTrimestre("2026-Q4");
        if (okr.getValorActual() == null) okr.setValorActual(BigDecimal.ZERO);
        if (okr.getUnidad() == null || okr.getUnidad().isBlank()) okr.setUnidad("ARS");
        okr.setActivo(true);
        analiticaService.invalidarCachePanel(empresaId);
        return ResponseEntity.ok(okrRepository.save(okr));
    }

    @PostMapping("/okrs/{okrId}/progreso")
    @Auditable(modulo = "M49_INDICADORES_KPI", accion = "ACTUALIZAR_PROGRESO_OKR")
    public ResponseEntity<ObjetivoEstrategicoOKR> actualizarProgresoOkr(
            @PathVariable Long okrId,
            @RequestParam BigDecimal valorActual) {
        Long empresaId = TenantContext.getEmpresaId();
        ObjetivoEstrategicoOKR okr = okrRepository.findById(okrId)
                .orElseThrow(() -> new RecursoNoEncontradoException("OKR no encontrado: " + okrId));
        if (!okr.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El OKR no pertenece a la empresa activa.");
        }
        okr.setValorActual(valorActual);
        analiticaService.invalidarCachePanel(empresaId);
        return ResponseEntity.ok(okrRepository.save(okr));
    }

    @GetMapping(value = "/reporte-ejecutivo-csv", produces = "text/csv")
    public ResponseEntity<String> descargarReporteEjecutivo() {
        String csv = analiticaService.exportarEvolucionCsv(TenantContext.getEmpresaId());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"evolucion-ejecutiva-mierp.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }
}
