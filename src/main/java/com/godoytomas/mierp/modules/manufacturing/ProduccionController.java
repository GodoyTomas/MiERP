package com.godoytomas.mierp.modules.manufacturing;

import com.godoytomas.mierp.core.security.BovedaCriptograficaService;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import com.godoytomas.mierp.modules.inventory.Deposito;
import com.godoytomas.mierp.modules.inventory.DepositoRepository;
import com.godoytomas.mierp.modules.inventory.ExistenciaStock;
import com.godoytomas.mierp.modules.inventory.ExistenciaStockRepository;
import com.godoytomas.mierp.modules.inventory.MovimientoStock;
import com.godoytomas.mierp.modules.inventory.MovimientoStockRepository;
import com.godoytomas.mierp.modules.inventory.Producto;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Módulos 40, 41, 42, 44 y 46: Manufactura 4.0 con MRP real, descuento automático de insumos BOM,
 * ingreso de producto terminado al stock y sellado Ed25519 al finalizar (sin falso TAMPERING).
 */
@RestController
@RequestMapping("/api/produccion")
@RequiereModulo(CodigoModulo.M40_GESTION_PRODUCCION)
public class ProduccionController {

    private final OrdenProduccionRepository ordenProduccionRepository;
    private final FormulaMaterialBOMRepository formulaRepository;
    private final DepositoRepository depositoRepository;
    private final ExistenciaStockRepository existenciaRepository;
    private final MovimientoStockRepository movimientoRepository;
    private final EmpresaRepository empresaRepository;
    private final BovedaCriptograficaService bovedaService;

    public ProduccionController(OrdenProduccionRepository ordenProduccionRepository,
                                FormulaMaterialBOMRepository formulaRepository,
                                DepositoRepository depositoRepository,
                                ExistenciaStockRepository existenciaRepository,
                                MovimientoStockRepository movimientoRepository,
                                EmpresaRepository empresaRepository,
                                BovedaCriptograficaService bovedaService) {
        this.ordenProduccionRepository = ordenProduccionRepository;
        this.formulaRepository = formulaRepository;
        this.depositoRepository = depositoRepository;
        this.existenciaRepository = existenciaRepository;
        this.movimientoRepository = movimientoRepository;
        this.empresaRepository = empresaRepository;
        this.bovedaService = bovedaService;
    }

    @GetMapping("/ordenes")
    public ResponseEntity<List<OrdenProduccion>> listarOrdenes() {
        return ResponseEntity.ok(ordenProduccionRepository.findByEmpresaIdOrderByFechaInicioDesc(TenantContext.getEmpresaId()));
    }

    @GetMapping("/formulas")
    public ResponseEntity<List<FormulaMaterialBOM>> listarFormulasBom() {
        return ResponseEntity.ok(formulaRepository.findByEmpresaIdAndActivaTrue(TenantContext.getEmpresaId()));
    }

    /**
     * FUNCIÓN FUTURISTA INDUSTRIA 4.0: Explosión MRP Real.
     * Analiza fórmulas BOM vs stock actual de insumos y sugiere qué materias primas comprar y cuánto se puede fabricar hoy.
     */
    @GetMapping("/mrp-sugerencias")
    @RequiereModulo(CodigoModulo.M41_PLANIFICACION_MRP)
    public ResponseEntity<Map<String, Object>> calcularMrpSugerencias() {
        Long empresaId = TenantContext.getEmpresaId();
        List<FormulaMaterialBOM> formulas = formulaRepository.findByEmpresaIdAndActivaTrue(empresaId);
        List<ExistenciaStock> existencias = existenciaRepository.findAllByEmpresaId(empresaId);

        Map<Long, BigDecimal> stockPorProducto = new HashMap<>();
        for (ExistenciaStock ex : existencias) {
            stockPorProducto.merge(ex.getProducto().getId(), ex.getCantidadDisponible(), BigDecimal::add);
        }

        List<Map<String, Object>> analisisFormulas = new ArrayList<>();
        List<Map<String, Object>> faltantesInsumos = new ArrayList<>();

        for (FormulaMaterialBOM f : formulas) {
            BigDecimal maxFabricable = null;
            BigDecimal costoUnitarioInsumos = BigDecimal.ZERO;

            for (ComponenteBOM comp : f.getInsumosRequeridos()) {
                Producto insumo = comp.getInsumo();
                BigDecimal req = comp.getCantidadNecesariaPorUnidad();
                BigDecimal disp = stockPorProducto.getOrDefault(insumo.getId(), BigDecimal.ZERO);
                if (req != null && req.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal posible = disp.divide(req, 0, RoundingMode.FLOOR);
                    maxFabricable = (maxFabricable == null) ? posible : maxFabricable.min(posible);
                    if (insumo.getCostoReposicion() != null) {
                        costoUnitarioInsumos = costoUnitarioInsumos.add(insumo.getCostoReposicion().multiply(req));
                    }
                    BigDecimal paraLote10 = req.multiply(BigDecimal.TEN);
                    if (disp.compareTo(paraLote10) < 0) {
                        Map<String, Object> falt = new LinkedHashMap<>();
                        falt.put("formula", f.getNombreFormula());
                        falt.put("insumoId", insumo.getId());
                        falt.put("insumoNombre", insumo.getNombre());
                        falt.put("sku", insumo.getSku());
                        falt.put("stockActual", disp);
                        falt.put("requeridoLote10", paraLote10);
                        falt.put("sugerenciaCompra", paraLote10.subtract(disp).setScale(2, RoundingMode.HALF_UP));
                        faltantesInsumos.add(falt);
                    }
                }
            }

            BigDecimal mo = f.getCostoManoObraUnitario() != null ? f.getCostoManoObraUnitario() : BigDecimal.ZERO;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("formulaId", f.getId());
            item.put("nombreFormula", f.getNombreFormula());
            item.put("productoTerminado", f.getProductoTerminado() != null ? f.getProductoTerminado().getNombre() : "N/A");
            item.put("stockActualTerminado", f.getProductoTerminado() != null
                    ? stockPorProducto.getOrDefault(f.getProductoTerminado().getId(), BigDecimal.ZERO) : BigDecimal.ZERO);
            item.put("capacidadFabricacionHoy", maxFabricable != null ? maxFabricable : BigDecimal.ZERO);
            item.put("costoUnitarioTeorico", costoUnitarioInsumos.add(mo).setScale(2, RoundingMode.HALF_UP));
            analisisFormulas.add(item);
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("formulasAnalizadas", analisisFormulas);
        resp.put("faltantesParaLote10", faltantesInsumos);
        return ResponseEntity.ok(resp);
    }

    // Módulo 41 y 46: Lanza orden cargando la fórmula BOM real desde BD (NO confía en costos del JSON!)
    @PostMapping("/ordenes")
    @RequiereModulo(CodigoModulo.M41_PLANIFICACION_MRP)
    @Transactional
    public ResponseEntity<OrdenProduccion> lanzarOrdenProduccion(@RequestBody OrdenProduccion orden) {
        Long empresaId = TenantContext.getEmpresaId();
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        if (orden.getFormula() == null || orden.getFormula().getId() == null) {
            throw new IllegalArgumentException("Debe seleccionar una fórmula BOM válida.");
        }
        FormulaMaterialBOM formulaReal = formulaRepository.findById(orden.getFormula().getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Fórmula BOM no encontrada: " + orden.getFormula().getId()));
        if (!formulaReal.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("La fórmula BOM no pertenece a la empresa activa.");
        }

        Deposito depDefault = depositoRepository.findByEmpresaIdAndActivoTrue(empresaId).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("La empresa no posee depósitos configurados."));

        Deposito depOrigen = resolverDeposito(empresaId, orden.getDepositoOrigenInsumos(), depDefault);
        Deposito depDestino = resolverDeposito(empresaId, orden.getDepositoDestinoTerminados(), depDefault);

        BigDecimal cantidad = (orden.getCantidadPlanificada() != null && orden.getCantidadPlanificada().compareTo(BigDecimal.ZERO) > 0)
                ? orden.getCantidadPlanificada() : BigDecimal.ONE;

        BigDecimal costoInsumosPorUnidad = BigDecimal.ZERO;
        if (formulaReal.getInsumosRequeridos() != null) {
            for (ComponenteBOM comp : formulaReal.getInsumosRequeridos()) {
                if (comp.getInsumo() != null && comp.getInsumo().getCostoReposicion() != null
                        && comp.getCantidadNecesariaPorUnidad() != null) {
                    costoInsumosPorUnidad = costoInsumosPorUnidad.add(
                            comp.getInsumo().getCostoReposicion().multiply(comp.getCantidadNecesariaPorUnidad()));
                }
            }
        }
        BigDecimal manoObra = formulaReal.getCostoManoObraUnitario() != null
                ? formulaReal.getCostoManoObraUnitario() : BigDecimal.ZERO;
        BigDecimal costoTotal = costoInsumosPorUnidad.add(manoObra).multiply(cantidad).setScale(2, RoundingMode.HALF_UP);

        orden.setId(null); // Prevenir Mass Assignment
        orden.setEmpresa(empresa);
        orden.setFormula(formulaReal);
        orden.setDepositoOrigenInsumos(depOrigen);
        orden.setDepositoDestinoTerminados(depDestino);
        orden.setCantidadPlanificada(cantidad);
        orden.setCantidadAprobadaCalidad(BigDecimal.ZERO);
        orden.setCantidadRechazadaCalidad(BigDecimal.ZERO);
        orden.setCostoTotalFabricacion(costoTotal);
        if (orden.getNumeroOrden() == null || orden.getNumeroOrden().isBlank()) {
            orden.setNumeroOrden("OP-" + LocalDate.now().getYear() + "-" + (System.currentTimeMillis() % 10000));
        }
        if (orden.getNumeroLoteGenerado() == null || orden.getNumeroLoteGenerado().isBlank()) {
            orden.setNumeroLoteGenerado("LOTE-" + LocalDate.now().toString().replace("-", "") + "-" + (System.currentTimeMillis() % 1000));
        }
        orden.setEstado(OrdenProduccion.EstadoProduccion.EN_PROCESO);
        orden.setFechaInicio(LocalDateTime.now());

        // FIX A3: NO sellar en EN_PROCESO; el sello Ed25519 inmutable se genera al pasar a FINALIZADA en Control de Calidad
        return ResponseEntity.ok(ordenProduccionRepository.save(orden));
    }

    // Módulo 44: Aprobación de Control de Calidad, consumo real de insumos BOM, alta de terminados y sellado Ed25519
    @PostMapping("/ordenes/{ordenId}/control-calidad")
    @RequiereModulo(CodigoModulo.M44_CONTROL_CALIDAD)
    @Transactional
    public ResponseEntity<OrdenProduccion> finalizarConControlCalidad(
            @PathVariable Long ordenId,
            @RequestParam BigDecimal aprobadas,
            @RequestParam(defaultValue = "0") BigDecimal rechazadas,
            @RequestParam(defaultValue = "Lote aprobado según estándares") String dictamen) {

        Long empresaId = TenantContext.getEmpresaId();
        OrdenProduccion orden = ordenProduccionRepository.findById(ordenId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden de producción no encontrada: " + ordenId));

        if (!orden.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("La orden de producción no pertenece a la empresa activa.");
        }
        if (orden.getEstado() == OrdenProduccion.EstadoProduccion.FINALIZADA) {
            throw new IllegalStateException("Esta orden de producción ya fue finalizada y sellada.");
        }
        if (aprobadas == null || aprobadas.compareTo(BigDecimal.ZERO) < 0 || rechazadas == null || rechazadas.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Las cantidades aprobadas y rechazadas deben ser mayores o iguales a cero.");
        }

        orden.setCantidadAprobadaCalidad(aprobadas);
        orden.setCantidadRechazadaCalidad(rechazadas);
        orden.setDictamenControlCalidad(dictamen);
        orden.setEstado(OrdenProduccion.EstadoProduccion.FINALIZADA);
        orden.setFechaFinalizacion(LocalDateTime.now());

        // Impacto real en Inventario: descontar insumos BOM y sumar producto terminado
        Empresa empresa = orden.getEmpresa();
        if (empresa.getModulosActivos().contains(CodigoModulo.M18_INVENTARIO_STOCK) && orden.getFormula() != null) {
            BigDecimal totalProducido = aprobadas.add(rechazadas);
            if (orden.getDepositoOrigenInsumos() != null && orden.getFormula().getInsumosRequeridos() != null
                    && totalProducido.compareTo(BigDecimal.ZERO) > 0) {
                for (ComponenteBOM comp : orden.getFormula().getInsumosRequeridos()) {
                    BigDecimal consumo = comp.getCantidadNecesariaPorUnidad().multiply(totalProducido);
                    existenciaRepository.findByProductoIdAndDepositoId(
                            comp.getInsumo().getId(), orden.getDepositoOrigenInsumos().getId()).ifPresent(ex -> {
                        BigDecimal saldo = ex.getCantidadDisponible().subtract(consumo).max(BigDecimal.ZERO);
                        ex.setCantidadDisponible(saldo);
                        existenciaRepository.save(ex);
                        movimientoRepository.save(MovimientoStock.builder()
                                .empresa(empresa)
                                .producto(comp.getInsumo())
                                .deposito(orden.getDepositoOrigenInsumos())
                                .tipo(MovimientoStock.TipoMovimiento.CONSUMO_PRODUCCION)
                                .cantidad(consumo.negate())
                                .saldoResultante(saldo)
                                .numeroLote(orden.getNumeroLoteGenerado())
                                .comprobanteReferencia(orden.getNumeroOrden())
                                .motivoObservacion("Consumo automático de insumo BOM")
                                .usuarioResponsable(TenantContext.getUsuarioActual())
                                .build());
                    });
                }
            }

            if (orden.getDepositoDestinoTerminados() != null && orden.getFormula().getProductoTerminado() != null
                    && aprobadas.compareTo(BigDecimal.ZERO) > 0) {
                Producto prodTerm = orden.getFormula().getProductoTerminado();
                ExistenciaStock exTerm = existenciaRepository.findByProductoIdAndDepositoId(
                        prodTerm.getId(), orden.getDepositoDestinoTerminados().getId())
                        .orElseGet(() -> ExistenciaStock.builder()
                                .producto(prodTerm)
                                .deposito(orden.getDepositoDestinoTerminados())
                                .cantidadDisponible(BigDecimal.ZERO)
                                .cantidadReservada(BigDecimal.ZERO)
                                .build());
                BigDecimal nuevoSaldo = exTerm.getCantidadDisponible().add(aprobadas);
                exTerm.setCantidadDisponible(nuevoSaldo);
                existenciaRepository.save(exTerm);
                movimientoRepository.save(MovimientoStock.builder()
                        .empresa(empresa)
                        .producto(prodTerm)
                        .deposito(orden.getDepositoDestinoTerminados())
                        .tipo(MovimientoStock.TipoMovimiento.ALTA_PRODUCCION)
                        .cantidad(aprobadas)
                        .saldoResultante(nuevoSaldo)
                        .numeroLote(orden.getNumeroLoteGenerado())
                        .comprobanteReferencia(orden.getNumeroOrden())
                        .motivoObservacion("Ingreso de producto terminado aprobado por Calidad")
                        .usuarioResponsable(TenantContext.getUsuarioActual())
                        .build());
            }
        }

        OrdenProduccion guardada = ordenProduccionRepository.save(orden);
        bovedaService.sellarOrdenProduccion(guardada);
        return ResponseEntity.ok(guardada);
    }

    private Deposito resolverDeposito(Long empresaId, Deposito req, Deposito fallback) {
        if (req == null || req.getId() == null) return fallback;
        Deposito dep = depositoRepository.findById(req.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Depósito no encontrado: " + req.getId()));
        if (!dep.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El depósito indicado no pertenece a la empresa activa.");
        }
        return dep;
    }
}
