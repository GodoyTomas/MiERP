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
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Escudo Perimetral WAF + Anti-Malware + Anti-Espía + Rate Limiting + Cabeceras OWASP.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityShieldFilter extends OncePerRequestFilter {

    private static final int MAX_BODY_INSPECT_BYTES = 256 * 1024; // 256 KB máx por request JSON

    // Patrones de ataques conocidos (ajustados para no bloquear textos fiscales/españoles legítimos)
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
        String ip = extraerIpCliente(request);

        // 1. Inspección de Path Traversal en cualquier ruta
        String query = request.getQueryString() != null ? request.getQueryString() : "";
        if (PATH_TRAVERSAL_PATTERN.matcher(path).find() || PATH_TRAVERSAL_PATTERN.matcher(query).find()) {
            monitorService.registrarBloqueoWaf("WAF_PATH_TRAVERSAL", ip, "Intento de Path Traversal bloqueado en: " + path);
            escribirErrorJson(response, 403, "WAF_BLOQUEADO", "Solicitud bloqueada por escudo de seguridad (Path Traversal).");
            return;
        }

        // Aplicar Rate Limit y WAF de payload sobre endpoints de API
        if (path.startsWith("/api/")) {
            // 2. Rate Limit Anti-DDoS / Scraping
            if (!monitorService.permitirRequestIp(ip)) {
                escribirErrorJson(response, 429, "RATE_LIMIT_EXCEEDED", "Demasiadas peticiones desde tu IP. Intentá nuevamente en unos segundos.");
                return;
            }

            // 3. Inspección de Query String (SQLi / XSS / Malware)
            String amenazaQuery = detectarAmenaza(query);
            if (amenazaQuery != null) {
                monitorService.registrarBloqueoWaf(amenazaQuery, ip, "Payload malicioso bloqueado en query de " + path);
                escribirErrorJson(response, 403, amenazaQuery, "Solicitud bloqueada por el escudo WAF de MiERP (" + amenazaQuery + ").");
                return;
            }

            // 4. Inspección de Body en POST / PUT / PATCH
            String method = request.getMethod();
            if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method)) {
                if (request.getContentLengthLong() > MAX_BODY_INSPECT_BYTES) {
                    monitorService.registrarBloqueoWaf("WAF_PAYLOAD_TOO_LARGE", ip, "Payload excesivo bloqueado (>256KB) en " + path);
                    escribirErrorJson(response, 413, "PAYLOAD_EXCESIVO", "El tamaño de la solicitud supera el límite de seguridad permitido.");
                    return;
                }

                byte[] bodyBytes = request.getInputStream().readAllBytes();
                if (bodyBytes.length > MAX_BODY_INSPECT_BYTES) {
                    monitorService.registrarBloqueoWaf("WAF_PAYLOAD_TOO_LARGE", ip, "Payload excesivo bloqueado (>256KB) en " + path);
                    escribirErrorJson(response, 413, "PAYLOAD_EXCESIVO", "El tamaño de la solicitud supera el límite de seguridad permitido.");
                    return;
                }

                // Detección de binarios ejecutables (MZ / ELF / Mach-O) disfrazados en requests JSON
                if (esBinarioEjecutable(bodyBytes)) {
                    monitorService.registrarBloqueoWaf("WAF_MALWARE_BINARY_BLOCKED", ip, "Archivo/firma ejecutable bloqueada en " + path);
                    escribirErrorJson(response, 403, "MALWARE_BLOCKED", "Contenido binario ejecutable rechazado por el escudo anti-virus.");
                    return;
                }

                String bodyText = new String(bodyBytes, StandardCharsets.UTF_8);
                String amenazaBody = detectarAmenaza(bodyText);
                if (amenazaBody != null) {
                    monitorService.registrarBloqueoWaf(amenazaBody, ip, "Intento de ataque " + amenazaBody + " bloqueado en " + path);
                    escribirErrorJson(response, 403, amenazaBody, "Contenido malicioso detectado y bloqueado por el escudo WAF (" + amenazaBody + ").");
                    return;
                }

                filterChain.doFilter(new CachedBodyHttpServletRequest(request, bodyBytes), response);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void aplicarCabecerasOwasp(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        response.setHeader("Permissions-Policy", "geolocation=(), microphone=(), camera=(), usb=(), payment=()");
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
                    "img-src 'self' data:; " +
                    "connect-src 'self'; " +
                    "frame-ancestors 'none'; " +
                    "object-src 'none'; " +
                    "base-uri 'self'; " +
                    "form-action 'self'");
        }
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
        // Windows PE/EXE ('M','Z') o Linux ELF (0x7F,'E','L','F')
        boolean isMz = bytes[0] == 0x4D && bytes[1] == 0x5A;
        boolean isElf = bytes[0] == 0x7F && bytes[1] == 0x45 && bytes[2] == 0x4C && bytes[3] == 0x46;
        return isMz || isElf;
    }

    private String extraerIpCliente(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void escribirErrorJson(HttpServletResponse response, int status, String error, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json; charset=UTF-8");
        String safeMsg = message.replace("\"", "'");
        response.getWriter().write("{\"status\":" + status + ",\"error\":\"" + error + "\",\"message\":\"" + safeMsg + "\"}");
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
