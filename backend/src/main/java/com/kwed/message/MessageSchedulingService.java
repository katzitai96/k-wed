package com.kwed.message;

import com.kwed.event.Event;
import com.kwed.event.EventService;
import com.kwed.guest.Guest;
import com.kwed.guest.GuestRepositoryImpl;
import com.kwed.whatsapp.WhatsAppService;
import com.kwed.whatsapp.dto.InteractiveButton;
import com.kwed.whatsapp.dto.WhatsAppMessageResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class MessageSchedulingService {
    private static final Logger logger = LoggerFactory.getLogger(MessageSchedulingService.class);

    private final PlannedMessageRepositoryImpl plannedMessageRepository;
    private final SentMessageRepositoryImpl sentMessageRepository;
    private final GuestRepositoryImpl guestRepository;
    private final EventService eventService;
    private final WhatsAppService whatsAppService;

    public MessageSchedulingService(
            PlannedMessageRepositoryImpl plannedMessageRepository,
            SentMessageRepositoryImpl sentMessageRepository,
            GuestRepositoryImpl guestRepository,
            EventService eventService,
            WhatsAppService whatsAppService) {
        this.plannedMessageRepository = plannedMessageRepository;
        this.sentMessageRepository = sentMessageRepository;
        this.guestRepository = guestRepository;
        this.eventService = eventService;
        this.whatsAppService = whatsAppService;
    }

    @Transactional
    public void schedulePlannedMessages(Long eventId, Map<String, LocalDateTime> timingConfig) {
        Event event = eventService.getEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found");
        }

        List<Guest> guests = guestRepository.findAll(eventId);
        
        for (Guest guest : guests) {
            for (Map.Entry<String, LocalDateTime> entry : timingConfig.entrySet()) {
                String messageType = entry.getKey();
                LocalDateTime plannedTime = entry.getValue();
                
                PlannedMessage plannedMessage = new PlannedMessage();
                plannedMessage.setGuestId(guest.getId());
                plannedMessage.setStatusToSendTo(guest.getStatus());
                plannedMessage.setPlannedTime(plannedTime);
                plannedMessage.setSent(false);
                
                plannedMessageRepository.save(plannedMessage, eventId);
                logger.info("Scheduled {} message for guest {} at {}", messageType, guest.getId(), plannedTime);
            }
        }
    }

    @Transactional
    public void processDueMessages() {
        logger.info("Processing due messages");
        
        List<Event> allEvents = eventService.getAllEvents();
        LocalDateTime now = LocalDateTime.now();
        
        for (Event event : allEvents) {
            try {
                processDueMessagesForEvent(event.getId(), now);
            } catch (Exception e) {
                logger.error("Error processing due messages for event {}: {}", event.getId(), e.getMessage(), e);
            }
        }
    }

    @Transactional
    public void processDueMessagesForEvent(Long eventId, LocalDateTime currentTime) {
        Event event = eventService.getEvent(eventId);
        if (event == null) {
            logger.warn("Event {} not found", eventId);
            return;
        }

        List<PlannedMessage> dueMessages = plannedMessageRepository.findDueMessages(eventId, currentTime);
        
        logger.info("Found {} due messages for event {}", dueMessages.size(), eventId);
        
        for (PlannedMessage plannedMessage : dueMessages) {
            try {
                sendPlannedMessage(plannedMessage, event);
                
                plannedMessage.setSent(true);
                plannedMessageRepository.save(plannedMessage, eventId);
                
                logger.info("Successfully sent planned message {}", plannedMessage.getId());
            } catch (Exception e) {
                logger.error("Failed to send planned message {}: {}", plannedMessage.getId(), e.getMessage(), e);
            }
        }
    }

    private void sendPlannedMessage(PlannedMessage plannedMessage, Event event) {
        Guest guest = guestRepository.findById(plannedMessage.getGuestId(), event.getId())
                .orElseThrow(() -> new IllegalArgumentException("Guest not found"));

        String messageText = buildMessageText(event, guest);
        List<InteractiveButton> buttons = whatsAppService.createRsvpButtons();

        WhatsAppMessageResponse response = whatsAppService.sendInteractiveMessage(
                guest.getPhone(),
                messageText,
                buttons
        );

        SentMessage sentMessage = new SentMessage();
        sentMessage.setGuestId(guest.getId());
        sentMessage.setContent(messageText);
        sentMessage.setStatus("pending");
        sentMessage.setProviderMessageId(response.getMessageId());
        sentMessage.setSentTime(LocalDateTime.now());
        
        sentMessageRepository.save(sentMessage, event.getId());
    }

    private String buildMessageText(Event event, Guest guest) {
        StringBuilder message = new StringBuilder();
        message.append("Hi ").append(guest.getName()).append("!\n\n");
        message.append("You're invited to ").append(event.getName());
        
        if (event.getDate() != null) {
            message.append(" on ").append(event.getDate());
        }
        
        if (event.getTime() != null) {
            message.append(" at ").append(event.getTime());
        }
        
        if (event.getLocation() != null) {
            message.append("\nLocation: ").append(event.getLocation());
        }
        
        message.append("\n\nPlease confirm your attendance:");
        
        return message.toString();
    }
}

