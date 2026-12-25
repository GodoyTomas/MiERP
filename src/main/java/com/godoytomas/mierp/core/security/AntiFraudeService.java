package com.godoytomas.mierp.core.security;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.URI;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Motor Anti-Fraude Contable, Fiscal y de Red:
 * - Validación real de CUIT/CUIL Argentino (algoritmo Módulo 11)
 * - Bloqueo de SSRF en Webhooks (evita espionaje de red interna / metadata cloud)
 * - Prevención de facturación/pagos duplicados por replay (ventana 20s)
 * - Control de topes y montos anómalos
 */
@Service
public class AntiFraudeService {

    private static final int[] COEFICIENTES_CUIT = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};
    private static final BigDecimal TOPE_OPERACION_INDIVIDUAL = new BigDecimal("500000000.00");
    private static final long VENTANA_REPLAY_MS = 20_000L;

    private final ConcurrentHashMap<String, Long> huellasRecientes = new ConcurrentHashMap<>();
    private final SecurityThreatMonitorService monitorService;

    public AntiFraudeService(SecurityThreatMonitorService monitorService) {
        this.monitorService = monitorService;
    }

    /**
     * Valida el Dígito Verificador (Módulo 11) de un CUIT/CUIL argentino de 11 dígitos.
     */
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
     * Bloquea montos negativos, cero o desproporcionados que indiquen fraude o manipulación.
     */
    public void validarMontoOperacion(Long empresaId, String tipoOperacion, BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            monitorService.registrarAlertaFraude("FRAUD_INVALID_AMOUNT", "Empresa#" + empresaId,
                    "Monto inválido (" + monto + ") en " + tipoOperacion);
            throw new IllegalArgumentException("El importe de la operación debe ser mayor a cero.");
        }
        if (monto.compareTo(TOPE_OPERACION_INDIVIDUAL) > 0) {
            monitorService.registrarAlertaFraude("FRAUD_AMOUNT_ANOMALY", "Empresa#" + empresaId,
                    "Monto inusualmente alto ($" + monto + ") bloqueado en " + tipoOperacion);
            throw new IllegalStateException("Alerta Anti-Fraude: El importe supera el tope operativo individual ($500.000.000) y requiere autorización especial.");
        }
    }

    /**
     * Evita doble facturación o doble pago accidental/malicioso (Replay Attack en ventana de 20 segundos).
     */
    public void verificarNoDuplicadoReciente(Long empresaId, String claveOperacion) {
        long now = System.currentTimeMillis();
        String key = empresaId + "|" + claveOperacion;

        // Limpieza liviana ocasional
        if (huellasRecientes.size() > 500) {
            huellasRecientes.entrySet().removeIf(e -> now - e.getValue() > VENTANA_REPLAY_MS);
        }

        Long anterior = huellasRecientes.putIfAbsent(key, now);
        if (anterior != null && (now - anterior) < VENTANA_REPLAY_MS) {
            monitorService.registrarAlertaFraude("FRAUD_DUPLICATE_REPLAY", "Empresa#" + empresaId,
                    "Operación duplicada bloqueada en ventana de 20s (" + claveOperacion + ").");
            throw new IllegalStateException("Escudo Anti-Fraude: Se detectó una operación idéntica hace menos de 20 segundos (posible doble cobro/pago).");
        }
        huellasRecientes.put(key, now);
    }

    /**
     * Escudo Anti-SSRF: impide que un Webhook sea usado para espiar servidores internos, localhost o metadata cloud.
     */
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
            String host = uri.getHost() != null ? uri.getHost().toLowerCase(Locale.ROOT) : "";
            if (host.isBlank()
                    || host.equals("localhost")
                    || host.endsWith(".local")
                    || host.endsWith(".internal")
                    || host.equals("metadata.google.internal")
                    || host.equals("169.254.169.254")
                    || host.equals("0.0.0.0")
                    || host.equals("::1")
                    || host.startsWith("127.")
                    || host.startsWith("10.")
                    || host.startsWith("192.168.")) {
                registrarYRechazarSsrf(empresaId, urlRaw, "Host interno/restringido bloqueado: " + host);
            }

            // Resolución DNS segura si el host existe: bloquear IPs privadas/loopback/link-local
            try {
                InetAddress addr = InetAddress.getByName(host);
                if (addr.isAnyLocalAddress() || addr.isLoopbackAddress()
                        || addr.isLinkLocalAddress() || addr.isSiteLocalAddress()) {
                    registrarYRechazarSsrf(empresaId, urlRaw, "IP privada o loopback resuelta: " + addr.getHostAddress());
                }
            } catch (Exception ignoredDns) {
                // Si el dominio no resuelve aún en entorno offline/demo, ya pasó la validación de lista negra
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("URL de webhook con formato inválido: " + urlRaw);
        }
    }

    private void registrarYRechazarSsrf(Long empresaId, String urlRaw, String motivo) {
        monitorService.registrarBloqueoWaf("SSRF_ATTACK_BLOCKED", "Empresa#" + empresaId,
                "Webhook bloqueado (" + motivo + "): " + urlRaw);
        throw new IllegalStateException("Escudo Anti-SSRF: URL de webhook rechazada por apuntar a red interna o protocolo inseguro.");
    }
}
