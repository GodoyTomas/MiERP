package com.godoytomas.mierp.modules.ai;

import com.godoytomas.mierp.modules.analytics.MetricaEvolucionMensual;
import com.godoytomas.mierp.modules.analytics.MetricaEvolucionMensualRepository;
import com.godoytomas.mierp.modules.bi.BusinessIntelligenceService;
import com.godoytomas.mierp.modules.bi.ResumenDashboardDTO;
import com.godoytomas.mierp.modules.finance.MovimientoTesoreria;
import com.godoytomas.mierp.modules.finance.MovimientoTesoreriaRepository;
import com.godoytomas.mierp.modules.hr.Empleado;
import com.godoytomas.mierp.modules.hr.EmpleadoRepository;
import com.godoytomas.mierp.modules.hr.LiquidacionSueldo;
import com.godoytomas.mierp.modules.hr.LiquidacionSueldoRepository;
import com.godoytomas.mierp.modules.inventory.ExistenciaStock;
import com.godoytomas.mierp.modules.inventory.ExistenciaStockRepository;
import com.godoytomas.mierp.modules.inventory.Producto;
import com.godoytomas.mierp.modules.inventory.ProductoRepository;
import com.godoytomas.mierp.modules.purchases.MercaderiaRecibidaEvent;
import com.godoytomas.mierp.modules.purchases.OrdenCompra;
import com.godoytomas.mierp.modules.purchases.OrdenCompraRepository;
import com.godoytomas.mierp.modules.purchases.Proveedor;
import com.godoytomas.mierp.modules.purchases.ProveedorRepository;
import com.godoytomas.mierp.modules.sales.Cliente;
import com.godoytomas.mierp.modules.sales.ClienteRepository;
import com.godoytomas.mierp.modules.sales.ComprobanteVenta;
import com.godoytomas.mierp.modules.sales.ComprobanteVentaRepository;
import com.godoytomas.mierp.modules.sales.VentaConfirmadaEvent;
import com.godoytomas.mierp.modules.verticals.ProyectoServicio;
import com.godoytomas.mierp.modules.verticals.ProyectoServicioRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Snapshot Relacional en Memoria por Tenant (Caché reactiva 35s):
 * - Carga una sola vez los registros operativos desde MySQL y los proyecta en tablas inmutables listas para:
 *   1. MiERP Vision Studio + Motor MQL (consultas y gráficos en < 15 ms sin saturar HikariCP pool=2).
 *   2. Consultor Experto en Ciencias Empresariales (ratios financieros reales y cero conexiones retenidas durante llamadas a Gemini).
 */
@Service
public class TenantBiSnapshotService {

    private static final long SNAPSHOT_TTL_MS = 35_000L;
    private final ConcurrentHashMap<Long, CachedSnapshot> cache = new ConcurrentHashMap<>();

    private final BusinessIntelligenceService biService;
    private final ComprobanteVentaRepository ventaRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final ExistenciaStockRepository stockRepository;
    private final ProveedorRepository proveedorRepository;
    private final OrdenCompraRepository ordenCompraRepository;
    private final MetricaEvolucionMensualRepository evolucionRepository;
    private final MovimientoTesoreriaRepository tesoreriaRepository;
    private final EmpleadoRepository empleadoRepository;
    private final LiquidacionSueldoRepository liquidacionRepository;
    private final ProyectoServicioRepository proyectoRepository;

    public TenantBiSnapshotService(BusinessIntelligenceService biService,
                                   ComprobanteVentaRepository ventaRepository,
                                   ClienteRepository clienteRepository,
                                   ProductoRepository productoRepository,
                                   ExistenciaStockRepository stockRepository,
                                   ProveedorRepository proveedorRepository,
                                   OrdenCompraRepository ordenCompraRepository,
                                   MetricaEvolucionMensualRepository evolucionRepository,
                                   MovimientoTesoreriaRepository tesoreriaRepository,
                                   EmpleadoRepository empleadoRepository,
                                   LiquidacionSueldoRepository liquidacionRepository,
                                   ProyectoServicioRepository proyectoRepository) {
        this.biService = biService;
        this.ventaRepository = ventaRepository;
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.stockRepository = stockRepository;
        this.proveedorRepository = proveedorRepository;
        this.ordenCompraRepository = ordenCompraRepository;
        this.evolucionRepository = evolucionRepository;
        this.tesoreriaRepository = tesoreriaRepository;
        this.empleadoRepository = empleadoRepository;
        this.liquidacionRepository = liquidacionRepository;
        this.proyectoRepository = proyectoRepository;
    }

    @EventListener
    public void onVentaConfirmada(VentaConfirmadaEvent event) {
        if (event != null && event.getComprobante() != null && event.getComprobante().getEmpresa() != null) {
            invalidar(event.getComprobante().getEmpresa().getId());
        }
    }

    @EventListener
    public void onMercaderiaRecibida(MercaderiaRecibidaEvent event) {
        if (event != null && event.getOrdenCompra() != null && event.getOrdenCompra().getEmpresa() != null) {
            invalidar(event.getOrdenCompra().getEmpresa().getId());
        }
    }

    public void invalidar(Long empresaId) {
        if (empresaId != null) {
            cache.remove(empresaId);
            biService.invalidarCache(empresaId);
        }
    }

    public TenantSnapshot obtenerSnapshot(Long empresaId, boolean forzarRefresco) {
        long now = System.currentTimeMillis();
        if (!forzarRefresco) {
            CachedSnapshot cached = cache.get(empresaId);
            if (cached != null && cached.expiresAt > now) {
                return cached.snapshot;
            }
        } else {
            biService.invalidarCache(empresaId);
        }

        ResumenDashboardDTO dash = biService.construirDashboard(empresaId);
        List<ComprobanteVenta> ventas = ventaRepository.findByEmpresaIdOrderByFechaEmisionDesc(empresaId);
        List<Cliente> clientes = clienteRepository.findByEmpresaIdAndActivoTrue(empresaId);
        List<Producto> productos = productoRepository.findByEmpresaIdAndActivoTrue(empresaId);
        List<ExistenciaStock> stock = stockRepository.findAllByEmpresaId(empresaId);
        List<Proveedor> proveedores = proveedorRepository.findByEmpresaIdAndActivoTrue(empresaId);
        List<OrdenCompra> compras = ordenCompraRepository.findByEmpresaIdOrderByFechaCreacionDesc(empresaId);
        List<MetricaEvolucionMensual> evolucion = evolucionRepository.findByEmpresaIdOrderByPeriodoAnioMesAsc(empresaId);
        List<MovimientoTesoreria> tesoreria = tesoreriaRepository.findByEmpresaIdOrderByFechaMovimientoDesc(empresaId);
        List<Empleado> empleados = empleadoRepository.findByEmpresaIdAndActivoTrue(empresaId);
        List<LiquidacionSueldo> liquidaciones = liquidacionRepository.findByEmpresaIdOrderByFechaLiquidacionDesc(empresaId);
        List<ProyectoServicio> proyectos = proyectoRepository.findByEmpresaIdAndActivoTrueOrderByIdDesc(empresaId);

        Map<String, List<Map<String, Object>>> tablas = construirTablasRelacionales(
                ventas, clientes, productos, stock, proveedores, compras, evolucion, tesoreria, liquidaciones, proyectos
        );
        Map<String, Object> ratios = calcularRatiosCienciasEmpresariales(
                dash, ventas, clientes, productos, stock, proveedores, evolucion, empleados, liquidaciones
        );

        TenantSnapshot snap = new TenantSnapshot(
                empresaId, dash, ventas, clientes, productos, stock, proveedores, compras,
                evolucion, tesoreria, empleados, liquidaciones, proyectos, tablas, ratios
        );
        cache.put(empresaId, new CachedSnapshot(snap, now + SNAPSHOT_TTL_MS));
        return snap;
    }

    /**
     * Proyecta las entidades JPA en 10 tablas relacionales planas con columnas RELATED pre-enlazadas
     * (esquema estrella listo para filtros, agrupaciones, pivotes y fórmulas MQL).
     */
    private Map<String, List<Map<String, Object>>> construirTablasRelacionales(
            List<ComprobanteVenta> ventas,
            List<Cliente> clientes,
            List<Producto> productos,
            List<ExistenciaStock> stock,
            List<Proveedor> proveedores,
            List<OrdenCompra> compras,
            List<MetricaEvolucionMensual> evolucion,
            List<MovimientoTesoreria> tesoreria,
            List<LiquidacionSueldo> liquidaciones,
            List<ProyectoServicio> proyectos) {

        Map<String, List<Map<String, Object>>> tables = new LinkedHashMap<>();

        // 1. VENTAS (con relaciones a Clientes y Sucursal)
        List<Map<String, Object>> tVentas = new ArrayList<>();
        for (ComprobanteVenta v : ventas) {
            if (v.getTipo() == ComprobanteVenta.TipoComprobante.PRESUPUESTO
                    || v.getTipo() == ComprobanteVenta.TipoComprobante.PEDIDO) continue;
            double signo = v.getTipo() == ComprobanteVenta.TipoComprobante.NOTA_CREDITO ? -1.0 : 1.0;
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("Id", v.getId());
            r.put("Numero", v.getPuntoVenta() + "-" + v.getNumeroComprobante());
            r.put("Tipo", v.getTipo().name());
            r.put("Fecha", v.getFechaEmision() != null ? v.getFechaEmision().toString().substring(0, 10) : "");
            r.put("Periodo", v.getFechaEmision() != null ? v.getFechaEmision().toString().substring(0, 7) : "");
            r.put("Neto", dec(v.getSubtotalNeto()) * signo);
            r.put("Iva", dec(v.getTotalIva()) * signo);
            r.put("Total", dec(v.getTotalFinal()) * signo);
            r.put("Cliente", v.getCliente() != null ? v.getCliente().getRazonSocialNombre() : "Consumidor Final");
            r.put("Clientes.CondicionIva", v.getCliente() != null && v.getCliente().getCondicionIva() != null
                    ? v.getCliente().getCondicionIva().name() : "CONSUMIDOR_FINAL");
            r.put("Clientes.Saldo", v.getCliente() != null ? dec(v.getCliente().getSaldoCuentaCorriente()) : 0.0);
            r.put("Sucursal", v.getSucursal() != null ? v.getSucursal().getNombre() : "Casa Central");
            tVentas.add(r);
        }
        tables.put("Ventas", tVentas);

        // 2. CLIENTES
        List<Map<String, Object>> tClientes = new ArrayList<>();
        for (Cliente c : clientes) {
            double saldo = dec(c.getSaldoCuentaCorriente());
            double lim = dec(c.getLimiteCredito());
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("Id", c.getId());
            r.put("Nombre", c.getRazonSocialNombre());
            r.put("Documento", c.getDocumentoFiscal());
            r.put("CondicionIva", c.getCondicionIva() != null ? c.getCondicionIva().name() : "N/A");
            r.put("Saldo", saldo);
            r.put("LimiteCredito", lim);
            r.put("UsoCreditoPct", lim > 0 ? round2((saldo / lim) * 100.0) : 0.0);
            r.put("CreditoDisponible", Math.max(0.0, lim - saldo));
            tClientes.add(r);
        }
        tables.put("Clientes", tClientes);

        // 3. PRODUCTOS
        List<Map<String, Object>> tProductos = new ArrayList<>();
        for (Producto p : productos) {
            double precio = dec(p.getPrecioVentaBase());
            double costo = dec(p.getCostoReposicion());
            double util = precio - costo;
            double margenPct = precio > 0 ? round2((util / precio) * 100.0) : 0.0;
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("Id", p.getId());
            r.put("Sku", p.getSku());
            r.put("Nombre", p.getNombre());
            r.put("Tipo", p.getTipo() != null ? p.getTipo().name() : "MERCADERIA");
            r.put("Precio", precio);
            r.put("Costo", costo);
            r.put("UtilidadUnitaria", round2(util));
            r.put("MargenPct", margenPct);
            r.put("StockMinimo", dec(p.getStockMinimoAlerta()));
            tProductos.add(r);
        }
        tables.put("Productos", tProductos);

        // 4. STOCK (con relaciones a Productos y Depositos)
        List<Map<String, Object>> tStock = new ArrayList<>();
        for (ExistenciaStock ex : stock) {
            double disp = dec(ex.getCantidadDisponible());
            double costo = ex.getProducto() != null ? dec(ex.getProducto().getCostoReposicion()) : 0.0;
            double precio = ex.getProducto() != null ? dec(ex.getProducto().getPrecioVentaBase()) : 0.0;
            double min = ex.getProducto() != null ? dec(ex.getProducto().getStockMinimoAlerta()) : 0.0;
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("Id", ex.getId());
            r.put("Producto", ex.getProducto() != null ? ex.getProducto().getNombre() : "N/A");
            r.put("Productos.Sku", ex.getProducto() != null ? ex.getProducto().getSku() : "");
            r.put("Productos.Tipo", ex.getProducto() != null && ex.getProducto().getTipo() != null ? ex.getProducto().getTipo().name() : "MERCADERIA");
            r.put("Productos.Costo", costo);
            r.put("Productos.Precio", precio);
            r.put("Deposito", ex.getDeposito() != null ? ex.getDeposito().getNombre() : "Principal");
            r.put("Disponible", disp);
            r.put("StockMinimo", min);
            r.put("ValorCosto", round2(disp * costo));
            r.put("ValorVenta", round2(disp * precio));
            r.put("EstadoAlerta", disp <= min ? "CRITICO" : "SALUDABLE");
            tStock.add(r);
        }
        tables.put("Stock", tStock);

        // 5. COMPRAS (con relaciones a Proveedores)
        List<Map<String, Object>> tCompras = new ArrayList<>();
        for (OrdenCompra oc : compras) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("Id", oc.getId());
            r.put("NumeroOrden", oc.getNumeroOrden());
            r.put("Estado", oc.getEstado() != null ? oc.getEstado().name() : "BORRADOR");
            r.put("Total", dec(oc.getTotalEstimado()));
            r.put("Proveedor", oc.getProveedor() != null ? oc.getProveedor().getRazonSocial() : "N/A");
            r.put("Proveedores.Calificacion", oc.getProveedor() != null ? (double) oc.getProveedor().getCalificacionDesempeno() : 0.0);
            r.put("Proveedores.PlazoDias", oc.getProveedor() != null ? (double) oc.getProveedor().getPlazoPagoDias() : 0.0);
            tCompras.add(r);
        }
        tables.put("Compras", tCompras);

        // 6. PROVEEDORES
        List<Map<String, Object>> tProv = new ArrayList<>();
        for (Proveedor p : proveedores) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("Id", p.getId());
            r.put("Nombre", p.getRazonSocial());
            r.put("CondicionIva", p.getCondicionIva() != null ? p.getCondicionIva().name() : "N/A");
            r.put("Deuda", dec(p.getSaldoDeuda()));
            r.put("PlazoDias", (double) (p.getPlazoPagoDias() != null ? p.getPlazoPagoDias() : 0));
            r.put("Calificacion", (double) (p.getCalificacionDesempeno() != null ? p.getCalificacionDesempeno() : 5));
            tProv.add(r);
        }
        tables.put("Proveedores", tProv);

        // 7. EVOLUCION MENSUAL
        List<Map<String, Object>> tEvo = new ArrayList<>();
        for (MetricaEvolucionMensual m : evolucion) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("Periodo", m.getPeriodoAnioMes());
            r.put("Anio", m.getPeriodoAnioMes() != null && m.getPeriodoAnioMes().length() >= 4 ? m.getPeriodoAnioMes().substring(0, 4) : "2026");
            r.put("Ventas", dec(m.getVentasTotales()));
            r.put("Costos", dec(m.getCostosDirectos()));
            r.put("GastosFijos", dec(m.getGastosOperativosFijos()));
            r.put("Utilidad", dec(m.getUtilidadNeta()));
            r.put("MargenPct", dec(m.getMargenNetoPct()));
            r.put("TicketPromedio", dec(m.getTicketPromedio()));
            r.put("InflacionPct", dec(m.getInflacionMensualPct()));
            tEvo.add(r);
        }
        tables.put("Evolucion", tEvo);

        // 8. TESORERIA
        List<Map<String, Object>> tTes = new ArrayList<>();
        for (MovimientoTesoreria mv : tesoreria) {
            double monto = dec(mv.getMonto());
            boolean esIng = mv.getTipoFlujo() == MovimientoTesoreria.TipoFlujo.INGRESO_COBRANZA;
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("Id", mv.getId());
            r.put("TipoFlujo", mv.getTipoFlujo() != null ? mv.getTipoFlujo().name() : "N/A");
            r.put("MedioPago", mv.getMedioPago() != null ? mv.getMedioPago().name() : "OTRO");
            r.put("Concepto", mv.getConcepto());
            r.put("Monto", monto);
            r.put("MontoNeto", esIng ? monto : -monto);
            r.put("Conciliado", mv.isConciliadoBanco() ? "SI" : "NO");
            tTes.add(r);
        }
        tables.put("Tesoreria", tTes);

        // 9. RRHH (Liquidaciones)
        List<Map<String, Object>> tRrhh = new ArrayList<>();
        for (LiquidacionSueldo l : liquidaciones) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("Id", l.getId());
            r.put("Empleado", l.getEmpleado() != null ? (l.getEmpleado().getApellido() + " " + l.getEmpleado().getNombre()) : "N/A");
            r.put("Periodo", l.getPeriodoAnioMes());
            r.put("Basico", dec(l.getSueldoBasico()));
            r.put("Bruto", dec(l.getTotalBrutoRemunerativo()));
            r.put("Descuentos", dec(l.getTotalDescuentos()));
            r.put("Neto", dec(l.getNetoACobrar()));
            r.put("Pagado", l.isPagado() ? "SI" : "NO");
            tRrhh.add(r);
        }
        tables.put("RRHH", tRrhh);

        // 10. PROYECTOS
        List<Map<String, Object>> tPry = new ArrayList<>();
        for (ProyectoServicio p : proyectos) {
            double presup = dec(p.getPresupuestoAcordado());
            double horas = dec(p.getHorasImputadas());
            double costoH = dec(p.getCostoHoraInterno());
            double costoReal = round2(horas * costoH);
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("Id", p.getId());
            r.put("Proyecto", p.getNombreProyecto());
            r.put("Cliente", p.getClienteNombre());
            r.put("Modalidad", p.getModalidad() != null ? p.getModalidad().name() : "PROYECTO_CERRADO");
            r.put("Presupuesto", presup);
            r.put("Horas", horas);
            r.put("CostoHora", costoH);
            r.put("CostoReal", costoReal);
            r.put("MargenArs", round2(presup - costoReal));
            r.put("AvancePct", (double) (p.getAvancePorcentaje() != null ? p.getAvancePorcentaje() : 0));
            tPry.add(r);
        }
        tables.put("Proyectos", tPry);

        return tables;
    }

    /**
     * Ratios clásicos y avanzados de Ciencias Empresariales / Finanzas Corporativas (100% determinísticos).
     */
    private Map<String, Object> calcularRatiosCienciasEmpresariales(
            ResumenDashboardDTO dash,
            List<ComprobanteVenta> ventas,
            List<Cliente> clientes,
            List<Producto> productos,
            List<ExistenciaStock> stock,
            List<Proveedor> proveedores,
            List<MetricaEvolucionMensual> evolucion,
            List<Empleado> empleados,
            List<LiquidacionSueldo> liquidaciones) {

        double totalVentas = dec(dash.getTotalVentasFacturadas());
        double porCobrar = dec(dash.getCuentasPorCobrarClientes());
        double deudaProv = dec(dash.getDeudaTotalProveedores());
        double resOp = dec(dash.getResultadoOperativoEstimado());

        double capitalStock = stock.stream()
                .mapToDouble(e -> dec(e.getCantidadDisponible()) * (e.getProducto() != null ? dec(e.getProducto().getCostoReposicion()) : 0.0))
                .sum();
        double margenBrutoProm = productos.stream()
                .filter(p -> dec(p.getPrecioVentaBase()) > 0 && dec(p.getCostoReposicion()) > 0)
                .mapToDouble(p -> ((dec(p.getPrecioVentaBase()) - dec(p.getCostoReposicion())) / dec(p.getPrecioVentaBase())) * 100.0)
                .average().orElse(30.0);

        double margenOperativoPct = totalVentas > 0 ? (resOp / totalVentas) * 100.0 : 0.0;
        double liquidezCorriente = deudaProv > 0 ? (porCobrar + capitalStock) / deudaProv : 3.5;
        double pruebaAcida = deudaProv > 0 ? porCobrar / deudaProv : 2.0;
        double dsoDias = totalVentas > 0 ? (porCobrar / (totalVentas / 90.0)) : 0.0;
        double plazoPromProv = proveedores.stream().mapToInt(p -> p.getPlazoPagoDias() != null ? p.getPlazoPagoDias() : 30).average().orElse(30.0);
        double cicloCajaDias = Math.max(0.0, dsoDias + 25.0 - plazoPromProv);

        double masaSalarial = liquidaciones.stream().mapToDouble(l -> dec(l.getTotalBrutoRemunerativo())).sum();
        int cantEmp = Math.max(1, empleados.size());
        double facturacionPorEmp = totalVentas / cantEmp;
        double incidenciaSueldosPct = totalVentas > 0 ? (masaSalarial / totalVentas) * 100.0 : 0.0;

        // Concentración Pareto del cliente #1
        Map<String, Double> ventasCli = new LinkedHashMap<>();
        for (ComprobanteVenta v : ventas) {
            if (v.getTipo() == ComprobanteVenta.TipoComprobante.PRESUPUESTO
                    || v.getTipo() == ComprobanteVenta.TipoComprobante.PEDIDO) continue;
            String nom = v.getCliente() != null ? v.getCliente().getRazonSocialNombre() : "Consumidor Final";
            double s = v.getTipo() == ComprobanteVenta.TipoComprobante.NOTA_CREDITO ? -1.0 : 1.0;
            ventasCli.merge(nom, dec(v.getTotalFinal()) * s, Double::sum);
        }
        double topCliVenta = ventasCli.values().stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
        double concentracionTopCliPct = totalVentas > 0 ? (topCliVenta / totalVentas) * 100.0 : 0.0;

        // Punto de Equilibrio (Break-Even mensual estimado desde Evolución)
        double gastosFijosMensuales = evolucion.isEmpty()
                ? Math.max(masaSalarial, totalVentas * 0.18)
                : dec(evolucion.get(evolucion.size() - 1).getGastosOperativosFijos());
        double contribMarginalRatio = Math.max(0.15, margenBrutoProm / 100.0);
        double puntoEquilibrioMensual = gastosFijosMensuales / contribMarginalRatio;

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("margenBrutoPromedioPct", round2(margenBrutoProm));
        r.put("margenOperativoEstimadoPct", round2(margenOperativoPct));
        r.put("liquidezCorrienteRatio", round2(liquidezCorriente));
        r.put("pruebaAcidaRatio", round2(pruebaAcida));
        r.put("dsoDiasCobro", round2(dsoDias));
        r.put("dpoDiasPagoProveedores", round2(plazoPromProv));
        r.put("cicloConversionEfectivoDias", round2(cicloCajaDias));
        r.put("capitalInmovilizadoStockArs", round2(capitalStock));
        r.put("facturacionPorEmpleadoArs", round2(facturacionPorEmp));
        r.put("incidenciaSueldosSobreVentasPct", round2(incidenciaSueldosPct));
        r.put("concentracionTopClientePct", round2(concentracionTopCliPct));
        r.put("puntoEquilibrioMensualArs", round2(puntoEquilibrioMensual));
        r.put("cantidadEmpleadosActivos", empleados.size());
        r.put("cantidadClientesActivos", clientes.size());
        r.put("cantidadProductosActivos", productos.size());
        return r;
    }

    private double dec(BigDecimal d) {
        return d != null ? d.doubleValue() : 0.0;
    }

    private double round2(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) return 0.0;
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private record CachedSnapshot(TenantSnapshot snapshot, long expiresAt) {}

    public record TenantSnapshot(
            Long empresaId,
            ResumenDashboardDTO dashboard,
            List<ComprobanteVenta> ventas,
            List<Cliente> clientes,
            List<Producto> productos,
            List<ExistenciaStock> stock,
            List<Proveedor> proveedores,
            List<OrdenCompra> compras,
            List<MetricaEvolucionMensual> evolucion,
            List<MovimientoTesoreria> tesoreria,
            List<Empleado> empleados,
            List<LiquidacionSueldo> liquidaciones,
            List<ProyectoServicio> proyectos,
            Map<String, List<Map<String, Object>>> tablasRelacionales,
            Map<String, Object> ratiosEmpresariales
    ) {}
}
