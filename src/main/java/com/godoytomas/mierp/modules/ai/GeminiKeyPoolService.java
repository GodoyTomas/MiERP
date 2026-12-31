package com.godoytomas.mierp.modules.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Pool de Alta Disponibilidad Multi-Key para Gemini API:
 * - Rotación Round-Robin + Failover automático entre hasta N claves privadas (configuradas en application-secret.properties, ignorado por Git).
 * - Cooldown automático de 60s para claves que respondan 429 (cuota agotada) o 403/503.
 * - NUNCA loguea ni expone el valor literal de las API Keys (solo slots #1, #2, #3).
 */
@Service
public class GeminiKeyPoolService {

    private static final Logger log = LoggerFactory.getLogger(GeminiKeyPoolService.class);
    private static final long COOLDOWN_MS = 60_000L;

    private final List<String> keys;
    private final List<String> modelosFallback;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    private final AtomicInteger roundRobinCursor = new AtomicInteger(0);
    private final ConcurrentHashMap<Integer, Long> cooldownUntilBySlot = new ConcurrentHashMap<>();
    private final AtomicLong totalRequests = new AtomicLong(0);
    private final AtomicLong totalSuccess = new AtomicLong(0);
    private final AtomicLong totalFailovers = new AtomicLong(0);

    public GeminiKeyPoolService(
            @Value("${mierp.ai.gemini-api-key:}") String key1,
            @Value("${mierp.ai.gemini-api-key-2:}") String key2,
            @Value("${mierp.ai.gemini-api-key-3:}") String key3,
            @Value("${mierp.ai.gemini-api-keys:}") String keysCsv,
            @Value("${mierp.ai.gemini-model:gemini-flash-lite-latest}") String primaryModel,
            ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(7)).build();

        Set<String> dedup = new LinkedHashSet<>();
        agregarSiValida(dedup, key1);
        agregarSiValida(dedup, key2);
        agregarSiValida(dedup, key3);
        if (keysCsv != null && !keysCsv.isBlank()) {
            for (String p : keysCsv.split(",")) {
                agregarSiValida(dedup, p);
            }
        }
        this.keys = List.copyOf(dedup);

        Set<String> modelos = new LinkedHashSet<>();
        if (primaryModel != null && !primaryModel.isBlank()) {
            modelos.add(primaryModel.trim());
        }
        modelos.add("gemini-3-flash-preview");
        modelos.add("gemini-2.0-flash");
        this.modelosFallback = List.copyOf(modelos);

        log.info("[GEMINI-POOL] Inicializado con {} clave(s) API privadas (rotación y failover activo).", this.keys.size());
    }

    public boolean tieneClavesConfiguradas() {
        return !keys.isEmpty();
    }

    public GeminiCallResult generarTexto(String prompt, int timeoutSegundos) {
        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of(
                        "role", "user",
                        "parts", List.of(Map.of("text", prompt))
                ))
        );
        return invocarPool(body, timeoutSegundos);
    }

    public GeminiCallResult generarMultimodal(String prompt, String mimeType, String base64Data, int timeoutSegundos) {
        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of(
                        "role", "user",
                        "parts", List.of(
                                Map.of("text", prompt),
                                Map.of("inline_data", Map.of("mime_type", mimeType, "data", base64Data))
                        )
                ))
        );
        return invocarPool(body, timeoutSegundos);
    }

    private GeminiCallResult invocarPool(Map<String, Object> body, int timeoutSegundos) {
        if (keys.isEmpty()) {
            return null;
        }
        totalRequests.incrementAndGet();
        final String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(body);
        } catch (Exception ex) {
            return null;
        }

        int n = keys.size();
        int startIdx = Math.floorMod(roundRobinCursor.getAndIncrement(), n);
        long now = System.currentTimeMillis();

        // Ordenar slots: primero los que no están en cooldown, luego los demás como último recurso
        List<Integer> ordenSlots = new ArrayList<>(n);
        List<Integer> enCooldown = new ArrayList<>();
        for (int offset = 0; offset < n; offset++) {
            int slot = (startIdx + offset) % n;
            Long until = cooldownUntilBySlot.get(slot);
            if (until == null || until <= now) {
                ordenSlots.add(slot);
            } else {
                enCooldown.add(slot);
            }
        }
        ordenSlots.addAll(enCooldown);

        int intentosFallidos = 0;
        for (int slot : ordenSlots) {
            String apiKey = keys.get(slot);
            boolean rotarPorCuota = false;

            for (String modelo : modelosFallback) {
                try {
                    HttpRequest req = HttpRequest.newBuilder()
                            .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/"
                                    + modelo + ":generateContent"))
                            .header("Content-Type", "application/json")
                            .header("x-goog-api-key", apiKey)
                            .timeout(Duration.ofSeconds(Math.max(8, timeoutSegundos)))
                            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                            .build();

                    HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                    int status = resp.statusCode();
                    if (status == 200) {
                        JsonNode root = objectMapper.readTree(resp.body());
                        String txt = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
                        if (!txt.isBlank()) {
                            cooldownUntilBySlot.remove(slot);
                            totalSuccess.incrementAndGet();
                            return new GeminiCallResult(txt.trim(), modelo, slot + 1);
                        }
                    } else if (status == 429 || status == 403 || status == 401) {
                        // Cuota agotada o clave inválida: poner en cooldown y saltar inmediato a la siguiente clave
                        cooldownUntilBySlot.put(slot, System.currentTimeMillis() + COOLDOWN_MS);
                        rotarPorCuota = true;
                        break;
                    }
                } catch (Exception ignored) {
                    // Timeout o red: intentar siguiente modelo/clave
                }
            }

            intentosFallidos++;
            if (intentosFallidos < ordenSlots.size()) {
                totalFailovers.incrementAndGet();
                if (rotarPorCuota) {
                    log.warn("[GEMINI-POOL] Failover automático activado desde Key #{} hacia la siguiente clave del pool.", slot + 1);
                }
            }
        }
        return null;
    }

    /**
     * Telemetría segura del pool (SIN exponer jamás ningún valor ni prefijo de API Key).
     */
    public Map<String, Object> obtenerEstadoPool() {
        long now = System.currentTimeMillis();
        int activas = 0;
        List<Map<String, Object>> slotsInfo = new ArrayList<>();
        for (int i = 0; i < keys.size(); i++) {
            Long until = cooldownUntilBySlot.get(i);
            boolean enCooldown = until != null && until > now;
            if (!enCooldown) activas++;
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("slot", "Key #" + (i + 1));
            s.put("estado", enCooldown ? "COOLDOWN" : "ACTIVA");
            slotsInfo.add(s);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalKeysConfiguradas", keys.size());
        out.put("keysActivas", activas);
        out.put("failoverHabilitado", keys.size() >= 2);
        out.put("modeloPrincipal", modelosFallback.isEmpty() ? "N/A" : modelosFallback.get(0));
        out.put("requestsTotales", totalRequests.get());
        out.put("respuestasExitosas", totalSuccess.get());
        out.put("failoversEjecutados", totalFailovers.get());
        out.put("slots", slotsInfo);
        out.put("protegidoGitignore", true);
        return out;
    }

    private void agregarSiValida(Set<String> set, String raw) {
        if (raw != null) {
            String k = raw.trim();
            if (k.length() >= 20) {
                set.add(k);
            }
        }
    }

    public record GeminiCallResult(String texto, String modeloUsado, int keySlotUsado) {}
}
