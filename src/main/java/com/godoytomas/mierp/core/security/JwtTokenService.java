package com.godoytomas.mierp.core.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Servicio JWT estándar RFC 7519 (HMAC-SHA256) sin dependencias externas.
 * Embebe empresaId, roles y expiración directamente en los claims firmados.
 */
@Service
public class JwtTokenService {

    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    private final ObjectMapper objectMapper;
    private final String secret;
    private final long expirationSeconds;

    public JwtTokenService(ObjectMapper objectMapper,
                           @Value("${mierp.security.jwt-secret:MiERP-Enterprise-2026-SuperSecret-HMAC-SHA256-Key-ChangeInProd}") String secret,
                           @Value("${mierp.security.jwt-expiration-seconds:28800}") long expirationSeconds) {
        this.objectMapper = objectMapper;
        this.secret = secret;
        this.expirationSeconds = expirationSeconds;
    }

    public String generarToken(Usuario usuario, List<String> roles) {
        try {
            long now = Instant.now().getEpochSecond();
            Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", usuario.getEmail());
            payload.put("uid", usuario.getId());
            payload.put("name", usuario.getNombreCompleto());
            payload.put("empresaId", usuario.getEmpresa().getId());
            payload.put("roles", roles);
            payload.put("mfa", usuario.isMfaHabilitado());
            payload.put("iat", now);
            payload.put("exp", now + expirationSeconds);

            String headerB64 = URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(header));
            String payloadB64 = URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(payload));
            String firmaB64 = firmarHmacSha256(headerB64 + "." + payloadB64);

            return headerB64 + "." + payloadB64 + "." + firmaB64;
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo generar el token JWT.", ex);
        }
    }

    public Optional<Map<String, Object>> validarYExtraerClaims(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            String[] partes = token.split("\\.");
            if (partes.length != 3) {
                return Optional.empty();
            }

            String firmaEsperada = firmarHmacSha256(partes[0] + "." + partes[1]);
            boolean valida = MessageDigest.isEqual(
                    firmaEsperada.getBytes(StandardCharsets.UTF_8),
                    partes[2].getBytes(StandardCharsets.UTF_8)
            );
            if (!valida) {
                return Optional.empty();
            }

            byte[] payloadBytes = URL_DECODER.decode(partes[1]);
            Map<String, Object> claims = objectMapper.readValue(payloadBytes, new TypeReference<>() {});

            Number exp = (Number) claims.get("exp");
            if (exp == null || Instant.now().getEpochSecond() > exp.longValue()) {
                return Optional.empty();
            }
            return Optional.of(claims);
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private String firmarHmacSha256(String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return URL_ENCODER.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }
}
