package com.kwed.message;

import com.kwed.event.Event;
import com.kwed.event.EventService;
import com.kwed.guest.Guest;
import com.kwed.guest.GuestRepositoryImpl;
import com.kwed.message.dto.SendMessageRequest;
import com.kwed.message.dto.SendMessageResponse;
import com.kwed.whatsapp.WhatsAppService;
import com.kwed.whatsapp.dto.InteractiveButton;
import com.kwed.whatsapp.dto.WhatsAppMessageResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {
    private final GuestRepositoryImpl guestRepositoryImpl;
    private final EventService eventService;
    private final WhatsAppService whatsAppService;
    private final SentMessageRepositoryImpl sentMessageRepository;

    public MessageController(
            GuestRepositoryImpl guestRepositoryImpl,
            EventService eventService,
            WhatsAppService whatsAppService,
            SentMessageRepositoryImpl sentMessageRepository) {
        this.guestRepositoryImpl = guestRepositoryImpl;
        this.eventService = eventService;
        this.whatsAppService = whatsAppService;
        this.sentMessageRepository = sentMessageRepository;
    }

    @PostMapping("/send")
    public ResponseEntity<SendMessageResponse> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        Event event = eventService.getEvent(request.getEventId());
        if (event == null) {
            throw new IllegalArgumentException("Event not found");
        }
        Guest guest = guestRepositoryImpl.findById(request.getGuestId(), event.getId())
                .orElseThrow(() -> new IllegalArgumentException("Guest not found"));

        String messageText = request.getMessage() != null 
                ? request.getMessage() 
                : "You're invited to " + event.getName() + "! Please confirm your attendance:";

        List<InteractiveButton> buttons = whatsAppService.createRsvpButtons();

        WhatsAppMessageResponse whatsappResponse = whatsAppService.sendInteractiveMessage(
                guest.getPhone(),
                messageText,
                buttons
        );

        SentMessage sentMessage = new SentMessage();
        sentMessage.setGuestId(guest.getId());
        sentMessage.setContent(messageText);
        sentMessage.setStatus("pending");
        sentMessage.setProviderMessageId(whatsappResponse.getMessageId());
        sentMessage.setSentTime(LocalDateTime.now());
        
        SentMessage savedMessage = sentMessageRepository.save(sentMessage, event.getId());

        SendMessageResponse response = new SendMessageResponse(
                savedMessage.getId(),
                whatsappResponse.getMessageId(),
                "pending",
                savedMessage.getSentTime()
        );

        return ResponseEntity.ok(response);
    }
}

