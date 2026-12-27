package com.godoytomas.mierp.modules.inventory;

import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.modules.purchases.DetalleOrdenCompra;
import com.godoytomas.mierp.modules.purchases.MercaderiaRecibidaEvent;
import com.godoytomas.mierp.modules.purchases.OrdenCompra;
import com.godoytomas.mierp.modules.sales.ComprobanteVenta;
import com.godoytomas.mierp.modules.sales.DetalleComprobanteVenta;
import com.godoytomas.mierp.modules.sales.VentaConfirmadaEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ActualizadorStockListener {

    private final ExistenciaStockRepository existenciaRepository;
    private final MovimientoStockRepository movimientoRepository;
    private final ProductoRepository productoRepository;
    private final DepositoRepository depositoRepository;

    public ActualizadorStockListener(ExistenciaStockRepository existenciaRepository,
                                     MovimientoStockRepository movimientoRepository,
                                     ProductoRepository productoRepository,
                                     DepositoRepository depositoRepository) {
        this.existenciaRepository = existenciaRepository;
        this.movimientoRepository = movimientoRepository;
        this.productoRepository = productoRepository;
        this.depositoRepository = depositoRepository;
    }

    // 1. Escucha cuando se emite una Venta -> Descuenta Stock (y si es Nota de Crédito -> REPONE Stock!)
    @EventListener
    public void alConfirmarVenta(VentaConfirmadaEvent event) {
        ComprobanteVenta comprobante = event.getComprobante();
        Empresa empresa = comprobante.getEmpresa();

        if (!empresa.getModulosActivos().contains(CodigoModulo.M18_INVENTARIO_STOCK)
                || event.getDepositoOrigenId() == null
                || comprobante.getItems() == null
                || comprobante.getItems().isEmpty()
                || comprobante.getTipo() == ComprobanteVenta.TipoComprobante.PRESUPUESTO
                || comprobante.getTipo() == ComprobanteVenta.TipoComprobante.PEDIDO) {
            return;
        }

        boolean esNotaCredito = comprobante.getTipo() == ComprobanteVenta.TipoComprobante.NOTA_CREDITO;

        for (DetalleComprobanteVenta item : comprobante.getItems()) {
            if (item.getProducto().getTipo() == Producto.TipoProducto.SERVICIO) {
                continue;
            }

            ExistenciaStock existencia = existenciaRepository
                    .findByProductoIdAndDepositoId(item.getProducto().getId(), event.getDepositoOrigenId())
                    .orElseGet(() -> {
                        if (esNotaCredito) {
                            Deposito dep = depositoRepository.findById(event.getDepositoOrigenId())
                                    .orElseThrow(() -> new IllegalStateException("Depósito no encontrado."));
                            return ExistenciaStock.builder()
                                    .producto(item.getProducto())
                                    .deposito(dep)
                                    .cantidadDisponible(BigDecimal.ZERO)
                                    .cantidadReservada(BigDecimal.ZERO)
                                    .build();
                        }
                        throw new IllegalStateException(
                                "No existe stock inicializado en el depósito para el producto: " + item.getProducto().getNombre()
                        );
                    });

            BigDecimal nuevoSaldo;
            if (esNotaCredito) {
                nuevoSaldo = existencia.getCantidadDisponible().add(item.getCantidad());
            } else {
                if (existencia.getCantidadDisponible().compareTo(item.getCantidad()) < 0) {
                    throw new IllegalStateException("Stock insuficiente para '" + item.getProducto().getNombre()
                            + "' (disponible: " + existencia.getCantidadDisponible()
                            + ", solicitado: " + item.getCantidad() + ").");
                }
                nuevoSaldo = existencia.getCantidadDisponible().subtract(item.getCantidad());
            }

            existencia.setCantidadDisponible(nuevoSaldo);
            existenciaRepository.save(existencia);

            MovimientoStock mov = MovimientoStock.builder()
                    .empresa(empresa)
                    .producto(item.getProducto())
                    .deposito(existencia.getDeposito())
                    .tipo(esNotaCredito ? MovimientoStock.TipoMovimiento.DEVOLUCION_VENTA : MovimientoStock.TipoMovimiento.EGRESO_VENTA)
                    .cantidad(esNotaCredito ? item.getCantidad() : item.getCantidad().negate())
                    .saldoResultante(nuevoSaldo)
                    .comprobanteReferencia(comprobante.getTipo() + "-" + comprobante.getPuntoVenta() + "-" + comprobante.getNumeroComprobante())
                    .motivoObservacion(esNotaCredito ? "Reposición automática por Nota de Crédito" : "Descuento automático por venta")
                    .usuarioResponsable(TenantContext.getUsuarioActual())
                    .build();

            movimientoRepository.save(mov);
        }
    }

    // 2. Escucha cuando se recibe una Orden de Compra -> Suma Stock y actualiza Costo
    @EventListener
    public void alRecibirMercaderiaCompra(MercaderiaRecibidaEvent event) {
        OrdenCompra orden = event.getOrdenCompra();
        Empresa empresa = orden.getEmpresa();

        if (!empresa.getModulosActivos().contains(CodigoModulo.M18_INVENTARIO_STOCK)
                || orden.getDepositoDestino() == null
                || orden.getItems() == null) {
            return;
        }

        for (DetalleOrdenCompra item : orden.getItems()) {
            Producto producto = item.getProducto();
            if (producto.getTipo() == Producto.TipoProducto.SERVICIO) {
                continue;
            }

            if (item.getCostoUnitarioPactado() != null && item.getCostoUnitarioPactado().compareTo(BigDecimal.ZERO) > 0) {
                producto.setCostoReposicion(item.getCostoUnitarioPactado());
                productoRepository.save(producto);
            }

            ExistenciaStock existencia = existenciaRepository
                    .findByProductoIdAndDepositoId(producto.getId(), orden.getDepositoDestino().getId())
                    .orElseGet(() -> ExistenciaStock.builder()
                            .producto(producto)
                            .deposito(orden.getDepositoDestino())
                            .cantidadDisponible(BigDecimal.ZERO)
                            .cantidadReservada(BigDecimal.ZERO)
                            .build());

            BigDecimal nuevoSaldo = existencia.getCantidadDisponible().add(item.getCantidadRecibida());
            existencia.setCantidadDisponible(nuevoSaldo);
            existenciaRepository.save(existencia);

            MovimientoStock mov = MovimientoStock.builder()
                    .empresa(empresa)
                    .producto(producto)
                    .deposito(orden.getDepositoDestino())
                    .tipo(MovimientoStock.TipoMovimiento.INGRESO_COMPRA)
                    .cantidad(item.getCantidadRecibida())
                    .saldoResultante(nuevoSaldo)
                    .comprobanteReferencia(orden.getNumeroOrden())
                    .motivoObservacion("Ingreso por recepción de Orden de Compra")
                    .usuarioResponsable(TenantContext.getUsuarioActual())
                    .build();

            movimientoRepository.save(mov);
        }
    }
}
