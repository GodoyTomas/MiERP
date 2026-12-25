package com.godoytomas.mierp.modules.portal;

import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import com.godoytomas.mierp.modules.purchases.OrdenCompra;
import com.godoytomas.mierp.modules.purchases.OrdenCompraRepository;
import com.godoytomas.mierp.modules.purchases.Proveedor;
import com.godoytomas.mierp.modules.purchases.ProveedorRepository;
import com.godoytomas.mierp.modules.sales.Cliente;
import com.godoytomas.mierp.modules.sales.ClienteRepository;
import com.godoytomas.mierp.modules.sales.ComprobanteVenta;
import com.godoytomas.mierp.modules.sales.ComprobanteVentaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Módulos 62 y 63: Portales de Autogestión para Clientes y Proveedores.
 */
@RestController
@RequestMapping("/api/portal")
public class PortalController {

    private final ClienteRepository clienteRepository;
    private final ComprobanteVentaRepository comprobanteRepository;
    private final ProveedorRepository proveedorRepository;
    private final OrdenCompraRepository ordenCompraRepository;

    public PortalController(ClienteRepository clienteRepository,
                            ComprobanteVentaRepository comprobanteRepository,
                            ProveedorRepository proveedorRepository,
                            OrdenCompraRepository ordenCompraRepository) {
        this.clienteRepository = clienteRepository;
        this.comprobanteRepository = comprobanteRepository;
        this.proveedorRepository = proveedorRepository;
        this.ordenCompraRepository = ordenCompraRepository;
    }

    @GetMapping("/clientes/{documentoFiscal}/resumen")
    @RequiereModulo(CodigoModulo.M62_PORTAL_CLIENTES)
    public ResponseEntity<Map<String, Object>> portalCliente(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @PathVariable String documentoFiscal) {
        Cliente cliente = clienteRepository.findByEmpresaIdAndActivoTrue(empresaId).stream()
                .filter(c -> c.getDocumentoFiscal().equalsIgnoreCase(documentoFiscal.trim()))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con documento: " + documentoFiscal));

        List<ComprobanteVenta> comprobantes = comprobanteRepository.findByEmpresaIdOrderByFechaEmisionDesc(empresaId).stream()
                .filter(c -> c.getCliente() != null && c.getCliente().getId().equals(cliente.getId()))
                .toList();

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("cliente", cliente);
        resp.put("saldoCuentaCorriente", cliente.getSaldoCuentaCorriente());
        resp.put("limiteCredito", cliente.getLimiteCredito());
        resp.put("cantidadComprobantes", comprobantes.size());
        resp.put("comprobantes", comprobantes);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/proveedores/{cuit}/resumen")
    @RequiereModulo(CodigoModulo.M63_PORTAL_PROVEEDORES)
    public ResponseEntity<Map<String, Object>> portalProveedor(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @PathVariable String cuit) {
        Proveedor proveedor = proveedorRepository.findByEmpresaIdAndActivoTrue(empresaId).stream()
                .filter(p -> p.getCuit().equalsIgnoreCase(cuit.trim()))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado con CUIT: " + cuit));

        List<OrdenCompra> ordenes = ordenCompraRepository.findByEmpresaIdOrderByFechaCreacionDesc(empresaId).stream()
                .filter(o -> o.getProveedor() != null && o.getProveedor().getId().equals(proveedor.getId()))
                .toList();

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("proveedor", proveedor);
        resp.put("saldoACobrar", proveedor.getSaldoDeuda());
        resp.put("calificacionDesempeno", proveedor.getCalificacionDesempeno());
        resp.put("cantidadOrdenes", ordenes.size());
        resp.put("ordenesCompra", ordenes);
        return ResponseEntity.ok(resp);
    }
}
