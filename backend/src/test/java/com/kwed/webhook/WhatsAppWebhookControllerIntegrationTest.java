package com.kwed.webhook;

import com.kwed.whatsapp.WhatsAppConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class WhatsAppWebhookControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WhatsAppConfig whatsAppConfig;

    @MockBean
    private WhatsAppWebhookService webhookService;

    @BeforeEach
    void setUp() {
        // Mock webhook service to avoid database operations
        doNothing().when(webhookService).processWebhookEvent(any());
    }

    @Test
    void testWebhookVerification_Success() throws Exception {
        mockMvc.perform(get("/api/webhooks/whatsapp")
                        .param("hub.mode", "subscribe")
                        .param("hub.verify_token", "test-verify-token")
                        .param("hub.challenge", "challenge123"))
                .andExpect(status().isOk())
                .andExpect(content().string("challenge123"));
    }

    @Test
    void testWebhookVerification_InvalidToken() throws Exception {
        mockMvc.perform(get("/api/webhooks/whatsapp")
                        .param("hub.mode", "subscribe")
                        .param("hub.verify_token", "wrong-token")
                        .param("hub.challenge", "challenge123"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testWebhookVerification_MissingParameters() throws Exception {
        mockMvc.perform(get("/api/webhooks/whatsapp")
                        .param("hub.mode", "subscribe"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testWebhookEvent_ValidSignature_ButtonReply() throws Exception {
        String payload = "{\n" +
                "  \"object\": \"whatsapp_business_account\",\n" +
                "  \"entry\": [{\n" +
                "    \"id\": \"WHATSAPP_BUSINESS_ACCOUNT_ID\",\n" +
                "    \"changes\": [{\n" +
                "      \"value\": {\n" +
                "        \"messaging_product\": \"whatsapp\",\n" +
                "        \"metadata\": {\n" +
                "          \"display_phone_number\": \"15551234567\",\n" +
                "          \"phone_number_id\": \"PHONE_NUMBER_ID\"\n" +
                "        },\n" +
                "        \"contacts\": [{\n" +
                "          \"profile\": {\n" +
                "            \"name\": \"John Doe\"\n" +
                "          },\n" +
                "          \"wa_id\": \"1234567890\"\n" +
                "        }],\n" +
                "        \"messages\": [{\n" +
                "          \"from\": \"+1234567890\",\n" +
                "          \"id\": \"wamid.ID\",\n" +
                "          \"timestamp\": \"1234567890\",\n" +
                "          \"type\": \"interactive\",\n" +
                "          \"interactive\": {\n" +
                "            \"type\": \"button_reply\",\n" +
                "            \"button_reply\": {\n" +
                "              \"id\": \"rsvp_yes\",\n" +
                "              \"title\": \"Yes\"\n" +
                "            }\n" +
                "          }\n" +
                "        }]\n" +
                "      },\n" +
                "      \"field\": \"messages\"\n" +
                "    }]\n" +
                "  }]\n" +
                "}";

        String signature = "sha256=" + computeHmacSha256(payload, whatsAppConfig.getVerifyToken());

        mockMvc.perform(post("/api/webhooks/whatsapp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("x-hub-signature-256", signature)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(content().string("EVENT_RECEIVED"));
        
        verify(webhookService).processWebhookEvent(any());
    }

    @Test
    void testWebhookEvent_InvalidSignature() throws Exception {
        String payload = "{\n" +
                "  \"object\": \"whatsapp_business_account\",\n" +
                "  \"entry\": []\n" +
                "}";

        mockMvc.perform(post("/api/webhooks/whatsapp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("x-hub-signature-256", "sha256=invalid")
                        .content(payload))
                .andExpect(status().isUnauthorized());
        
        verify(webhookService, never()).processWebhookEvent(any());
    }

    @Test
    void testWebhookEvent_TextReply() throws Exception {
        String payload = "{\n" +
                "  \"object\": \"whatsapp_business_account\",\n" +
                "  \"entry\": [{\n" +
                "    \"id\": \"WHATSAPP_BUSINESS_ACCOUNT_ID\",\n" +
                "    \"changes\": [{\n" +
                "      \"value\": {\n" +
                "        \"messaging_product\": \"whatsapp\",\n" +
                "        \"metadata\": {\n" +
                "          \"display_phone_number\": \"15551234567\",\n" +
                "          \"phone_number_id\": \"PHONE_NUMBER_ID\"\n" +
                "        },\n" +
                "        \"contacts\": [{\n" +
                "          \"profile\": {\n" +
                "            \"name\": \"John Doe\"\n" +
                "          },\n" +
                "          \"wa_id\": \"1234567890\"\n" +
                "        }],\n" +
                "        \"messages\": [{\n" +
                "          \"from\": \"+1234567890\",\n" +
                "          \"id\": \"wamid.ID\",\n" +
                "          \"timestamp\": \"1234567890\",\n" +
                "          \"type\": \"text\",\n" +
                "          \"text\": {\n" +
                "            \"body\": \"yes\"\n" +
                "          }\n" +
                "        }]\n" +
                "      },\n" +
                "      \"field\": \"messages\"\n" +
                "    }]\n" +
                "  }]\n" +
                "}";

        String signature = "sha256=" + computeHmacSha256(payload, whatsAppConfig.getVerifyToken());

        mockMvc.perform(post("/api/webhooks/whatsapp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("x-hub-signature-256", signature)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(content().string("EVENT_RECEIVED"));
        
        verify(webhookService).processWebhookEvent(any());
    }

    private String computeHmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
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

