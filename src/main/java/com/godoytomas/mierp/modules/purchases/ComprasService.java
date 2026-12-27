package com.godoytomas.mierp.modules.purchases;

import com.godoytomas.mierp.core.security.BovedaCriptograficaService;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.Sucursal;
import com.godoytomas.mierp.core.tenant.SucursalRepository;
import com.godoytomas.mierp.modules.inventory.Deposito;
import com.godoytomas.mierp.modules.inventory.DepositoRepository;
import com.godoytomas.mierp.modules.inventory.Producto;
import com.godoytomas.mierp.modules.inventory.ProductoRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ComprasService {

    private final OrdenCompraRepository ordenCompraRepository;
    private final ProveedorRepository proveedorRepository;
    private final EmpresaRepository empresaRepository;
    private final SucursalRepository sucursalRepository;
    private final DepositoRepository depositoRepository;
    private final ProductoRepository productoRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final BovedaCriptograficaService bovedaService;

    public ComprasService(OrdenCompraRepository ordenCompraRepository,
                          ProveedorRepository proveedorRepository,
                          EmpresaRepository empresaRepository,
                          SucursalRepository sucursalRepository,
                          DepositoRepository depositoRepository,
                          ProductoRepository productoRepository,
                          ApplicationEventPublisher eventPublisher,
                          BovedaCriptograficaService bovedaService) {
        this.ordenCompraRepository = ordenCompraRepository;
        this.proveedorRepository = proveedorRepository;
        this.empresaRepository = empresaRepository;
        this.sucursalRepository = sucursalRepository;
        this.depositoRepository = depositoRepository;
        this.productoRepository = productoRepository;
        this.eventPublisher = eventPublisher;
        this.bovedaService = bovedaService;
    }

    @Transactional
    public OrdenCompra emitirOrdenCompra(Long empresaId, OrdenCompra orden) {
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        orden.setId(null); // Prevenir Mass Assignment
        orden.setEmpresa(empresa);

        // Validar sucursal del tenant
        if (orden.getSucursal() != null && orden.getSucursal().getId() != null) {
            Sucursal suc = sucursalRepository.findById(orden.getSucursal().getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Sucursal no encontrada: " + orden.getSucursal().getId()));
            if (!suc.getEmpresa().getId().equals(empresaId)) {
                throw new IllegalArgumentException("La sucursal indicada no pertenece a la empresa activa.");
            }
            orden.setSucursal(suc);
        } else {
            Sucursal sucursal = sucursalRepository.findByEmpresaId(empresaId).stream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("La empresa no posee sucursales configuradas."));
            orden.setSucursal(sucursal);
        }

        // Validar depósito destino del tenant
        if (orden.getDepositoDestino() != null && orden.getDepositoDestino().getId() != null) {
            Deposito dep = depositoRepository.findById(orden.getDepositoDestino().getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Depósito no encontrado: " + orden.getDepositoDestino().getId()));
            if (!dep.getEmpresa().getId().equals(empresaId)) {
                throw new IllegalArgumentException("El depósito destino no pertenece a la empresa activa.");
            }
            orden.setDepositoDestino(dep);
        } else {
            depositoRepository.findByEmpresaIdAndActivoTrue(empresaId).stream()
                    .findFirst()
                    .ifPresent(orden::setDepositoDestino);
        }

        // Validar proveedor del tenant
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

        if (orden.getNumeroOrden() == null || orden.getNumeroOrden().isBlank()) {
            orden.setNumeroOrden("OC-" + LocalDate.now().getYear() + "-" + (System.currentTimeMillis() % 100000));
        }

        List<DetalleOrdenCompra> items = orden.getItems() != null ? orden.getItems() : new ArrayList<>();
        orden.setItems(items);

        BigDecimal total = BigDecimal.ZERO;
        for (DetalleOrdenCompra item : items) {
            item.setId(null);
            item.setOrdenCompra(orden);

            if (item.getProducto() == null || item.getProducto().getId() == null) {
                throw new IllegalArgumentException("Cada ítem de la orden de compra debe indicar un producto válido.");
            }
            Producto prod = productoRepository.findById(item.getProducto().getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + item.getProducto().getId()));
            if (!prod.getEmpresa().getId().equals(empresaId)) {
                throw new IllegalArgumentException("El producto '" + prod.getNombre() + "' no pertenece a la empresa activa.");
            }
            item.setProducto(prod);

            BigDecimal cant = item.getCantidadPedida() != null ? item.getCantidadPedida() : BigDecimal.ONE;
            BigDecimal costo = item.getCostoUnitarioPactado() != null ? item.getCostoUnitarioPactado() : prod.getCostoReposicion();
            if (cant.compareTo(BigDecimal.ZERO) <= 0 || costo == null || costo.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Cantidad y costo unitario deben ser positivos.");
            }
            item.setCantidadPedida(cant);
            item.setCostoUnitarioPactado(costo);
            if (item.getCantidadRecibida() == null) {
                item.setCantidadRecibida(BigDecimal.ZERO);
            }
            BigDecimal subtotal = costo.multiply(cant).setScale(2, RoundingMode.HALF_UP);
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

        Empresa empresa = orden.getEmpresa();
        if (empresa.getModulosActivos().contains(CodigoModulo.M15_PROVEEDORES_CTA_CTE)) {
            Proveedor proveedor = orden.getProveedor();
            BigDecimal deudaActual = proveedor.getSaldoDeuda() != null ? proveedor.getSaldoDeuda() : BigDecimal.ZERO;
            proveedor.setSaldoDeuda(deudaActual.add(orden.getTotalEstimado()));
            proveedorRepository.save(proveedor);
        }

        OrdenCompra guardada = ordenCompraRepository.save(orden);
        bovedaService.sellarOrdenCompra(guardada);

        eventPublisher.publishEvent(new MercaderiaRecibidaEvent(guardada));
        return guardada;
    }
}
