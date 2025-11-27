package com.kwed.whatsapp;

import com.kwed.whatsapp.dto.InteractiveButton;
import com.kwed.whatsapp.dto.WhatsAppMessageRequest;
import com.kwed.whatsapp.dto.WhatsAppMessageResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class WhatsAppService {
    private static final Logger logger = LoggerFactory.getLogger(WhatsAppService.class);
    private static final String WHATSAPP_API_BASE_URL = "https://graph.facebook.com/v18.0";

    private final RestTemplate restTemplate;
    private final WhatsAppConfig whatsAppConfig;

    public WhatsAppService(RestTemplate whatsAppRestTemplate, WhatsAppConfig whatsAppConfig) {
        this.restTemplate = whatsAppRestTemplate;
        this.whatsAppConfig = whatsAppConfig;
    }

    public WhatsAppMessageResponse sendInteractiveMessage(String phone, String bodyText, List<InteractiveButton> buttons) {
        String url = String.format("%s/%s/messages", WHATSAPP_API_BASE_URL, whatsAppConfig.getPhoneNumberId());

        WhatsAppMessageRequest request = new WhatsAppMessageRequest();
        request.setTo(phone);
        request.setType("interactive");

        WhatsAppMessageRequest.Interactive interactive = new WhatsAppMessageRequest.Interactive();
        interactive.setType("button");
        interactive.setBody(new WhatsAppMessageRequest.Body(bodyText));
        interactive.setAction(new WhatsAppMessageRequest.Action(buttons));

        request.setInteractive(interactive);

        return sendMessage(url, request);
    }

    public WhatsAppMessageResponse sendTemplateMessage(String phone, String templateName, Map<String, String> params) {
        String url = String.format("%s/%s/messages", WHATSAPP_API_BASE_URL, whatsAppConfig.getPhoneNumberId());

        WhatsAppMessageRequest request = new WhatsAppMessageRequest();
        request.setTo(phone);
        request.setType("template");

        WhatsAppMessageRequest.Template template = new WhatsAppMessageRequest.Template();
        template.setName(templateName);
        template.setLanguage(new WhatsAppMessageRequest.Language("en"));

        if (params != null && !params.isEmpty()) {
            List<WhatsAppMessageRequest.Component> components = new ArrayList<>();
            WhatsAppMessageRequest.Component component = new WhatsAppMessageRequest.Component();
            component.setType("body");

            List<WhatsAppMessageRequest.Parameter> parameters = new ArrayList<>();
            for (String value : params.values()) {
                parameters.add(new WhatsAppMessageRequest.Parameter("text", value));
            }
            component.setParameters(parameters);
            components.add(component);
            template.setComponents(components);
        }

        request.setTemplate(template);

        return sendMessage(url, request);
    }

    private WhatsAppMessageResponse sendMessage(String url, WhatsAppMessageRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(whatsAppConfig.getAccessToken());

            HttpEntity<WhatsAppMessageRequest> entity = new HttpEntity<>(request, headers);

            logger.info("Sending WhatsApp message to: {}", request.getTo());
            WhatsAppMessageResponse response = restTemplate.postForObject(url, entity, WhatsAppMessageResponse.class);
            logger.info("WhatsApp message sent successfully. Message ID: {}", response != null ? response.getMessageId() : "null");

            return response;
        } catch (RestClientException e) {
            logger.error("Failed to send WhatsApp message: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send WhatsApp message: " + e.getMessage(), e);
        }
    }

    public List<InteractiveButton> createRsvpButtons() {
        List<InteractiveButton> buttons = new ArrayList<>();
        buttons.add(new InteractiveButton("rsvp_yes", "Yes"));
        buttons.add(new InteractiveButton("rsvp_no", "No"));
        buttons.add(new InteractiveButton("rsvp_maybe", "Maybe"));
        return buttons;
    }
}

