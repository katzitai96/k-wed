package com.kwed.webhook;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@Component
public class WebhookSignatureValidator {
    private static final Logger logger = LoggerFactory.getLogger(WebhookSignatureValidator.class);
    private static final String HMAC_SHA256 = "HmacSHA256";

    public boolean validateSignature(String payload, String signature, String secret) {
        if (signature == null || signature.isEmpty()) {
            logger.warn("Missing signature header");
            return false;
        }

        if (!signature.startsWith("sha256=")) {
            logger.warn("Invalid signature format");
            return false;
        }

        String expectedSignature = signature.substring(7);
        String computedSignature = computeHmacSha256(payload, secret);

        if (computedSignature == null) {
            logger.error("Failed to compute HMAC signature");
            return false;
        }

        boolean isValid = computedSignature.equals(expectedSignature);
        if (!isValid) {
            logger.warn("Signature validation failed");
        }
        return isValid;
    }

    private String computeHmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            logger.error("Error computing HMAC-SHA256: {}", e.getMessage(), e);
            return null;
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
}

