package com.kwed.webhook;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WebhookSignatureValidatorTest {

    private WebhookSignatureValidator validator;

    @BeforeEach
    void setUp() {
        validator = new WebhookSignatureValidator();
    }

    @Test
    void testValidateSignature_ValidSignature() {
        String payload = "{\"test\":\"data\"}";
        String secret = "test-secret";
        String expectedSignature = computeExpectedSignature(payload, secret);
        String signature = "sha256=" + expectedSignature;

        boolean result = validator.validateSignature(payload, signature, secret);

        assertTrue(result);
    }

    @Test
    void testValidateSignature_InvalidSignature() {
        String payload = "{\"test\":\"data\"}";
        String secret = "test-secret";
        String signature = "sha256=invalidsignature";

        boolean result = validator.validateSignature(payload, signature, secret);

        assertFalse(result);
    }

    @Test
    void testValidateSignature_MissingSignature() {
        String payload = "{\"test\":\"data\"}";
        String secret = "test-secret";

        boolean result = validator.validateSignature(payload, null, secret);

        assertFalse(result);
    }

    @Test
    void testValidateSignature_EmptySignature() {
        String payload = "{\"test\":\"data\"}";
        String secret = "test-secret";

        boolean result = validator.validateSignature(payload, "", secret);

        assertFalse(result);
    }

    @Test
    void testValidateSignature_InvalidFormat() {
        String payload = "{\"test\":\"data\"}";
        String secret = "test-secret";
        String signature = "invalidsignature";

        boolean result = validator.validateSignature(payload, signature, secret);

        assertFalse(result);
    }

    @Test
    void testValidateSignature_DifferentPayload() {
        String payload1 = "{\"test\":\"data1\"}";
        String payload2 = "{\"test\":\"data2\"}";
        String secret = "test-secret";
        String expectedSignature = computeExpectedSignature(payload1, secret);
        String signature = "sha256=" + expectedSignature;

        boolean result = validator.validateSignature(payload2, signature, secret);

        assertFalse(result);
    }

    @Test
    void testValidateSignature_DifferentSecret() {
        String payload = "{\"test\":\"data\"}";
        String secret1 = "test-secret1";
        String secret2 = "test-secret2";
        String expectedSignature = computeExpectedSignature(payload, secret1);
        String signature = "sha256=" + expectedSignature;

        boolean result = validator.validateSignature(payload, signature, secret2);

        assertFalse(result);
    }

    private String computeExpectedSignature(String data, String secret) {
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            javax.crypto.spec.SecretKeySpec secretKeySpec = 
                new javax.crypto.spec.SecretKeySpec(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error computing HMAC", e);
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

