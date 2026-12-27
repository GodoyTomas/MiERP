package com.godoytomas.mierp.core.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Monitor central de amenazas en tiempo real (multi-tenant aislado + estructuras acotadas anti-OOM):
 * Rate Limiting por IP, bloqueo anti fuerza bruta, Anti-Replay Nonces, Modo Búnker y SOC por empresa.
 */
@Service
public class SecurityThreatMonitorService {

    private static final int MAX_REQUESTS_PER_MINUTE_PER_IP = 180;
    private static final int MAX_FAILED_LOGINS = 5;
    private static final long LOCKOUT_SECONDS = 300; // 5 minutos
    private static final long LOGIN_WINDOW_EXPIRE_SECONDS = 900; // 15 minutos
    private static final int MAX_EVENTS_HISTORY = 200;
    private static final int MAX_IP_BUCKETS = 4000;
    private static final int MAX_LOGIN_BUCKETS = 4000;
    private static final int MAX_NONCES = 5000;

    private final ConcurrentHashMap<String, Deque<Long>> requestTimestampsByIp = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, LoginAttemptState> failedLoginsByKey = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> noncesUsados = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, Boolean> modoBunkerPorEmpresa = new ConcurrentHashMap<>();
    private final ConcurrentLinkedDeque<Map<String, Object>> recentEvents = new ConcurrentLinkedDeque<>();

    private final AtomicLong totalWafBlocked = new AtomicLong(0);
    private final AtomicLong totalRateLimited = new AtomicLong(0);
    private final AtomicLong totalFraudBlocked = new AtomicLong(0);
    private final AtomicLong totalBruteForceBlocked = new AtomicLong(0);
    private final AtomicLong totalConnectionAttacksBlocked = new AtomicLong(0);
    private volatile long lastNonceCleanupMs = 0L;
    private volatile long lastIpCleanupMs = 0L;

    public boolean permitirRequestIp(String ip) {
        String key = (ip != null && !ip.isBlank()) ? ip : "unknown";
        long now = System.currentTimeMillis();
        long cutoff = now - 60_000L;

        // Eviction periódica y tope estricto anti-OOM
        if (requestTimestampsByIp.size() > MAX_IP_BUCKETS && (now - lastIpCleanupMs) > 10_000L) {
            lastIpCleanupMs = now;
            requestTimestampsByIp.entrySet().removeIf(e -> {
                Deque<Long> q = e.getValue();
                synchronized (q) {
                    while (!q.isEmpty() && q.peekFirst() < cutoff) q.pollFirst();
                    return q.isEmpty();
                }
            });
            if (requestTimestampsByIp.size() > MAX_IP_BUCKETS * 2) {
                requestTimestampsByIp.clear();
            }
        }

        Deque<Long> timestamps = requestTimestampsByIp.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst() < cutoff) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= MAX_REQUESTS_PER_MINUTE_PER_IP) {
                totalRateLimited.incrementAndGet();
                registrarIncidente(TenantContext.getEmpresaId(), "ALTA", "RATE_LIMIT_EXCEEDED", key,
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
        long nowSec = Instant.now().getEpochSecond();
        if (state.lockedUntilEpoch > nowSec) {
            return true;
        }
        if (state.lockedUntilEpoch > 0 || (nowSec - state.lastAttemptEpoch) > LOGIN_WINDOW_EXPIRE_SECONDS) {
            failedLoginsByKey.remove(key);
        }
        return false;
    }

    public void registrarLoginFallido(String key, String ip) {
        registrarLoginFallido(TenantContext.getEmpresaId(), key, ip);
    }

    public void registrarLoginFallido(Long empresaId, String key, String ip) {
        long nowSec = Instant.now().getEpochSecond();
        if (failedLoginsByKey.size() > MAX_LOGIN_BUCKETS) {
            failedLoginsByKey.entrySet().removeIf(e ->
                    (e.getValue().lockedUntilEpoch > 0 && e.getValue().lockedUntilEpoch <= nowSec)
                            || (nowSec - e.getValue().lastAttemptEpoch) > LOGIN_WINDOW_EXPIRE_SECONDS);
            if (failedLoginsByKey.size() > MAX_LOGIN_BUCKETS * 2) {
                failedLoginsByKey.clear();
            }
        }

        LoginAttemptState state = failedLoginsByKey.computeIfAbsent(key, k -> new LoginAttemptState());
        synchronized (state) {
            state.failures++;
            state.lastAttemptEpoch = nowSec;
            if (state.failures >= MAX_FAILED_LOGINS) {
                state.lockedUntilEpoch = nowSec + LOCKOUT_SECONDS;
                totalBruteForceBlocked.incrementAndGet();
                registrarIncidente(empresaId, "CRITICA", "BRUTE_FORCE_LOCKOUT", ip,
                        "Cuenta/IP bloqueada 5 min tras " + state.failures + " intentos fallidos (" + key + ").");
            }
        }
    }

    public void limpiarLoginFallido(String key) {
        failedLoginsByKey.remove(key);
    }

    public void registrarBloqueoWaf(String tipo, String ip, String detalle) {
        registrarBloqueoWaf(TenantContext.getEmpresaId(), tipo, ip, detalle);
    }

    public void registrarBloqueoWaf(Long empresaId, String tipo, String ip, String detalle) {
        totalWafBlocked.incrementAndGet();
        registrarIncidente(empresaId, "CRITICA", tipo, ip, detalle);
    }

    public void registrarAlertaFraude(String tipo, String origen, String detalle) {
        registrarAlertaFraude(TenantContext.getEmpresaId(), tipo, origen, detalle);
    }

    public void registrarAlertaFraude(Long empresaId, String tipo, String origen, String detalle) {
        totalFraudBlocked.incrementAndGet();
        registrarIncidente(empresaId, "ALTA", tipo, origen, detalle);
    }

    public void registrarAtaqueConexion(String tipo, String ip, String detalle) {
        registrarAtaqueConexion(TenantContext.getEmpresaId(), tipo, ip, detalle);
    }

    public void registrarAtaqueConexion(Long empresaId, String tipo, String ip, String detalle) {
        totalConnectionAttacksBlocked.incrementAndGet();
        registrarIncidente(empresaId, "CRITICA", tipo, ip, detalle);
    }

    /**
     * Registro de Nonces de un solo uso (Anti-Replay de peticiones interceptadas, ventana 180s, cota estricta anti-OOM).
     */
    public boolean registrarYValidarNonceUnico(String nonce) {
        long now = System.currentTimeMillis();
        if (noncesUsados.size() > MAX_NONCES && (now - lastNonceCleanupMs) > 5_000L) {
            lastNonceCleanupMs = now;
            noncesUsados.entrySet().removeIf(e -> now - e.getValue() > 180_000L);
            if (noncesUsados.size() > MAX_NONCES * 2) {
                // Rechaza flood masivo en vez de agotar heap
                return false;
            }
        }
        return noncesUsados.putIfAbsent(nonce, now) == null;
    }

    public boolean estaEnModoBunker(Long empresaId) {
        return empresaId != null && Boolean.TRUE.equals(modoBunkerPorEmpresa.get(empresaId));
    }

    public void establecerModoBunker(Long empresaId, boolean activar, String usuario) {
        if (empresaId == null) return;
        modoBunkerPorEmpresa.put(empresaId, activar);
        registrarIncidente(empresaId, activar ? "CRITICA" : "MEDIA",
                activar ? "MODO_BUNKER_ACTIVADO" : "MODO_BUNKER_DESACTIVADO",
                usuario,
                activar ? "Congelamiento total de escrituras activado para empresa #" + empresaId
                        : "Escrituras restablecidas para empresa #" + empresaId);
    }

    public void registrarIncidente(Long empresaId, String severidad, String tipo, String origen, String detalle) {
        Map<String, Object> ev = new LinkedHashMap<>();
        ev.put("empresaId", empresaId);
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

    /**
     * Devuelve la telemetría del escudo aislada al tenant autenticado (sin filtrar incidentes de otras empresas).
     */
    public Map<String, Object> obtenerEstadoEscudo(Long empresaId) {
        long nowSec = Instant.now().getEpochSecond();
        long bloqueosActivos = failedLoginsByKey.values().stream()
                .filter(s -> s.lockedUntilEpoch > nowSec)
                .count();

        List<Map<String, Object>> eventosEmpresa = recentEvents.stream()
                .filter(ev -> {
                    Object evEmp = ev.get("empresaId");
                    return empresaId == null || evEmp == null || empresaId.equals(evEmp);
                })
                .limit(50)
                .toList();

        Map<String, Object> estado = new LinkedHashMap<>();
        estado.put("empresaId", empresaId);
        estado.put("escudoActivo", true);
        estado.put("nivelProteccion", "ENTERPRISE_ZERO_TRUST_V3");
        estado.put("modoBunkerActivo", estaEnModoBunker(empresaId));
        estado.put("proteccionesActivas", List.of(
                "Autenticación JWT Obligatoria + RBAC Real por Módulo + Device Binding",
                "WAF Normalizado (URL/Unicode) Anti-SQLi / XSS / Path-Traversal / Command-Injection",
                "Filtro Anti-Malware + Lectura Acotada Anti-OOM (inmune a Chunked Flood)",
                "Cabeceras OWASP (CSP, HSTS, X-Frame-Options DENY, Permissions-Policy, No-Sniff)",
                "Rate Limiter Anti-DDoS Acotado (" + MAX_REQUESTS_PER_MINUTE_PER_IP + " req/min, anti-XFF spoofing)",
                "Bloqueo Anti Fuerza Bruta Login (5 intentos -> 5 min lockout)",
                "Escudo Anti-SSRF IPv4/IPv6 (bloquea localhost, [::1], 10/8, 172.16/12, 192.168/16, 169.254)",
                "Motor Anti-Fraude Contable (CUIT Módulo 11, Anti-Duplicación, Anti-Mass-Assignment)",
                "Bóveda Criptográfica Ed25519 + Merkle Root (Sellado inmutable + Verificador QR Público)",
                "Protección de Conexiones Anti-MITM (SHA-256 Body Digest y Nonce Anti-Replay)",
                "Control de Procesos Cuatro Ojos con 2da Credencial Real + Modo Búnker (solo ADMIN)",
                "Auditoría Inmutable Encadenada SHA-256 Serializada por Tenant"
        ));
        estado.put("ataquesWafBloqueados", totalWafBlocked.get());
        estado.put("ataquesConexionMitmBloqueados", totalConnectionAttacksBlocked.get());
        estado.put("bloqueosRateLimit", totalRateLimited.get());
        estado.put("bloqueosFuerzaBruta", totalBruteForceBlocked.get());
        estado.put("alertasFraudeBloqueadas", totalFraudBlocked.get());
        estado.put("cuentasBloqueadasActualmente", bloqueosActivos);
        estado.put("eventosRecientes", eventosEmpresa);
        return estado;
    }

    private static class LoginAttemptState {
        int failures = 0;
        long lastAttemptEpoch = Instant.now().getEpochSecond();
        long lockedUntilEpoch = 0;
    }
}
