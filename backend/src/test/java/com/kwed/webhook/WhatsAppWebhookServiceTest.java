package com.kwed.webhook;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kwed.event.Event;
import com.kwed.event.EventService;
import com.kwed.guest.Guest;
import com.kwed.guest.GuestRepositoryImpl;
import com.kwed.guest.GuestService;
import com.kwed.message.SentMessage;
import com.kwed.message.SentMessageRepositoryImpl;
import com.kwed.message.WebhookLogRepositoryImpl;
import com.kwed.webhook.dto.WebhookPayload;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WhatsAppWebhookServiceTest {

    @Mock
    private GuestRepositoryImpl guestRepository;

    @Mock
    private GuestService guestService;

    @Mock
    private SentMessageRepositoryImpl sentMessageRepository;

    @Mock
    private WebhookLogRepositoryImpl webhookLogRepository;

    @Mock
    private EventService eventService;

    @Mock
    private ObjectMapper objectMapper;

    private WhatsAppWebhookService webhookService;

    private Event testEvent;
    private Guest testGuest;

    @BeforeEach
    void setUp() {
        webhookService = new WhatsAppWebhookService(
                guestRepository,
                guestService,
                sentMessageRepository,
                webhookLogRepository,
                eventService,
                objectMapper
        );

        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setName("Test Event");

        testGuest = new Guest();
        testGuest.setId(1L);
        testGuest.setName("John Doe");
        testGuest.setPhone("+1234567890");
        testGuest.setStatus("PENDING");
    }

    @Test
    void testProcessWebhookEvent_ButtonReplyYes() throws Exception {
        WebhookPayload payload = createButtonReplyPayload("rsvp_yes", "+1234567890");

        when(eventService.getAllEvents()).thenReturn(List.of(testEvent));
        when(guestRepository.findByPhone("+1234567890", testEvent.getId())).thenReturn(Optional.of(testGuest));
        when(guestRepository.findById(testGuest.getId(), testEvent.getId())).thenReturn(Optional.of(testGuest));
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        when(webhookLogRepository.save(any(), eq(1L))).thenAnswer(invocation -> invocation.getArgument(0));

        webhookService.processWebhookEvent(payload);

        verify(guestService).updateGuestStatusByPhone(1L, "+1234567890", "CONFIRMED");
        verify(webhookLogRepository).save(any(), eq(1L));
    }

    @Test
    void testProcessWebhookEvent_ButtonReplyNo() throws Exception {
        WebhookPayload payload = createButtonReplyPayload("rsvp_no", "+1234567890");

        when(eventService.getAllEvents()).thenReturn(List.of(testEvent));
        when(guestRepository.findByPhone("+1234567890", testEvent.getId())).thenReturn(Optional.of(testGuest));
        when(guestRepository.findById(testGuest.getId(), testEvent.getId())).thenReturn(Optional.of(testGuest));
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        when(webhookLogRepository.save(any(), eq(1L))).thenAnswer(invocation -> invocation.getArgument(0));

        webhookService.processWebhookEvent(payload);

        verify(guestService).updateGuestStatusByPhone(1L, "+1234567890", "DECLINED");
        verify(webhookLogRepository).save(any(), eq(1L));
    }

    @Test
    void testProcessWebhookEvent_ButtonReplyMaybe() throws Exception {
        WebhookPayload payload = createButtonReplyPayload("rsvp_maybe", "+1234567890");

        when(eventService.getAllEvents()).thenReturn(List.of(testEvent));
        when(guestRepository.findByPhone("+1234567890", testEvent.getId())).thenReturn(Optional.of(testGuest));
        when(guestRepository.findById(testGuest.getId(), testEvent.getId())).thenReturn(Optional.of(testGuest));
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        when(webhookLogRepository.save(any(), eq(1L))).thenAnswer(invocation -> invocation.getArgument(0));

        webhookService.processWebhookEvent(payload);

        verify(guestService).updateGuestStatusByPhone(1L, "+1234567890", "MAYBE");
        verify(webhookLogRepository).save(any(), eq(1L));
    }

    @Test
    void testProcessWebhookEvent_TextReplyYes() throws Exception {
        WebhookPayload payload = createTextReplyPayload("yes", "+1234567890");

        when(eventService.getAllEvents()).thenReturn(List.of(testEvent));
        when(guestRepository.findByPhone("+1234567890", testEvent.getId())).thenReturn(Optional.of(testGuest));
        when(guestRepository.findById(testGuest.getId(), testEvent.getId())).thenReturn(Optional.of(testGuest));
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        when(webhookLogRepository.save(any(), eq(1L))).thenAnswer(invocation -> invocation.getArgument(0));

        webhookService.processWebhookEvent(payload);

        verify(guestService).updateGuestStatusByPhone(1L, "+1234567890", "CONFIRMED");
        verify(webhookLogRepository).save(any(), eq(1L));
    }

    @Test
    void testProcessWebhookEvent_TextReplyNo() throws Exception {
        WebhookPayload payload = createTextReplyPayload("no", "+1234567890");

        when(eventService.getAllEvents()).thenReturn(List.of(testEvent));
        when(guestRepository.findByPhone("+1234567890", testEvent.getId())).thenReturn(Optional.of(testGuest));
        when(guestRepository.findById(testGuest.getId(), testEvent.getId())).thenReturn(Optional.of(testGuest));
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        when(webhookLogRepository.save(any(), eq(1L))).thenAnswer(invocation -> invocation.getArgument(0));

        webhookService.processWebhookEvent(payload);

        verify(guestService).updateGuestStatusByPhone(1L, "+1234567890", "DECLINED");
        verify(webhookLogRepository).save(any(), eq(1L));
    }

    @Test
    void testProcessWebhookEvent_GuestNotFound() {
        WebhookPayload payload = createButtonReplyPayload("rsvp_yes", "+9999999999");

        when(eventService.getAllEvents()).thenReturn(List.of(testEvent));
        when(guestRepository.findByPhone("+9999999999", testEvent.getId())).thenReturn(Optional.empty());

        webhookService.processWebhookEvent(payload);

        verify(guestService, never()).updateGuestStatusByPhone(anyLong(), anyString(), anyString());
        verify(webhookLogRepository, never()).save(any(), anyLong());
    }

    @Test
    void testProcessWebhookEvent_StatusUpdate() throws Exception {
        WebhookPayload payload = createStatusUpdatePayload("wamid.123", "delivered");

        SentMessage sentMessage = new SentMessage();
        sentMessage.setId(1L);
        sentMessage.setGuestId(testGuest.getId());
        sentMessage.setStatus("pending");
        sentMessage.setProviderMessageId("wamid.123");

        when(eventService.getAllEvents()).thenReturn(List.of(testEvent));
        when(sentMessageRepository.findByProviderMessageId("wamid.123", testEvent.getId())).thenReturn(Optional.of(sentMessage));
        when(sentMessageRepository.findById(sentMessage.getId(), testEvent.getId())).thenReturn(Optional.of(sentMessage));
        when(sentMessageRepository.save(any(SentMessage.class), eq(1L))).thenAnswer(invocation -> invocation.getArgument(0));
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        when(webhookLogRepository.save(any(), eq(1L))).thenAnswer(invocation -> invocation.getArgument(0));

        webhookService.processWebhookEvent(payload);

        ArgumentCaptor<SentMessage> captor = ArgumentCaptor.forClass(SentMessage.class);
        verify(sentMessageRepository).save(captor.capture(), eq(1L));
        assertEquals("delivered", captor.getValue().getStatus());
        verify(webhookLogRepository).save(any(), eq(1L));
    }

    @Test
    void testProcessWebhookEvent_EmptyPayload() {
        WebhookPayload payload = new WebhookPayload();
        payload.setEntry(List.of());

        webhookService.processWebhookEvent(payload);

        verify(guestService, never()).updateGuestStatusByPhone(anyLong(), anyString(), anyString());
    }

    private WebhookPayload createButtonReplyPayload(String buttonId, String phone) {
        WebhookPayload payload = new WebhookPayload();
        payload.setObject("whatsapp_business_account");

        WebhookPayload.Entry entry = new WebhookPayload.Entry();
        entry.setId("entry-id");

        WebhookPayload.Change change = new WebhookPayload.Change();
        change.setField("messages");

        WebhookPayload.Value value = new WebhookPayload.Value();
        value.setMessagingProduct("whatsapp");

        WebhookPayload.Message message = new WebhookPayload.Message();
        message.setId("msg-id");
        message.setFrom(phone);
        message.setType("interactive");

        WebhookPayload.Interactive interactive = new WebhookPayload.Interactive();
        interactive.setType("button_reply");

        WebhookPayload.ButtonReply buttonReply = new WebhookPayload.ButtonReply();
        buttonReply.setId(buttonId);
        buttonReply.setTitle("Test");

        interactive.setButtonReply(buttonReply);
        message.setInteractive(interactive);

        value.setMessages(List.of(message));
        change.setValue(value);
        entry.setChanges(List.of(change));
        payload.setEntry(List.of(entry));

        return payload;
    }

    private WebhookPayload createTextReplyPayload(String text, String phone) {
        WebhookPayload payload = new WebhookPayload();
        payload.setObject("whatsapp_business_account");

        WebhookPayload.Entry entry = new WebhookPayload.Entry();
        entry.setId("entry-id");

        WebhookPayload.Change change = new WebhookPayload.Change();
        change.setField("messages");

        WebhookPayload.Value value = new WebhookPayload.Value();
        value.setMessagingProduct("whatsapp");

        WebhookPayload.Message message = new WebhookPayload.Message();
        message.setId("msg-id");
        message.setFrom(phone);
        message.setType("text");

        WebhookPayload.Text textObj = new WebhookPayload.Text();
        textObj.setBody(text);
        message.setText(textObj);

        value.setMessages(List.of(message));
        change.setValue(value);
        entry.setChanges(List.of(change));
        payload.setEntry(List.of(entry));

        return payload;
    }

    private WebhookPayload createStatusUpdatePayload(String messageId, String status) {
        WebhookPayload payload = new WebhookPayload();
        payload.setObject("whatsapp_business_account");

        WebhookPayload.Entry entry = new WebhookPayload.Entry();
        entry.setId("entry-id");

        WebhookPayload.Change change = new WebhookPayload.Change();
        change.setField("messages");

        WebhookPayload.Value value = new WebhookPayload.Value();
        value.setMessagingProduct("whatsapp");

        WebhookPayload.Status statusObj = new WebhookPayload.Status();
        statusObj.setId(messageId);
        statusObj.setStatus(status);
        statusObj.setRecipientId("recipient-id");

        value.setStatuses(List.of(statusObj));
        change.setValue(value);
        entry.setChanges(List.of(change));
        payload.setEntry(List.of(entry));

        return payload;
    }
}

