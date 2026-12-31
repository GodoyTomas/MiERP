package com.godoytomas.mierp.modules.analytics;

import com.godoytomas.mierp.core.audit.RegistroAuditoriaRepository;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.modules.inventory.ExistenciaStock;
import com.godoytomas.mierp.modules.inventory.ExistenciaStockRepository;
import com.godoytomas.mierp.modules.inventory.Producto;
import com.godoytomas.mierp.modules.inventory.ProductoRepository;
import com.godoytomas.mierp.modules.manufacturing.ComponenteBOM;
import com.godoytomas.mierp.modules.manufacturing.FormulaMaterialBOM;
import com.godoytomas.mierp.modules.manufacturing.FormulaMaterialBOMRepository;
import com.godoytomas.mierp.modules.purchases.Proveedor;
import com.godoytomas.mierp.modules.purchases.ProveedorRepository;
import com.godoytomas.mierp.modules.sales.Cliente;
import com.godoytomas.mierp.modules.sales.ClienteRepository;
import com.godoytomas.mierp.modules.sales.ComprobanteVenta;
import com.godoytomas.mierp.modules.sales.ComprobanteVentaRepository;
import lombok.Data;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Motor Revolucionario de Analítica Ejecutiva, Evolución Histórica, Predicción Estadística (OLS),
 * Clasificación ABC Pareto, Scoring Crediticio, OKRs y Gemelo Digital Financiero.
 */
@Service
public class AnaliticaEstrategicaService {

    private static final long PANEL_CACHE_TTL_MS = 30_000L;

    private final EmpresaRepository empresaRepository;
    private final MetricaEvolucionMensualRepository evolucionRepository;
    private final ObjetivoEstrategicoOKRRepository okrRepository;
    private final ProductoRepository productoRepository;
    private final ExistenciaStockRepository stockRepository;
    private final ClienteRepository clienteRepository;
    private final ProveedorRepository proveedorRepository;
    private final ComprobanteVentaRepository ventaRepository;
    private final RegistroAuditoriaRepository auditoriaRepository;
    private final FormulaMaterialBOMRepository formulaBomRepository;
    private final ConcurrentHashMap<Long, CachedPanel> panelCache = new ConcurrentHashMap<>();

    public AnaliticaEstrategicaService(EmpresaRepository empresaRepository,
                                       MetricaEvolucionMensualRepository evolucionRepository,
                                       ObjetivoEstrategicoOKRRepository okrRepository,
                                       ProductoRepository productoRepository,
                                       ExistenciaStockRepository stockRepository,
                                       ClienteRepository clienteRepository,
                                       ProveedorRepository proveedorRepository,
                                       ComprobanteVentaRepository ventaRepository,
                                       RegistroAuditoriaRepository auditoriaRepository,
                                       FormulaMaterialBOMRepository formulaBomRepository) {
        this.empresaRepository = empresaRepository;
        this.evolucionRepository = evolucionRepository;
        this.okrRepository = okrRepository;
        this.productoRepository = productoRepository;
        this.stockRepository = stockRepository;
        this.clienteRepository = clienteRepository;
        this.proveedorRepository = proveedorRepository;
        this.ventaRepository = ventaRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.formulaBomRepository = formulaBomRepository;
    }

    private final ConcurrentHashMap<String, CachedPanel> cuboCache = new ConcurrentHashMap<>();

    public void invalidarCachePanel(Long empresaId) {
        if (empresaId != null) {
            panelCache.remove(empresaId);
            String prefix = empresaId + "|";
            cuboCache.keySet().removeIf(k -> k.startsWith(prefix));
        }
    }

    public Map<String, Object> construirPanel360(Long empresaId) {
        long now = System.currentTimeMillis();
        CachedPanel cached = panelCache.get(empresaId);
        if (cached != null && cached.expiresAt > now) {
            return cached.data;
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        List<MetricaEvolucionMensual> historico = evolucionRepository.findByEmpresaIdOrderByPeriodoAnioMesAsc(empresaId);
        List<Producto> productos = productoRepository.findByEmpresaIdAndActivoTrue(empresaId);
        List<Cliente> clientes = clienteRepository.findByEmpresaIdAndActivoTrue(empresaId);
        List<Proveedor> proveedores = proveedorRepository.findByEmpresaIdAndActivoTrue(empresaId);
        List<ObjetivoEstrategicoOKR> okrs = okrRepository.findByEmpresaIdAndActivoTrueOrderByIdDesc(empresaId);
        int alertasStock = empresa.getModulosActivos().contains(CodigoModulo.M18_INVENTARIO_STOCK)
                ? stockRepository.buscarAlertasStockBajo(empresaId).size() : 0;

        Map<String, Object> panel = new LinkedHashMap<>();
        panel.put("empresa", empresa.getRazonSocial());
        panel.put("tamano", empresa.getTamano().name());
        panel.put("healthScore", calcularHealthScore360(empresa, historico, productos, clientes, proveedores, alertasStock));
        panel.put("evolucionYPrediccion", calcularEvolucionYRegresion(historico));
        panel.put("paretoAbcProductos", calcularParetoAbc(productos));
        panel.put("scoringRiesgoClientes", calcularScoringRiesgoClientes(clientes));
        panel.put("okrs", formatearOkrs(okrs));
        panelCache.put(empresaId, new CachedPanel(panel, now + PANEL_CACHE_TTL_MS));
        return panel;
    }

    // =========================================================================
    // CUBO MULTIDIMENSIONAL MIERP VISION STUDIO (Ejercicios, Clientes, Productos, Materia Prima)
    // =========================================================================
    public Map<String, Object> construirCuboVisionStudio(Long empresaId, String ejercicioFiltro,
                                                    String tipoProductoFiltro, String condicionIvaFiltro) {
        String ejNorm = (ejercicioFiltro == null || ejercicioFiltro.isBlank()) ? "TODOS" : ejercicioFiltro.trim().toUpperCase();
        String tipoNorm = (tipoProductoFiltro == null || tipoProductoFiltro.isBlank()) ? "TODOS" : tipoProductoFiltro.trim().toUpperCase();
        String ivaNorm = (condicionIvaFiltro == null || condicionIvaFiltro.isBlank()) ? "TODOS" : condicionIvaFiltro.trim().toUpperCase();

        String cacheKey = empresaId + "|" + ejNorm + "|" + tipoNorm + "|" + ivaNorm;
        long now = System.currentTimeMillis();
        CachedPanel cachedCubo = cuboCache.get(cacheKey);
        if (cachedCubo != null && cachedCubo.expiresAt > now) {
            return cachedCubo.data;
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        List<MetricaEvolucionMensual> histTotal = evolucionRepository.findByEmpresaIdOrderByPeriodoAnioMesAsc(empresaId);
        List<Producto> productos = productoRepository.findByEmpresaIdAndActivoTrue(empresaId);
        List<ExistenciaStock> existencias = stockRepository.findAllByEmpresaId(empresaId);
        List<Cliente> clientes = clienteRepository.findByEmpresaIdAndActivoTrue(empresaId);
        List<ComprobanteVenta> comprobantes = ventaRepository.findByEmpresaIdOrderByFechaEmisionDesc(empresaId);
        List<FormulaMaterialBOM> formulas = formulaBomRepository.findByEmpresaIdAndActivaTrue(empresaId);

        // Mapear stock total por productoId
        Map<Long, BigDecimal> stockPorProducto = new HashMap<>();
        for (ExistenciaStock ex : existencias) {
            if (ex.getProducto() != null) {
                stockPorProducto.merge(ex.getProducto().getId(), nz(ex.getCantidadDisponible()), BigDecimal::add);
            }
        }

        // 1. DIMENSIÓN EJERCICIOS FISCALES (Anual YoY + Trimestral + Mensual)
        TreeMap<String, List<MetricaEvolucionMensual>> porAnio = new TreeMap<>();
        for (MetricaEvolucionMensual m : histTotal) {
            String anio = m.getPeriodoAnioMes() != null && m.getPeriodoAnioMes().length() >= 4
                    ? m.getPeriodoAnioMes().substring(0, 4) : "2026";
            porAnio.computeIfAbsent(anio, k -> new ArrayList<>()).add(m);
        }

        List<String> ejerciciosDisponibles = new ArrayList<>();
        ejerciciosDisponibles.add("TODOS");
        List<String> aniosDesc = new ArrayList<>(porAnio.keySet());
        aniosDesc.sort(Comparator.reverseOrder());
        ejerciciosDisponibles.addAll(aniosDesc);

        List<Map<String, Object>> comparativaAnual = new ArrayList<>();
        double ventasAnioPrevio = 0;
        for (Map.Entry<String, List<MetricaEvolucionMensual>> e : porAnio.entrySet()) {
            double v = e.getValue().stream().mapToDouble(m -> nz(m.getVentasTotales()).doubleValue()).sum();
            double c = e.getValue().stream().mapToDouble(m -> nz(m.getCostosDirectos()).doubleValue()).sum();
            double gf = e.getValue().stream().mapToDouble(m -> nz(m.getGastosOperativosFijos()).doubleValue()).sum();
            double u = e.getValue().stream().mapToDouble(m -> nz(m.getUtilidadNeta()).doubleValue()).sum();
            double margen = v > 0 ? (u / v) * 100.0 : 0;
            double yoy = ventasAnioPrevio > 0 ? ((v - ventasAnioPrevio) / ventasAnioPrevio) * 100.0 : 0;
            ventasAnioPrevio = v;

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("ejercicio", e.getKey());
            row.put("meses", e.getValue().size());
            row.put("ventas", bd(v));
            row.put("costos", bd(c));
            row.put("gastosFijos", bd(gf));
            row.put("utilidad", bd(u));
            row.put("margenPct", bd1(margen));
            row.put("variacionYoYPct", bd1(yoy));
            comparativaAnual.add(row);
        }

        List<MetricaEvolucionMensual> histFiltrado = "TODOS".equals(ejNorm)
                ? histTotal
                : histTotal.stream().filter(m -> m.getPeriodoAnioMes() != null && m.getPeriodoAnioMes().startsWith(ejNorm)).toList();

        // Agrupación trimestral (Q1-Q4)
        TreeMap<String, double[]> trimMap = new TreeMap<>();
        for (MetricaEvolucionMensual m : histFiltrado) {
            if (m.getPeriodoAnioMes() == null || m.getPeriodoAnioMes().length() < 7) continue;
            String yr = m.getPeriodoAnioMes().substring(0, 4);
            int mes = Integer.parseInt(m.getPeriodoAnioMes().substring(5, 7));
            int q = ((mes - 1) / 3) + 1;
            String key = yr + "-Q" + q;
            double[] acc = trimMap.computeIfAbsent(key, k -> new double[3]);
            acc[0] += nz(m.getVentasTotales()).doubleValue();
            acc[1] += nz(m.getCostosDirectos()).doubleValue();
            acc[2] += nz(m.getUtilidadNeta()).doubleValue();
        }
        List<Map<String, Object>> trimestral = new ArrayList<>();
        for (Map.Entry<String, double[]> e : trimMap.entrySet()) {
            double v = e.getValue()[0], c = e.getValue()[1], u = e.getValue()[2];
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("trimestre", e.getKey());
            row.put("ventas", bd(v));
            row.put("costos", bd(c));
            row.put("utilidad", bd(u));
            row.put("margenPct", bd1(v > 0 ? (u / v) * 100.0 : 0));
            trimestral.add(row);
        }

        List<Map<String, Object>> mensual = histFiltrado.stream().map(m -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("periodo", m.getPeriodoAnioMes());
            row.put("ventas", m.getVentasTotales());
            row.put("costos", m.getCostosDirectos());
            row.put("utilidad", m.getUtilidadNeta());
            row.put("margenPct", m.getMargenNetoPct());
            row.put("clientesActivos", m.getClientesActivos());
            return row;
        }).toList();

        // 2. DIMENSIÓN CLIENTES (Facturación real + Cartera + Condición IVA)
        Map<Long, double[]> factPorCliente = new HashMap<>(); // [total, count]
        for (ComprobanteVenta comp : comprobantes) {
            if (comp.getCliente() == null || comp.getTipo() == ComprobanteVenta.TipoComprobante.PRESUPUESTO) continue;
            if (!"TODOS".equals(ejNorm) && comp.getFechaEmision() != null
                    && !String.valueOf(comp.getFechaEmision().getYear()).equals(ejNorm)) {
                continue;
            }
            double monto = nz(comp.getTotalFinal()).doubleValue();
            if (comp.getTipo() == ComprobanteVenta.TipoComprobante.NOTA_CREDITO) monto = -monto;
            double[] acc = factPorCliente.computeIfAbsent(comp.getCliente().getId(), k -> new double[2]);
            acc[0] += monto;
            acc[1] += 1;
        }

        List<Cliente> clientesFiltrados = "TODOS".equals(ivaNorm)
                ? clientes
                : clientes.stream().filter(c -> c.getCondicionIva() != null && c.getCondicionIva().name().equals(ivaNorm)).toList();

        double totalFactClientes = clientesFiltrados.stream()
                .mapToDouble(c -> {
                    double[] f = factPorCliente.get(c.getId());
                    double fact = f != null ? Math.max(0, f[0]) : 0;
                    return fact > 0 ? fact : nz(c.getSaldoCuentaCorriente()).doubleValue();
                }).sum();
        if (totalFactClientes <= 0) totalFactClientes = 1.0;

        List<Map<String, Object>> dimClientes = new ArrayList<>();
        Map<String, Double> distIvaMap = new LinkedHashMap<>();
        double carteraTotal = 0;
        for (Cliente c : clientesFiltrados) {
            double[] f = factPorCliente.get(c.getId());
            double fact = f != null ? Math.max(0, f[0]) : 0;
            int cantComp = f != null ? (int) f[1] : 0;
            double saldo = nz(c.getSaldoCuentaCorriente()).doubleValue();
            double limite = nz(c.getLimiteCredito()).doubleValue();
            carteraTotal += saldo;

            double volumenAnalisis = fact > 0 ? fact : saldo;
            double partPct = (volumenAnalisis / totalFactClientes) * 100.0;
            double usoCred = limite > 0 ? (saldo / limite) * 100.0 : 0;
            String tier = usoCred >= 80 ? "RIESGO_ALTO" : (partPct >= 35 ? "VIP" : (partPct >= 15 ? "ESTRATEGICO" : "ESTANDAR"));
            String ivaKey = c.getCondicionIva() != null ? c.getCondicionIva().name() : "OTRO";
            distIvaMap.merge(ivaKey, volumenAnalisis, Double::sum);

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("nombre", c.getRazonSocialNombre());
            m.put("documentoFiscal", c.getDocumentoFiscal());
            m.put("condicionIva", ivaKey);
            m.put("cantidadComprobantes", cantComp);
            m.put("totalFacturado", bd(volumenAnalisis));
            m.put("participacionPct", bd1(partPct));
            m.put("ticketPromedio", bd(cantComp > 0 ? volumenAnalisis / cantComp : volumenAnalisis));
            m.put("saldoCtaCte", bd(saldo));
            m.put("limiteCredito", bd(limite));
            m.put("utilizacionCreditoPct", bd1(usoCred));
            m.put("tier", tier);
            dimClientes.add(m);
        }
        dimClientes.sort(Comparator.comparing((Map<String, Object> m) -> ((BigDecimal) m.get("totalFacturado"))).reversed());

        double top3Pct = dimClientes.stream().limit(3).mapToDouble(m -> ((BigDecimal) m.get("participacionPct")).doubleValue()).sum();
        List<Map<String, Object>> distribucionIva = distIvaMap.entrySet().stream().map(e -> {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("label", e.getKey().replace("_", " "));
            r.put("valor", bd(e.getValue()));
            return r;
        }).toList();

        // 3. DIMENSIÓN PRODUCTOS & VALORIZACIÓN DE INVENTARIO
        List<Producto> prodFiltrados = "TODOS".equals(tipoNorm)
                ? productos
                : productos.stream().filter(p -> p.getTipo() != null && p.getTipo().name().equals(tipoNorm)).toList();

        Map<String, Double> invPorTipo = new LinkedHashMap<>();
        double valorStockCostoTotal = 0;
        double valorStockVentaTotal = 0;
        int alertasStockCount = 0;

        List<Map<String, Object>> dimProductos = new ArrayList<>();
        for (Producto p : prodFiltrados) {
            double stk = stockPorProducto.getOrDefault(p.getId(), BigDecimal.ZERO).doubleValue();
            double min = nz(p.getStockMinimoAlerta()).doubleValue();
            double costo = nz(p.getCostoReposicion()).doubleValue();
            double precio = nz(p.getPrecioVentaBase()).doubleValue();
            double ganUnit = precio - costo;
            double margenPct = precio > 0 ? (ganUnit / precio) * 100.0 : 0;
            double valCosto = stk * costo;
            double valVenta = stk * precio;
            boolean alerta = stk <= min;

            valorStockCostoTotal += valCosto;
            valorStockVentaTotal += valVenta;
            if (alerta) alertasStockCount++;
            String tipoKey = p.getTipo() != null ? p.getTipo().name() : "MERCADERIA";
            invPorTipo.merge(tipoKey, valCosto > 0 ? valCosto : costo, Double::sum);

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("sku", p.getSku());
            m.put("nombre", p.getNombre());
            m.put("tipo", tipoKey);
            m.put("unidadMedida", p.getUnidadMedida());
            m.put("stockDisponible", bd1(stk));
            m.put("stockMinimo", bd1(min));
            m.put("enAlertaStock", alerta);
            m.put("costoUnitario", bd(costo));
            m.put("precioNeto", bd(precio));
            m.put("gananciaUnitaria", bd(ganUnit));
            m.put("margenBrutoPct", bd1(margenPct));
            m.put("valorStockCosto", bd(valCosto));
            m.put("valorStockVenta", bd(valVenta));
            dimProductos.add(m);
        }
        dimProductos.sort(Comparator.comparing((Map<String, Object> m) -> ((BigDecimal) m.get("valorStockVenta"))).reversed());

        List<Map<String, Object>> composicionInventario = invPorTipo.entrySet().stream().map(e -> {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("label", e.getKey().replace("_", " "));
            r.put("valor", bd(e.getValue()));
            return r;
        }).toList();

        // 4. DIMENSIÓN MATERIA PRIMA, INSUMOS & BOM
        Map<Long, List<ComponenteBOM>> usoBomPorInsumo = new HashMap<>();
        for (FormulaMaterialBOM f : formulas) {
            if (f.getInsumosRequeridos() != null) {
                for (ComponenteBOM comp : f.getInsumosRequeridos()) {
                    if (comp.getInsumo() != null) {
                        usoBomPorInsumo.computeIfAbsent(comp.getInsumo().getId(), k -> new ArrayList<>()).add(comp);
                    }
                }
            }
        }

        List<Producto> materiasPrimas = productos.stream()
                .filter(p -> p.getTipo() == Producto.TipoProducto.INSUMO)
                .toList();

        double capitalMateriaPrima = 0;
        int mpCriticas = 0;
        List<Map<String, Object>> dimMateriaPrima = new ArrayList<>();
        for (Producto mp : materiasPrimas) {
            double stk = stockPorProducto.getOrDefault(mp.getId(), BigDecimal.ZERO).doubleValue();
            double min = Math.max(1.0, nz(mp.getStockMinimoAlerta()).doubleValue());
            double costo = nz(mp.getCostoReposicion()).doubleValue();
            double capital = stk * costo;
            capitalMateriaPrima += capital;

            int coberturaDias = (int) Math.round((stk / min) * 20.0);
            String estado = stk <= min ? "CRITICO" : (stk <= min * 1.5 ? "ATENCION" : "OPTIMO");
            if ("CRITICO".equals(estado)) mpCriticas++;

            List<ComponenteBOM> usos = usoBomPorInsumo.getOrDefault(mp.getId(), List.of());
            double mermaProm = usos.stream().mapToDouble(u -> nz(u.getPorcentajeMerma()).doubleValue()).average().orElse(2.0);

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("sku", mp.getSku());
            m.put("nombre", mp.getNombre());
            m.put("unidadMedida", mp.getUnidadMedida());
            m.put("stockActual", bd1(stk));
            m.put("stockMinimo", bd1(min));
            m.put("coberturaDias", coberturaDias);
            m.put("estadoAbastecimiento", estado);
            m.put("costoUnitario", bd(costo));
            m.put("capitalInmovilizado", bd(capital));
            m.put("impactoDolarMas15", bd(capital * 0.15));
            m.put("formulasBomAsociadas", usos.size());
            m.put("mermaPromedioPct", bd1(mermaProm));
            dimMateriaPrima.add(m);
        }
        dimMateriaPrima.sort(Comparator.comparing((Map<String, Object> m) -> ((BigDecimal) m.get("capitalInmovilizado"))).reversed());

        // KPIs consolidados del ejercicio filtrado
        double vEj = histFiltrado.stream().mapToDouble(m -> nz(m.getVentasTotales()).doubleValue()).sum();
        double uEj = histFiltrado.stream().mapToDouble(m -> nz(m.getUtilidadNeta()).doubleValue()).sum();
        double margenEj = vEj > 0 ? (uEj / vEj) * 100.0 : 0;
        double varYoY = !comparativaAnual.isEmpty()
                ? ((BigDecimal) comparativaAnual.get(comparativaAnual.size() - 1).get("variacionYoYPct")).doubleValue() : 0;

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("facturacionEjercicio", bd(vEj));
        kpis.put("utilidadEjercicio", bd(uEj));
        kpis.put("margenNetoEjercicioPct", bd1(margenEj));
        kpis.put("variacionYoYPct", bd1(varYoY));
        kpis.put("valorStockCosto", bd(valorStockCostoTotal));
        kpis.put("valorStockVenta", bd(valorStockVentaTotal));
        kpis.put("capitalMateriaPrima", bd(capitalMateriaPrima));
        kpis.put("materiasPrimasCriticas", mpCriticas);
        kpis.put("carteraClientesTotal", bd(carteraTotal));
        kpis.put("concentracionTop3ClientesPct", bd1(Math.min(100.0, top3Pct)));
        kpis.put("alertasStockCritico", alertasStockCount);
        kpis.put("formulasBomActivas", formulas.size());

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("empresa", empresa.getRazonSocial());
        resp.put("filtrosAplicados", Map.of("ejercicio", ejNorm, "tipoProducto", tipoNorm, "condicionIva", ivaNorm));
        resp.put("ejerciciosDisponibles", ejerciciosDisponibles);
        resp.put("kpisEjecutivos", kpis);
        resp.put("porEjercicios", Map.of("anual", comparativaAnual, "trimestral", trimestral, "mensual", mensual));
        resp.put("porClientes", Map.of("ranking", dimClientes, "distribucionIva", distribucionIva));
        resp.put("porProductos", Map.of("detalle", dimProductos, "composicionInventario", composicionInventario));
        resp.put("porMateriaPrima", Map.of("detalle", dimMateriaPrima, "totalCapital", bd(capitalMateriaPrima), "criticas", mpCriticas, "impactoUsd15Total", bd(capitalMateriaPrima * 0.15)));
        resp.put("panel360", construirPanel360(empresaId));
        if (cuboCache.size() > 200) cuboCache.clear();
        cuboCache.put(cacheKey, new CachedPanel(resp, System.currentTimeMillis() + PANEL_CACHE_TTL_MS));
        return resp;
    }

    private BigDecimal bd(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal bd1(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP);
    }

    // =========================================================================
    // 1. HEALTH SCORE 360° (0 a 100 en 5 dimensiones ejecutivas)
    // =========================================================================
    private Map<String, Object> calcularHealthScore360(Empresa emp, List<MetricaEvolucionMensual> hist,
                                                       List<Producto> productos, List<Cliente> clientes,
                                                       List<Proveedor> proveedores, int alertasStock) {
        // Dim 1: Liquidez (Ventas último mes + Cobranzas vs Deuda Proveedores)
        BigDecimal ventasRecientes = !hist.isEmpty() ? hist.get(hist.size() - 1).getVentasTotales() : BigDecimal.ZERO;
        BigDecimal cobrar = clientes.stream().map(c -> nz(c.getSaldoCuentaCorriente())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pagar = proveedores.stream().map(p -> nz(p.getSaldoDeuda())).reduce(BigDecimal.ZERO, BigDecimal::add);
        int scoreLiquidez = pagar.compareTo(BigDecimal.ZERO) == 0 ? 95
                : clamp((int) Math.round(ventasRecientes.add(cobrar).divide(pagar, 2, RoundingMode.HALF_UP).doubleValue() * 22.0), 25, 100);

        // Dim 2: Rentabilidad (margen bruto promedio de productos)
        double margenProm = productos.stream()
                .filter(p -> nz(p.getPrecioVentaBase()).compareTo(BigDecimal.ZERO) > 0)
                .mapToDouble(p -> {
                    double pv = p.getPrecioVentaBase().doubleValue();
                    double cr = nz(p.getCostoReposicion()).doubleValue();
                    return ((pv - cr) / pv) * 100.0;
                }).average().orElse(25.0);
        int scoreRentabilidad = clamp((int) Math.round(margenProm * 2.4), 15, 100);

        // Dim 3: Salud Inventario
        int totalProd = Math.max(1, productos.size());
        int scoreInventario = clamp((int) Math.round(((totalProd - alertasStock) / (double) totalProd) * 100.0), 20, 100);

        // Dim 4: Calidad Crediticia de Cartera
        double expPromedio = clientes.stream()
                .filter(c -> nz(c.getLimiteCredito()).compareTo(BigDecimal.ZERO) > 0)
                .mapToDouble(c -> (nz(c.getSaldoCuentaCorriente()).doubleValue() / c.getLimiteCredito().doubleValue()) * 100.0)
                .average().orElse(25.0);
        int scoreCredito = clamp((int) Math.round(105.0 - expPromedio), 20, 100);

        // Dim 5: Madurez Digital & Compliance
        int pctModulos = (int) Math.round((emp.getModulosActivos().size() / (double) CodigoModulo.values().length) * 100.0);
        boolean audOk = auditoriaRepository.findTopByEmpresaIdOrderByIdDesc(emp.getId()).isPresent();
        int scoreDigital = clamp((int) Math.round(pctModulos * 0.65 + (audOk ? 35 : 0)), 30, 100);

        int global = (int) Math.round(scoreLiquidez * 0.25 + scoreRentabilidad * 0.25 + scoreInventario * 0.15
                + scoreCredito * 0.20 + scoreDigital * 0.15);
        String grado = global >= 90 ? "AAA" : (global >= 80 ? "AA" : (global >= 70 ? "A" : (global >= 55 ? "B" : "C")));

        List<Map<String, Object>> dims = List.of(
                dim("Liquidez & Caja", scoreLiquidez),
                dim("Rentabilidad", scoreRentabilidad),
                dim("Salud Stock", scoreInventario),
                dim("Cartera Crédito", scoreCredito),
                dim("Madurez Digital", scoreDigital)
        );

        Map<String, Object> masDebil = dims.stream()
                .min(Comparator.comparingInt(d -> (Integer) d.get("score")))
                .orElse(dims.get(0));

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("scoreGlobal", global);
        res.put("grado", grado);
        res.put("margenBrutoPromedioPct", BigDecimal.valueOf(margenProm).setScale(1, RoundingMode.HALF_UP));
        res.put("dimensiones", dims);
        res.put("cuelloBotella", masDebil.get("nombre") + " (" + masDebil.get("score") + "/100)");
        res.put("accionPrioritaria", generarAccionPrioritaria((String) masDebil.get("nombre")));
        return res;
    }

    // =========================================================================
    // 2. EVOLUCIÓN HISTÓRICA + REGRESIÓN LINEAL (OLS) + PRONÓSTICO 3 MESES
    // =========================================================================
    private Map<String, Object> calcularEvolucionYRegresion(List<MetricaEvolucionMensual> hist) {
        List<Map<String, Object>> serie = new ArrayList<>();
        int n = hist.size();

        // Índice acumulado de inflación para deflactar ventas a moneda constante del último mes
        double[] factorInflacionAcum = new double[n];
        if (n > 0) {
            factorInflacionAcum[n - 1] = 1.0;
            for (int i = n - 2; i >= 0; i--) {
                double inf = nz(hist.get(i + 1).getInflacionMensualPct()).doubleValue() / 100.0;
                factorInflacionAcum[i] = factorInflacionAcum[i + 1] * (1.0 + inf);
            }
        }

        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < n; i++) {
            MetricaEvolucionMensual m = hist.get(i);
            double x = i + 1.0;
            double y = nz(m.getVentasTotales()).doubleValue();
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;

            BigDecimal ventasConstantes = BigDecimal.valueOf(y * factorInflacionAcum[i]).setScale(2, RoundingMode.HALF_UP);
            Map<String, Object> punto = new LinkedHashMap<>();
            punto.put("periodo", m.getPeriodoAnioMes());
            punto.put("ventasNominales", m.getVentasTotales());
            punto.put("ventasRealesConstantes", ventasConstantes);
            punto.put("costosDirectos", m.getCostosDirectos());
            punto.put("gastosFijos", m.getGastosOperativosFijos());
            punto.put("utilidadNeta", m.getUtilidadNeta());
            punto.put("margenNetoPct", m.getMargenNetoPct());
            punto.put("clientesActivos", m.getClientesActivos());
            punto.put("ticketPromedio", m.getTicketPromedio());
            punto.put("inflacionPct", m.getInflacionMensualPct());
            serie.add(punto);
        }

        double pendiente = 0;
        double intercepto = n > 0 ? sumY / n : 0;
        double r2 = 0;
        if (n >= 2) {
            double denom = (n * sumX2) - (sumX * sumX);
            if (denom != 0) {
                pendiente = ((n * sumXY) - (sumX * sumY)) / denom;
                intercepto = (sumY - pendiente * sumX) / n;
            }
            double mediaY = sumY / n;
            double ssTot = 0, ssRes = 0;
            for (int i = 0; i < n; i++) {
                double y = nz(hist.get(i).getVentasTotales()).doubleValue();
                double yHat = intercepto + pendiente * (i + 1.0);
                ssTot += Math.pow(y - mediaY, 2);
                ssRes += Math.pow(y - yHat, 2);
            }
            r2 = ssTot > 0 ? Math.max(0.0, Math.min(1.0, 1.0 - (ssRes / ssTot))) : 0.85;
        }

        // Pronóstico T+1, T+2, T+3 con bandas de confianza
        List<Map<String, Object>> pronostico = new ArrayList<>();
        YearMonth ultimoMes = n > 0 ? YearMonth.parse(hist.get(n - 1).getPeriodoAnioMes()) : YearMonth.now();
        double margenUltimo = n > 0 ? nz(hist.get(n - 1).getMargenNetoPct()).doubleValue() / 100.0 : 0.22;

        for (int k = 1; k <= 3; k++) {
            double predBase = Math.max(0, intercepto + pendiente * (n + k));
            double banda = 0.06 * k; // +/- 6%, 12%, 18% según horizonte
            Map<String, Object> f = new LinkedHashMap<>();
            f.put("periodo", ultimoMes.plusMonths(k).toString());
            f.put("escenarioPesimista", BigDecimal.valueOf(predBase * (1.0 - banda)).setScale(2, RoundingMode.HALF_UP));
            f.put("escenarioBase", BigDecimal.valueOf(predBase).setScale(2, RoundingMode.HALF_UP));
            f.put("escenarioOptimista", BigDecimal.valueOf(predBase * (1.0 + banda)).setScale(2, RoundingMode.HALF_UP));
            f.put("utilidadEstimada", BigDecimal.valueOf(predBase * Math.max(0.05, margenUltimo)).setScale(2, RoundingMode.HALF_UP));
            pronostico.add(f);
        }

        // Crecimiento nominal vs real (ajustado por inflación) y Punto de Equilibrio
        double crecimientoNominalTotal = 0;
        double crecimientoRealTotal = 0;
        BigDecimal breakEven = BigDecimal.ZERO;
        if (n >= 2) {
            double vIni = nz(hist.get(0).getVentasTotales()).doubleValue();
            double vFin = nz(hist.get(n - 1).getVentasTotales()).doubleValue();
            if (vIni > 0) {
                crecimientoNominalTotal = ((vFin - vIni) / vIni) * 100.0;
                double vIniReal = vIni * factorInflacionAcum[0];
                crecimientoRealTotal = vIniReal > 0 ? ((vFin - vIniReal) / vIniReal) * 100.0 : 0;
            }
        }
        if (n >= 1) {
            MetricaEvolucionMensual ult = hist.get(n - 1);
            double v = nz(ult.getVentasTotales()).doubleValue();
            double c = nz(ult.getCostosDirectos()).doubleValue();
            double gf = nz(ult.getGastosOperativosFijos()).doubleValue();
            double ratioContrib = v > 0 ? (v - c) / v : 0.35;
            if (ratioContrib > 0.01) {
                breakEven = BigDecimal.valueOf(gf / ratioContrib).setScale(2, RoundingMode.HALF_UP);
            }
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("historico", serie);
        res.put("pronostico3Meses", pronostico);
        res.put("pendienteMensual", BigDecimal.valueOf(pendiente).setScale(2, RoundingMode.HALF_UP));
        res.put("r2Confianza", BigDecimal.valueOf(r2).setScale(3, RoundingMode.HALF_UP));
        res.put("crecimientoNominalPeriodoPct", BigDecimal.valueOf(crecimientoNominalTotal).setScale(1, RoundingMode.HALF_UP));
        res.put("crecimientoRealSinInflacionPct", BigDecimal.valueOf(crecimientoRealTotal).setScale(1, RoundingMode.HALF_UP));
        res.put("puntoEquilibrioMensual", breakEven);
        return res;
    }

    // =========================================================================
    // 3. PARETO ABC (80/20) & RENTABILIDAD UNITARIA POR PRODUCTO
    // =========================================================================
    private List<Map<String, Object>> calcularParetoAbc(List<Producto> productos) {
        List<Producto> ordenados = productos.stream()
                .sorted(Comparator.comparing((Producto p) -> nz(p.getPrecioVentaBase()).subtract(nz(p.getCostoReposicion()))).reversed())
                .toList();

        double sumaGanancia = ordenados.stream()
                .mapToDouble(p -> Math.max(0, nz(p.getPrecioVentaBase()).subtract(nz(p.getCostoReposicion())).doubleValue()))
                .sum();
        if (sumaGanancia <= 0) sumaGanancia = 1.0;

        List<Map<String, Object>> lista = new ArrayList<>();
        double acumulado = 0;
        for (Producto p : ordenados) {
            double pv = nz(p.getPrecioVentaBase()).doubleValue();
            double cr = nz(p.getCostoReposicion()).doubleValue();
            double ganancia = pv - cr;
            double margenPct = pv > 0 ? (ganancia / pv) * 100.0 : 0;
            acumulado += Math.max(0, ganancia);
            double pctAcum = (acumulado / sumaGanancia) * 100.0;

            String clase = pctAcum <= 80.0 ? "A" : (pctAcum <= 95.0 ? "B" : "C");
            String accion = margenPct < 15 ? "SUBIR PRECIO"
                    : ("A".equals(clase) ? "ESTRELLA (CUIDAR STOCK)" : ("B".equals(clase) ? "IMPULSAR VENTAS" : "OPTIMIZAR / COMBO"));

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("sku", p.getSku());
            row.put("nombre", p.getNombre());
            row.put("claseAbc", clase);
            row.put("precioNeto", p.getPrecioVentaBase());
            row.put("costo", p.getCostoReposicion());
            row.put("gananciaUnitaria", BigDecimal.valueOf(ganancia).setScale(2, RoundingMode.HALF_UP));
            row.put("margenBrutoPct", BigDecimal.valueOf(margenPct).setScale(1, RoundingMode.HALF_UP));
            row.put("participacionAcumPct", BigDecimal.valueOf(Math.min(100.0, pctAcum)).setScale(1, RoundingMode.HALF_UP));
            row.put("accionSugerida", accion);
            lista.add(row);
        }
        return lista;
    }

    // =========================================================================
    // 4. SCORING PREDICTIVO DE RIESGO DE CLIENTES
    // =========================================================================
    private List<Map<String, Object>> calcularScoringRiesgoClientes(List<Cliente> clientes) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Cliente c : clientes) {
            double saldo = nz(c.getSaldoCuentaCorriente()).doubleValue();
            double limite = nz(c.getLimiteCredito()).doubleValue();
            double utilizacion = limite > 0 ? (saldo / limite) * 100.0 : (saldo > 0 ? 60.0 : 5.0);
            int scoreRiesgo = clamp((int) Math.round(utilizacion), 5, 100);
            String nivel = scoreRiesgo >= 80 ? "CRITICO" : (scoreRiesgo >= 60 ? "ALTO" : (scoreRiesgo >= 35 ? "MEDIO" : "BAJO"));
            String recomendacion = switch (nivel) {
                case "CRITICO" -> "Congelar Cta. Cte. y gestionar cobro inmediato";
                case "ALTO" -> "Exigir anticipo 50% en próximos pedidos";
                case "MEDIO" -> "Monitorear vencimientos semanales";
                default -> "Cliente sano — elegible para ampliar crédito";
            };

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("cliente", c.getRazonSocialNombre());
            m.put("documentoFiscal", c.getDocumentoFiscal());
            m.put("saldoActual", c.getSaldoCuentaCorriente());
            m.put("limiteCredito", c.getLimiteCredito());
            m.put("utilizacionPct", BigDecimal.valueOf(utilizacion).setScale(1, RoundingMode.HALF_UP));
            m.put("scoreRiesgo", scoreRiesgo);
            m.put("nivelRiesgo", nivel);
            m.put("recomendacion", recomendacion);
            out.add(m);
        }
        out.sort(Comparator.comparingInt((Map<String, Object> m) -> (Integer) m.get("scoreRiesgo")).reversed());
        return out;
    }

    // =========================================================================
    // 5. GEMELO DIGITAL FINANCIERO ("WHAT-IF" ESTRATÉGICO)
    // =========================================================================
    @Transactional(readOnly = true)
    public Map<String, Object> simularGemeloDigital(Long empresaId, GemeloDigitalRequest req) {
        List<MetricaEvolucionMensual> hist = evolucionRepository.findByEmpresaIdOrderByPeriodoAnioMesAsc(empresaId);
        double ventasBase = !hist.isEmpty() ? nz(hist.get(hist.size() - 1).getVentasTotales()).doubleValue() : 2500000.0;
        double costosBase = !hist.isEmpty() ? nz(hist.get(hist.size() - 1).getCostosDirectos()).doubleValue() : 1450000.0;
        double fijosBase = !hist.isEmpty() ? nz(hist.get(hist.size() - 1).getGastosOperativosFijos()).doubleValue() : 550000.0;

        double ajustePrecio = req.getAjustePrecioPct() != null ? req.getAjustePrecioPct().doubleValue() : 0.0;
        double cambioVolumen = req.getCambioVolumenPct() != null ? req.getCambioVolumenPct().doubleValue() : 0.0;
        double reduccionCostos = req.getReduccionCostosPct() != null ? req.getReduccionCostosPct().doubleValue() : 0.0;
        double extraFijo = req.getInversionGastoFijoMensual() != null ? req.getInversionGastoFijoMensual().doubleValue() : 0.0;
        double inflacion = req.getInflacionEsperadaPct() != null ? req.getInflacionEsperadaPct().doubleValue() : 3.0;

        double utilidadBase = ventasBase - costosBase - fijosBase;
        double ventasSim = ventasBase * (1.0 + ajustePrecio / 100.0) * (1.0 + cambioVolumen / 100.0);
        double costosSim = costosBase * (1.0 + cambioVolumen / 100.0) * (1.0 - reduccionCostos / 100.0) * (1.0 + inflacion / 100.0);
        double fijosSim = (fijosBase + extraFijo) * (1.0 + inflacion / 100.0);
        double utilidadSim = ventasSim - costosSim - fijosSim;

        double deltaMensual = utilidadSim - utilidadBase;
        double margenSimPct = ventasSim > 0 ? (utilidadSim / ventasSim) * 100.0 : 0.0;
        double ratioContribSim = ventasSim > 0 ? (ventasSim - costosSim) / ventasSim : 0.3;
        double nuevoBreakEven = ratioContribSim > 0.01 ? fijosSim / ratioContribSim : 0.0;

        String veredicto = deltaMensual > 0 && margenSimPct >= 15
                ? "ESCENARIO ALTAMENTE RENTABLE: Mejora utilidad neta en +$" + Math.round(deltaMensual) + "/mes."
                : (utilidadSim >= 0
                ? "ESCENARIO VIABLE CON CAUTELA: Margen ajustado (" + String.format("%.1f", margenSimPct) + "%); vigilar costos fijos."
                : "ALERTA ESTRATÉGICA: Este escenario genera pérdida operativa mensual. Revisar precios o volumen.");

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("ventasBase", BigDecimal.valueOf(ventasBase).setScale(2, RoundingMode.HALF_UP));
        out.put("ventasSimuladas", BigDecimal.valueOf(ventasSim).setScale(2, RoundingMode.HALF_UP));
        out.put("utilidadBase", BigDecimal.valueOf(utilidadBase).setScale(2, RoundingMode.HALF_UP));
        out.put("utilidadSimulada", BigDecimal.valueOf(utilidadSim).setScale(2, RoundingMode.HALF_UP));
        out.put("deltaUtilidadMensual", BigDecimal.valueOf(deltaMensual).setScale(2, RoundingMode.HALF_UP));
        out.put("impactoAnualizado", BigDecimal.valueOf(deltaMensual * 12).setScale(2, RoundingMode.HALF_UP));
        out.put("margenNetoSimuladoPct", BigDecimal.valueOf(margenSimPct).setScale(1, RoundingMode.HALF_UP));
        out.put("nuevoPuntoEquilibrio", BigDecimal.valueOf(nuevoBreakEven).setScale(2, RoundingMode.HALF_UP));
        out.put("veredictoEstrategico", veredicto);
        return out;
    }

    // =========================================================================
    // 6. SNAPSHOT EN VIVO DEL MES (FILTRADO AL MES ACTUAL) + DYNAMIC PRICING IA
    // =========================================================================
    @Transactional(readOnly = true)
    public Map<String, Object> calcularDynamicPricingIa(Long empresaId, BigDecimal variacionDolarPct, BigDecimal margenObjetivoPct) {
        double varUsd = variacionDolarPct != null ? variacionDolarPct.doubleValue() : 10.0;
        double margenObj = margenObjetivoPct != null ? Math.max(5.0, Math.min(85.0, margenObjetivoPct.doubleValue())) : 35.0;
        double factorUsd = 1.0 + (varUsd / 100.0);

        List<Producto> productos = productoRepository.findByEmpresaIdAndActivoTrue(empresaId);
        List<Map<String, Object>> sugerencias = new ArrayList<>();
        int enRiesgoPerdida = 0;
        double ingresoAdicionalMensual = 0;

        for (Producto p : productos) {
            double costoActual = nz(p.getCostoReposicion()).doubleValue();
            double precioActual = nz(p.getPrecioVentaBase()).doubleValue();
            if (costoActual <= 0 && precioActual <= 0) continue;

            double costoProyectado = costoActual * factorUsd;
            double precioSugerido = costoProyectado > 0
                    ? costoProyectado / (1.0 - (margenObj / 100.0))
                    : precioActual * factorUsd;
            double margenActualPct = precioActual > 0 ? ((precioActual - costoActual) / precioActual) * 100.0 : 0;
            double deltaPct = precioActual > 0 ? ((precioSugerido - precioActual) / precioActual) * 100.0 : 0;

            String alerta = precioActual < costoProyectado
                    ? "PERDIDA_REPOSICION"
                    : (margenActualPct < (margenObj - 5.0) ? "MARGEN_EROSIONADO" : "OPTIMO");
            if (!"OPTIMO".equals(alerta)) {
                enRiesgoPerdida++;
                if (precioSugerido > precioActual) {
                    ingresoAdicionalMensual += (precioSugerido - precioActual) * 5.0;
                }
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("productoId", p.getId());
            row.put("sku", p.getSku());
            row.put("nombre", p.getNombre());
            row.put("tipo", p.getTipo().name());
            row.put("costoActual", bd(costoActual));
            row.put("costoProyectadoUsd", bd(costoProyectado));
            row.put("precioActual", bd(precioActual));
            row.put("precioSugeridoIa", bd(Math.ceil(precioSugerido / 100.0) * 100.0));
            row.put("margenActualPct", bd1(margenActualPct));
            row.put("ajusteSugeridoPct", bd1(deltaPct));
            row.put("estadoPrecio", alerta);
            sugerencias.add(row);
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("variacionDolarAplicadaPct", bd1(varUsd));
        resp.put("margenObjetivoPct", bd1(margenObj));
        resp.put("totalProductosAnalizados", sugerencias.size());
        resp.put("productosEnRiesgo", enRiesgoPerdida);
        resp.put("impactoEstimadoMensual", bd(ingresoAdicionalMensual));
        resp.put("sugerencias", sugerencias);
        return resp;
    }

    @Transactional
    public MetricaEvolucionMensual capturarSnapshotMesActual(Long empresaId) {
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        YearMonth mesActual = YearMonth.now();
        String periodo = mesActual.toString();

        // Filtrar SOLO comprobantes fiscales emitidos dentro del mes en curso (evita sumar histórico completo)
        List<ComprobanteVenta> ventasMes = ventaRepository.findByEmpresaIdOrderByFechaEmisionDesc(empresaId).stream()
                .filter(v -> v.getTipo() != ComprobanteVenta.TipoComprobante.PRESUPUESTO
                        && v.getTipo() != ComprobanteVenta.TipoComprobante.PEDIDO)
                .filter(v -> v.getFechaEmision() != null && YearMonth.from(v.getFechaEmision()).equals(mesActual))
                .toList();

        BigDecimal totalVentas = ventasMes.stream()
                .map(v -> v.getTipo() == ComprobanteVenta.TipoComprobante.NOTA_CREDITO
                        ? nz(v.getTotalFinal()).negate() : nz(v.getTotalFinal()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int clientesActivos = clienteRepository.findByEmpresaIdAndActivoTrue(empresaId).size();
        BigDecimal costosEst = totalVentas.multiply(new BigDecimal("0.56")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal fijosEst = totalVentas.multiply(new BigDecimal("0.18")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal utilidad = totalVentas.subtract(costosEst).subtract(fijosEst);
        BigDecimal margen = totalVentas.compareTo(BigDecimal.ZERO) > 0
                ? utilidad.multiply(new BigDecimal("100")).divide(totalVentas, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal ticket = ventasMes.isEmpty() ? BigDecimal.ZERO
                : totalVentas.divide(BigDecimal.valueOf(ventasMes.size()), 2, RoundingMode.HALF_UP);

        MetricaEvolucionMensual reg = evolucionRepository.findByEmpresaIdAndPeriodoAnioMes(empresaId, periodo)
                .orElseGet(() -> MetricaEvolucionMensual.builder().empresa(empresa).periodoAnioMes(periodo).build());

        reg.setVentasTotales(totalVentas);
        reg.setCostosDirectos(costosEst);
        reg.setGastosOperativosFijos(fijosEst);
        reg.setUtilidadNeta(utilidad);
        reg.setMargenNetoPct(margen);
        reg.setClientesActivos(clientesActivos);
        reg.setTicketPromedio(ticket);
        invalidarCachePanel(empresaId);
        return evolucionRepository.save(reg);
    }

    @Transactional(readOnly = true)
    public String exportarEvolucionCsv(Long empresaId) {
        List<MetricaEvolucionMensual> hist = evolucionRepository.findByEmpresaIdOrderByPeriodoAnioMesAsc(empresaId);
        StringBuilder sb = new StringBuilder();
        sb.append("Periodo;Ventas_Totales;Costos_Directos;Gastos_Fijos;Utilidad_Neta;Margen_Neto_Pct;Clientes_Activos;Ticket_Promedio;Inflacion_Mensual_Pct\n");
        for (MetricaEvolucionMensual m : hist) {
            sb.append(m.getPeriodoAnioMes()).append(';')
                    .append(m.getVentasTotales()).append(';')
                    .append(m.getCostosDirectos()).append(';')
                    .append(m.getGastosOperativosFijos()).append(';')
                    .append(m.getUtilidadNeta()).append(';')
                    .append(m.getMargenNetoPct()).append(';')
                    .append(m.getClientesActivos()).append(';')
                    .append(m.getTicketPromedio()).append(';')
                    .append(m.getInflacionMensualPct()).append('\n');
        }
        return sb.toString();
    }

    private List<Map<String, Object>> formatearOkrs(List<ObjetivoEstrategicoOKR> okrs) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (ObjetivoEstrategicoOKR o : okrs) {
            double meta = nz(o.getValorMeta()).doubleValue();
            double actual = nz(o.getValorActual()).doubleValue();
            double pct = meta > 0 ? Math.min(150.0, (actual / meta) * 100.0) : 0.0;
            String sem = pct >= 100 ? "CUMPLIDO" : (pct >= 75 ? "EN_META" : (pct >= 45 ? "EN_RIESGO" : "CRITICO"));

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", o.getId());
            m.put("titulo", o.getTitulo());
            m.put("area", o.getArea().name());
            m.put("trimestre", o.getTrimestre());
            m.put("valorMeta", o.getValorMeta());
            m.put("valorActual", o.getValorActual());
            m.put("unidad", o.getUnidad());
            m.put("responsable", o.getResponsable());
            m.put("porcentajeAvance", BigDecimal.valueOf(pct).setScale(1, RoundingMode.HALF_UP));
            m.put("semaforo", sem);
            out.add(m);
        }
        return out;
    }

    private Map<String, Object> dim(String nombre, int score) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("nombre", nombre);
        m.put("score", score);
        return m;
    }

    private String generarAccionPrioritaria(String dim) {
        return switch (dim) {
            case "Liquidez & Caja" -> "Acelerar cobranzas de cuentas corrientes y renegociar plazos con proveedores.";
            case "Rentabilidad" -> "Revisar precios de artículos Clase A/B y optimizar costos de reposición.";
            case "Salud Stock" -> "Ejecutar reposición automática en artículos por debajo del stock mínimo.";
            case "Cartera Crédito" -> "Ajustar límites de crédito en clientes con exposición mayor al 75%.";
            default -> "Activar módulos de BI avanzado, MFA 2FA y auditoría continua.";
        };
    }

    private BigDecimal nz(BigDecimal v) {
        return v != null ? v : BigDecimal.ZERO;
    }

    private int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }

    private record CachedPanel(Map<String, Object> data, long expiresAt) {}

    @Data
    public static class GemeloDigitalRequest {
        private BigDecimal ajustePrecioPct;
        private BigDecimal cambioVolumenPct;
        private BigDecimal reduccionCostosPct;
        private BigDecimal inversionGastoFijoMensual;
        private BigDecimal inflacionEsperadaPct;
    }
}
