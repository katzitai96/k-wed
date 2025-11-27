package com.kwed.guest;

import com.kwed.event.Event;
import com.kwed.event.EventRepository;
import com.kwed.event.EventService;
import com.kwed.schema.EventSchemaService;
import com.kwed.security.JwtService;
import com.kwed.user.User;
import com.kwed.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.Optional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class GuestControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private UserRepository userRepository;

    @MockBean
    private GuestRepositoryImpl guestRepository;

    @MockBean
    private EventService eventService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private EventSchemaService eventSchemaService;

    private String userToken;
    private User testUser;
    private Event testEvent;

    @BeforeEach
    void setUp() {

        testUser = new User();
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
        // testEvent = eventRepository.save(testEvent);
        when(eventService.getEvent(1L)).thenReturn(testEvent);  // Mock for specific ID
        when(eventService.getEvent(any(Long.class))).thenReturn(testEvent);
        

        when(guestRepository.save(any(Guest.class), any(Long.class))).thenAnswer(invocation -> {
            Guest guest = invocation.getArgument(0);
            guest.setId(1L);
            return guest;
        });

        when(guestRepository.findById(any(Long.class), any(Long.class))).thenAnswer(invocation -> {
            Long guestId = invocation.getArgument(0);
            Guest guest = new Guest();
            guest.setId(guestId);
            return Optional.of(guest);
        });
    }

    @Test
    void addGuest_Success() throws Exception {
        String requestBody = 
                """
                {
                    "name": "John Doe",
                    "phone": "+1234567890",
                    "groupName": "Family",
                    "notes": "VIP guest"
                }
                """;

        mockMvc.perform(post("/api/events/1/guests")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.phone").value("+1234567890"))
                .andExpect(jsonPath("$.groupName").value("Family"))
                .andExpect(jsonPath("$.notes").value("VIP guest"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.rsvpToken").exists());
    }

    @Test
    void getGuests_Success() throws Exception {
        
        Guest guest1 = new Guest();
        guest1.setName("Guest 1");
        guest1.setPhone("+1111111111");
        guest1.setStatus("PENDING");
        guestRepository.save(guest1, testEvent.getId());

        Guest guest2 = new Guest();
        guest2.setName("Guest 2");
        guest2.setPhone("+2222222222");
        guest2.setStatus("CONFIRMED");
        guestRepository.save(guest2, testEvent.getId());


        when(guestRepository.findAll(testEvent.getId())).thenReturn(Arrays.asList(guest1, guest2));
        
        mockMvc.perform(get("/api/events/" + testEvent.getId() + "/guests")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void updateGuest_Success() throws Exception {
        Guest guest = new Guest();
        guest.setName("Original Name");
        guest.setPhone("+1234567890");
        guest.setStatus("PENDING");
        guest = guestRepository.save(guest, testEvent.getId());

        String requestBody = """
                {
                    "name": "Updated Name",
                    "status": "CONFIRMED"
                }
                """;

        mockMvc.perform(put("/api/events/" + testEvent.getId() + "/guests/" + guest.getId())
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void deleteGuest_Success() throws Exception {
        Guest guest = new Guest();
        guest.setName("Guest to Delete");
        guest.setPhone("+1234567890");
        guest = guestRepository.save(guest, testEvent.getId());

        mockMvc.perform(delete("/api/events/" + testEvent.getId() + "/guests/" + guest.getId())
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isNoContent());

        assertEquals(0, guestRepository.findAll(testEvent.getId()).size());
    }

    @Test
    void importGuests_CsvSuccess() throws Exception {
        String csvContent = """
                John Doe,+1234567890,Family,VIP guest
                Jane Smith,+0987654321,Friends,
                Bob Johnson,+1122334455,,
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "guests.csv",
                "text/csv",
                csvContent.getBytes()
        );

        mockMvc.perform(multipart("/api/events/" + testEvent.getId() + "/guests/import")
                        .file(file)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successCount").value(3))
                .andExpect(jsonPath("$.errors.length()").value(0));

        //mock the number of calls to guestRepository.save
        verify(guestRepository, times(3)).save(any(Guest.class), any(Long.class));
    }
}

