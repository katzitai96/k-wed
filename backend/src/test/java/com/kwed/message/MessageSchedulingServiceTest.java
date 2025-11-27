package com.kwed.message;

import com.kwed.event.Event;
import com.kwed.event.EventService;
import com.kwed.guest.Guest;
import com.kwed.guest.GuestRepositoryImpl;
import com.kwed.whatsapp.WhatsAppService;
import com.kwed.whatsapp.dto.InteractiveButton;
import com.kwed.whatsapp.dto.WhatsAppMessageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageSchedulingServiceTest {

    @Mock
    private PlannedMessageRepositoryImpl plannedMessageRepository;

    @Mock
    private SentMessageRepositoryImpl sentMessageRepository;

    @Mock
    private GuestRepositoryImpl guestRepository;

    @Mock
    private EventService eventService;

    @Mock
    private WhatsAppService whatsAppService;

    private MessageSchedulingService messageSchedulingService;

    @BeforeEach
    void setUp() {
        messageSchedulingService = new MessageSchedulingService(
                plannedMessageRepository,
                sentMessageRepository,
                guestRepository,
                eventService,
                whatsAppService
        );
    }

    @Test
    void testSchedulePlannedMessages_Success() {
        Long eventId = 1L;
        Event event = new Event();
        event.setId(eventId);
        event.setName("Test Event");

        Guest guest1 = new Guest();
        guest1.setId(1L);
        guest1.setName("Guest 1");
        guest1.setPhone("+1234567890");
        guest1.setStatus("PENDING");

        Guest guest2 = new Guest();
        guest2.setId(2L);
        guest2.setName("Guest 2");
        guest2.setPhone("+1234567891");
        guest2.setStatus("PENDING");

        Map<String, LocalDateTime> timingConfig = Map.of(
                "invitation", LocalDateTime.now().plusDays(1),
                "reminder", LocalDateTime.now().plusDays(3)
        );

        when(eventService.getEvent(eventId)).thenReturn(event);
        when(guestRepository.findAll(eventId)).thenReturn(List.of(guest1, guest2));
        when(plannedMessageRepository.save(any(PlannedMessage.class), eq(eventId)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        messageSchedulingService.schedulePlannedMessages(eventId, timingConfig);

        verify(plannedMessageRepository, times(4)).save(any(PlannedMessage.class), eq(eventId));
    }

    @Test
    void testProcessDueMessagesForEvent_Success() {
        Long eventId = 1L;
        Event event = new Event();
        event.setId(eventId);
        event.setName("Test Event");

        Guest guest = new Guest();
        guest.setId(1L);
        guest.setName("John Doe");
        guest.setPhone("+1234567890");
        guest.setStatus("PENDING");

        PlannedMessage plannedMessage = new PlannedMessage();
        plannedMessage.setId(1L);
        plannedMessage.setGuestId(guest.getId());
        plannedMessage.setPlannedTime(LocalDateTime.now().minusHours(1));
        plannedMessage.setSent(false);

        WhatsAppMessageResponse whatsappResponse = new WhatsAppMessageResponse();
        WhatsAppMessageResponse.MessageInfo messageInfo = new WhatsAppMessageResponse.MessageInfo();
        messageInfo.setId("wamid.123456");
        whatsappResponse.setMessages(List.of(messageInfo));

        when(eventService.getEvent(eventId)).thenReturn(event);
        when(plannedMessageRepository.findDueMessages(eq(eventId), any(LocalDateTime.class)))
                .thenReturn(List.of(plannedMessage));
        when(guestRepository.findById(guest.getId(), eventId)).thenReturn(Optional.of(guest));
        when(whatsAppService.createRsvpButtons()).thenReturn(List.of(
                new InteractiveButton("rsvp_yes", "Yes"),
                new InteractiveButton("rsvp_no", "No"),
                new InteractiveButton("rsvp_maybe", "Maybe")
        ));
        when(whatsAppService.sendInteractiveMessage(anyString(), anyString(), anyList()))
                .thenReturn(whatsappResponse);
        when(sentMessageRepository.save(any(SentMessage.class), eq(eventId)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(plannedMessageRepository.save(any(PlannedMessage.class), eq(eventId)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        messageSchedulingService.processDueMessagesForEvent(eventId, LocalDateTime.now());

        verify(whatsAppService).sendInteractiveMessage(eq(guest.getPhone()), anyString(), anyList());
        verify(sentMessageRepository).save(any(SentMessage.class), eq(eventId));
        
        ArgumentCaptor<PlannedMessage> captor = ArgumentCaptor.forClass(PlannedMessage.class);
        verify(plannedMessageRepository).save(captor.capture(), eq(eventId));
        assertTrue(captor.getValue().getSent());
    }

    @Test
    void testProcessDueMessages_MultipleEvents() {
        Event event1 = new Event();
        event1.setId(1L);
        event1.setName("Event 1");

        Event event2 = new Event();
        event2.setId(2L);
        event2.setName("Event 2");

        when(eventService.getAllEvents()).thenReturn(List.of(event1, event2));
        when(eventService.getEvent(anyLong())).thenReturn(event1, event2);
        when(plannedMessageRepository.findDueMessages(anyLong(), any(LocalDateTime.class)))
                .thenReturn(List.of());

        messageSchedulingService.processDueMessages();

        verify(eventService).getAllEvents();
        verify(plannedMessageRepository, times(2)).findDueMessages(anyLong(), any(LocalDateTime.class));
    }

    @Test
    void testSchedulePlannedMessages_EventNotFound() {
        Long eventId = 999L;
        Map<String, LocalDateTime> timingConfig = Map.of();

        when(eventService.getEvent(eventId)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> {
            messageSchedulingService.schedulePlannedMessages(eventId, timingConfig);
        });
    }
}

