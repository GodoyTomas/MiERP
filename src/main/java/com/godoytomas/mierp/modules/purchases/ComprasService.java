package com.godoytomas.mierp.modules.purchases;

import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.Sucursal;
import com.godoytomas.mierp.core.tenant.SucursalRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ComprasService {

    private final OrdenCompraRepository ordenCompraRepository;
    private final ProveedorRepository proveedorRepository;
    private final EmpresaRepository empresaRepository;
    private final SucursalRepository sucursalRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ComprasService(OrdenCompraRepository ordenCompraRepository,
                          ProveedorRepository proveedorRepository,
                          EmpresaRepository empresaRepository,
                          SucursalRepository sucursalRepository,
                          ApplicationEventPublisher eventPublisher) {
        this.ordenCompraRepository = ordenCompraRepository;
        this.proveedorRepository = proveedorRepository;
        this.empresaRepository = empresaRepository;
        this.sucursalRepository = sucursalRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public OrdenCompra emitirOrdenCompra(Long empresaId, OrdenCompra orden) {
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        orden.setEmpresa(empresa);

        if (orden.getSucursal() == null || orden.getSucursal().getId() == null) {
            Sucursal sucursal = sucursalRepository.findByEmpresaId(empresaId).stream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("La empresa no posee sucursales configuradas."));
            orden.setSucursal(sucursal);
        }

        if (orden.getProveedor() != null && orden.getProveedor().getId() != null) {
            Proveedor proveedor = proveedorRepository.findById(orden.getProveedor().getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado: " + orden.getProveedor().getId()));
            if (!proveedor.getEmpresa().getId().equals(empresaId)) {
                throw new IllegalArgumentException("El proveedor no pertenece a la empresa activa.");
            }
            orden.setProveedor(proveedor);
        } else {
            throw new IllegalArgumentException("La orden de compra debe especificar un proveedor válido.");
        }

        List<DetalleOrdenCompra> items = orden.getItems() != null ? orden.getItems() : new ArrayList<>();
        orden.setItems(items);

        BigDecimal total = BigDecimal.ZERO;
        for (DetalleOrdenCompra item : items) {
            item.setOrdenCompra(orden);
            if (item.getCantidadRecibida() == null) {
                item.setCantidadRecibida(BigDecimal.ZERO);
            }
            BigDecimal subtotal = item.getCostoUnitarioPactado()
                    .multiply(item.getCantidadPedida())
                    .setScale(2, RoundingMode.HALF_UP);
            item.setSubtotal(subtotal);
            total = total.add(subtotal);
        }

        if (items.isEmpty() && orden.getTotalEstimado() != null && orden.getTotalEstimado().compareTo(BigDecimal.ZERO) > 0) {
            total = orden.getTotalEstimado().setScale(2, RoundingMode.HALF_UP);
        }

        orden.setTotalEstimado(total);
        orden.setEstado(OrdenCompra.EstadoOrden.APROBADA);
        if (orden.getFechaCreacion() == null) {
            orden.setFechaCreacion(LocalDateTime.now());
        }
        return ordenCompraRepository.save(orden);
    }

    // Módulo 15 y 17: Control de recepción de mercadería e impacto en deuda y stock
    @Transactional
    public OrdenCompra registrarRecepcionMercaderia(Long empresaId, Long ordenId, String observacionesCalidad) {
        OrdenCompra orden = ordenCompraRepository.findById(ordenId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden de compra no encontrada: " + ordenId));

        if (!orden.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("La orden de compra no pertenece a la empresa activa.");
        }

        if (orden.getEstado() == OrdenCompra.EstadoOrden.RECIBIDA_COMPLETA) {
            throw new IllegalStateException("Esta orden de compra ya fue recibida anteriormente.");
        }

        if (orden.getItems() != null) {
            for (DetalleOrdenCompra item : orden.getItems()) {
                if (item.getCantidadRecibida() == null || item.getCantidadRecibida().compareTo(BigDecimal.ZERO) == 0) {
                    item.setCantidadRecibida(item.getCantidadPedida());
                }
            }
        }

        orden.setEstado(OrdenCompra.EstadoOrden.RECIBIDA_COMPLETA);
        orden.setObservacionesRecepcion(observacionesCalidad);
        orden.setFechaRecepcion(LocalDateTime.now());

        // Módulo 15: Sumar deuda en la cuenta corriente del proveedor
        Empresa empresa = orden.getEmpresa();
        if (empresa.getModulosActivos().contains(CodigoModulo.M15_PROVEEDORES_CTA_CTE)) {
            Proveedor proveedor = orden.getProveedor();
            BigDecimal deudaActual = proveedor.getSaldoDeuda() != null ? proveedor.getSaldoDeuda() : BigDecimal.ZERO;
            proveedor.setSaldoDeuda(deudaActual.add(orden.getTotalEstimado()));
            proveedorRepository.save(proveedor);
        }

        OrdenCompra guardada = ordenCompraRepository.save(orden);

        // Disparar evento para que el módulo de Inventario sume el stock y actualice el costo
        eventPublisher.publishEvent(new MercaderiaRecibidaEvent(guardada));

        return guardada;
    }
}
