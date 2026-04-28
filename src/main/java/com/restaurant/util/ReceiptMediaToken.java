package com.restaurant.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * HMAC token so receipt PNG URLs are not guessable from {@code orderId} alone.
 */
public final class ReceiptMediaToken {

    private ReceiptMediaToken() {
    }

    public static String sign(int orderId, String secret) {
        if (secret == null || secret.isBlank()) {
            return "";
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(String.valueOf(orderId).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception e) {
            return "";
        }
    }

    public static boolean valid(int orderId, String token, String secret) {
        if (token == null || token.isBlank() || secret == null || secret.isBlank()) {
            return false;
        }
        String expected = sign(orderId, secret);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                token.getBytes(StandardCharsets.UTF_8));
    }
}
