package com.godoytomas.mierp.core.security;

import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;

/**
 * Implementación RFC 6238 (TOTP 6 dígitos / 30 segundos) compatible con Google Authenticator y Authy.
 */
@Service
public class TotpMfaService {

    private static final String BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int TIME_STEP_SECONDS = 30;

    public String generarSecretoBase32() {
        byte[] bytes = new byte[20];
        RANDOM.nextBytes(bytes);
        return encodeBase32(bytes);
    }

    public String construirOtpAuthUri(String issuer, String email, String secretBase32) {
        String encIssuer = URLEncoder.encode(issuer, StandardCharsets.UTF_8);
        String encEmail = URLEncoder.encode(email, StandardCharsets.UTF_8);
        return "otpauth://totp/" + encIssuer + ":" + encEmail +
                "?secret=" + secretBase32 +
                "&issuer=" + encIssuer +
                "&algorithm=SHA1&digits=6&period=30";
    }

    public String generarCodigoActual(String secretBase32) {
        long step = Instant.now().getEpochSecond() / TIME_STEP_SECONDS;
        return generarCodigoParaPaso(secretBase32, step);
    }

    public boolean verificarCodigo(String secretBase32, String codigoIngresado) {
        if (secretBase32 == null || secretBase32.isBlank() || codigoIngresado == null) {
            return false;
        }
        String limpio = codigoIngresado.replaceAll("\\s+", "");
        if (!limpio.matches("\\d{6}")) {
            return false;
        }
        long stepActual = Instant.now().getEpochSecond() / TIME_STEP_SECONDS;
        // Tolerancia de ±1 ventana de 30s por desfase de reloj
        for (long delta = -1; delta <= 1; delta++) {
            if (generarCodigoParaPaso(secretBase32, stepActual + delta).equals(limpio)) {
                return true;
            }
        }
        return false;
    }

    private String generarCodigoParaPaso(String secretBase32, long step) {
        try {
            byte[] key = decodeBase32(secretBase32);
            byte[] data = ByteBuffer.allocate(8).putLong(step).array();

            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(data);

            int offset = hash[hash.length - 1] & 0x0F;
            int binary = ((hash[offset] & 0x7F) << 24)
                    | ((hash[offset + 1] & 0xFF) << 16)
                    | ((hash[offset + 2] & 0xFF) << 8)
                    | (hash[offset + 3] & 0xFF);

            int otp = binary % 1_000_000;
            return String.format("%06d", otp);
        } catch (Exception ex) {
            throw new IllegalStateException("Error calculando código TOTP.", ex);
        }
    }

    private String encodeBase32(byte[] data) {
        StringBuilder sb = new StringBuilder((data.length * 8 + 4) / 5);
        int buffer = 0;
        int bitsLeft = 0;
        for (byte b : data) {
            buffer = (buffer << 8) | (b & 0xFF);
            bitsLeft += 8;
            while (bitsLeft >= 5) {
                sb.append(BASE32_ALPHABET.charAt((buffer >> (bitsLeft - 5)) & 0x1F));
                bitsLeft -= 5;
            }
        }
        if (bitsLeft > 0) {
            sb.append(BASE32_ALPHABET.charAt((buffer << (5 - bitsLeft)) & 0x1F));
        }
        return sb.toString();
    }

    private byte[] decodeBase32(String base32) {
        String normalized = base32.toUpperCase().replaceAll("[^A-Z2-7]", "");
        byte[] out = new byte[(normalized.length() * 5) / 8];
        int buffer = 0;
        int bitsLeft = 0;
        int idx = 0;
        for (int i = 0; i < normalized.length(); i++) {
            int val = BASE32_ALPHABET.indexOf(normalized.charAt(i));
            if (val < 0) continue;
            buffer = (buffer << 5) | val;
            bitsLeft += 5;
            if (bitsLeft >= 8) {
                out[idx++] = (byte) ((buffer >> (bitsLeft - 8)) & 0xFF);
                bitsLeft -= 8;
            }
        }
        return out;
    }
}
