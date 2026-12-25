package com.godoytomas.mierp.modules.purchases;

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
@RequestMapping("/api/compras")
@RequiereModulo(CodigoModulo.M13_COMPRAS)
public class ComprasController {

    private final ComprasService comprasService;
    private final ProveedorRepository proveedorRepository;
    private final OrdenCompraRepository ordenCompraRepository;
    private final EmpresaRepository empresaRepository;

    public ComprasController(ComprasService comprasService,
                             ProveedorRepository proveedorRepository,
                             OrdenCompraRepository ordenCompraRepository,
                             EmpresaRepository empresaRepository) {
        this.comprasService = comprasService;
        this.proveedorRepository = proveedorRepository;
        this.ordenCompraRepository = ordenCompraRepository;
        this.empresaRepository = empresaRepository;
    }

    @GetMapping("/proveedores")
    @RequiereModulo(CodigoModulo.M14_PROVEEDORES)
    public ResponseEntity<List<Proveedor>> listarProveedores(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(proveedorRepository.findByEmpresaIdAndActivoTrue(empresaId));
    }

    @PostMapping("/proveedores")
    @RequiereModulo(CodigoModulo.M14_PROVEEDORES)
    public ResponseEntity<Proveedor> crearProveedor(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestBody Proveedor proveedor) {
        if (proveedor.getRazonSocial() == null || proveedor.getRazonSocial().isBlank()) {
            throw new IllegalArgumentException("La razón social del proveedor es obligatoria.");
        }
        if (proveedor.getCuit() == null || proveedor.getCuit().isBlank()) {
            throw new IllegalArgumentException("El CUIT del proveedor es obligatorio.");
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        proveedor.setEmpresa(empresa);
        if (proveedor.getCondicionIva() == null) proveedor.setCondicionIva(Empresa.CondicionIva.RESPONSABLE_INSCRIPTO);
        if (proveedor.getPlazoPagoDias() == null) proveedor.setPlazoPagoDias(0);
        if (proveedor.getCalificacionDesempeno() == null) proveedor.setCalificacionDesempeno(5);
        if (proveedor.getSaldoDeuda() == null) proveedor.setSaldoDeuda(BigDecimal.ZERO);
        proveedor.setActivo(true);

        return ResponseEntity.ok(proveedorRepository.save(proveedor));
    }

    @PostMapping("/ordenes")
    public ResponseEntity<OrdenCompra> crearOrdenCompra(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestBody OrdenCompra orden) {
        return ResponseEntity.ok(comprasService.emitirOrdenCompra(empresaId, orden));
    }

    @PostMapping("/ordenes/{ordenId}/recibir")
    @RequiereModulo(CodigoModulo.M17_CONTROL_RECEPCION)
    public ResponseEntity<OrdenCompra> recibirMercaderia(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @PathVariable Long ordenId,
            @RequestParam(defaultValue = "Control de recepción conforme") String observaciones) {
        return ResponseEntity.ok(comprasService.registrarRecepcionMercaderia(empresaId, ordenId, observaciones));
    }

    @GetMapping("/ordenes")
    public ResponseEntity<List<OrdenCompra>> listarOrdenes(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(ordenCompraRepository.findByEmpresaIdOrderByFechaCreacionDesc(empresaId));
    }
}
