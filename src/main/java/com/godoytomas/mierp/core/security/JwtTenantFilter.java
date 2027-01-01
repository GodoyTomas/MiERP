package com.godoytomas.mierp.core.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Filtro Zero-Trust JWT + Tenant Binding + Anti-Session-Hijacking.
 * Rechaza tokens inválidos/expirados con 401 y NUNCA confía en X-Empresa-Id sin JWT válido.
 */
@Component
public class JwtTenantFilter extends OncePerRequestFilter {

    private final JwtTokenService jwtTokenService;
    private final SecurityThreatMonitorService threatMonitorService;

    public JwtTenantFilter(JwtTokenService jwtTokenService,
                           SecurityThreatMonitorService threatMonitorService) {
        this.jwtTokenService = jwtTokenService;
        this.threatMonitorService = threatMonitorService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String path = request.getRequestURI() != null ? request.getRequestURI() : "";
            // Permitir login, onboarding y verificadores públicos sin bloquear por un JWT viejo/expirado del navegador
            if (path.equals("/api/auth/login")
                    || path.equals("/api/empresas/onboarding")
                    || path.startsWith("/api/boveda/verificar-publico/")
                    || path.startsWith("/api/portal/publico/")
                    || path.startsWith("/api/seguimiento/publico/")
                    || path.startsWith("/api/seguimiento/chofer/")
                    || path.equals("/api/seguimiento/telemetria-gps")
                    || path.startsWith("/api/seguimiento/webhook-operador/")) {
                filterChain.doFilter(request, response);
                return;
            }

            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7).trim();
                Optional<Map<String, Object>> claimsOpt = jwtTokenService.validarYExtraerClaims(token);
                if (claimsOpt.isEmpty()) {
                    escribir401(response, "TOKEN_INVALIDO", "Tu sesión JWT es inválida o expiró. Iniciá sesión nuevamente.");
                    return;
                }

                Map<String, Object> claims = claimsOpt.get();
                Long empIdClaim = (claims.get("empresaId") instanceof Number n) ? n.longValue() : null;

                // Anti-Secuestro de Sesión (Session Hijacking): validar Device Fingerprint embebido en JWT
                Object fpClaim = claims.get("fp");
                if (fpClaim instanceof String fpEsperado && !fpEsperado.isBlank()) {
                    String ipCliente = extraerIpConfiable(request);
                    String fpActual = jwtTokenService.calcularDeviceFingerprint(request.getHeader("User-Agent"), ipCliente);
                    if (!fpEsperado.equals(fpActual)) {
                        threatMonitorService.registrarAtaqueConexion(empIdClaim, "SESSION_HIJACKING_BLOCKED",
                                ipCliente,
                                "Token JWT robado/reusado desde otro dispositivo o navegador (usuario: " + claims.get("sub") + ").");
                        escribir401(response, "SESSION_HIJACKING_BLOCKED",
                                "Sesión bloqueada: el token JWT no corresponde a este dispositivo/navegador.");
                        return;
                    }
                }

                // Validar que X-Empresa-Id (si se envió) coincida estrictamente con el JWT
                String empresaHeader = request.getHeader("X-Empresa-Id");
                if (empIdClaim != null && empresaHeader != null && !empresaHeader.isBlank()) {
                    try {
                        long headerId = Long.parseLong(empresaHeader.trim());
                        if (headerId != empIdClaim) {
                            threatMonitorService.registrarAtaqueConexion(empIdClaim, "TENANT_SPOOFING_BLOCKED",
                                    extraerIpConfiable(request),
                                    "Intento de operar sobre empresa #" + headerId + " usando JWT de empresa #" + empIdClaim);
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json; charset=UTF-8");
                            response.getWriter().write("{\"status\":403,\"error\":\"TENANT_MISMATCH\",\"message\":\"Acceso denegado: tu sesión pertenece a la empresa #" + empIdClaim + ".\"}");
                            response.getWriter().flush();
                            return;
                        }
                    } catch (NumberFormatException ignored) {}
                }

                // Validar Modo Búnker directamente contra el empresaId del JWT (impide bypass omitiendo X-Empresa-Id)
                String method = request.getMethod();
                boolean esEscritura = "POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)
                        || "PATCH".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method);
                if (esEscritura && empIdClaim != null
                        && !path.startsWith("/api/boveda/modo-bunker")
                        && !path.equals("/api/auth/login")
                        && threatMonitorService.estaEnModoBunker(empIdClaim)) {
                    threatMonitorService.registrarAtaqueConexion(empIdClaim, "BUNKER_MODE_JWT_WRITE_BLOCKED",
                            extraerIpConfiable(request),
                            "Escritura bloqueada por Modo Búnker (verificación JWT) en " + method + " " + path);
                    response.setStatus(423);
                    response.setContentType("application/json; charset=UTF-8");
                    response.getWriter().write("{\"status\":423,\"error\":\"MODO_BUNKER_ACTIVO\",\"message\":\"MODO BÚNKER ACTIVO: Todas las modificaciones están congeladas por emergencia de seguridad.\"}");
                    response.getWriter().flush();
                    return;
                }

                establecerContextoDesdeClaims(claims);
            }

            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private void establecerContextoDesdeClaims(Map<String, Object> claims) {
        String email = String.valueOf(claims.getOrDefault("sub", "SISTEMA"));
        Object empObj = claims.get("empresaId");
        if (empObj instanceof Number num) {
            TenantContext.setEmpresaId(num.longValue());
        }
        TenantContext.setUsuarioActual(email);

        Set<String> rolesSet = new LinkedHashSet<>();
        List<SimpleGrantedAuthority> authorities = List.of();
        Object rolesObj = claims.get("roles");
        if (rolesObj instanceof Collection<?> rawRoles) {
            for (Object r : rawRoles) {
                rolesSet.add(String.valueOf(r).toUpperCase());
            }
            authorities = rolesSet.stream()
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                    .toList();
        }
        TenantContext.setRoles(rolesSet);

        Set<String> modsSet = new LinkedHashSet<>();
        Object modsObj = claims.get("mods");
        if (modsObj instanceof Collection<?> rawMods) {
            for (Object m : rawMods) {
                modsSet.add(String.valueOf(m));
            }
        }
        TenantContext.setModulosPermitidos(modsSet);

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(email, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private String extraerIpConfiable(HttpServletRequest request) {
        String remote = request.getRemoteAddr();
        if (esProxyLocal(remote)) {
            String xff = request.getHeader("X-Forwarded-For");
            if (xff != null && !xff.isBlank()) {
                return xff.split(",")[0].trim();
            }
        }
        return remote != null ? remote : "local";
    }

    private boolean esProxyLocal(String ip) {
        if (ip == null) return false;
        return "127.0.0.1".equals(ip) || "::1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip)
                || ip.startsWith("10.") || ip.startsWith("192.168.");
    }

    private void escribir401(HttpServletResponse response, String error, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json; charset=UTF-8");
        response.getWriter().write("{\"status\":401,\"error\":\"" + error + "\",\"message\":\"" + msg.replace("\"", "'") + "\"}");
        response.getWriter().flush();
    }
}
