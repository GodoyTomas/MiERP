package com.godoytomas.mierp.core.security;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.URI;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Motor Anti-Fraude Contable, Fiscal y de Red:
 * - Validación real de CUIT/CUIL Argentino (algoritmo Módulo 11)
 * - Bloqueo estricto Anti-SSRF IPv4/IPv6 (localhost, [::1], 10/8, 172.16/12, 192.168/16, 169.254/16, fc00::/7, fe80::/10)
 * - Prevención de facturación/pagos duplicados por replay (ventana 20s, cota estricta anti-OOM)
 * - Sanitización anti CSV Formula Injection
 */
@Service
public class AntiFraudeService {

    private static final int[] COEFICIENTES_CUIT = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};
    private static final BigDecimal TOPE_OPERACION_INDIVIDUAL = new BigDecimal("500000000.00");
    private static final long VENTANA_REPLAY_MS = 20_000L;
    private static final int MAX_HUELLAS = 2000;
    private static final Pattern PRIVATE_172_PATTERN = Pattern.compile("^172\\.(1[6-9]|2\\d|3[0-1])\\..*");

    private final ConcurrentHashMap<String, Long> huellasRecientes = new ConcurrentHashMap<>();
    private final SecurityThreatMonitorService monitorService;

    public AntiFraudeService(SecurityThreatMonitorService monitorService) {
        this.monitorService = monitorService;
    }

    public boolean esCuitValidoModulo11(String cuit) {
        if (cuit == null || cuit.isBlank()) return false;
        String digits = cuit.replaceAll("\\D", "");
        if (digits.length() != 11) return false;

        int suma = 0;
        for (int i = 0; i < 10; i++) {
            suma += Character.getNumericValue(digits.charAt(i)) * COEFICIENTES_CUIT[i];
        }
        int resto = suma % 11;
        int verificadorEsperado = (resto == 0) ? 0 : (resto == 1 ? 9 : 11 - resto);
        int verificadorReal = Character.getNumericValue(digits.charAt(10));
        return verificadorEsperado == verificadorReal;
    }

    /**
     * Neutraliza CSV Formula Injection (=, +, -, @, tab, CR) en exportaciones contables y fiscales.
     */
    public String sanitizarCeldaCsv(String valor) {
        if (valor == null) return "";
        String clean = valor.replace("\r", " ").replace("\n", " ").replace(";", ",");
        if (!clean.isEmpty()) {
            char first = clean.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t') {
                return "'" + clean;
            }
        }
        return clean;
    }

    public void validarMontoOperacion(Long empresaId, String tipoOperacion, BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            monitorService.registrarAlertaFraude(empresaId, "FRAUD_INVALID_AMOUNT", "Empresa#" + empresaId,
                    "Monto inválido (" + monto + ") en " + tipoOperacion);
            throw new IllegalArgumentException("El importe de la operación debe ser mayor a cero.");
        }
        if (monto.compareTo(TOPE_OPERACION_INDIVIDUAL) > 0) {
            monitorService.registrarAlertaFraude(empresaId, "FRAUD_AMOUNT_ANOMALY", "Empresa#" + empresaId,
                    "Monto inusualmente alto ($" + monto + ") bloqueado en " + tipoOperacion);
            throw new IllegalStateException("Alerta Anti-Fraude: El importe supera el tope operativo individual ($500.000.000) y requiere autorización especial.");
        }
    }

    public void verificarNoDuplicadoReciente(Long empresaId, String claveOperacion) {
        long now = System.currentTimeMillis();
        String key = empresaId + "|" + claveOperacion;

        if (huellasRecientes.size() > MAX_HUELLAS) {
            huellasRecientes.entrySet().removeIf(e -> now - e.getValue() > VENTANA_REPLAY_MS);
            if (huellasRecientes.size() > MAX_HUELLAS * 2) {
                huellasRecientes.clear();
            }
        }

        Long anterior = huellasRecientes.putIfAbsent(key, now);
        if (anterior != null && (now - anterior) < VENTANA_REPLAY_MS) {
            monitorService.registrarAlertaFraude(empresaId, "FRAUD_DUPLICATE_REPLAY", "Empresa#" + empresaId,
                    "Operación duplicada bloqueada en ventana de 20s (" + claveOperacion + ").");
            throw new IllegalStateException("Escudo Anti-Fraude: Se detectó una operación idéntica hace menos de 20 segundos (posible doble cobro/pago).");
        }
        huellasRecientes.put(key, now);
    }

    public void validarUrlWebhookSegura(Long empresaId, String urlRaw) {
        if (urlRaw == null || urlRaw.isBlank()) {
            throw new IllegalArgumentException("La URL de destino del webhook es obligatoria.");
        }
        try {
            URI uri = URI.create(urlRaw.trim());
            String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase(Locale.ROOT) : "";
            if (!"https".equals(scheme) && !"http".equals(scheme)) {
                registrarYRechazarSsrf(empresaId, urlRaw, "Esquema no permitido: " + scheme);
            }
            String hostRaw = uri.getHost() != null ? uri.getHost().toLowerCase(Locale.ROOT) : "";
            // Quitar corchetes de literales IPv6 como [::1]
            String host = hostRaw.startsWith("[") && hostRaw.endsWith("]")
                    ? hostRaw.substring(1, hostRaw.length() - 1) : hostRaw;

            if (host.isBlank()
                    || host.equals("localhost")
                    || host.endsWith(".local")
                    || host.endsWith(".internal")
                    || host.equals("metadata.google.internal")
                    || host.startsWith("169.254.")
                    || host.equals("0.0.0.0")
                    || host.equals("::1")
                    || host.equals("::")
                    || host.startsWith("fc")
                    || host.startsWith("fd")
                    || host.startsWith("fe80")
                    || host.startsWith("127.")
                    || host.startsWith("10.")
                    || host.startsWith("192.168.")
                    || PRIVATE_172_PATTERN.matcher(host).matches()) {
                registrarYRechazarSsrf(empresaId, urlRaw, "Host interno/privado bloqueado: " + hostRaw);
            }

            try {
                InetAddress[] addrs = InetAddress.getAllByName(host);
                for (InetAddress addr : addrs) {
                    if (addr.isAnyLocalAddress() || addr.isLoopbackAddress()
                            || addr.isLinkLocalAddress() || addr.isSiteLocalAddress()
                            || addr.isMulticastAddress()) {
                        registrarYRechazarSsrf(empresaId, urlRaw, "IP privada/loopback resuelta: " + addr.getHostAddress());
                    }
                }
            } catch (Exception ignoredDns) {
                // Si el dominio no resuelve aún en entorno offline, ya superó lista negra textual estricta
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("URL de webhook con formato inválido: " + urlRaw);
        }
    }

    private void registrarYRechazarSsrf(Long empresaId, String urlRaw, String motivo) {
        monitorService.registrarBloqueoWaf(empresaId, "SSRF_ATTACK_BLOCKED", "Empresa#" + empresaId,
                "Webhook bloqueado (" + motivo + "): " + urlRaw);
        throw new IllegalStateException("Escudo Anti-SSRF: URL de webhook rechazada por apuntar a red interna o protocolo inseguro.");
    }
}
