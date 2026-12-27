package com.godoytomas.mierp.modules.purchases;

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
import com.godoytomas.mierp.modules.inventory.Producto;
import com.godoytomas.mierp.modules.inventory.ProductoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/compras")
@RequiereModulo(CodigoModulo.M13_COMPRAS)
public class ComprasController {

    private final ComprasService comprasService;
    private final ProveedorRepository proveedorRepository;
    private final OrdenCompraRepository ordenCompraRepository;
    private final EmpresaRepository empresaRepository;
    private final ExistenciaStockRepository existenciaRepository;
    private final ProductoRepository productoRepository;
    private final DepositoRepository depositoRepository;

    public ComprasController(ComprasService comprasService,
                             ProveedorRepository proveedorRepository,
                             OrdenCompraRepository ordenCompraRepository,
                             EmpresaRepository empresaRepository,
                             ExistenciaStockRepository existenciaRepository,
                             ProductoRepository productoRepository,
                             DepositoRepository depositoRepository) {
        this.comprasService = comprasService;
        this.proveedorRepository = proveedorRepository;
        this.ordenCompraRepository = ordenCompraRepository;
        this.empresaRepository = empresaRepository;
        this.existenciaRepository = existenciaRepository;
        this.productoRepository = productoRepository;
        this.depositoRepository = depositoRepository;
    }

    @GetMapping("/proveedores")
    @RequiereModulo(CodigoModulo.M14_PROVEEDORES)
    public ResponseEntity<List<Proveedor>> listarProveedores() {
        return ResponseEntity.ok(proveedorRepository.findByEmpresaIdAndActivoTrue(TenantContext.getEmpresaId()));
    }

    @PostMapping("/proveedores")
    @RequiereModulo(CodigoModulo.M14_PROVEEDORES)
    public ResponseEntity<Proveedor> crearProveedor(@RequestBody Proveedor proveedor) {
        Long empresaId = TenantContext.getEmpresaId();
        if (proveedor.getRazonSocial() == null || proveedor.getRazonSocial().isBlank()) {
            throw new IllegalArgumentException("La razón social del proveedor es obligatoria.");
        }
        if (proveedor.getCuit() == null || proveedor.getCuit().isBlank()) {
            throw new IllegalArgumentException("El CUIT del proveedor es obligatorio.");
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        proveedor.setId(null); // Prevenir Mass Assignment
        proveedor.setEmpresa(empresa);
        if (proveedor.getCondicionIva() == null) proveedor.setCondicionIva(Empresa.CondicionIva.RESPONSABLE_INSCRIPTO);
        if (proveedor.getPlazoPagoDias() == null) proveedor.setPlazoPagoDias(0);
        if (proveedor.getCalificacionDesempeno() == null) proveedor.setCalificacionDesempeno(5);
        if (proveedor.getSaldoDeuda() == null) proveedor.setSaldoDeuda(BigDecimal.ZERO);
        proveedor.setActivo(true);

        return ResponseEntity.ok(proveedorRepository.save(proveedor));
    }

    @PostMapping("/ordenes")
    public ResponseEntity<OrdenCompra> crearOrdenCompra(@RequestBody OrdenCompra orden) {
        return ResponseEntity.ok(comprasService.emitirOrdenCompra(TenantContext.getEmpresaId(), orden));
    }

    /**
     * Reposición automática disponible para TODA empresa con M13_COMPRAS (incluso PyMEs sin M52_ASISTENTE_IA).
     */
    @PostMapping("/reposicion-automatica")
    public ResponseEntity<Map<String, Object>> generarReposicionAutomatica() {
        Long empresaId = TenantContext.getEmpresaId();
        List<ExistenciaStock> alertas = existenciaRepository.buscarAlertasStockBajo(empresaId);
        List<Proveedor> proveedores = proveedorRepository.findByEmpresaIdAndActivoTrue(empresaId);
        if (proveedores.isEmpty()) {
            throw new IllegalStateException("Debés registrar al menos un proveedor antes de generar una orden de reposición.");
        }
        Proveedor mejorProveedor = proveedores.get(0);
        Deposito dep = depositoRepository.findByEmpresaIdAndActivoTrue(empresaId).stream().findFirst().orElse(null);

        List<DetalleOrdenCompra> items = new ArrayList<>();
        if (!alertas.isEmpty()) {
            for (ExistenciaStock ex : alertas) {
                Producto prod = ex.getProducto();
                BigDecimal faltante = prod.getStockMinimoAlerta().multiply(BigDecimal.valueOf(2))
                        .subtract(ex.getCantidadDisponible());
                if (faltante.compareTo(BigDecimal.ONE) < 0) faltante = BigDecimal.TEN;
                items.add(DetalleOrdenCompra.builder()
                        .producto(prod)
                        .cantidadPedida(faltante)
                        .costoUnitarioPactado(prod.getCostoReposicion() != null && prod.getCostoReposicion().compareTo(BigDecimal.ZERO) > 0
                                ? prod.getCostoReposicion() : new BigDecimal("10000.00"))
                        .build());
            }
        } else {
            Producto prod = productoRepository.findByEmpresaIdAndActivoTrue(empresaId).stream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No hay productos cargados para reponer."));
            items.add(DetalleOrdenCompra.builder()
                    .producto(prod)
                    .cantidadPedida(BigDecimal.TEN)
                    .costoUnitarioPactado(prod.getCostoReposicion() != null && prod.getCostoReposicion().compareTo(BigDecimal.ZERO) > 0
                            ? prod.getCostoReposicion() : new BigDecimal("10000.00"))
                    .build());
        }

        OrdenCompra oc = OrdenCompra.builder()
                .numeroOrden("OC-REP-" + LocalDate.now().getYear() + "-" + (System.currentTimeMillis() % 100000))
                .proveedor(mejorProveedor)
                .depositoDestino(dep)
                .items(items)
                .observacionesRecepcion("Reposición automática por umbral mínimo de stock")
                .build();

        OrdenCompra guardada = comprasService.emitirOrdenCompra(empresaId, oc);
        return ResponseEntity.ok(Map.of(
                "mensaje", "Orden de Compra " + guardada.getNumeroOrden() + " generada correctamente.",
                "orden", guardada
        ));
    }

    @PostMapping("/ordenes/{ordenId}/recibir")
    @RequiereModulo(CodigoModulo.M17_CONTROL_RECEPCION)
    public ResponseEntity<OrdenCompra> recibirMercaderia(
            @PathVariable Long ordenId,
            @RequestParam(defaultValue = "Control de recepción conforme") String observaciones) {
        return ResponseEntity.ok(comprasService.registrarRecepcionMercaderia(
                TenantContext.getEmpresaId(), ordenId, observaciones));
    }

    @GetMapping("/ordenes")
    public ResponseEntity<List<OrdenCompra>> listarOrdenes() {
        return ResponseEntity.ok(ordenCompraRepository.findByEmpresaIdOrderByFechaCreacionDesc(TenantContext.getEmpresaId()));
    }
}
