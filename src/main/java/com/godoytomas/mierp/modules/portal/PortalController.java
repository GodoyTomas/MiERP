package com.godoytomas.mierp.modules.portal;

import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.ModuloNoHabilitadoException;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Módulos 62 y 63: Portales de Autogestión para Clientes y Proveedores con Token HMAC Firmado.
 */
@RestController
@RequestMapping("/api/portal")
public class PortalController {

    private final ClienteRepository clienteRepository;
    private final ComprobanteVentaRepository comprobanteRepository;
    private final ProveedorRepository proveedorRepository;
    private final OrdenCompraRepository ordenCompraRepository;
    private final String portalSecret;

    public PortalController(ClienteRepository clienteRepository,
                            ComprobanteVentaRepository comprobanteRepository,
                            ProveedorRepository proveedorRepository,
                            OrdenCompraRepository ordenCompraRepository,
                            @Value("${mierp.security.jwt-secret:MiERP-Enterprise-2026-SuperSecret-HMAC-SHA256-Key-ChangeInProd}") String portalSecret) {
        this.clienteRepository = clienteRepository;
        this.comprobanteRepository = comprobanteRepository;
        this.proveedorRepository = proveedorRepository;
        this.ordenCompraRepository = ordenCompraRepository;
        this.portalSecret = portalSecret;
    }

    @GetMapping("/clientes/{documentoFiscal}/resumen")
    @RequiereModulo(CodigoModulo.M62_PORTAL_CLIENTES)
    public ResponseEntity<Map<String, Object>> portalCliente(@PathVariable String documentoFiscal) {
        Long empresaId = TenantContext.getEmpresaId();
        Map<String, Object> resp = construirResumenCliente(empresaId, documentoFiscal);
        String token = generarTokenPortal(empresaId, "CLIENTE", documentoFiscal.trim());
        resp.put("tokenAccesoExterno", token);
        resp.put("enlacePublico", "/api/portal/publico/cliente/" + empresaId + "/" + documentoFiscal.trim() + "?token=" + token);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/proveedores/{cuit}/resumen")
    @RequiereModulo(CodigoModulo.M63_PORTAL_PROVEEDORES)
    public ResponseEntity<Map<String, Object>> portalProveedor(@PathVariable String cuit) {
        Long empresaId = TenantContext.getEmpresaId();
        Map<String, Object> resp = construirResumenProveedor(empresaId, cuit);
        String token = generarTokenPortal(empresaId, "PROVEEDOR", cuit.trim());
        resp.put("tokenAccesoExterno", token);
        resp.put("enlacePublico", "/api/portal/publico/proveedor/" + empresaId + "/" + cuit.trim() + "?token=" + token);
        return ResponseEntity.ok(resp);
    }

    /**
     * Acceso externo autenticado mediante token HMAC firmado por empresa+documento (sin exponer acceso solo por CUIT).
     */
    @GetMapping("/publico/cliente/{empresaId}/{documentoFiscal}")
    public ResponseEntity<Map<String, Object>> portalClientePublico(
            @PathVariable Long empresaId,
            @PathVariable String documentoFiscal,
            @RequestParam String token) {
        validarTokenPortal(empresaId, "CLIENTE", documentoFiscal.trim(), token);
        return ResponseEntity.ok(construirResumenCliente(empresaId, documentoFiscal));
    }

    @GetMapping("/publico/proveedor/{empresaId}/{cuit}")
    public ResponseEntity<Map<String, Object>> portalProveedorPublico(
            @PathVariable Long empresaId,
            @PathVariable String cuit,
            @RequestParam String token) {
        validarTokenPortal(empresaId, "PROVEEDOR", cuit.trim(), token);
        return ResponseEntity.ok(construirResumenProveedor(empresaId, cuit));
    }

    private Map<String, Object> construirResumenCliente(Long empresaId, String documentoFiscal) {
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
        return resp;
    }

    private Map<String, Object> construirResumenProveedor(Long empresaId, String cuit) {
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
        return resp;
    }

    private String generarTokenPortal(Long empresaId, String tipo, String doc) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec((portalSecret + "|PORTAL-B2B").getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] sig = mac.doFinal((empresaId + "|" + tipo + "|" + doc.toUpperCase()).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(sig).substring(0, 32);
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo generar token de portal.", ex);
        }
    }

    private void validarTokenPortal(Long empresaId, String tipo, String doc, String token) {
        String esperado = generarTokenPortal(empresaId, tipo, doc);
        boolean ok = token != null && MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8),
                token.trim().toLowerCase().getBytes(StandardCharsets.UTF_8));
        if (!ok) {
            throw new ModuloNoHabilitadoException("Token de acceso al portal inválido o expirado.");
        }
    }
}
