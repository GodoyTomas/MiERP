package com.godoytomas.mierp.core.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Escudo Perimetral WAF Normalizado (URL + Unicode) + Lectura Acotada Anti-OOM
 * + Anti-Malware + Anti-MITM + Anti-Replay + Modo Búnker + Cabeceras OWASP.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityShieldFilter extends OncePerRequestFilter {

    // 4 MB para permitir fotos/PDFs base64 en OCR multimodal, pero 256 KB para APIs JSON estándar
    private static final int MAX_BODY_INSPECT_BYTES = 256 * 1024;
    private static final int MAX_OCR_IMAGE_BYTES = 4 * 1024 * 1024;

    private static final Pattern SQLI_PATTERN = Pattern.compile(
            "(?i)(\\bunion\\s+all\\s+select\\b|\\bunion\\s+select\\b|\\bdrop\\s+table\\b|\\btruncate\\s+table\\b|" +
                    "\\bdelete\\s+from\\b|\\binsert\\s+into\\b|('\\s*or\\s*'1'\\s*=\\s*'1)|('\\s*or\\s*1\\s*=\\s*1\\b)|" +
                    "\\bsleep\\s*\\(\\s*\\d+\\s*\\)|\\bbenchmark\\s*\\(|\\binformation_schema\\b)"
    );

    private static final Pattern XSS_SPYWARE_PATTERN = Pattern.compile(
            "(?i)(<\\s*script\\b|</\\s*script\\s*>|javascript\\s*:|vbscript\\s*:|<\\s*iframe\\b|" +
                    "<\\s*object\\b|<\\s*embed\\b|\\bonerror\\s*=|\\bonload\\s*=|\\bdocument\\.cookie\\b|\\beval\\s*\\()"
    );

    private static final Pattern PATH_TRAVERSAL_PATTERN = Pattern.compile(
            "(?i)(\\.\\./|\\.\\.\\\\|%2e%2e%2f|%2e%2e/|/etc/passwd|c:\\\\windows\\\\system32)"
    );

    private static final Pattern MALWARE_CMD_PATTERN = Pattern.compile(
            "(?i)(<\\?php|powershell\\s+-[eE]|cmd\\.exe\\s+/c|\\bwget\\s+http|\\bcurl\\s+http.*\\|\\s*sh|" +
                    "\\.(exe|bat|cmd|ps1|vbs|scr|dll|msi)\\b)"
    );

    private static final Pattern UNICODE_ESCAPE_PATTERN = Pattern.compile("\\\\u([0-9a-fA-F]{4})");

    private final SecurityThreatMonitorService monitorService;

    public SecurityShieldFilter(SecurityThreatMonitorService monitorService) {
        this.monitorService = monitorService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        aplicarCabecerasOwasp(request, response);

        String path = request.getRequestURI() != null ? request.getRequestURI() : "";
        String ip = extraerIpClienteConfiable(request);
        Long empHeaderId = parsearEmpresaHeader(request.getHeader("X-Empresa-Id"));

        // 0. Protección contra Host Header Injection
        String hostHdr = request.getHeader("Host");
        if (hostHdr != null && !hostHdr.matches("^[a-zA-Z0-9._:\\-\\[\\]]+$")) {
            monitorService.registrarAtaqueConexion(empHeaderId, "HOST_HEADER_INJECTION", ip, "Cabecera Host manipulada: " + hostHdr);
            escribirErrorJson(response, 400, "CONEXION_INVALIDA", "Cabecera Host inválida rechazada por escudo de conexión.");
            return;
        }

        // 1. Inspección de Path Traversal (decodificando URL)
        String queryRaw = request.getQueryString() != null ? request.getQueryString() : "";
        String pathNorm = decodificarSeguro(path);
        String queryNorm = decodificarSeguro(queryRaw);
        if (PATH_TRAVERSAL_PATTERN.matcher(path).find() || PATH_TRAVERSAL_PATTERN.matcher(pathNorm).find()
                || PATH_TRAVERSAL_PATTERN.matcher(queryRaw).find() || PATH_TRAVERSAL_PATTERN.matcher(queryNorm).find()) {
            monitorService.registrarBloqueoWaf(empHeaderId, "WAF_PATH_TRAVERSAL", ip, "Intento de Path Traversal bloqueado en: " + path);
            escribirErrorJson(response, 403, "WAF_BLOQUEADO", "Solicitud bloqueada por escudo de seguridad (Path Traversal).");
            return;
        }

        if (path.startsWith("/api/")) {
            // 2. Rate Limit Anti-DDoS / Scraping (con IP confiable anti-XFF spoofing)
            if (!monitorService.permitirRequestIp(ip)) {
                escribirErrorJson(response, 429, "RATE_LIMIT_EXCEEDED", "Demasiadas peticiones desde tu IP. Intentá nuevamente en unos segundos.");
                return;
            }

            // 3. Inspección normalizada de Query String
            String amenazaQuery = detectarAmenaza(queryNorm);
            if (amenazaQuery != null) {
                monitorService.registrarBloqueoWaf(empHeaderId, amenazaQuery, ip, "Payload malicioso bloqueado en query de " + path);
                escribirErrorJson(response, 403, amenazaQuery, "Solicitud bloqueada por el escudo WAF de MiERP (" + amenazaQuery + ").");
                return;
            }

            // 4. Inspección de Body + Integridad de Conexión
            String method = request.getMethod();
            if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)
                    || "PATCH".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method)) {

                // 4.1 Modo Búnker (Congelamiento total de escrituras ante incidente)
                if (empHeaderId != null && !path.startsWith("/api/boveda/modo-bunker") && !path.equals("/api/auth/login")) {
                    if (monitorService.estaEnModoBunker(empHeaderId)) {
                        monitorService.registrarAtaqueConexion(empHeaderId, "BUNKER_MODE_WRITE_BLOCKED", ip,
                                "Escritura bloqueada por Modo Búnker activo en " + method + " " + path);
                        escribirErrorJson(response, 423, "MODO_BUNKER_ACTIVO",
                                "MODO BÚNKER ACTIVO: Todas las modificaciones están congeladas por emergencia de seguridad.");
                        return;
                    }
                }

                // 4.2 Anti-Replay Nonce & Timestamp
                String nonce = request.getHeader("X-MiERP-Nonce");
                String tsHdr = request.getHeader("X-MiERP-Timestamp");
                if (tsHdr != null && !tsHdr.isBlank()) {
                    try {
                        long tsMs = Long.parseLong(tsHdr.trim());
                        if (Math.abs(System.currentTimeMillis() - tsMs) > 120_000L) {
                            monitorService.registrarAtaqueConexion(empHeaderId, "CONNECTION_STALE_REPLAY", ip,
                                    "Petición caducada (>120s) rechazada en " + path);
                            escribirErrorJson(response, 403, "CONNECTION_REPLAY_BLOCKED",
                                    "Escudo de Conexión: Petición expirada o reenviada (Anti-Replay).");
                            return;
                        }
                    } catch (NumberFormatException ex) {
                        escribirErrorJson(response, 400, "TIMESTAMP_INVALIDO", "Cabecera X-MiERP-Timestamp inválida.");
                        return;
                    }
                }
                if (nonce != null && !nonce.isBlank()) {
                    if (!monitorService.registrarYValidarNonceUnico(nonce.trim())) {
                        monitorService.registrarAtaqueConexion(empHeaderId, "CONNECTION_REPLAY_NONCE", ip,
                                "Reuso de Nonce detectado (Replay Attack) en " + path);
                        escribirErrorJson(response, 403, "CONNECTION_REPLAY_BLOCKED",
                                "Escudo de Conexión: Nonce ya utilizado (ataque de repetición bloqueado).");
                        return;
                    }
                }

                int maxAllowed = path.equals("/api/ia/ocr-imagen") ? MAX_OCR_IMAGE_BYTES : MAX_BODY_INSPECT_BYTES;
                if (request.getContentLengthLong() > maxAllowed) {
                    monitorService.registrarBloqueoWaf(empHeaderId, "WAF_PAYLOAD_TOO_LARGE", ip, "Payload excesivo bloqueado en " + path);
                    escribirErrorJson(response, 413, "PAYLOAD_EXCESIVO", "El tamaño de la solicitud supera el límite de seguridad permitido.");
                    return;
                }

                // Lectura estrictamente acotada (inmune a OOM por Transfer-Encoding: chunked)
                byte[] bodyBytes = leerBodyAcotado(request.getInputStream(), maxAllowed);
                if (bodyBytes == null) {
                    monitorService.registrarBloqueoWaf(empHeaderId, "WAF_CHUNKED_OVERFLOW_BLOCKED", ip,
                            "Stream chunked excedió el límite de bytes en " + path);
                    escribirErrorJson(response, 413, "PAYLOAD_EXCESIVO", "El flujo de datos excede el tamaño máximo permitido.");
                    return;
                }

                // 4.3 Verificación Criptográfica Anti-MITM del Body (X-MiERP-Body-Hash == SHA-256(rawBody))
                String expectedBodyHash = request.getHeader("X-MiERP-Body-Hash");
                if (expectedBodyHash != null && !expectedBodyHash.isBlank()) {
                    String actualHash = calcularSha256Bytes(bodyBytes);
                    boolean intacto = MessageDigest.isEqual(
                            expectedBodyHash.trim().toLowerCase().getBytes(StandardCharsets.UTF_8),
                            actualHash.getBytes(StandardCharsets.UTF_8)
                    );
                    if (!intacto) {
                        monitorService.registrarAtaqueConexion(empHeaderId, "CONNECTION_MITM_TAMPERING", ip,
                                "Integridad de conexión alterada en tránsito (SHA-256 body mismatch) en " + path);
                        escribirErrorJson(response, 403, "CONNECTION_TAMPERING_BLOCKED",
                                "ALERTA MITM: El contenido de la conexión fue alterado en tránsito y bloqueado automáticamente.");
                        return;
                    }
                }

                // Detección de binarios ejecutables (MZ / ELF) disfrazados en requests
                if (esBinarioEjecutable(bodyBytes)) {
                    monitorService.registrarBloqueoWaf(empHeaderId, "WAF_MALWARE_BINARY_BLOCKED", ip, "Archivo/firma ejecutable bloqueada en " + path);
                    escribirErrorJson(response, 403, "MALWARE_BLOCKED", "Contenido binario ejecutable rechazado por el escudo anti-virus.");
                    return;
                }

                // Inspección WAF de texto (salteando payload binario base64 masivo del endpoint ocr-imagen)
                if (!path.equals("/api/ia/ocr-imagen")) {
                    String bodyText = decodificarEscapesUnicode(new String(bodyBytes, StandardCharsets.UTF_8));
                    String amenazaBody = detectarAmenaza(bodyText);
                    if (amenazaBody != null) {
                        monitorService.registrarBloqueoWaf(empHeaderId, amenazaBody, ip, "Intento de ataque " + amenazaBody + " bloqueado en " + path);
                        escribirErrorJson(response, 403, amenazaBody, "Contenido malicioso detectado y bloqueado por el escudo WAF (" + amenazaBody + ").");
                        return;
                    }
                }

                filterChain.doFilter(new CachedBodyHttpServletRequest(request, bodyBytes), response);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private byte[] leerBodyAcotado(InputStream is, int maxBytes) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int read;
        while ((read = is.read(buffer)) != -1) {
            total += read;
            if (total > maxBytes) {
                return null;
            }
            baos.write(buffer, 0, read);
        }
        return baos.toByteArray();
    }

    private void aplicarCabecerasOwasp(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        response.setHeader("Permissions-Policy", "geolocation=(self), microphone=(), camera=(self), usb=(), payment=()");
        response.setHeader("Cross-Origin-Opener-Policy", "same-origin");
        response.setHeader("X-Permitted-Cross-Domain-Policies", "none");
        response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");

        String path = request.getRequestURI() != null ? request.getRequestURI() : "";
        if (path.startsWith("/api/")) {
            response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
            response.setHeader("Pragma", "no-cache");
        } else if (!path.startsWith("/swagger-ui") && !path.startsWith("/v3/api-docs")) {
            response.setHeader("Content-Security-Policy",
                    "default-src 'self'; " +
                    "script-src 'self' 'unsafe-inline'; " +
                    "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; " +
                    "font-src 'self' https://fonts.gstatic.com data:; " +
                    "img-src 'self' data: blob:; " +
                    "connect-src 'self'; " +
                    "frame-ancestors 'none'; " +
                    "object-src 'none'; " +
                    "base-uri 'self'; " +
                    "form-action 'self'");
        }
    }

    private String decodificarSeguro(String raw) {
        if (raw == null || raw.isBlank()) return "";
        try {
            return URLDecoder.decode(raw, StandardCharsets.UTF_8);
        } catch (Exception ex) {
            return raw;
        }
    }

    private String decodificarEscapesUnicode(String input) {
        if (input == null || !input.contains("\\u")) return input;
        Matcher m = UNICODE_ESCAPE_PATTERN.matcher(input);
        StringBuilder sb = new StringBuilder(input.length());
        while (m.find()) {
            char ch = (char) Integer.parseInt(m.group(1), 16);
            m.appendReplacement(sb, Matcher.quoteReplacement(String.valueOf(ch)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private String detectarAmenaza(String text) {
        if (text == null || text.isBlank()) return null;
        if (SQLI_PATTERN.matcher(text).find()) return "WAF_SQL_INJECTION_BLOCKED";
        if (XSS_SPYWARE_PATTERN.matcher(text).find()) return "WAF_XSS_SPYWARE_BLOCKED";
        if (MALWARE_CMD_PATTERN.matcher(text).find()) return "WAF_MALWARE_SCRIPT_BLOCKED";
        return null;
    }

    private boolean esBinarioEjecutable(byte[] bytes) {
        if (bytes.length < 4) return false;
        boolean isMz = bytes[0] == 0x4D && bytes[1] == 0x5A;
        boolean isElf = bytes[0] == 0x7F && bytes[1] == 0x45 && bytes[2] == 0x4C && bytes[3] == 0x46;
        return isMz || isElf;
    }

    private String calcularSha256Bytes(byte[] bytes) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(bytes));
        } catch (Exception ex) {
            return "";
        }
    }

    /**
     * Solo confía en X-Forwarded-For cuando la conexión proviene de un proxy interno/loopback confiable.
     */
    private String extraerIpClienteConfiable(HttpServletRequest request) {
        String remote = request.getRemoteAddr();
        if (remote != null && ("127.0.0.1".equals(remote) || "::1".equals(remote) || "0:0:0:0:0:0:0:1".equals(remote)
                || remote.startsWith("10.") || remote.startsWith("192.168."))) {
            String xff = request.getHeader("X-Forwarded-For");
            if (xff != null && !xff.isBlank()) {
                return xff.split(",")[0].trim();
            }
        }
        return remote != null ? remote : "unknown";
    }

    private Long parsearEmpresaHeader(String empHdr) {
        if (empHdr == null || empHdr.isBlank()) return null;
        try {
            return Long.parseLong(empHdr.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void escribirErrorJson(HttpServletResponse response, int status, String error, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json; charset=UTF-8");
        String safeMsg = message.replace("\"", "'");
        response.getWriter().write("{\"status\":" + status + ",\"error\":\"" + error + "\",\"message\":\"" + safeMsg + "\"}");
        response.getWriter().flush();
    }

    private static class CachedBodyHttpServletRequest extends HttpServletRequestWrapper {
        private final byte[] cachedBody;

        CachedBodyHttpServletRequest(HttpServletRequest request, byte[] cachedBody) {
            super(request);
            this.cachedBody = cachedBody;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream bais = new ByteArrayInputStream(cachedBody);
            return new ServletInputStream() {
                @Override public boolean isFinished() { return bais.available() == 0; }
                @Override public boolean isReady() { return true; }
                @Override public void setReadListener(ReadListener readListener) {}
                @Override public int read() { return bais.read(); }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
        }
    }
}
