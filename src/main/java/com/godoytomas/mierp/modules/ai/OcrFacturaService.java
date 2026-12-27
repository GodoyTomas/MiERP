package com.godoytomas.mierp.modules.ai;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Módulo 56: Motor OCR y extracción estructurada de comprobantes fiscales ARCA (ex-AFIP).
 * Extrae CUIT, Punto de Venta/Número, CAE de 14 dígitos, Neto, IVA y Total, validando consistencia fiscal.
 */
@Service
public class OcrFacturaService {

    private static final Pattern CUIT_PATTERN = Pattern.compile("\\b(20|23|24|27|30|33|34)-?\\d{8}-?\\d\\b");
    private static final Pattern CAE_PATTERN = Pattern.compile("(?i)(?:CAE|C\\.A\\.E\\.?)\\s*(?:N[°º]?|:)?\\s*(\\d{14})");
    private static final Pattern COMP_PATTERN = Pattern.compile("\\b(\\d{4,5}-\\d{8})\\b");
    private static final Pattern FECHA_PATTERN = Pattern.compile("\\b(\\d{2}/\\d{2}/\\d{4}|\\d{4}-\\d{2}-\\d{2})\\b");
    private static final Pattern TIPO_PATTERN = Pattern.compile("(?i)FACTURA\\s+([ABC])");
    private static final Pattern NETO_PATTERN = Pattern.compile("(?i)(?:NETO|SUBTOTAL(?:\\s+NETO)?)\\s*[:\\$]*\\s*([\\d.,]+)");
    private static final Pattern IVA_PATTERN = Pattern.compile("(?i)IVA(?:\\s*21%?)?\\s*[:\\$]*\\s*([\\d.,]+)");
    private static final Pattern TOTAL_PATTERN = Pattern.compile("(?i)(?:IMPORTE\\s+)?TOTAL\\s*[:\\$]*\\s*([\\d.,]+)");

    public ConsultaAsistenteDTO.OcrFacturaResultado extraerDatosFactura(String textoCrudo) {
        if (textoCrudo == null || textoCrudo.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar o pegar el texto extraído de la factura para procesar con OCR.");
        }

        List<String> observaciones = new ArrayList<>();
        int camposDetectados = 0;

        String cuit = extraerGrupo(CUIT_PATTERN, textoCrudo, 0);
        if (cuit != null) {
            cuit = normalizarCuit(cuit);
            camposDetectados++;
        } else {
            observaciones.add("No se detectó un CUIT emisor válido (formato XX-XXXXXXXX-X).");
        }

        String cae = extraerGrupo(CAE_PATTERN, textoCrudo, 1);
        boolean caeValido = cae != null && cae.matches("\\d{14}");
        if (caeValido) {
            camposDetectados++;
        } else {
            observaciones.add("No se encontró un CAE ARCA de 14 dígitos; revisar validez fiscal antes de contabilizar.");
        }

        String numero = extraerGrupo(COMP_PATTERN, textoCrudo, 1);
        if (numero != null) camposDetectados++;

        String fecha = extraerGrupo(FECHA_PATTERN, textoCrudo, 1);
        if (fecha != null) camposDetectados++;

        String letra = extraerGrupo(TIPO_PATTERN, textoCrudo, 1);
        String tipo = letra != null ? "FACTURA_" + letra.toUpperCase() : "FACTURA_A";

        BigDecimal neto = parseMonto(extraerGrupo(NETO_PATTERN, textoCrudo, 1));
        BigDecimal iva = parseMonto(extraerGrupo(IVA_PATTERN, textoCrudo, 1));
        BigDecimal total = parseMonto(extraerGrupo(TOTAL_PATTERN, textoCrudo, 1));

        if (total != null) camposDetectados++;
        if (neto == null && total != null) {
            if ("FACTURA_C".equals(tipo)) {
                neto = total;
                iva = BigDecimal.ZERO;
            } else {
                neto = total.divide(new BigDecimal("1.21"), 2, RoundingMode.HALF_UP);
                iva = total.subtract(neto);
                observaciones.add("Neto e IVA 21% inferidos automáticamente desde el importe total.");
            }
        } else if (neto != null && iva == null && total != null) {
            iva = total.subtract(neto).max(BigDecimal.ZERO);
        } else if (neto != null && iva != null && total == null) {
            total = neto.add(iva);
        }

        if (neto == null) neto = BigDecimal.ZERO;
        if (iva == null) iva = BigDecimal.ZERO;
        if (total == null) total = neto.add(iva);

        BigDecimal diferencia = neto.add(iva).subtract(total).abs();
        boolean cuadreOk = total.compareTo(BigDecimal.ZERO) > 0 && diferencia.compareTo(new BigDecimal("1.00")) <= 0;
        if (!cuadreOk) {
            observaciones.add("Diferencia matemática detectada entre Neto + IVA y Total (" + diferencia + ").");
        }

        // Extraer primera línea no vacía como Razón Social candidata
        String razonSocial = textoCrudo.lines()
                .map(String::trim)
                .filter(l -> !l.isBlank() && l.length() >= 3 && !l.toUpperCase().startsWith("FACTURA"))
                .findFirst()
                .orElse("Proveedor Detectado por OCR");
        if (razonSocial.length() > 120) {
            razonSocial = razonSocial.substring(0, 120);
        }

        int confianza = Math.min(99, 35 + camposDetectados * 13);

        return ConsultaAsistenteDTO.OcrFacturaResultado.builder()
                .razonSocialEmisor(razonSocial)
                .cuitEmisor(cuit != null ? cuit : "NO_DETECTADO")
                .tipoComprobante(tipo)
                .numeroComprobante(numero != null ? numero : "0001-00000000")
                .fechaEmision(fecha != null ? fecha : "NO_DETECTADA")
                .caeArca(cae != null ? cae : "NO_DETECTADO")
                .subtotalNeto(neto)
                .importeIva(iva)
                .totalFinal(total)
                .caeValidoFormato(caeValido)
                .cuadreMatematicoOk(cuadreOk)
                .confianzaPorcentaje(confianza)
                .observaciones(observaciones)
                .build();
    }

    private String extraerGrupo(Pattern pattern, String texto, int group) {
        Matcher m = pattern.matcher(texto);
        return m.find() ? m.group(group) : null;
    }

    private String normalizarCuit(String raw) {
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() == 11) {
            return digits.substring(0, 2) + "-" + digits.substring(2, 10) + "-" + digits.substring(10);
        }
        return raw;
    }

    private BigDecimal parseMonto(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            String s = raw.trim();
            // Formato AR con ambos separadores: 1.250.000,50 -> 1250000.50
            if (s.contains(",") && s.contains(".")) {
                if (s.lastIndexOf(',') > s.lastIndexOf('.')) {
                    s = s.replace(".", "").replace(",", ".");
                } else {
                    s = s.replace(",", "");
                }
            } else if (s.contains(",")) {
                // Solo comas: si hay múltiples o exactamente 3 dígitos al final tras coma, evaluar
                int idx = s.lastIndexOf(',');
                if (s.indexOf(',') != idx) {
                    s = s.replace(",", "");
                } else {
                    s = s.replace(",", ".");
                }
            } else if (s.contains(".")) {
                // Solo puntos: "1.250.000" o "1.250" (separador de miles AR con 3 dígitos después del punto!)
                if (s.matches("^\\d{1,3}(\\.\\d{3})+$")) {
                    s = s.replace(".", "");
                }
            }
            return new BigDecimal(s).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
