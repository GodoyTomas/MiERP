package com.godoytomas.mierp.modules.finance;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.security.AntiFraudeService;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import com.godoytomas.mierp.core.tenant.Sucursal;
import com.godoytomas.mierp.core.tenant.SucursalRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finanzas")
public class FinanzasController {

    private final ContabilidadService contabilidadService;
    private final ConciliacionBancariaService conciliacionService;
    private final AsientoContableRepository asientoRepository;
    private final CuentaContableRepository cuentaRepository;
    private final MovimientoTesoreriaRepository tesoreriaRepository;
    private final CotizacionMonedaRepository cotizacionRepository;
    private final EmpresaRepository empresaRepository;
    private final SucursalRepository sucursalRepository;
    private final AntiFraudeService antiFraudeService;

    public FinanzasController(ContabilidadService contabilidadService,
                              ConciliacionBancariaService conciliacionService,
                              AsientoContableRepository asientoRepository,
                              CuentaContableRepository cuentaRepository,
                              MovimientoTesoreriaRepository tesoreriaRepository,
                              CotizacionMonedaRepository cotizacionRepository,
                              EmpresaRepository empresaRepository,
                              SucursalRepository sucursalRepository,
                              AntiFraudeService antiFraudeService) {
        this.contabilidadService = contabilidadService;
        this.conciliacionService = conciliacionService;
        this.asientoRepository = asientoRepository;
        this.cuentaRepository = cuentaRepository;
        this.tesoreriaRepository = tesoreriaRepository;
        this.cotizacionRepository = cotizacionRepository;
        this.empresaRepository = empresaRepository;
        this.sucursalRepository = sucursalRepository;
        this.antiFraudeService = antiFraudeService;
    }

    @GetMapping("/plan-cuentas")
    @RequiereModulo(CodigoModulo.M26_CONTABILIDAD_GENERAL)
    public ResponseEntity<List<CuentaContable>> listarPlanCuentas() {
        return ResponseEntity.ok(cuentaRepository.findByEmpresaIdOrderByCodigoAsc(TenantContext.getEmpresaId()));
    }

    @GetMapping("/libro-diario")
    @RequiereModulo(CodigoModulo.M26_CONTABILIDAD_GENERAL)
    public ResponseEntity<List<AsientoContable>> consultarLibroDiario() {
        return ResponseEntity.ok(asientoRepository.findByEmpresaIdOrderByFechaContableDesc(TenantContext.getEmpresaId()));
    }

    @GetMapping(value = "/libro-diario/export-csv", produces = "text/csv")
    @RequiereModulo(CodigoModulo.M26_CONTABILIDAD_GENERAL)
    public ResponseEntity<String> exportarLibroDiarioCsv() {
        List<AsientoContable> asientos = asientoRepository.findByEmpresaIdOrderByFechaContableDesc(TenantContext.getEmpresaId());
        StringBuilder sb = new StringBuilder();
        sb.append("ID;Fecha;Concepto;Comprobante_Origen;Automatico;Total_Debe;Total_Haber\n");
        for (AsientoContable a : asientos) {
            sb.append(a.getId()).append(';')
                    .append(a.getFechaContable()).append(';')
                    .append(antiFraudeService.sanitizarCeldaCsv(a.getConcepto())).append(';')
                    .append(antiFraudeService.sanitizarCeldaCsv(a.getComprobanteOrigen())).append(';')
                    .append(a.isAutomatico() ? "SI" : "NO").append(';')
                    .append(a.getTotalDebe()).append(';')
                    .append(a.getTotalHaber()).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"libro-diario-mierp.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(sb.toString());
    }

    @PostMapping("/asientos")
    @RequiereModulo(CodigoModulo.M26_CONTABILIDAD_GENERAL)
    @Auditable(modulo = "M26_CONTABILIDAD_GENERAL", accion = "ASIENTO_MANUAL")
    public ResponseEntity<AsientoContable> crearAsientoManual(@RequestBody AsientoContable asiento) {
        Long empresaId = TenantContext.getEmpresaId();
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        asiento.setId(null); // Prevenir Mass Assignment
        asiento.setEmpresa(empresa);
        asiento.setAutomatico(false);
        return ResponseEntity.ok(contabilidadService.registrarAsiento(asiento));
    }

    @GetMapping("/tesoreria/movimientos")
    @RequiereModulo(CodigoModulo.M27_TESORERIA)
    public ResponseEntity<List<MovimientoTesoreria>> listarFlujoFondos() {
        return ResponseEntity.ok(tesoreriaRepository.findByEmpresaIdOrderByFechaMovimientoDesc(TenantContext.getEmpresaId()));
    }

    @PostMapping("/tesoreria/movimientos")
    @RequiereModulo(CodigoModulo.M27_TESORERIA)
    @Auditable(modulo = "M27_TESORERIA", accion = "MOVIMIENTO_TESORERIA")
    public ResponseEntity<MovimientoTesoreria> registrarCobroOPago(@RequestBody MovimientoTesoreria movimiento) {
        Long empresaId = TenantContext.getEmpresaId();
        antiFraudeService.validarMontoOperacion(empresaId, "TESORERIA_" + movimiento.getTipoFlujo(), movimiento.getMonto());
        if (movimiento.getReferenciaExterna() != null && !movimiento.getReferenciaExterna().isBlank()) {
            String refNorm = movimiento.getReferenciaExterna().trim();
            if (tesoreriaRepository.existsByEmpresaIdAndReferenciaExternaIgnoreCase(empresaId, refNorm)) {
                throw new IllegalStateException("Escudo Anti-Fraude: Ya existe un movimiento de tesorería con la referencia externa '" + refNorm + "'.");
            }
            movimiento.setReferenciaExterna(refNorm);
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        movimiento.setId(null); // Prevenir Mass Assignment
        movimiento.setEmpresa(empresa);

        if (movimiento.getSucursal() != null && movimiento.getSucursal().getId() != null) {
            Sucursal suc = sucursalRepository.findById(movimiento.getSucursal().getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Sucursal no encontrada."));
            if (!suc.getEmpresa().getId().equals(empresaId)) {
                throw new IllegalArgumentException("La sucursal indicada no pertenece a la empresa activa.");
            }
            movimiento.setSucursal(suc);
        } else {
            Sucursal sucursal = sucursalRepository.findByEmpresaId(empresaId).stream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("La empresa no posee sucursales configuradas."));
            movimiento.setSucursal(sucursal);
        }
        if (movimiento.getFechaMovimiento() == null) {
            movimiento.setFechaMovimiento(LocalDateTime.now());
        }
        return ResponseEntity.ok(tesoreriaRepository.save(movimiento));
    }

    @PostMapping("/tesoreria/conciliar")
    @RequiereModulo(CodigoModulo.M28_CAJA_BANCOS)
    @Auditable(modulo = "M28_CAJA_BANCOS", accion = "CONCILIACION_BANCARIA")
    public ResponseEntity<Map<String, Object>> conciliarExtractoBancario(
            @RequestBody List<ConciliacionBancariaService.LineaExtractoDTO> lineasBanco) {
        return ResponseEntity.ok(conciliacionService.conciliarExtracto(TenantContext.getEmpresaId(), lineasBanco));
    }

    @GetMapping("/cotizaciones")
    @RequiereModulo(CodigoModulo.M27_TESORERIA)
    public ResponseEntity<List<CotizacionMoneda>> listarCotizaciones() {
        return ResponseEntity.ok(cotizacionRepository.findByEmpresaIdOrderByFechaVigenciaDesc(TenantContext.getEmpresaId()));
    }

    @PostMapping("/cotizaciones")
    @RequiereModulo(CodigoModulo.M27_TESORERIA)
    @Auditable(modulo = "M27_TESORERIA", accion = "ACTUALIZAR_COTIZACION_MONEDA")
    public ResponseEntity<CotizacionMoneda> registrarCotizacion(@RequestBody CotizacionMoneda cotizacion) {
        Long empresaId = TenantContext.getEmpresaId();
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        if (cotizacion.getValorVenta() == null || cotizacion.getValorVenta().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El valor de venta de la cotización debe ser mayor a cero.");
        }
        cotizacion.setId(null); // Prevenir Mass Assignment
        cotizacion.setEmpresa(empresa);
        if (cotizacion.getMonedaOrigen() == null || cotizacion.getMonedaOrigen().isBlank()) cotizacion.setMonedaOrigen("USD");
        if (cotizacion.getMonedaDestino() == null || cotizacion.getMonedaDestino().isBlank()) cotizacion.setMonedaDestino("ARS");
        if (cotizacion.getTipoCambio() == null || cotizacion.getTipoCambio().isBlank()) cotizacion.setTipoCambio("BNA_OFICIAL");
        if (cotizacion.getValorCompra() == null) cotizacion.setValorCompra(cotizacion.getValorVenta());
        if (cotizacion.getFechaVigencia() == null) cotizacion.setFechaVigencia(LocalDateTime.now());
        return ResponseEntity.ok(cotizacionRepository.save(cotizacion));
    }

    @GetMapping("/cotizaciones/convertir")
    @RequiereModulo(CodigoModulo.M27_TESORERIA)
    public ResponseEntity<Map<String, Object>> convertirMoneda(
            @RequestParam BigDecimal monto,
            @RequestParam(defaultValue = "USD") String moneda,
            @RequestParam(defaultValue = "BNA_OFICIAL") String tipoCambio) {
        Long empresaId = TenantContext.getEmpresaId();
        BigDecimal tasa = cotizacionRepository
                .findTopByEmpresaIdAndMonedaOrigenAndTipoCambioOrderByFechaVigenciaDesc(empresaId, moneda.toUpperCase(), tipoCambio.toUpperCase())
                .map(CotizacionMoneda::getValorVenta)
                .orElse(new BigDecimal("1150.00"));

        BigDecimal convertidoArs = monto.multiply(tasa).setScale(2, RoundingMode.HALF_UP);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("montoOriginal", monto);
        resp.put("moneda", moneda.toUpperCase());
        resp.put("tipoCambio", tipoCambio.toUpperCase());
        resp.put("cotizacionAplicada", tasa);
        resp.put("equivalenteArs", convertidoArs);
        return ResponseEntity.ok(resp);
    }
}
