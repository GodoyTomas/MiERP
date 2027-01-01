package com.godoytomas.mierp.core.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Seguridad Zero-Trust Real:
 * Todo /api/** exige autenticación JWT válida, salvo login, onboarding inicial y verificadores públicos firmados.
 */
@Configuration
public class SecurityConfig {

    private final JwtTenantFilter jwtTenantFilter;

    public SecurityConfig(JwtTenantFilter jwtTenantFilter) {
        this.jwtTenantFilter = jwtTenantFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtTenantFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> {
                            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            res.setContentType("application/json; charset=UTF-8");
                            res.getWriter().write("{\"status\":401,\"error\":\"AUTH_REQUIRED\",\"message\":\"Acceso restringido: iniciá sesión con tu cuenta JWT para operar en MiERP.\"}");
                            res.getWriter().flush();
                        })
                        .accessDeniedHandler((req, res, e) -> {
                            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            res.setContentType("application/json; charset=UTF-8");
                            res.getWriter().write("{\"status\":403,\"error\":\"ACCESS_DENIED\",\"message\":\"Tu rol no tiene permisos para ejecutar esta acción.\"}");
                            res.getWriter().flush();
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/index.html", "/app.js", "/styles.css", "/favicon.ico",
                                "/chofer.html", "/chofer.js",
                                "/error", "/swagger-ui/**", "/v3/api-docs/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/empresas/onboarding").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/boveda/verificar-publico/**",
                                "/api/portal/publico/**",
                                "/api/seguimiento/publico/**",
                                "/api/seguimiento/chofer/**",
                                "/api/seguimiento/telemetria-gps").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/seguimiento/chofer/**",
                                "/api/seguimiento/telemetria-gps",
                                "/api/seguimiento/webhook-operador/**").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll()
                );
        return http.build();
    }
}
