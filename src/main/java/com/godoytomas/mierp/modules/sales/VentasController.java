package com.godoytomas.mierp.modules.sales;

import com.godoytomas.mierp.core.audit.Auditable;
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
    public ResponseEntity<List<Cliente>> listarClientes(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(clienteRepository.findByEmpresaIdAndActivoTrue(empresaId));
    }

    @PostMapping("/clientes")
    @Auditable(modulo = "M08_CLIENTES_CTA_CTE", accion = "ALTA_CLIENTE")
    public ResponseEntity<Cliente> crearCliente(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestBody Cliente cliente) {
        if (cliente.getRazonSocialNombre() == null || cliente.getRazonSocialNombre().isBlank()) {
            throw new IllegalArgumentException("La razón social o nombre del cliente es obligatorio.");
        }
        if (cliente.getDocumentoFiscal() == null || cliente.getDocumentoFiscal().isBlank()) {
            throw new IllegalArgumentException("El documento fiscal (CUIT/DNI) del cliente es obligatorio.");
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        cliente.setEmpresa(empresa);
        if (cliente.getCondicionIva() == null) cliente.setCondicionIva(Empresa.CondicionIva.RESPONSABLE_INSCRIPTO);
        if (cliente.getLimiteCredito() == null) cliente.setLimiteCredito(BigDecimal.ZERO);
        if (cliente.getSaldoCuentaCorriente() == null) cliente.setSaldoCuentaCorriente(BigDecimal.ZERO);
        cliente.setActivo(true);

        return ResponseEntity.ok(clienteRepository.save(cliente));
    }

    @PostMapping("/facturar")
    @Auditable(modulo = "M09_FACTURACION_ARCA", accion = "EMITIR_COMPROBANTE_ARCA")
    public ResponseEntity<ComprobanteVenta> emitirFactura(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestBody ComprobanteVenta comprobante,
            @RequestParam(required = false) Long depositoId,
            @RequestParam(defaultValue = "false") boolean cuentaCorriente) {
        return ResponseEntity.ok(facturacionService.emitirComprobante(empresaId, comprobante, depositoId, cuentaCorriente));
    }

    @PostMapping("/comprobantes/{comprobanteId}/nota-credito")
    @RequiereModulo(CodigoModulo.M09_FACTURACION_ARCA)
    @Auditable(modulo = "M09_FACTURACION_ARCA", accion = "EMITIR_NOTA_CREDITO")
    public ResponseEntity<ComprobanteVenta> emitirNotaCredito(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @PathVariable Long comprobanteId) {
        ComprobanteVenta original = comprobanteRepository.findById(comprobanteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Comprobante no encontrado: " + comprobanteId));
        if (!original.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El comprobante no pertenece a la empresa activa.");
        }

        ComprobanteVenta nc = ComprobanteVenta.builder()
                .sucursal(original.getSucursal())
                .cliente(original.getCliente())
                .tipo(ComprobanteVenta.TipoComprobante.NOTA_CREDITO)
                .puntoVenta(original.getPuntoVenta())
                .subtotalNeto(original.getSubtotalNeto())
                .build();

        return ResponseEntity.ok(facturacionService.emitirComprobante(empresaId, nc, null, false));
    }

    @GetMapping("/comprobantes")
    public ResponseEntity<List<ComprobanteVenta>> listarComprobantes(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(comprobanteRepository.findByEmpresaIdOrderByFechaEmisionDesc(empresaId));
    }

    @GetMapping("/comprobantes/{comprobanteId}/qr-arca")
    @RequiereModulo(CodigoModulo.M09_FACTURACION_ARCA)
    public ResponseEntity<Map<String, Object>> obtenerQrArca(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @PathVariable Long comprobanteId) {
        return ResponseEntity.ok(arcaFiscalService.generarQrOficialArca(empresaId, comprobanteId));
    }

    @GetMapping(value = "/libro-iva-digital", produces = "text/csv")
    @RequiereModulo(CodigoModulo.M31_IMPUESTOS)
    public ResponseEntity<String> descargarLibroIvaDigital(@RequestHeader("X-Empresa-Id") Long empresaId) {
        String csv = arcaFiscalService.exportarLibroIvaVentasCsv(empresaId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"libro-iva-ventas-arca.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }
}
