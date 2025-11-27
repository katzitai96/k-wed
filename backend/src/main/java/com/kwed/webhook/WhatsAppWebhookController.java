package com.kwed.webhook;

import com.kwed.whatsapp.WhatsAppConfig;
import com.kwed.webhook.dto.WebhookPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks/whatsapp")
public class WhatsAppWebhookController {
    private static final Logger logger = LoggerFactory.getLogger(WhatsAppWebhookController.class);

    private final WhatsAppConfig whatsAppConfig;
    private final WebhookSignatureValidator signatureValidator;
    private final WhatsAppWebhookService webhookService;

    public WhatsAppWebhookController(
            WhatsAppConfig whatsAppConfig,
            WebhookSignatureValidator signatureValidator,
            WhatsAppWebhookService webhookService) {
        this.whatsAppConfig = whatsAppConfig;
        this.signatureValidator = signatureValidator;
        this.webhookService = webhookService;
    }

    @GetMapping
    public ResponseEntity<String> verifyWebhook(
            @RequestParam(name = "hub.mode", required = false) String mode,
            @RequestParam(name = "hub.verify_token", required = false) String token,
            @RequestParam(name = "hub.challenge", required = false) String challenge) {

        logger.info("Webhook verification request received");

        if (mode == null || token == null || challenge == null) {
            logger.warn("Missing required verification parameters");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing parameters");
        }

        if (!"subscribe".equals(mode)) {
            logger.warn("Invalid mode: {}", mode);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid mode");
        }

        if (!whatsAppConfig.getVerifyToken().equals(token)) {
            logger.warn("Invalid verify token");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid verify token");
        }

        logger.info("Webhook verified successfully");
        return ResponseEntity.ok(challenge);
    }

    @PostMapping
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "x-hub-signature-256", required = false) String signature) {

        logger.info("Webhook event received");

        if (!signatureValidator.validateSignature(payload, signature, whatsAppConfig.getVerifyToken())) {
            logger.error("Webhook signature validation failed");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signature");
        }

        try {
            WebhookPayload webhookPayload = parsePayload(payload);
            webhookService.processWebhookEvent(webhookPayload);
            return ResponseEntity.ok("EVENT_RECEIVED");
        } catch (Exception e) {
            logger.error("Error processing webhook: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing webhook");
        }
    }

    private WebhookPayload parsePayload(String payload) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(payload, WebhookPayload.class);
        } catch (Exception e) {
            logger.error("Failed to parse webhook payload: {}", e.getMessage(), e);
            throw new RuntimeException("Invalid webhook payload", e);
        }
    }
}

