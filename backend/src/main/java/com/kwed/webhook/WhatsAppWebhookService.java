package com.kwed.webhook;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kwed.event.Event;
import com.kwed.event.EventService;
import com.kwed.guest.Guest;
import com.kwed.guest.GuestRepositoryImpl;
import com.kwed.guest.GuestService;
import com.kwed.message.SentMessage;
import com.kwed.message.SentMessageRepositoryImpl;
import com.kwed.message.WebhookLog;
import com.kwed.message.WebhookLogRepositoryImpl;
import com.kwed.webhook.dto.WebhookPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WhatsAppWebhookService {
    private static final Logger logger = LoggerFactory.getLogger(WhatsAppWebhookService.class);

    private final GuestRepositoryImpl guestRepository;
    private final GuestService guestService;
    private final SentMessageRepositoryImpl sentMessageRepository;
    private final WebhookLogRepositoryImpl webhookLogRepository;
    private final EventService eventService;
    private final ObjectMapper objectMapper;

    public WhatsAppWebhookService(
            GuestRepositoryImpl guestRepository,
            GuestService guestService,
            SentMessageRepositoryImpl sentMessageRepository,
            WebhookLogRepositoryImpl webhookLogRepository,
            EventService eventService,
            ObjectMapper objectMapper) {
        this.guestRepository = guestRepository;
        this.guestService = guestService;
        this.sentMessageRepository = sentMessageRepository;
        this.webhookLogRepository = webhookLogRepository;
        this.eventService = eventService;
        this.objectMapper = objectMapper;
    }

    public void processWebhookEvent(WebhookPayload payload) {
        if (payload.getEntry() == null || payload.getEntry().isEmpty()) {
            logger.warn("Received webhook with no entries");
            return;
        }

        for (WebhookPayload.Entry entry : payload.getEntry()) {
            if (entry.getChanges() == null) {
                continue;
            }

            for (WebhookPayload.Change change : entry.getChanges()) {
                if (change.getValue() == null) {
                    continue;
                }

                WebhookPayload.Value value = change.getValue();

                if (value.getMessages() != null && !value.getMessages().isEmpty()) {
                    processIncomingMessages(value.getMessages());
                }

                if (value.getStatuses() != null && !value.getStatuses().isEmpty()) {
                    processMessageStatuses(value.getStatuses());
                }
            }
        }
    }

    private void processIncomingMessages(List<WebhookPayload.Message> messages) {
        for (WebhookPayload.Message message : messages) {
            String phone = message.getFrom();
            String messageId = message.getId();
            
            logger.info("Processing incoming message from: {}, type: {}", phone, message.getType());

            Optional<Guest> guestOpt = findGuestByPhone(phone);
            if (guestOpt.isEmpty()) {
                logger.warn("No guest found for phone: {}", phone);
                logWebhookEvent(null, "message_received", message);
                continue;
            }

            Guest guest = guestOpt.get();
            Long eventId = findEventIdForGuest(guest);
            
            if (eventId == null) {
                logger.error("Could not determine event ID for guest: {}", guest.getId());
                continue;
            }

            String newStatus = extractRsvpStatus(message);
            if (newStatus != null) {
                logger.info("Updating guest {} status to: {}", guest.getId(), newStatus);
                guestService.updateGuestStatusByPhone(eventId, phone, newStatus);
            }

            logWebhookEvent(eventId, "message_received", message);
        }
    }

    private void processMessageStatuses(List<WebhookPayload.Status> statuses) {
        for (WebhookPayload.Status status : statuses) {
            String messageId = status.getId();
            String messageStatus = status.getStatus();
            
            logger.info("Processing status update for message {}: {}", messageId, messageStatus);

            Optional<SentMessage> sentMessageOpt = findSentMessageByProviderId(messageId);
            if (sentMessageOpt.isEmpty()) {
                logger.warn("No sent message found for provider ID: {}", messageId);
                logWebhookEvent(null, "status_update", status);
                continue;
            }

            SentMessage sentMessage = sentMessageOpt.get();
            Long eventId = findEventIdForSentMessage(sentMessage);
            
            if (eventId == null) {
                logger.error("Could not determine event ID for sent message: {}", sentMessage.getId());
                continue;
            }

            sentMessage.setStatus(messageStatus);
            sentMessageRepository.save(sentMessage, eventId);

            logWebhookEvent(eventId, "status_update", status);
        }
    }

    private String extractRsvpStatus(WebhookPayload.Message message) {
        if (message.getInteractive() != null && message.getInteractive().getButtonReply() != null) {
            String buttonId = message.getInteractive().getButtonReply().getId();
            return mapButtonIdToStatus(buttonId);
        }

        if (message.getText() != null && message.getText().getBody() != null) {
            String text = message.getText().getBody().trim().toLowerCase();
            return mapTextToStatus(text);
        }

        return null;
    }

    private String mapButtonIdToStatus(String buttonId) {
        return switch (buttonId) {
            case "rsvp_yes" -> "CONFIRMED";
            case "rsvp_no" -> "DECLINED";
            case "rsvp_maybe" -> "MAYBE";
            default -> null;
        };
    }

    private String mapTextToStatus(String text) {
        if (text.contains("yes") || text.contains("confirm") || text.contains("attending")) {
            return "CONFIRMED";
        }
        if (text.contains("no") || text.contains("decline") || text.contains("not attending")) {
            return "DECLINED";
        }
        if (text.contains("maybe") || text.contains("not sure") || text.contains("unsure")) {
            return "MAYBE";
        }
        return null;
    }

    private Optional<Guest> findGuestByPhone(String phone) {
        List<Event> allEvents = eventService.getAllEvents();
        for (Event event : allEvents) {
            Optional<Guest> guestOpt = guestRepository.findByPhone(phone, event.getId());
            if (guestOpt.isPresent()) {
                return guestOpt;
            }
        }
        return Optional.empty();
    }

    private Optional<SentMessage> findSentMessageByProviderId(String providerId) {
        List<Event> allEvents = eventService.getAllEvents();
        for (Event event : allEvents) {
            Optional<SentMessage> messageOpt = sentMessageRepository.findByProviderMessageId(providerId, event.getId());
            if (messageOpt.isPresent()) {
                return messageOpt;
            }
        }
        return Optional.empty();
    }

    private Long findEventIdForGuest(Guest guest) {
        List<Event> allEvents = eventService.getAllEvents();
        for (Event event : allEvents) {
            Optional<Guest> guestOpt = guestRepository.findById(guest.getId(), event.getId());
            if (guestOpt.isPresent()) {
                return event.getId();
            }
        }
        return null;
    }

    private Long findEventIdForSentMessage(SentMessage sentMessage) {
        List<Event> allEvents = eventService.getAllEvents();
        for (Event event : allEvents) {
            Optional<SentMessage> messageOpt = sentMessageRepository.findById(sentMessage.getId(), event.getId());
            if (messageOpt.isPresent()) {
                return event.getId();
            }
        }
        return null;
    }

    private void logWebhookEvent(Long eventId, String eventType, Object data) {
        if (eventId == null) {
            logger.warn("Cannot log webhook event without event ID");
            return;
        }

        try {
            WebhookLog log = new WebhookLog();
            log.setEvent(eventType);
            log.setPayload(objectMapper.writeValueAsString(data));
            
            if (data instanceof WebhookPayload.Message) {
                log.setMessageId(((WebhookPayload.Message) data).getId());
            } else if (data instanceof WebhookPayload.Status) {
                log.setMessageId(((WebhookPayload.Status) data).getId());
            }
            
            webhookLogRepository.save(log, eventId);
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize webhook payload: {}", e.getMessage(), e);
        }
    }
}

