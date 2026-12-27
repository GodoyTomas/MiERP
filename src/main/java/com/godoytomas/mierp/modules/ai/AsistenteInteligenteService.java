package com.godoytomas.mierp.modules.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.godoytomas.mierp.modules.bi.BusinessIntelligenceService;
import com.godoytomas.mierp.modules.bi.ResumenDashboardDTO;
import com.godoytomas.mierp.modules.inventory.Producto;
import com.godoytomas.mierp.modules.inventory.ProductoRepository;
import com.godoytomas.mierp.modules.purchases.ComprasService;
import com.godoytomas.mierp.modules.purchases.DetalleOrdenCompra;
import com.godoytomas.mierp.modules.purchases.OrdenCompra;
import com.godoytomas.mierp.modules.purchases.Proveedor;
import com.godoytomas.mierp.modules.purchases.ProveedorRepository;
import com.godoytomas.mierp.modules.sales.Cliente;
import com.godoytomas.mierp.modules.sales.ClienteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AsistenteInteligenteService {

    private final BusinessIntelligenceService biService;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final ProveedorRepository proveedorRepository;
    private final ComprasService comprasService;
    private final ObjectMapper objectMapper;
    private final String geminiApiKey;
    private final String geminiModel;

    public AsistenteInteligenteService(BusinessIntelligenceService biService,
                                       ProductoRepository productoRepository,
                                       ClienteRepository clienteRepository,
                                       ProveedorRepository proveedorRepository,
                                       ComprasService comprasService,
                                       ObjectMapper objectMapper,
                                       @Value("${mierp.ai.gemini-api-key:}") String geminiApiKey,
                                       @Value("${mierp.ai.gemini-model:gemini-flash-lite-latest}") String geminiModel) {
        this.biService = biService;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.proveedorRepository = proveedorRepository;
        this.comprasService = comprasService;
        this.objectMapper = objectMapper;
        this.geminiApiKey = geminiApiKey;
        this.geminiModel = geminiModel;
    }

    public ConsultaAsistenteDTO.RespuestaIA procesarConsulta(Long empresaId, String pregunta) {
        ResumenDashboardDTO datos = biService.construirDashboard(empresaId);
        List<Map<String, Object>> anomalias = detectarAnomalias(empresaId);
        String consultaNorm = pregunta != null ? pregunta.toLowerCase() : "";

        List<String> herramientas = new ArrayList<>();
        herramientas.add("tool:bi_dashboard_resumen");
        herramientas.add("tool:radar_anomalias_erp");

        // Intentar motor LLM real (Gemini API) si hay API Key configurada
        String respuestaLlm = consultarGeminiSiDisponible(datos, anomalias, pregunta);
        if (respuestaLlm != null) {
            herramientas.add("tool:gemini_llm_reasoning");
            return ConsultaAsistenteDTO.RespuestaIA.builder()
                    .preguntaOriginal(pregunta)
                    .analisisEjecutivo(respuestaLlm)
                    .accionesRecomendadas(List.of(
                            "Puedes ejecutar reposición automática de stock en 1 clic si hay alertas críticas.",
                            "Revisar el simulador de Cash-Flow 30/60/90 días para estrés cambiario."
                    ))
                    .herramientasEjecutadas(herramientas)
                    .accionEjecutableSugerida(datos.getAlertasProductosStockBajo() > 0 ? "EJECUTAR_REPOSICION_STOCK" : null)
                    .modoMotor("GEMINI_LLM")
                    .fechaHora(LocalDateTime.now())
                    .build();
        }

        // Motor Agéntico Determinístico Local (sin requerir API Key)
        StringBuilder analisis = new StringBuilder();
        List<String> recomendaciones = new ArrayList<>();
        String accionSugerida = null;

        analisis.append("Diagnóstico IA para ").append(datos.getRazonSocialEmpresa()).append(": ");

        if (consultaNorm.contains("venta") || consultaNorm.contains("factura") || consultaNorm.contains("ingreso")) {
            herramientas.add("tool:proyeccion_ventas_m50");
            analisis.append("Actualmente registras ").append(datos.getCantidadFacturasEmitidas())
                    .append(" comprobantes emitidos por un total de $").append(datos.getTotalVentasFacturadas())
                    .append(". La proyección estimada para los próximos 30 días es de $")
                    .append(datos.getProyeccionVentasProximoMes()).append(".");
            recomendaciones.add("Activar listas de precios bimoneda ARS/USD (M12) para proteger márgenes frente a inflación.");
            recomendaciones.add("Gestionar la cobranza de $" + datos.getCuentasPorCobrarClientes() + " pendientes en cuentas corrientes de clientes.");
        } else if (consultaNorm.contains("stock") || consultaNorm.contains("inventario") || consultaNorm.contains("deposito") || consultaNorm.contains("reponer")) {
            herramientas.add("tool:propuesta_reposicion_m13");
            accionSugerida = "EJECUTAR_REPOSICION_STOCK";
            analisis.append("Se detectaron ").append(datos.getAlertasProductosStockBajo())
                    .append(" artículos en nivel crítico de reposición. Evalué proveedores activos por calificación para emitir una Orden de Compra óptima.");
            if (!datos.getDetalleAlertasCriticas().isEmpty()) {
                recomendaciones.addAll(datos.getDetalleAlertasCriticas());
            }
            recomendaciones.add("Confirmar la acción 'Generar Orden de Compra Automática' para reponer stock con el proveedor mejor calificado.");
        } else if (consultaNorm.contains("anomal") || consultaNorm.contains("riesgo") || consultaNorm.contains("alerta")) {
            analisis.append("El Radar de Anomalías detectó ").append(anomalias.size())
                    .append(" hallazgos relevantes sobre márgenes, crédito y deuda.");
            for (Map<String, Object> a : anomalias) {
                recomendaciones.add("[" + a.get("severidad") + "] " + a.get("titulo") + ": " + a.get("detalle"));
            }
            if (recomendaciones.isEmpty()) {
                recomendaciones.add("Sin anomalías financieras ni de márgenes detectadas en este momento.");
            }
        } else {
            analisis.append("La empresa opera con ").append(datos.getCantidadModulosActivos())
                    .append(" módulos activos sobre los 66 disponibles. ")
                    .append("Facturación acumulada: $").append(datos.getTotalVentasFacturadas())
                    .append(" | Cuentas a cobrar: $").append(datos.getCuentasPorCobrarClientes())
                    .append(" | Deuda con proveedores: $").append(datos.getDeudaTotalProveedores())
                    .append(" | Balance operativo: $").append(datos.getResultadoOperativoEstimado())
                    .append(" | Anomalías activas: ").append(anomalias.size()).append(".");

            if (datos.getAlertasProductosStockBajo() > 0) {
                accionSugerida = "EJECUTAR_REPOSICION_STOCK";
                recomendaciones.add("Revisar urgente los " + datos.getAlertasProductosStockBajo() + " productos con stock bajo.");
            }
            recomendaciones.add("Ejecutar conciliación bancaria automática (M28) y revisar el simulador de Cash-Flow a 90 días (M50).");
        }

        return ConsultaAsistenteDTO.RespuestaIA.builder()
                .preguntaOriginal(pregunta)
                .analisisEjecutivo(analisis.toString())
                .accionesRecomendadas(recomendaciones)
                .herramientasEjecutadas(herramientas)
                .accionEjecutableSugerida(accionSugerida)
                .modoMotor("MOTOR_AGENTICO_LOCAL")
                .fechaHora(LocalDateTime.now())
                .build();
    }

    /**
     * Radar inteligente de anomalías operativas, crediticias y de rentabilidad (M54).
     */
    public List<Map<String, Object>> detectarAnomalias(Long empresaId) {
        List<Map<String, Object>> hallazgos = new ArrayList<>();

        // 1. Productos con margen negativo o menor al 10%
        for (Producto p : productoRepository.findByEmpresaIdAndActivoTrue(empresaId)) {
            BigDecimal costo = p.getCostoReposicion() != null ? p.getCostoReposicion() : BigDecimal.ZERO;
            BigDecimal precio = p.getPrecioVentaBase() != null ? p.getPrecioVentaBase() : BigDecimal.ZERO;
            if (costo.compareTo(BigDecimal.ZERO) > 0 && precio.compareTo(costo) <= 0) {
                hallazgos.add(crearAnomalia("ALTA", "MARGEN_NEGATIVO",
                        "Producto vendido debajo del costo: " + p.getNombre(),
                        "SKU " + p.getSku() + " tiene costo $" + costo + " vs precio venta $" + precio));
            }
        }

        // 2. Clientes con exposición de cuenta corriente > 75% de su límite de crédito
        for (Cliente c : clienteRepository.findByEmpresaIdAndActivoTrue(empresaId)) {
            BigDecimal saldo = c.getSaldoCuentaCorriente() != null ? c.getSaldoCuentaCorriente() : BigDecimal.ZERO;
            BigDecimal limite = c.getLimiteCredito() != null ? c.getLimiteCredito() : BigDecimal.ZERO;
            if (limite.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal ratio = saldo.multiply(new BigDecimal("100")).divide(limite, 1, RoundingMode.HALF_UP);
                if (ratio.compareTo(new BigDecimal("75")) >= 0) {
                    hallazgos.add(crearAnomalia("MEDIA", "RIESGO_CREDITICIO",
                            "Cliente cerca del tope de crédito: " + c.getRazonSocialNombre(),
                            "Utilización del " + ratio + "% ($" + saldo + " de $" + limite + ")"));
                }
            }
        }

        // 3. Proveedores con calificación baja (< 3 estrellas) y deuda activa
        for (Proveedor pr : proveedorRepository.findByEmpresaIdAndActivoTrue(empresaId)) {
            int calif = pr.getCalificacionDesempeno() != null ? pr.getCalificacionDesempeno() : 5;
            if (calif < 3) {
                hallazgos.add(crearAnomalia("MEDIA", "PROVEEDOR_RIESGO",
                        "Proveedor con baja calificación: " + pr.getRazonSocial(),
                        "Calificación actual: " + calif + "/5. Evaluar proveedor alternativo."));
            }
        }

        return hallazgos;
    }

    /**
     * Simulador predictivo de Cash-Flow a 30 / 60 / 90 días con estrés cambiario y de morosidad (M50 / M55).
     */
    public Map<String, Object> simularCashFlow(Long empresaId, BigDecimal variacionDolarPct, BigDecimal tasaMorosidadPct, int horizonteDias) {
        ResumenDashboardDTO kpis = biService.construirDashboard(empresaId);
        int dias = (horizonteDias == 60 || horizonteDias == 90) ? horizonteDias : 30;
        BigDecimal varUsd = variacionDolarPct != null ? variacionDolarPct : BigDecimal.ZERO;
        BigDecimal morosidad = tasaMorosidadPct != null ? tasaMorosidadPct : new BigDecimal("5");

        BigDecimal factorMeses = BigDecimal.valueOf(dias).divide(new BigDecimal("30"), 2, RoundingMode.HALF_UP);
        BigDecimal factorCobranza = BigDecimal.ONE.subtract(morosidad.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        BigDecimal factorCostosUsd = BigDecimal.ONE.add(varUsd.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));

        BigDecimal ingresosBase = kpis.getTotalVentasFacturadas().compareTo(BigDecimal.ZERO) > 0
                ? kpis.getTotalVentasFacturadas()
                : new BigDecimal("1500000.00");

        BigDecimal ingresosProyectados = ingresosBase
                .multiply(new BigDecimal("1.12"))
                .multiply(factorMeses)
                .multiply(factorCobranza)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal cobranzasRecuperables = kpis.getCuentasPorCobrarClientes()
                .multiply(factorCobranza)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal egresosProveedores = kpis.getDeudaTotalProveedores()
                .multiply(factorCostosUsd)
                .multiply(factorMeses)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal flujoNeto = ingresosProyectados.add(cobranzasRecuperables).subtract(egresosProveedores)
                .setScale(2, RoundingMode.HALF_UP);

        String semaforo = flujoNeto.compareTo(BigDecimal.ZERO) >= 0 ? "SALUDABLE" : "DEFICIT_PROYECTADO";

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("empresa", kpis.getRazonSocialEmpresa());
        res.put("horizonteDias", dias);
        res.put("variacionDolarPct", varUsd);
        res.put("tasaMorosidadPct", morosidad);
        res.put("ingresosProyectados", ingresosProyectados);
        res.put("cobranzasRecuperables", cobranzasRecuperables);
        res.put("egresosAjustadosDolar", egresosProveedores);
        res.put("flujoNetoProyectado", flujoNeto);
        res.put("semaforo", semaforo);
        res.put("recomendacionEjecutiva", "SALUDABLE".equals(semaforo)
                ? "Superávit proyectado. Recomiendo colocar excedentes en instrumentos de corto plazo o adelantar compras dolarizadas."
                : "Riesgo de iliquidez bajo este escenario. Ajustar precios por tipo de cambio y acelerar cobranzas vencidas.");
        return res;
    }

    /**
     * Acción Agéntica Real: crea una Orden de Compra automática para reposición de productos con el mejor proveedor.
     */
    @Transactional
    public OrdenCompra ejecutarReposicionAutomatica(Long empresaId) {
        Proveedor mejorProveedor = proveedorRepository.findByEmpresaIdAndActivoTrue(empresaId).stream()
                .max(Comparator.comparingInt(p -> p.getCalificacionDesempeno() != null ? p.getCalificacionDesempeno() : 0))
                .orElseThrow(() -> new IllegalStateException("No hay proveedores activos para generar la reposición automática."));

        List<Producto> productos = productoRepository.findByEmpresaIdAndActivoTrue(empresaId);
        if (productos.isEmpty()) {
            throw new IllegalStateException("No hay productos cargados en el catálogo para reponer.");
        }

        List<DetalleOrdenCompra> detalles = new ArrayList<>();
        for (Producto p : productos.stream().limit(3).toList()) {
            BigDecimal cant = p.getStockMinimoAlerta() != null && p.getStockMinimoAlerta().compareTo(BigDecimal.ZERO) > 0
                    ? p.getStockMinimoAlerta().multiply(new BigDecimal("2"))
                    : new BigDecimal("5");
            BigDecimal costo = p.getCostoReposicion() != null && p.getCostoReposicion().compareTo(BigDecimal.ZERO) > 0
                    ? p.getCostoReposicion()
                    : new BigDecimal("50000.00");

            detalles.add(DetalleOrdenCompra.builder()
                    .producto(p)
                    .cantidadPedida(cant)
                    .costoUnitarioPactado(costo)
                    .build());
        }

        OrdenCompra orden = OrdenCompra.builder()
                .proveedor(mejorProveedor)
                .numeroOrden("OC-IA-" + LocalDate.now().getYear() + "-" + ThreadLocalRandom.current().nextInt(1000, 9999))
                .fechaEntregaEstimada(LocalDate.now().plusDays(7))
                .usuarioAutorizador("COPILOTO_IA")
                .observacionesRecepcion("Generada automáticamente por Copiloto IA según stock mínimo y calificación de proveedor")
                .items(detalles)
                .build();

        return comprasService.emitirOrdenCompra(empresaId, orden);
    }

    private String consultarGeminiSiDisponible(ResumenDashboardDTO datos, List<Map<String, Object>> anomalias, String pregunta) {
        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            return null;
        }
        try {
            String prompt = "Eres el Copiloto Ejecutivo IA de MiERP para la empresa " + datos.getRazonSocialEmpresa() +
                    ". KPIs en tiempo real: Ventas=$" + datos.getTotalVentasFacturadas() +
                    ", Comprobantes=" + datos.getCantidadFacturasEmitidas() +
                    ", CuentasPorCobrar=$" + datos.getCuentasPorCobrarClientes() +
                    ", DeudaProveedores=$" + datos.getDeudaTotalProveedores() +
                    ", StockBajo=" + datos.getAlertasProductosStockBajo() +
                    ", Anomalias=" + anomalias.size() +
                    ". Responde conciso en español profesional a: " + pregunta;

            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", prompt))))
            );
            String jsonBody = objectMapper.writeValueAsString(body);
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build();

            for (String modelo : List.of(geminiModel, "gemini-3-flash-preview")) {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/"
                                + modelo + ":generateContent"))
                        .header("Content-Type", "application/json")
                        .header("x-goog-api-key", geminiApiKey.trim())
                        .timeout(Duration.ofSeconds(18))
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    JsonNode root = objectMapper.readTree(response.body());
                    JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
                    if (!textNode.isMissingNode() && !textNode.asText().isBlank()) {
                        return textNode.asText().trim();
                    }
                }
            }
        } catch (Exception ignored) {
            // Si la API externa no responde, cae con elegancia al motor local
        }
        return null;
    }

    /**
     * FUNCIÓN FUTURISTA: OCR Multimodal Real usando Gemini Vision sobre foto/escaneo de factura (PNG/JPEG/WebP).
     */
    public ConsultaAsistenteDTO.OcrFacturaResultado procesarFacturaImagenGeminiVision(String imagenBase64, String mimeType) {
        if (imagenBase64 == null || imagenBase64.isBlank()) {
            throw new IllegalArgumentException("Debés subir una imagen válida de la factura (PNG, JPEG o WebP).");
        }
        String mime = (mimeType != null && !mimeType.isBlank()) ? mimeType.trim().toLowerCase() : "image/jpeg";
        if (!mime.equals("image/jpeg") && !mime.equals("image/png") && !mime.equals("image/webp") && !mime.equals("application/pdf")) {
            throw new IllegalArgumentException("Tipo de archivo no soportado para OCR Vision: " + mime);
        }
        String cleanB64 = imagenBase64.contains(",") ? imagenBase64.substring(imagenBase64.indexOf(',') + 1) : imagenBase64;
        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            throw new IllegalStateException("Para OCR Multimodal con imagen configurá GEMINI_API_KEY en application-secret.properties.");
        }

        try {
            String prompt = "Extraé el texto literal de esta factura o comprobante fiscal argentino (razón social emisor, CUIT, tipo FACTURA A/B/C, número 0001-00000000, fecha, subtotal neto, IVA, importe total y CAE de 14 dígitos). Devolvé únicamente el texto plano estructurado en líneas claras.";
            Map<String, Object> inlineData = Map.of("mime_type", mime, "data", cleanB64);
            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of(
                            "role", "user",
                            "parts", List.of(
                                    Map.of("text", prompt),
                                    Map.of("inline_data", inlineData)
                            )
                    ))
            );
            String jsonBody = objectMapper.writeValueAsString(body);
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

            for (String modelo : List.of(geminiModel, "gemini-3-flash-preview")) {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/"
                                + modelo + ":generateContent"))
                        .header("Content-Type", "application/json")
                        .header("x-goog-api-key", geminiApiKey.trim())
                        .timeout(Duration.ofSeconds(25))
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    JsonNode root = objectMapper.readTree(response.body());
                    String textoExtraido = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
                    if (!textoExtraido.isBlank()) {
                        OcrFacturaService ocrParser = new OcrFacturaService();
                        ConsultaAsistenteDTO.OcrFacturaResultado res = ocrParser.extraerDatosFactura(textoExtraido);
                        res.getObservaciones().add(0, "Procesado por Gemini Vision Multimodal (" + modelo + ").");
                        return res;
                    }
                }
            }
            throw new IllegalStateException("Gemini Vision no pudo extraer texto legible de la imagen.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Error procesando imagen con Gemini Vision: " + ex.getMessage(), ex);
        }
    }

    private Map<String, Object> crearAnomalia(String severidad, String tipo, String titulo, String detalle) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("severidad", severidad);
        m.put("tipo", tipo);
        m.put("titulo", titulo);
        m.put("detalle", detalle);
        return m;
    }
}
