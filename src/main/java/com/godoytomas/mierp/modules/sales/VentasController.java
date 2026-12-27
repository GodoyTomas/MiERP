package com.godoytomas.mierp.modules.sales;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ventas")
@RequiereModulo(CodigoModulo.M06_VENTAS)
public class VentasController {

    private final FacturacionService facturacionService;
    private final ArcaFiscalService arcaFiscalService;
    private final ComprobanteVentaRepository comprobanteRepository;
    private final ClienteRepository clienteRepository;
    private final EmpresaRepository empresaRepository;

    public VentasController(FacturacionService facturacionService,
                            ArcaFiscalService arcaFiscalService,
                            ComprobanteVentaRepository comprobanteRepository,
                            ClienteRepository clienteRepository,
                            EmpresaRepository empresaRepository) {
        this.facturacionService = facturacionService;
        this.arcaFiscalService = arcaFiscalService;
        this.comprobanteRepository = comprobanteRepository;
        this.clienteRepository = clienteRepository;
        this.empresaRepository = empresaRepository;
    }

    @GetMapping("/clientes")
    public ResponseEntity<List<Cliente>> listarClientes() {
        return ResponseEntity.ok(clienteRepository.findByEmpresaIdAndActivoTrue(TenantContext.getEmpresaId()));
    }

    @PostMapping("/clientes")
    @Auditable(modulo = "M08_CLIENTES_CTA_CTE", accion = "ALTA_CLIENTE")
    public ResponseEntity<Cliente> crearCliente(@RequestBody Cliente cliente) {
        Long empresaId = TenantContext.getEmpresaId();
        if (cliente.getRazonSocialNombre() == null || cliente.getRazonSocialNombre().isBlank()) {
            throw new IllegalArgumentException("La razón social o nombre del cliente es obligatorio.");
        }
        if (cliente.getDocumentoFiscal() == null || cliente.getDocumentoFiscal().isBlank()) {
            throw new IllegalArgumentException("El documento fiscal (CUIT/DNI) del cliente es obligatorio.");
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        cliente.setId(null); // Prevenir Mass Assignment / sobrescritura cross-tenant
        cliente.setEmpresa(empresa);
        if (cliente.getCondicionIva() == null) cliente.setCondicionIva(Empresa.CondicionIva.RESPONSABLE_INSCRIPTO);
        if (cliente.getLimiteCredito() == null || cliente.getLimiteCredito().compareTo(BigDecimal.ZERO) < 0) {
            cliente.setLimiteCredito(BigDecimal.ZERO);
        }
        if (cliente.getSaldoCuentaCorriente() == null) cliente.setSaldoCuentaCorriente(BigDecimal.ZERO);
        cliente.setActivo(true);

        return ResponseEntity.ok(clienteRepository.save(cliente));
    }

    @PostMapping("/facturar")
    @Auditable(modulo = "M09_FACTURACION_ARCA", accion = "EMITIR_COMPROBANTE_ARCA")
    public ResponseEntity<ComprobanteVenta> emitirFactura(
            @RequestBody ComprobanteVenta comprobante,
            @RequestParam(required = false) Long depositoId,
            @RequestParam(defaultValue = "false") boolean cuentaCorriente) {
        return ResponseEntity.ok(facturacionService.emitirComprobante(
                TenantContext.getEmpresaId(), comprobante, depositoId, cuentaCorriente));
    }

    @PostMapping("/comprobantes/{comprobanteId}/nota-credito")
    @RequiereModulo(CodigoModulo.M09_FACTURACION_ARCA)
    @Auditable(modulo = "M09_FACTURACION_ARCA", accion = "EMITIR_NOTA_CREDITO")
    public ResponseEntity<ComprobanteVenta> emitirNotaCredito(@PathVariable Long comprobanteId) {
        Long empresaId = TenantContext.getEmpresaId();
        ComprobanteVenta original = comprobanteRepository.findById(comprobanteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Comprobante no encontrado: " + comprobanteId));
        if (!original.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El comprobante no pertenece a la empresa activa.");
        }
        if (original.getTipo() == ComprobanteVenta.TipoComprobante.NOTA_CREDITO) {
            throw new IllegalStateException("No se puede emitir una Nota de Crédito sobre otra Nota de Crédito.");
        }
        if (original.getTipo() == ComprobanteVenta.TipoComprobante.PRESUPUESTO
                || original.getTipo() == ComprobanteVenta.TipoComprobante.PEDIDO) {
            throw new IllegalStateException("Solo se puede emitir Nota de Crédito sobre comprobantes fiscales facturados.");
        }

        // Clonar ítems para que Inventario reponga el stock automáticamente al emitir la NC
        List<DetalleComprobanteVenta> itemsNc = new ArrayList<>();
        if (original.getItems() != null) {
            for (DetalleComprobanteVenta det : original.getItems()) {
                itemsNc.add(DetalleComprobanteVenta.builder()
                        .producto(det.getProducto())
                        .cantidad(det.getCantidad())
                        .precioUnitario(det.getPrecioUnitario())
                        .porcentajeDescuento(det.getPorcentajeDescuento())
                        .build());
            }
        }

        boolean acreditarCtaCte = original.getCliente() != null
                && original.getCliente().getSaldoCuentaCorriente() != null
                && original.getCliente().getSaldoCuentaCorriente().compareTo(BigDecimal.ZERO) > 0;

        ComprobanteVenta nc = ComprobanteVenta.builder()
                .sucursal(original.getSucursal())
                .cliente(original.getCliente())
                .tipo(ComprobanteVenta.TipoComprobante.NOTA_CREDITO)
                .puntoVenta(original.getPuntoVenta())
                .subtotalNeto(original.getSubtotalNeto())
                .items(itemsNc)
                .build();

        return ResponseEntity.ok(facturacionService.emitirComprobante(empresaId, nc, null, acreditarCtaCte));
    }

    @GetMapping("/comprobantes")
    public ResponseEntity<List<ComprobanteVenta>> listarComprobantes() {
        return ResponseEntity.ok(comprobanteRepository.findByEmpresaIdOrderByFechaEmisionDesc(TenantContext.getEmpresaId()));
    }

    @GetMapping("/comprobantes/{comprobanteId}/qr-arca")
    @RequiereModulo(CodigoModulo.M09_FACTURACION_ARCA)
    public ResponseEntity<Map<String, Object>> obtenerQrArca(@PathVariable Long comprobanteId) {
        return ResponseEntity.ok(arcaFiscalService.generarQrOficialArca(TenantContext.getEmpresaId(), comprobanteId));
    }

    @GetMapping(value = "/libro-iva-digital", produces = "text/csv")
    @RequiereModulo(CodigoModulo.M31_IMPUESTOS)
    public ResponseEntity<String> descargarLibroIvaDigital() {
        String csv = arcaFiscalService.exportarLibroIvaVentasCsv(TenantContext.getEmpresaId());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"libro-iva-ventas-arca.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }
}
