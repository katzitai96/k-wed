package com.kwed.whatsapp;

import com.kwed.whatsapp.dto.InteractiveButton;
import com.kwed.whatsapp.dto.WhatsAppMessageRequest;
import com.kwed.whatsapp.dto.WhatsAppMessageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class WhatsAppServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private WhatsAppConfig whatsAppConfig;

    private WhatsAppService whatsAppService;

    @BeforeEach
    void setUp() {
        lenient().when(whatsAppConfig.getPhoneNumberId()).thenReturn("test-phone-id");
        lenient().when(whatsAppConfig.getAccessToken()).thenReturn("test-access-token");
        
        whatsAppService = new WhatsAppService(restTemplate, whatsAppConfig);
    }

    @Test
    void testSendInteractiveMessage_Success() {
        String phone = "+1234567890";
        String bodyText = "Please confirm your attendance:";
        List<InteractiveButton> buttons = List.of(
                new InteractiveButton("rsvp_yes", "Yes"),
                new InteractiveButton("rsvp_no", "No"),
                new InteractiveButton("rsvp_maybe", "Maybe")
        );

        WhatsAppMessageResponse mockResponse = new WhatsAppMessageResponse();
        WhatsAppMessageResponse.MessageInfo messageInfo = new WhatsAppMessageResponse.MessageInfo();
        messageInfo.setId("wamid.123456");
        mockResponse.setMessages(List.of(messageInfo));

        when(restTemplate.postForObject(
                anyString(),
                any(HttpEntity.class),
                eq(WhatsAppMessageResponse.class)
        )).thenReturn(mockResponse);

        WhatsAppMessageResponse response = whatsAppService.sendInteractiveMessage(phone, bodyText, buttons);

        assertNotNull(response);
        assertEquals("wamid.123456", response.getMessageId());

        ArgumentCaptor<HttpEntity> captor = ArgumentCaptor.forClass(HttpEntity.class);
        verify(restTemplate).postForObject(anyString(), captor.capture(), eq(WhatsAppMessageResponse.class));

        HttpEntity<WhatsAppMessageRequest> entity = captor.getValue();
        WhatsAppMessageRequest request = entity.getBody();

        assertNotNull(request);
        assertEquals(phone, request.getTo());
        assertEquals("interactive", request.getType());
        assertNotNull(request.getInteractive());
        assertEquals("button", request.getInteractive().getType());
        assertEquals(bodyText, request.getInteractive().getBody().getText());
        assertEquals(3, request.getInteractive().getAction().getButtons().size());
    }

    @Test
    void testSendTemplateMessage_Success() {
        String phone = "+1234567890";
        String templateName = "invitation_template";
        Map<String, String> params = Map.of("name", "John Doe");

        WhatsAppMessageResponse mockResponse = new WhatsAppMessageResponse();
        WhatsAppMessageResponse.MessageInfo messageInfo = new WhatsAppMessageResponse.MessageInfo();
        messageInfo.setId("wamid.654321");
        mockResponse.setMessages(List.of(messageInfo));

        when(restTemplate.postForObject(
                anyString(),
                any(HttpEntity.class),
                eq(WhatsAppMessageResponse.class)
        )).thenReturn(mockResponse);

        WhatsAppMessageResponse response = whatsAppService.sendTemplateMessage(phone, templateName, params);

        assertNotNull(response);
        assertEquals("wamid.654321", response.getMessageId());

        ArgumentCaptor<HttpEntity> captor = ArgumentCaptor.forClass(HttpEntity.class);
        verify(restTemplate).postForObject(anyString(), captor.capture(), eq(WhatsAppMessageResponse.class));

        HttpEntity<WhatsAppMessageRequest> entity = captor.getValue();
        WhatsAppMessageRequest request = entity.getBody();

        assertNotNull(request);
        assertEquals(phone, request.getTo());
        assertEquals("template", request.getType());
        assertNotNull(request.getTemplate());
        assertEquals(templateName, request.getTemplate().getName());
    }

    @Test
    void testCreateRsvpButtons() {
        // No mocks needed for this test
        WhatsAppService service = new WhatsAppService(restTemplate, whatsAppConfig);
        List<InteractiveButton> buttons = service.createRsvpButtons();

        assertNotNull(buttons);
        assertEquals(3, buttons.size());

        assertEquals("rsvp_yes", buttons.get(0).getReply().getId());
        assertEquals("Yes", buttons.get(0).getReply().getTitle());

        assertEquals("rsvp_no", buttons.get(1).getReply().getId());
        assertEquals("No", buttons.get(1).getReply().getTitle());

        assertEquals("rsvp_maybe", buttons.get(2).getReply().getId());
        assertEquals("Maybe", buttons.get(2).getReply().getTitle());
    }

    @Test
    void testSendInteractiveMessage_Failure() {
        String phone = "+1234567890";
        String bodyText = "Test message";
        List<InteractiveButton> buttons = whatsAppService.createRsvpButtons();

        when(restTemplate.postForObject(
                anyString(),
                any(HttpEntity.class),
                eq(WhatsAppMessageResponse.class)
        )).thenThrow(new RuntimeException("Network error"));

        assertThrows(RuntimeException.class, () -> {
            whatsAppService.sendInteractiveMessage(phone, bodyText, buttons);
        });
    }
}

