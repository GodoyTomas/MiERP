package com.godoytomas.mierp.modules.inventory;

import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@RequiereModulo(CodigoModulo.M18_INVENTARIO_STOCK)
public class InventarioController {

    private final ProductoRepository productoRepository;
    private final ExistenciaStockRepository existenciaStockRepository;
    private final DepositoRepository depositoRepository;
    private final MovimientoStockRepository movimientoStockRepository;
    private final EmpresaRepository empresaRepository;

    public InventarioController(ProductoRepository productoRepository,
                                ExistenciaStockRepository existenciaStockRepository,
                                DepositoRepository depositoRepository,
                                MovimientoStockRepository movimientoStockRepository,
                                EmpresaRepository empresaRepository) {
        this.productoRepository = productoRepository;
        this.existenciaStockRepository = existenciaStockRepository;
        this.depositoRepository = depositoRepository;
        this.movimientoStockRepository = movimientoStockRepository;
        this.empresaRepository = empresaRepository;
    }

    @GetMapping("/productos")
    public ResponseEntity<List<Producto>> listarProductos() {
        return ResponseEntity.ok(productoRepository.findByEmpresaIdAndActivoTrue(TenantContext.getEmpresaId()));
    }

    @PostMapping("/productos")
    @Transactional
    public ResponseEntity<Producto> crearProducto(
            @RequestBody Producto producto,
            @RequestParam(defaultValue = "25") BigDecimal stockInicial) {
        Long empresaId = TenantContext.getEmpresaId();
        if (producto.getSku() == null || producto.getSku().isBlank()) {
            throw new IllegalArgumentException("El código SKU del producto es obligatorio.");
        }
        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        if (productoRepository.findByEmpresaIdAndSku(empresaId, producto.getSku().trim()).isPresent()) {
            throw new IllegalStateException("Ya existe un producto con el SKU '" + producto.getSku() + "' en esta empresa.");
        }

        producto.setId(null); // Prevenir Mass Assignment
        producto.setEmpresa(empresa);
        producto.setSku(producto.getSku().trim());
        if (producto.getTipo() == null) producto.setTipo(Producto.TipoProducto.MERCADERIA);
        if (producto.getUnidadMedida() == null || producto.getUnidadMedida().isBlank()) producto.setUnidadMedida("UN");
        if (producto.getCostoReposicion() == null) producto.setCostoReposicion(BigDecimal.ZERO);
        if (producto.getPrecioVentaBase() == null) producto.setPrecioVentaBase(BigDecimal.ZERO);
        if (producto.getAlicuotaIva() == null) producto.setAlicuotaIva(new BigDecimal("21.00"));
        if (producto.getStockMinimoAlerta() == null) producto.setStockMinimoAlerta(BigDecimal.ZERO);
        producto.setActivo(true);

        Producto guardado = productoRepository.save(producto);

        // Inicializar existencia en el depósito principal para habilitar ventas/POS inmediatamente
        if (guardado.getTipo() != Producto.TipoProducto.SERVICIO) {
            depositoRepository.findByEmpresaIdAndActivoTrue(empresaId).stream().findFirst().ifPresent(dep -> {
                BigDecimal qty = (stockInicial != null && stockInicial.compareTo(BigDecimal.ZERO) >= 0)
                        ? stockInicial : BigDecimal.ZERO;
                existenciaStockRepository.save(ExistenciaStock.builder()
                        .producto(guardado)
                        .deposito(dep)
                        .cantidadDisponible(qty)
                        .cantidadReservada(BigDecimal.ZERO)
                        .build());
            });
        }

        return ResponseEntity.ok(guardado);
    }

    @PostMapping("/productos/{productoId}/precio")
    @Transactional
    public ResponseEntity<Producto> actualizarPrecioProducto(
            @PathVariable Long productoId,
            @RequestParam BigDecimal nuevoPrecio) {
        Long empresaId = TenantContext.getEmpresaId();
        if (nuevoPrecio == null || nuevoPrecio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El nuevo precio debe ser mayor a cero.");
        }
        Producto prod = productoRepository.findById(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + productoId));
        if (!prod.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El producto no pertenece a la empresa activa.");
        }
        prod.setPrecioVentaBase(nuevoPrecio);
        return ResponseEntity.ok(productoRepository.save(prod));
    }

    @GetMapping("/existencias")
    public ResponseEntity<List<ExistenciaStock>> listarExistencias() {
        return ResponseEntity.ok(existenciaStockRepository.findAllByEmpresaId(TenantContext.getEmpresaId()));
    }

    @GetMapping("/depositos")
    public ResponseEntity<List<Deposito>> listarDepositos() {
        return ResponseEntity.ok(depositoRepository.findByEmpresaIdAndActivoTrue(TenantContext.getEmpresaId()));
    }

    @GetMapping("/kardex")
    public ResponseEntity<List<MovimientoStock>> listarKardex() {
        return ResponseEntity.ok(movimientoStockRepository.findTop50ByEmpresaIdOrderByFechaHoraDesc(TenantContext.getEmpresaId()));
    }

    @GetMapping("/alertas-stock-bajo")
    @RequiereModulo(CodigoModulo.M54_ALERTAS_INTELIGENTES)
    public ResponseEntity<List<ExistenciaStock>> obtenerAlertasStock() {
        return ResponseEntity.ok(existenciaStockRepository.buscarAlertasStockBajo(TenantContext.getEmpresaId()));
    }
}
