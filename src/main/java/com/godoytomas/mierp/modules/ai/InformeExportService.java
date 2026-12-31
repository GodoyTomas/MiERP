package com.godoytomas.mierp.modules.ai;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Generador Multi-Formato de Informes Empresariales (cero dependencias externas):
 * - DOC (.doc): Documento ejecutivo nativo compatible con Microsoft Word / LibreOffice Writer.
 * - XLS (.xls): Libro Excel Multi-Hoja en SpreadsheetML XML real (Resumen, Ratios, Vencimientos/Stock, Plan de Acción y 1 hoja por gráfico BI).
 * - PPS (.pps): Presentación ejecutiva multi-diapositiva compatible con Microsoft PowerPoint / LibreOffice Impress.
 */
@Service
public class InformeExportService {

    public ExportedReport generarArchivo(String formatoRaw, String empresaAutenticada,
                                         Map<String, Object> informeRaw, Map<String, Object> radar) {
        Map<String, Object> informe = new java.util.LinkedHashMap<>(informeRaw != null ? informeRaw : Map.of());
        // Seguridad Zero-Trust: el emisor del documento SIEMPRE proviene del tenant JWT autenticado (anti-forging)
        String empReal = (empresaAutenticada != null && !empresaAutenticada.isBlank()) ? empresaAutenticada : "MiERP";
        informe.put("empresa", empReal);

        String fmt = formatoRaw != null ? formatoRaw.trim().toUpperCase(Locale.ROOT) : "DOC";
        String empresaSlug = slug(empReal);
        if (empresaSlug.length() > 42) empresaSlug = empresaSlug.substring(0, 42);
        String fecha = LocalDate.now().toString();

        return switch (fmt) {
            case "XLS", "XLSX" -> new ExportedReport(
                    "Informe_MiERP_" + empresaSlug + "_" + fecha + ".xls",
                    "application/vnd.ms-excel; charset=UTF-8",
                    construirExcelMultiHojaXml(informe, radar).getBytes(StandardCharsets.UTF_8)
            );
            case "PPS", "PPT" -> new ExportedReport(
                    "Presentacion_MiERP_" + empresaSlug + "_" + fecha + ".pps",
                    "application/vnd.ms-powerpoint; charset=UTF-8",
                    construirPresentacionPpsHtml(informe, radar).getBytes(StandardCharsets.UTF_8)
            );
            default -> new ExportedReport(
                    "Informe_MiERP_" + empresaSlug + "_" + fecha + ".doc",
                    "application/msword; charset=UTF-8",
                    construirWordDocHtml(informe, radar).getBytes(StandardCharsets.UTF_8)
            );
        };
    }

    // =========================================================================
    // 1. MICROSOFT WORD (.doc)
    // =========================================================================
    private String construirWordDocHtml(Map<String, Object> inf, Map<String, Object> radar) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html xmlns:o='urn:schemas-microsoft-com:office:office' xmlns:w='urn:schemas-microsoft-com:office:word' xmlns='http://www.w3.org/TR/REC-html40'>\n");
        sb.append("<head><meta charset='UTF-8'><title>").append(escHtml(str(inf.get("tituloInforme"), "Informe Ejecutivo MiERP"))).append("</title>\n");
        sb.append("<style>@page{size:A4;margin:2cm;} body{font-family:Calibri,Arial,sans-serif;color:#0f172a;font-size:11pt;line-height:1.45;} ");
        sb.append("h1{color:#0369a1;font-size:18pt;border-bottom:2px solid #0ea5e9;padding-bottom:6px;} ");
        sb.append("h2{color:#1e293b;font-size:13pt;margin-top:18px;border-left:4px solid #0ea5e9;padding-left:8px;} ");
        sb.append(".box{background:#f0f9ff;border:1px solid #bae6fd;padding:10px 12px;margin:10px 0;} ");
        sb.append("table{width:100%;border-collapse:collapse;margin:8px 0;font-size:10pt;} ");
        sb.append("th{background:#0f172a;color:#ffffff;padding:6px 8px;text-align:left;} ");
        sb.append("td{border:1px solid #cbd5e1;padding:5px 8px;}</style></head><body>\n");

        sb.append("<h1>").append(escHtml(str(inf.get("tituloInforme"), "Informe Ejecutivo Empresarial"))).append("</h1>\n");
        sb.append("<p><strong>Organización:</strong> ").append(escHtml(str(inf.get("empresa"), "-")))
                .append(" &nbsp;|&nbsp; <strong>Fecha:</strong> ").append(LocalDate.now())
                .append(" &nbsp;|&nbsp; <strong>Semáforo:</strong> ").append(escHtml(str(inf.get("semaforoSituacion"), "-")))
                .append(" (").append(escHtml(str(inf.get("puntajeSituacion"), "-"))).append("/100)</p>\n");

        sb.append("<div class='box'><strong>Diagnóstico Ejecutivo:</strong><br/>")
                .append(escHtml(str(inf.get("diagnosticoEjecutivo"), ""))).append("</div>\n");

        // Secciones del informe
        List<Map<String, Object>> secciones = asListOfMaps(inf.get("seccionesInforme"));
        if (!secciones.isEmpty()) {
            sb.append("<h2>Desarrollo Metodológico (Ciencias Empresariales)</h2>\n");
            for (Map<String, Object> s : secciones) {
                sb.append("<p><strong>").append(escHtml(str(s.get("titulo"), ""))).append(":</strong> ")
                        .append(escHtml(str(s.get("contenido"), ""))).append("</p>\n");
            }
        }

        // Ratios de Ciencias Empresariales
        Map<String, Object> ratios = asMap(inf.get("ratiosEmpresariales"));
        if (!ratios.isEmpty()) {
            sb.append("<h2>Ratios Financieros y Gerenciales Reales</h2><table><tr><th>Indicador</th><th>Valor</th></tr>\n");
            for (Map.Entry<String, Object> r : ratios.entrySet()) {
                sb.append("<tr><td>").append(escHtml(humanizeKey(r.getKey()))).append("</td><td><strong>")
                        .append(escHtml(String.valueOf(r.getValue()))).append("</strong></td></tr>\n");
            }
            sb.append("</table>\n");
        }

        // Vencimientos y Stock Crítico del Radar
        if (radar != null) {
            List<Map<String, Object>> vencs = asListOfMaps(radar.get("vencimientos"));
            if (!vencs.isEmpty()) {
                sb.append("<h2>Vencimientos Próximos y Obligaciones Críticas</h2><table><tr><th>Urgencia</th><th>Categoría</th><th>Detalle</th><th>Fecha / Plazo</th></tr>\n");
                for (Map<String, Object> v : vencs) {
                    sb.append("<tr><td>").append(escHtml(str(v.get("urgencia"), ""))).append("</td><td>")
                            .append(escHtml(str(v.get("categoria"), ""))).append("</td><td>")
                            .append(escHtml(str(v.get("titulo"), ""))).append(" — ").append(escHtml(str(v.get("detalle"), "")))
                            .append("</td><td>").append(escHtml(str(v.get("fechaLimite"), ""))).append("</td></tr>\n");
                }
                sb.append("</table>\n");
            }
            List<Map<String, Object>> stockList = asListOfMaps(radar.get("alertasStock"));
            if (!stockList.isEmpty()) {
                sb.append("<h2>Estado Crítico de Stock e Inventario</h2><table><tr><th>Producto</th><th>Depósito</th><th>Disponible / Mínimo</th><th>Costo Reposición Est.</th></tr>\n");
                for (Map<String, Object> st : stockList) {
                    sb.append("<tr><td>").append(escHtml(str(st.get("producto"), ""))).append("</td><td>")
                            .append(escHtml(str(st.get("deposito"), ""))).append("</td><td>")
                            .append(escHtml(str(st.get("disponible"), "0"))).append(" / ").append(escHtml(str(st.get("minimo"), "0")))
                            .append("</td><td>$").append(escHtml(str(st.get("costoReposicionEstimadoArs"), "0"))).append("</td></tr>\n");
                }
                sb.append("</table>\n");
            }
        }

        // Plan de acción
        List<Map<String, Object>> plan = asListOfMaps(inf.get("planAccion"));
        if (!plan.isEmpty()) {
            sb.append("<h2>Plan de Acción Priorizado</h2><table><tr><th>Prioridad</th><th>Área</th><th>Acción Recomendada</th><th>Impacto Esperado</th></tr>\n");
            for (Map<String, Object> p : plan) {
                sb.append("<tr><td>").append(escHtml(str(p.get("prioridad"), ""))).append("</td><td>")
                        .append(escHtml(str(p.get("area"), ""))).append("</td><td>")
                        .append(escHtml(str(p.get("accion"), ""))).append("</td><td>")
                        .append(escHtml(str(p.get("impactoEsperado"), ""))).append("</td></tr>\n");
            }
            sb.append("</table>\n");
        }

        // Tablas de datos de gráficos MiERP Vision Studio
        List<Map<String, Object>> graficos = asListOfMaps(inf.get("graficosVision"));
        if (!graficos.isEmpty()) {
            sb.append("<h2>Anexo Analítico: Series de Gráficos MiERP Vision Studio</h2>\n");
            for (Map<String, Object> g : graficos) {
                sb.append("<h3>").append(escHtml(str(g.get("titulo"), "Gráfico"))).append("</h3>\n");
                sb.append("<p><em>").append(escHtml(str(g.get("insightClave"), ""))).append("</em></p>\n");
                sb.append("<table><tr><th>Dimensión</th><th>").append(escHtml(str(g.get("etiquetaPrimaria"), "Valor")))
                        .append("</th><th>Detalle</th></tr>\n");
                for (Map<String, Object> pt : asListOfMaps(g.get("series"))) {
                    sb.append("<tr><td>").append(escHtml(str(pt.get("etiqueta"), ""))).append("</td><td>")
                            .append(escHtml(str(pt.get("valor"), "0"))).append("</td><td>")
                            .append(escHtml(str(pt.get("detalle"), ""))).append("</td></tr>\n");
                }
                sb.append("</table>\n");
            }
        }

        sb.append("<p style='margin-top:24px;color:#64748b;font-size:9pt;'>Documento generado automáticamente por MiERP Enterprise v4.4 — Consultor de Ciencias Empresariales &amp; Vision Studio.</p></body></html>");
        return sb.toString();
    }

    // =========================================================================
    // 2. MICROSOFT EXCEL MULTI-HOJA (.xls SpreadsheetML XML)
    // =========================================================================
    private String construirExcelMultiHojaXml(Map<String, Object> inf, Map<String, Object> radar) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<?mso-application progid=\"Excel.Sheet\"?>\n");
        xml.append("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\" ")
                .append("xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">\n");
        xml.append("<Styles>")
                .append("<Style ss:ID=\"hdr\"><Font ss:Bold=\"1\" ss:Color=\"#FFFFFF\"/><Interior ss:Color=\"#0F172A\" ss:Pattern=\"Solid\"/></Style>")
                .append("<Style ss:ID=\"title\"><Font ss:Bold=\"1\" ss:Size=\"13\" ss:Color=\"#0369A1\"/></Style>")
                .append("</Styles>\n");

        // HOJA 1: Resumen Ejecutivo & Ratios
        xml.append("<Worksheet ss:Name=\"Resumen_Ejecutivo\"><Table>\n");
        addRow(xml, "title", str(inf.get("tituloInforme"), "Informe Ejecutivo MiERP"), str(inf.get("empresa"), ""));
        addRow(xml, null, "Fecha Emisión", LocalDate.now().toString());
        addRow(xml, null, "Semáforo Situación", str(inf.get("semaforoSituacion"), "-") + " (" + str(inf.get("puntajeSituacion"), "-") + "/100)");
        addRow(xml, null, "Diagnóstico Ejecutivo", str(inf.get("diagnosticoEjecutivo"), ""));
        addRow(xml, null, "", "");
        addRow(xml, "hdr", "Ratio Ciencias Empresariales", "Valor Medido");
        for (Map.Entry<String, Object> r : asMap(inf.get("ratiosEmpresariales")).entrySet()) {
            addRowTyped(xml, humanizeKey(r.getKey()), r.getValue());
        }
        xml.append("</Table></Worksheet>\n");

        // HOJA 2: Vencimientos, Novedades y Stock
        xml.append("<Worksheet ss:Name=\"Vencimientos_y_Stock\"><Table>\n");
        addRow(xml, "hdr", "Tipo", "Urgencia", "Categoría", "Título / Producto", "Detalle", "Fecha / Stock");
        if (radar != null) {
            for (Map<String, Object> v : asListOfMaps(radar.get("vencimientos"))) {
                addRow(xml, null, "VENCIMIENTO", str(v.get("urgencia"), ""), str(v.get("categoria"), ""),
                        str(v.get("titulo"), ""), str(v.get("detalle"), ""), str(v.get("fechaLimite"), ""));
            }
            for (Map<String, Object> st : asListOfMaps(radar.get("alertasStock"))) {
                addRow(xml, null, "STOCK_BAJO", "ALTA", str(st.get("deposito"), ""), str(st.get("producto"), ""),
                        "Reposición est: $" + str(st.get("costoReposicionEstimadoArs"), "0"),
                        str(st.get("disponible"), "0") + " / min " + str(st.get("minimo"), "0"));
            }
            for (Map<String, Object> nov : asListOfMaps(radar.get("novedades"))) {
                addRow(xml, null, "NOVEDAD", str(nov.get("nivel"), "INFO"), str(nov.get("modulo"), ""),
                        str(nov.get("titulo"), ""), str(nov.get("detalle"), ""), str(nov.get("fecha"), ""));
            }
        }
        xml.append("</Table></Worksheet>\n");

        // HOJA 3: Plan de Acción
        xml.append("<Worksheet ss:Name=\"Plan_de_Accion\"><Table>\n");
        addRow(xml, "hdr", "Prioridad", "Área", "Acción Recomendada", "Impacto Esperado");
        for (Map<String, Object> p : asListOfMaps(inf.get("planAccion"))) {
            addRow(xml, null, str(p.get("prioridad"), ""), str(p.get("area"), ""),
                    str(p.get("accion"), ""), str(p.get("impactoEsperado"), ""));
        }
        xml.append("</Table></Worksheet>\n");

        // HOJA 4+: 1 hoja real por cada gráfico MiERP Vision Studio
        int idx = 1;
        for (Map<String, Object> g : asListOfMaps(inf.get("graficosVision"))) {
            String sheetName = safeSheetName("VS_" + idx++ + "_" + str(g.get("dataset"), "Datos"));
            xml.append("<Worksheet ss:Name=\"").append(escXml(sheetName)).append("\"><Table>\n");
            addRow(xml, "title", str(g.get("titulo"), "Gráfico MiERP Vision"));
            addRow(xml, null, "Insight", str(g.get("insightClave"), ""));
            String secLbl = str(g.get("etiquetaSecundaria"), "");
            if (!secLbl.isBlank()) {
                addRow(xml, "hdr", "Dimensión", str(g.get("etiquetaPrimaria"), "Valor"), secLbl, "Detalle");
            } else {
                addRow(xml, "hdr", "Dimensión", str(g.get("etiquetaPrimaria"), "Valor"), "Detalle");
            }
            for (Map<String, Object> pt : asListOfMaps(g.get("series"))) {
                xml.append("<Row>");
                appendCell(xml, pt.get("etiqueta"), null);
                appendCell(xml, pt.get("valor"), null);
                if (!secLbl.isBlank()) appendCell(xml, pt.get("valorSecundario"), null);
                appendCell(xml, pt.get("detalle"), null);
                xml.append("</Row>\n");
            }
            xml.append("</Table></Worksheet>\n");
        }

        xml.append("</Workbook>");
        return xml.toString();
    }

    // =========================================================================
    // 3. PRESENTACIÓN EJECUTIVA MULTI-SLIDE (.pps compatible PowerPoint)
    // =========================================================================
    private String construirPresentacionPpsHtml(Map<String, Object> inf, Map<String, Object> radar) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html xmlns:o='urn:schemas-microsoft-com:office:office' xmlns:p='urn:schemas-microsoft-com:office:powerpoint' xmlns='http://www.w3.org/TR/REC-html40'>\n");
        sb.append("<head><meta charset='UTF-8'><title>Presentación Ejecutiva — ").append(escHtml(str(inf.get("empresa"), "MiERP"))).append("</title>\n");
        sb.append("<style>@page{size:landscape;margin:1.2cm;} body{font-family:Calibri,Arial,sans-serif;background:#0f172a;color:#f8fafc;margin:0;padding:16px;} ");
        sb.append(".slide{background:#1e293b;border:2px solid #38bdf8;border-radius:12px;padding:28px 34px;margin:0 auto 24px;max-width:960px;min-height:460px;page-break-after:always;} ");
        sb.append("h1{color:#38bdf8;font-size:26pt;margin-bottom:8px;} h2{color:#38bdf8;font-size:18pt;border-bottom:1px solid #334155;padding-bottom:6px;margin-top:0;} ");
        sb.append(".kpi-row{display:table;width:100%;margin:14px 0;} .kpi-box{display:table-cell;background:#0f172a;border:1px solid #334155;padding:12px;text-align:center;} ");
        sb.append("table{width:100%;border-collapse:collapse;font-size:10.5pt;margin-top:10px;} th{background:#0284c7;color:#fff;padding:7px;text-align:left;} td{border:1px solid #334155;padding:6px;background:#0f172a;}</style></head><body>\n");

        // SLIDE 1: PORTADA
        sb.append("<div class='slide'>")
                .append("<p style='color:#94a3b8;text-transform:uppercase;letter-spacing:2px;'>MiERP Enterprise · Informe Ejecutivo de Dirección</p>")
                .append("<h1>").append(escHtml(str(inf.get("tituloInforme"), "Informe Estratégico Empresarial"))).append("</h1>")
                .append("<h3 style='color:#e2e8f0;font-size:16pt;'>").append(escHtml(str(inf.get("empresa"), ""))).append("</h3>")
                .append("<p style='margin-top:24px;font-size:13pt;'>Semáforo Situacional: <strong style='color:#10b981;'>")
                .append(escHtml(str(inf.get("semaforoSituacion"), "-"))).append(" (").append(escHtml(str(inf.get("puntajeSituacion"), "-"))).append("/100)</strong></p>")
                .append("<p style='color:#cbd5e1;font-size:12pt;margin-top:18px;'>").append(escHtml(str(inf.get("diagnosticoEjecutivo"), ""))).append("</p>")
                .append("<p style='color:#64748b;margin-top:36px;'>Fecha: ").append(LocalDate.now()).append("</p>")
                .append("</div>\n");

        // SLIDE 2: KPIs & SECCIONES
        sb.append("<div class='slide'><h2>Diagnóstico &amp; Indicadores Clave (Ciencias Empresariales)</h2>");
        sb.append("<div class='kpi-row'>");
        for (Map<String, Object> k : asListOfMaps(inf.get("kpisResumen"))) {
            sb.append("<div class='kpi-box'><div style='color:#94a3b8;font-size:9pt;'>").append(escHtml(str(k.get("titulo"), "")))
                    .append("</div><div style='color:#38bdf8;font-size:16pt;font-weight:bold;'>").append(escHtml(str(k.get("valor"), "")))
                    .append("</div><div style='color:#cbd5e1;font-size:8.5pt;'>").append(escHtml(str(k.get("subtitulo"), ""))).append("</div></div>");
        }
        sb.append("</div>");
        for (Map<String, Object> s : asListOfMaps(inf.get("seccionesInforme"))) {
            sb.append("<p><strong style='color:#38bdf8;'>▸ ").append(escHtml(str(s.get("titulo"), ""))).append(":</strong> ")
                    .append(escHtml(str(s.get("contenido"), ""))).append("</p>");
        }
        sb.append("</div>\n");

        // SLIDE 3: VENCIMIENTOS, NOVEDADES Y STOCK
        if (radar != null) {
            sb.append("<div class='slide'><h2>Radar de Vencimientos, Stock Crítico &amp; Novedades</h2>");
            sb.append("<table><tr><th>Tipo</th><th>Urgencia</th><th>Resumen</th><th>Fecha / Estado</th></tr>");
            for (Map<String, Object> v : asListOfMaps(radar.get("vencimientos"))) {
                sb.append("<tr><td>Vencimiento</td><td>").append(escHtml(str(v.get("urgencia"), ""))).append("</td><td>")
                        .append(escHtml(str(v.get("titulo"), ""))).append("</td><td>").append(escHtml(str(v.get("fechaLimite"), ""))).append("</td></tr>");
            }
            for (Map<String, Object> st : asListOfMaps(radar.get("alertasStock"))) {
                sb.append("<tr><td>Stock Crítico</td><td>ALTA</td><td>").append(escHtml(str(st.get("producto"), "")))
                        .append(" (").append(escHtml(str(st.get("deposito"), ""))).append(")</td><td>Disp: ")
                        .append(escHtml(str(st.get("disponible"), "0"))).append(" / Min: ").append(escHtml(str(st.get("minimo"), "0"))).append("</td></tr>");
            }
            sb.append("</table></div>\n");
        }

        // SLIDES 4+: 1 SLIDE POR GRÁFICO MIERP VISION STUDIO
        for (Map<String, Object> g : asListOfMaps(inf.get("graficosVision"))) {
            sb.append("<div class='slide'><h2>📊 ").append(escHtml(str(g.get("titulo"), "Análisis MiERP Vision"))).append("</h2>")
                    .append("<p style='color:#38bdf8;'>💡 ").append(escHtml(str(g.get("insightClave"), ""))).append("</p>")
                    .append("<table><tr><th>Dimensión</th><th>").append(escHtml(str(g.get("etiquetaPrimaria"), "Valor")))
                    .append("</th><th>Detalle</th></tr>");
            for (Map<String, Object> pt : asListOfMaps(g.get("series"))) {
                sb.append("<tr><td>").append(escHtml(str(pt.get("etiqueta"), ""))).append("</td><td><strong>")
                        .append(escHtml(str(pt.get("valor"), "0"))).append("</strong></td><td>")
                        .append(escHtml(str(pt.get("detalle"), ""))).append("</td></tr>");
            }
            sb.append("</table></div>\n");
        }

        // SLIDE FINAL: PLAN DE ACCIÓN
        sb.append("<div class='slide'><h2>🎯 Plan de Acción Priorizado</h2><table><tr><th>Prioridad</th><th>Área</th><th>Acción</th><th>Impacto</th></tr>");
        for (Map<String, Object> p : asListOfMaps(inf.get("planAccion"))) {
            sb.append("<tr><td>").append(escHtml(str(p.get("prioridad"), ""))).append("</td><td>")
                    .append(escHtml(str(p.get("area"), ""))).append("</td><td>")
                    .append(escHtml(str(p.get("accion"), ""))).append("</td><td>")
                    .append(escHtml(str(p.get("impactoEsperado"), ""))).append("</td></tr>");
        }
        sb.append("</table></div></body></html>");
        return sb.toString();
    }

    // =========================================================================
    // HELPERS SEGUROS (ANTI-INYECCIÓN DE FÓRMULAS EXCEL Y ESCAPE XML/HTML)
    // =========================================================================
    private void addRow(StringBuilder xml, String styleId, String... cols) {
        xml.append("<Row>");
        for (String c : cols) appendCell(xml, c, styleId);
        xml.append("</Row>\n");
    }

    private void addRowTyped(StringBuilder xml, String label, Object value) {
        xml.append("<Row>");
        appendCell(xml, label, null);
        appendCell(xml, value, null);
        xml.append("</Row>\n");
    }

    private void appendCell(StringBuilder xml, Object val, String styleId) {
        String styleAttr = styleId != null ? " ss:StyleID=\"" + styleId + "\"" : "";
        if (val instanceof Number n && Double.isFinite(n.doubleValue())) {
            xml.append("<Cell").append(styleAttr).append("><Data ss:Type=\"Number\">").append(n).append("</Data></Cell>");
        } else {
            String s = val != null ? String.valueOf(val) : "";
            if (!s.isEmpty() && ("=+-@\t\r".indexOf(s.charAt(0)) >= 0)) {
                s = "'" + s; // Protección Anti Excel Formula Injection
            }
            xml.append("<Cell").append(styleAttr).append("><Data ss:Type=\"String\">").append(escXml(s)).append("</Data></Cell>");
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> asListOfMaps(Object obj) {
        if (obj instanceof Collection<?> col) {
            return col.stream().filter(Map.class::isInstance).map(m -> (Map<String, Object>) m).toList();
        }
        return List.of();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asMap(Object obj) {
        return obj instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
    }

    private String safeSheetName(String raw) {
        String clean = raw.replaceAll("[\\\\/?*\\[\\]:]", "_");
        return clean.length() > 30 ? clean.substring(0, 30) : clean;
    }

    private String slug(String s) {
        return s.replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_|_$", "");
    }

    private String humanizeKey(String k) {
        return k.replaceAll("([a-z])([A-Z])", "$1 $2");
    }

    private String str(Object o, String def) {
        return o != null && !String.valueOf(o).isBlank() ? String.valueOf(o) : def;
    }

    private String escHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private String escXml(String s) {
        // Eliminar caracteres de control ilegales en XML 1.0 (evita corrupción en lectores de hojas de cálculo)
        String clean = s.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", "");
        return escHtml(clean).replace("'", "&apos;");
    }

    public record ExportedReport(String filename, String contentType, byte[] bytes) {}
}
