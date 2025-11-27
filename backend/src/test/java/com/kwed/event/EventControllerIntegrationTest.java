package com.kwed.event;

import com.kwed.schema.EventSchemaService;
import com.kwed.security.JwtService;
import com.kwed.user.User;
import com.kwed.user.UserRepository;
import com.kwed.user.UserService;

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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class EventControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private EventRepository eventRepository;

    @MockBean
    private EventSchemaService eventSchemaService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private String userToken;
    private String otherUserToken;
    private String adminToken;
    private User testUser;
    private User otherUser;
    private User adminUser;
    private Event testEvent;
    private Event otherEvent;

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

        otherUser = new User();
        otherUser.setId(2L);
        otherUser.setName("Other User");
        otherUser.setEmail("other@test.com");
        otherUser.setPhone("+1234567891");
        otherUser.setPasswordHash(passwordEncoder.encode("password123"));
        otherUser.setRole("USER");
        
        otherUserToken = jwtService.generateToken(otherUser.getEmail());

        adminUser = new User();
        adminUser.setId(3L);
        adminUser.setName("Admin User");
        adminUser.setEmail("admin@test.com");
        adminUser.setPhone("+1234567892");
        adminUser.setPasswordHash(passwordEncoder.encode("password123"));
        adminUser.setRole("ADMIN");
        
        adminToken = jwtService.generateToken(adminUser.getEmail());

        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setUserId(testUser.getId());
        testEvent.setName("Test Event");
        testEvent.setStatus("ACTIVE");

        otherEvent = new Event();
        otherEvent.setId(2L);
        otherEvent.setUserId(otherUser.getId());
        otherEvent.setName("Other Event");
        otherEvent.setStatus("ACTIVE");
        
        when(userService.getCurrentUser()).thenReturn(testUser);
        doNothing().when(eventSchemaService).createEventSchema(anyString());
    }

    @Test
    void createEvent_Success() throws Exception {
        String requestBody = """
                {
                    "userId": 1,
                    "name": "New Event"
                }
                """;

        Event newEvent = new Event();
        newEvent.setId(2L);
        newEvent.setUserId(1L);
        newEvent.setName("New Event");
        newEvent.setStatus("ACTIVE");

        when(eventRepository.save(any(Event.class))).thenReturn(newEvent);

        mockMvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("New Event"))
                .andExpect(jsonPath("$.userId").value(testUser.getId()));
    }

    @Test
    void getEvent_Authorized() throws Exception {
        when(eventRepository.findById(testEvent.getId())).thenReturn(Optional.of(testEvent));
        
        mockMvc.perform(get("/api/events/" + testEvent.getId())
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testEvent.getId()))
                .andExpect(jsonPath("$.name").value("Test Event"))
                .andExpect(jsonPath("$.userId").value(testUser.getId()));
    }

    @Test
    void updateEvent_Success() throws Exception {
        String requestBody = """
                {
                    "name": "Updated Event",
                    "location": "New Location"
                }
                """;

        Event updatedEvent = new Event();
        updatedEvent.setId(testEvent.getId());
        updatedEvent.setUserId(testUser.getId());
        updatedEvent.setName("Updated Event");
        updatedEvent.setLocation("New Location");
        updatedEvent.setStatus("ACTIVE");

        when(eventRepository.findById(testEvent.getId())).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(updatedEvent);

        mockMvc.perform(put("/api/events/" + testEvent.getId())
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testEvent.getId()))
                .andExpect(jsonPath("$.name").value("Updated Event"))
                .andExpect(jsonPath("$.location").value("New Location"));
    }

    @Test
    void getUserEvents_RegularUser_ReturnsOwnEvents() throws Exception {
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(eventRepository.findByUserId(testUser.getId())).thenReturn(List.of(testEvent));

        mockMvc.perform(get("/api/events/user")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(testEvent.getId()))
                .andExpect(jsonPath("$[0].name").value("Test Event"))
                .andExpect(jsonPath("$[0].userId").value(testUser.getId()));
    }

    @Test
    void getUserEvents_AdminUser_ReturnsAllEvents() throws Exception {
        when(userService.getCurrentUser()).thenReturn(adminUser);
        when(eventRepository.findAll()).thenReturn(List.of(testEvent, otherEvent));

        mockMvc.perform(get("/api/events/user")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(testEvent.getId()))
                .andExpect(jsonPath("$[1].id").value(otherEvent.getId()));
    }

    @Test
    void getUserEvents_UserWithMultipleEvents() throws Exception {
        Event secondEvent = new Event();
        secondEvent.setId(3L);
        secondEvent.setUserId(testUser.getId());
        secondEvent.setName("Second Event");
        secondEvent.setStatus("ACTIVE");

        when(userService.getCurrentUser()).thenReturn(testUser);
        when(eventRepository.findByUserId(testUser.getId())).thenReturn(List.of(testEvent, secondEvent));

        mockMvc.perform(get("/api/events/user")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(testEvent.getId()))
                .andExpect(jsonPath("$[1].id").value(secondEvent.getId()));
    }
}

