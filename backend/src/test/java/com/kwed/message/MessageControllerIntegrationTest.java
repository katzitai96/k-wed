package com.kwed.message;

import com.kwed.event.Event;
import com.kwed.event.EventService;
import com.kwed.guest.Guest;
import com.kwed.guest.GuestRepositoryImpl;
import com.kwed.security.JwtService;
import com.kwed.user.User;
import com.kwed.user.UserService;
import com.kwed.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class MessageControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private EventService eventService;

    @MockBean
    private GuestRepositoryImpl guestRepository;

    @MockBean
    private com.kwed.whatsapp.WhatsAppService whatsAppService;

    @MockBean
    private SentMessageRepositoryImpl sentMessageRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private String userToken;
    private User testUser;
    private Event testEvent;
    private Guest testGuest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("user@test.com");
        testUser.setPhone("+1234567890");
        testUser.setPasswordHash(passwordEncoder.encode("password123"));
        testUser.setRole("USER");
        
        userToken = jwtService.generateToken(testUser.getEmail());

        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setUserId(testUser.getId());
        testEvent.setName("Test Event");
        testEvent.setStatus("ACTIVE");

        testGuest = new Guest();
        testGuest.setId(1L);
        testGuest.setName("Test Guest");
        testGuest.setPhone("+1234567890");
        testGuest.setStatus("PENDING");
        
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(eventService.getEvent(testEvent.getId())).thenReturn(testEvent);
        when(guestRepository.findById(testGuest.getId(), testEvent.getId())).thenReturn(Optional.of(testGuest));
        
        // Mock WhatsApp service
        com.kwed.whatsapp.dto.WhatsAppMessageResponse whatsappResponse = new com.kwed.whatsapp.dto.WhatsAppMessageResponse();
        com.kwed.whatsapp.dto.WhatsAppMessageResponse.MessageInfo messageInfo = new com.kwed.whatsapp.dto.WhatsAppMessageResponse.MessageInfo();
        messageInfo.setId("wamid.123456");
        whatsappResponse.setMessages(java.util.List.of(messageInfo));
        
        when(whatsAppService.createRsvpButtons()).thenReturn(java.util.List.of(
                new com.kwed.whatsapp.dto.InteractiveButton("rsvp_yes", "Yes"),
                new com.kwed.whatsapp.dto.InteractiveButton("rsvp_no", "No"),
                new com.kwed.whatsapp.dto.InteractiveButton("rsvp_maybe", "Maybe")
        ));
        when(whatsAppService.sendInteractiveMessage(anyString(), anyString(), anyList())).thenReturn(whatsappResponse);
        
        when(sentMessageRepository.save(any(SentMessage.class), eq(testEvent.getId()))).thenAnswer(invocation -> {
            SentMessage msg = invocation.getArgument(0);
            msg.setId(1L);
            return msg;
        });
    }

    @Test
    void sendMessage_Success() throws Exception {
        String requestBody = """
                {
                    "eventId": %d,
                    "guestId": %d,
                    "message": "Test message"
                }
                """.formatted(testEvent.getId(), testGuest.getId());

        mockMvc.perform(post("/api/messages/send")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sentMessageId").value(1L))
                .andExpect(jsonPath("$.whatsappMessageId").value("wamid.123456"))
                .andExpect(jsonPath("$.status").value("pending"));
    }

    @Test
    void sendMessage_GuestNotFound() throws Exception {
        when(guestRepository.findById(99999L, testEvent.getId())).thenReturn(Optional.empty());
        
        String requestBody = """
                {
                    "eventId": %d,
                    "guestId": 99999,
                    "message": "Test message"
                }
                """.formatted(testEvent.getId());

        mockMvc.perform(post("/api/messages/send")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Guest not found"));
    }
}

