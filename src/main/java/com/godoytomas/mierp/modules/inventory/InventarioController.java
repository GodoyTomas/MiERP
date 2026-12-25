package com.godoytomas.mierp.modules.inventory;

import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@RequiereModulo(CodigoModulo.M18_INVENTARIO_STOCK) // ¡El guardián AOP en acción!
public class InventarioController {

    private final ProductoRepository productoRepository;
    private final ExistenciaStockRepository existenciaStockRepository;
    private final EmpresaRepository empresaRepository;

    public InventarioController(ProductoRepository productoRepository,
                                ExistenciaStockRepository existenciaStockRepository,
                                EmpresaRepository empresaRepository) {
        this.productoRepository = productoRepository;
        this.existenciaStockRepository = existenciaStockRepository;
        this.empresaRepository = empresaRepository;
    }

    @GetMapping("/productos")
    public ResponseEntity<List<Producto>> listarProductos(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(productoRepository.findByEmpresaIdAndActivoTrue(empresaId));
    }

    @PostMapping("/productos")
    public ResponseEntity<Producto> crearProducto(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestBody Producto producto) {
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

        producto.setEmpresa(empresa);
        producto.setSku(producto.getSku().trim());
        if (producto.getTipo() == null) producto.setTipo(Producto.TipoProducto.MERCADERIA);
        if (producto.getUnidadMedida() == null || producto.getUnidadMedida().isBlank()) producto.setUnidadMedida("UN");
        if (producto.getCostoReposicion() == null) producto.setCostoReposicion(BigDecimal.ZERO);
        if (producto.getPrecioVentaBase() == null) producto.setPrecioVentaBase(BigDecimal.ZERO);
        if (producto.getAlicuotaIva() == null) producto.setAlicuotaIva(new BigDecimal("21.00"));
        if (producto.getStockMinimoAlerta() == null) producto.setStockMinimoAlerta(BigDecimal.ZERO);
        producto.setActivo(true);

        return ResponseEntity.ok(productoRepository.save(producto));
    }

    // Módulo 54: Endpoint de Alertas Inteligentes de Stock Bajo
    @GetMapping("/alertas-stock-bajo")
    @RequiereModulo(CodigoModulo.M54_ALERTAS_INTELIGENTES)
    public ResponseEntity<List<ExistenciaStock>> obtenerAlertasStock(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(existenciaStockRepository.buscarAlertasStockBajo(empresaId));
    }
}
