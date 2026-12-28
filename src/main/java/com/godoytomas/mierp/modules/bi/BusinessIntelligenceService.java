package com.godoytomas.mierp.modules.bi;

import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.modules.inventory.ExistenciaStock;
import com.godoytomas.mierp.modules.inventory.ExistenciaStockRepository;
import com.godoytomas.mierp.modules.purchases.MercaderiaRecibidaEvent;
import com.godoytomas.mierp.modules.purchases.Proveedor;
import com.godoytomas.mierp.modules.purchases.ProveedorRepository;
import com.godoytomas.mierp.modules.sales.Cliente;
import com.godoytomas.mierp.modules.sales.ClienteRepository;
import com.godoytomas.mierp.modules.sales.ComprobanteVenta;
import com.godoytomas.mierp.modules.sales.ComprobanteVentaRepository;
import com.godoytomas.mierp.modules.sales.VentaConfirmadaEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class BusinessIntelligenceService {

    private static final long DASHBOARD_CACHE_TTL_MS = 20_000L;

    private final ConcurrentHashMap<Long, CachedDashboard> dashboardCache = new ConcurrentHashMap<>();
    private final EmpresaRepository empresaRepository;
    private final ComprobanteVentaRepository ventaRepository;
    private final ClienteRepository clienteRepository;
    private final ProveedorRepository proveedorRepository;
    private final ExistenciaStockRepository stockRepository;

    public BusinessIntelligenceService(EmpresaRepository empresaRepository,
                                       ComprobanteVentaRepository ventaRepository,
                                       ClienteRepository clienteRepository,
                                       ProveedorRepository proveedorRepository,
                                       ExistenciaStockRepository stockRepository) {
        this.empresaRepository = empresaRepository;
        this.ventaRepository = ventaRepository;
        this.clienteRepository = clienteRepository;
        this.proveedorRepository = proveedorRepository;
        this.stockRepository = stockRepository;
    }

    @EventListener
    public void alConfirmarVenta(VentaConfirmadaEvent event) {
        if (event != null && event.getComprobante() != null && event.getComprobante().getEmpresa() != null) {
            dashboardCache.remove(event.getComprobante().getEmpresa().getId());
        }
    }

    @EventListener
    public void alRecibirMercaderia(MercaderiaRecibidaEvent event) {
        if (event != null && event.getOrdenCompra() != null && event.getOrdenCompra().getEmpresa() != null) {
            dashboardCache.remove(event.getOrdenCompra().getEmpresa().getId());
        }
    }

    public void invalidarCache(Long empresaId) {
        if (empresaId != null) dashboardCache.remove(empresaId);
    }

    public ResumenDashboardDTO construirDashboard(Long empresaId) {
        long now = System.currentTimeMillis();
        CachedDashboard cached = dashboardCache.get(empresaId);
        if (cached != null && cached.expiresAt > now) {
            return cached.dto;
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        List<ComprobanteVenta> ventas = ventaRepository.findByEmpresaIdOrderByFechaEmisionDesc(empresaId);
        BigDecimal totalVentas = ventas.stream()
                .filter(v -> v.getTipo() != ComprobanteVenta.TipoComprobante.PRESUPUESTO
                        && v.getTipo() != ComprobanteVenta.TipoComprobante.PEDIDO)
                .map(v -> {
                    BigDecimal total = v.getTotalFinal() != null ? v.getTotalFinal() : BigDecimal.ZERO;
                    return v.getTipo() == ComprobanteVenta.TipoComprobante.NOTA_CREDITO ? total.negate() : total;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal porCobrar = clienteRepository.findByEmpresaIdAndActivoTrue(empresaId).stream()
                .map(c -> c.getSaldoCuentaCorriente() != null ? c.getSaldoCuentaCorriente() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal porPagar = proveedorRepository.findByEmpresaIdAndActivoTrue(empresaId).stream()
                .map(p -> p.getSaldoDeuda() != null ? p.getSaldoDeuda() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> alertas = new ArrayList<>();
        int contadorStockBajo = 0;

        if (empresa.getModulosActivos().contains(CodigoModulo.M18_INVENTARIO_STOCK)) {
            List<ExistenciaStock> criticos = stockRepository.buscarAlertasStockBajo(empresaId);
            contadorStockBajo = criticos.size();
            for (ExistenciaStock ex : criticos) {
                alertas.add("STOCK CRÍTICO: " + ex.getProducto().getNombre() +
                        " en depósito " + ex.getDeposito().getNombre() +
                        " (Disponible: " + ex.getCantidadDisponible() + ")");
            }
        }

        if (porPagar.compareTo(totalVentas) > 0 && porPagar.compareTo(BigDecimal.ZERO) > 0) {
            alertas.add("ALERTA FINANCIERA: La deuda exigible con proveedores ($" + porPagar +
                    ") supera la facturación acumulada.");
        }

        BigDecimal proyeccion = totalVentas.multiply(new BigDecimal("1.12")).setScale(2, RoundingMode.HALF_UP);

        ResumenDashboardDTO dto = ResumenDashboardDTO.builder()
                .razonSocialEmpresa(empresa.getRazonSocial())
                .tamanoEmpresa(empresa.getTamano().name())
                .cantidadModulosActivos(empresa.getModulosActivos().size())
                .modulosHabilitados(empresa.getModulosActivos().stream().map(Enum::name).collect(Collectors.toSet()))
                .totalVentasFacturadas(totalVentas)
                .cantidadFacturasEmitidas(ventas.size())
                .cuentasPorCobrarClientes(porCobrar)
                .deudaTotalProveedores(porPagar)
                .resultadoOperativoEstimado(totalVentas.subtract(porPagar))
                .alertasProductosStockBajo(contadorStockBajo)
                .detalleAlertasCriticas(alertas)
                .proyeccionVentasProximoMes(proyeccion)
                .build();

        dashboardCache.put(empresaId, new CachedDashboard(dto, now + DASHBOARD_CACHE_TTL_MS));
        return dto;
    }

    private record CachedDashboard(ResumenDashboardDTO dto, long expiresAt) {}
}
