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
import java.util.List;
import java.util.Map;

@Component
public class JwtTenantFilter extends OncePerRequestFilter {

    private final JwtTokenService jwtTokenService;

    public JwtTenantFilter(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7).trim();
                jwtTokenService.validarYExtraerClaims(token).ifPresent(this::establecerContextoDesdeClaims);
            }

            if (TenantContext.getEmpresaId() == null) {
                String empresaHeader = request.getHeader("X-Empresa-Id");
                if (empresaHeader != null && !empresaHeader.isBlank()) {
                    try {
                        TenantContext.setEmpresaId(Long.parseLong(empresaHeader.trim()));
                    } catch (NumberFormatException ignored) {
                        // La validación explícita la realiza ValidadorModuloAspect o el Controller
                    }
                }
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

        List<SimpleGrantedAuthority> authorities = List.of();
        Object rolesObj = claims.get("roles");
        if (rolesObj instanceof Collection<?> rawRoles) {
            authorities = rawRoles.stream()
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                    .toList();
        }

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(email, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
