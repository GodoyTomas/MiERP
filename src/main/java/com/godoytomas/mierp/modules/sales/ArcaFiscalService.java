package com.godoytomas.mierp.modules.sales;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Módulo 9 y 31: Servicios Fiscales ARCA (ex-AFIP) Argentina.
 * Genera QR oficial (RG 4892/2020), códigos de comprobante y exportación Libro IVA Ventas Digital.
 */
@Service
public class ArcaFiscalService {

    private final ComprobanteVentaRepository comprobanteRepository;
    private final ObjectMapper objectMapper;

    public ArcaFiscalService(ComprobanteVentaRepository comprobanteRepository,
                             ObjectMapper objectMapper) {
        this.comprobanteRepository = comprobanteRepository;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> generarQrOficialArca(Long empresaId, Long comprobanteId) {
        ComprobanteVenta comp = comprobanteRepository.findById(comprobanteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Comprobante no encontrado: " + comprobanteId));
        if (!comp.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El comprobante no pertenece a la empresa activa.");
        }

        long cuitEmisor = soloDigitos(comp.getEmpresa().getCuit());
        long docReceptor = soloDigitos(comp.getCliente() != null ? comp.getCliente().getDocumentoFiscal() : "0");
        long caeNum = soloDigitos(comp.getCaeArca());

        Map<String, Object> payloadQr = new LinkedHashMap<>();
        payloadQr.put("ver", 1);
        payloadQr.put("fecha", (comp.getFechaEmision() != null ? comp.getFechaEmision().toLocalDate() : java.time.LocalDate.now())
                .format(DateTimeFormatter.ISO_LOCAL_DATE));
        payloadQr.put("cuit", cuitEmisor);
        payloadQr.put("ptoVta", comp.getPuntoVenta());
        payloadQr.put("tipoCmp", codigoTipoComprobanteArca(comp.getTipo()));
        payloadQr.put("nroCmp", comp.getNumeroComprobante());
        payloadQr.put("importe", comp.getTotalFinal());
        payloadQr.put("moneda", "PES");
        payloadQr.put("ctz", BigDecimal.ONE);
        payloadQr.put("tipoDocRec", docReceptor > 99_999_999L ? 80 : 96);
        payloadQr.put("nroDocRec", docReceptor);
        payloadQr.put("tipoCodAut", "E");
        payloadQr.put("codAut", caeNum);

        try {
            String json = objectMapper.writeValueAsString(payloadQr);
            String base64 = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
            String urlOficial = "https://www.afip.gob.ar/fe/qr/?p=" + base64;

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("comprobanteId", comp.getId());
            resp.put("codigoArca", codigoTipoComprobanteArca(comp.getTipo()));
            resp.put("urlQrArca", urlOficial);
            resp.put("payloadBase64", base64);
            resp.put("datosQr", payloadQr);
            return resp;
        } catch (Exception ex) {
            throw new IllegalStateException("Error generando payload QR ARCA.", ex);
        }
    }

    public String exportarLibroIvaVentasCsv(Long empresaId) {
        List<ComprobanteVenta> comprobantes = comprobanteRepository.findByEmpresaIdOrderByFechaEmisionDesc(empresaId);
        StringBuilder sb = new StringBuilder();
        sb.append("Fecha;Tipo_Comprobante;Cod_ARCA;Punto_Venta;Numero;CUIT_Receptor;Cliente;Neto_Gravado;IVA_21;Total;CAE;Vto_CAE\n");

        for (ComprobanteVenta c : comprobantes) {
            if (c.getTipo() == ComprobanteVenta.TipoComprobante.PRESUPUESTO || c.getTipo() == ComprobanteVenta.TipoComprobante.PEDIDO) {
                continue;
            }
            sb.append(c.getFechaEmision() != null ? c.getFechaEmision().toLocalDate() : "").append(';')
                    .append(c.getTipo()).append(';')
                    .append(codigoTipoComprobanteArca(c.getTipo())).append(';')
                    .append(String.format("%04d", c.getPuntoVenta() != null ? c.getPuntoVenta() : 1)).append(';')
                    .append(String.format("%08d", c.getNumeroComprobante() != null ? c.getNumeroComprobante() : 0)).append(';')
                    .append(c.getCliente() != null ? limpiarCsv(c.getCliente().getDocumentoFiscal()) : "").append(';')
                    .append(c.getCliente() != null ? limpiarCsv(c.getCliente().getRazonSocialNombre()) : "").append(';')
                    .append(c.getSubtotalNeto()).append(';')
                    .append(c.getTotalIva()).append(';')
                    .append(c.getTotalFinal()).append(';')
                    .append(c.getCaeArca() != null ? c.getCaeArca() : "").append(';')
                    .append(c.getVencimientoCaeArca() != null ? c.getVencimientoCaeArca() : "")
                    .append('\n');
        }
        return sb.toString();
    }

    public int codigoTipoComprobanteArca(ComprobanteVenta.TipoComprobante tipo) {
        if (tipo == null) return 1;
        return switch (tipo) {
            case FACTURA_A -> 1;
            case FACTURA_B -> 6;
            case FACTURA_C -> 11;
            case NOTA_CREDITO -> 3;
            case TICKET_POS -> 83;
            default -> 0;
        };
    }

    private long soloDigitos(String valor) {
        if (valor == null) return 0L;
        String digits = valor.replaceAll("\\D", "");
        if (digits.isBlank()) return 0L;
        try {
            return Long.parseLong(digits);
        } catch (NumberFormatException ex) {
            return 0L;
        }
    }

    private String limpiarCsv(String s) {
        if (s == null) return "";
        String clean = s.replace(";", ",").replace("\r", " ").replace("\n", " ");
        if (!clean.isEmpty()) {
            char c = clean.charAt(0);
            if (c == '=' || c == '+' || c == '-' || c == '@' || c == '\t') {
                return "'" + clean;
            }
        }
        return clean;
    }
}
