package com.godoytomas.mierp.core.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Monitor central de amenazas en tiempo real: Rate Limiting por IP, bloqueo anti fuerza bruta
 * y registro de incidentes WAF / Anti-Fraude / SSRF / Anti-Malware.
 */
@Service
public class SecurityThreatMonitorService {

    private static final int MAX_REQUESTS_PER_MINUTE_PER_IP = 180;
    private static final int MAX_FAILED_LOGINS = 5;
    private static final long LOCKOUT_SECONDS = 300; // 5 minutos
    private static final int MAX_EVENTS_HISTORY = 100;

    private final ConcurrentHashMap<String, Deque<Long>> requestTimestampsByIp = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, LoginAttemptState> failedLoginsByKey = new ConcurrentHashMap<>();
    private final ConcurrentLinkedDeque<Map<String, Object>> recentEvents = new ConcurrentLinkedDeque<>();

    private final AtomicLong totalWafBlocked = new AtomicLong(0);
    private final AtomicLong totalRateLimited = new AtomicLong(0);
    private final AtomicLong totalFraudBlocked = new AtomicLong(0);
    private final AtomicLong totalBruteForceBlocked = new AtomicLong(0);

    public boolean permitirRequestIp(String ip) {
        String key = (ip != null && !ip.isBlank()) ? ip : "unknown";
        long now = System.currentTimeMillis();
        long cutoff = now - 60_000L;

        Deque<Long> timestamps = requestTimestampsByIp.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst() < cutoff) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= MAX_REQUESTS_PER_MINUTE_PER_IP) {
                totalRateLimited.incrementAndGet();
                registrarIncidente("ALTA", "RATE_LIMIT_EXCEEDED", key,
                        "Límite de " + MAX_REQUESTS_PER_MINUTE_PER_IP + " req/min superado (posible DDoS o scraping).");
                return false;
            }
            timestamps.addLast(now);
            return true;
        }
    }

    public boolean estaBloqueadoPorFuerzaBruta(String key) {
        LoginAttemptState state = failedLoginsByKey.get(key);
        if (state == null) return false;
        if (state.lockedUntilEpoch > Instant.now().getEpochSecond()) {
            return true;
        }
        if (state.lockedUntilEpoch > 0) {
            failedLoginsByKey.remove(key);
        }
        return false;
    }

    public void registrarLoginFallido(String key, String ip) {
        LoginAttemptState state = failedLoginsByKey.computeIfAbsent(key, k -> new LoginAttemptState());
        synchronized (state) {
            state.failures++;
            if (state.failures >= MAX_FAILED_LOGINS) {
                state.lockedUntilEpoch = Instant.now().getEpochSecond() + LOCKOUT_SECONDS;
                totalBruteForceBlocked.incrementAndGet();
                registrarIncidente("CRITICA", "BRUTE_FORCE_LOCKOUT", ip,
                        "Cuenta/IP bloqueada 5 min tras " + state.failures + " intentos fallidos (" + key + ").");
            }
        }
    }

    public void limpiarLoginFallido(String key) {
        failedLoginsByKey.remove(key);
    }

    public void registrarBloqueoWaf(String tipo, String ip, String detalle) {
        totalWafBlocked.incrementAndGet();
        registrarIncidente("CRITICA", tipo, ip, detalle);
    }

    public void registrarAlertaFraude(String tipo, String origen, String detalle) {
        totalFraudBlocked.incrementAndGet();
        registrarIncidente("ALTA", tipo, origen, detalle);
    }

    public void registrarIncidente(String severidad, String tipo, String origen, String detalle) {
        Map<String, Object> ev = new LinkedHashMap<>();
        ev.put("fechaHora", LocalDateTime.now().toString());
        ev.put("severidad", severidad);
        ev.put("tipo", tipo);
        ev.put("origen", origen != null ? origen : "N/A");
        ev.put("detalle", detalle);

        recentEvents.addFirst(ev);
        while (recentEvents.size() > MAX_EVENTS_HISTORY) {
            recentEvents.pollLast();
        }
    }

    public Map<String, Object> obtenerEstadoEscudo() {
        long bloqueosActivos = failedLoginsByKey.values().stream()
                .filter(s -> s.lockedUntilEpoch > Instant.now().getEpochSecond())
                .count();

        Map<String, Object> estado = new LinkedHashMap<>();
        estado.put("escudoActivo", true);
        estado.put("nivelProteccion", "ENTERPRISE_MAXIMO");
        estado.put("proteccionesActivas", List.of(
                "WAF Anti-SQLi / XSS / Path-Traversal / Command-Injection",
                "Filtro Anti-Malware / Bloqueo de Payloads Ejecutables y Scripts Espía",
                "Cabeceras OWASP (CSP Anti-Espía, HSTS, X-Frame-Options DENY, Permissions-Policy, No-Sniff)",
                "Rate Limiter Anti-DDoS (" + MAX_REQUESTS_PER_MINUTE_PER_IP + " req/min por IP)",
                "Bloqueo Anti Fuerza Bruta Login (5 intentos -> 5 min lockout)",
                "Escudo Anti-SSRF en Webhooks (bloquea localhost, LAN y cloud metadata 169.254.169.254)",
                "Motor Anti-Fraude Contable (CUIT Módulo 11, Anti-Duplicación Facturas/Pagos, Control NC)",
                "Auditoría Inmutable Encadenada SHA-256 (Detección de manipulación)"
        ));
        estado.put("ataquesWafBloqueados", totalWafBlocked.get());
        estado.put("bloqueosRateLimit", totalRateLimited.get());
        estado.put("bloqueosFuerzaBruta", totalBruteForceBlocked.get());
        estado.put("alertasFraudeBloqueadas", totalFraudBlocked.get());
        estado.put("cuentasBloqueadasActualmente", bloqueosActivos);
        estado.put("eventosRecientes", new ArrayList<>(recentEvents));
        return estado;
    }

    private static class LoginAttemptState {
        int failures = 0;
        long lockedUntilEpoch = 0;
    }
}
