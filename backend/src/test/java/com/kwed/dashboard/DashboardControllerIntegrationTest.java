package com.kwed.dashboard;

import com.kwed.event.Event;
import com.kwed.event.EventService;
import com.kwed.guest.Guest;
import com.kwed.guest.GuestRepositoryImpl;
import com.kwed.security.JwtService;
import com.kwed.user.User;
import com.kwed.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class DashboardControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private EventService eventService;

    @MockBean
    private GuestRepositoryImpl guestRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private String userToken;
    private User testUser;
    private Event testEvent;
    private List<Guest> mockGuestList;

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
        
        mockGuestList = new ArrayList<>();
        
        when(eventService.getEvent(anyLong())).thenReturn(testEvent);
        when(guestRepository.findAll(anyLong())).thenReturn(mockGuestList);
    }

    @Test
    void getDashboard_Success() throws Exception {
        mockGuestList.clear();
        
        for (int i = 0; i < 5; i++) {
            Guest guest = new Guest();
            guest.setId((long) i);
            guest.setName("Confirmed Guest " + i);
            guest.setPhone("+111111111" + i);
            guest.setStatus("CONFIRMED");
            mockGuestList.add(guest);
        }

        for (int i = 0; i < 3; i++) {
            Guest guest = new Guest();
            guest.setId((long) (i + 5));
            guest.setName("Pending Guest " + i);
            guest.setPhone("+222222222" + i);
            guest.setStatus("PENDING");
            mockGuestList.add(guest);
        }

        for (int i = 0; i < 2; i++) {
            Guest guest = new Guest();
            guest.setId((long) (i + 8));
            guest.setName("Declined Guest " + i);
            guest.setPhone("+333333333" + i);
            guest.setStatus("DECLINED");
            mockGuestList.add(guest);
        }

        when(guestRepository.findAll(testEvent.getId())).thenReturn(mockGuestList);

        mockMvc.perform(get("/api/events/" + testEvent.getId() + "/dashboard")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invited").value(10))
                .andExpect(jsonPath("$.confirmed").value(5))
                .andExpect(jsonPath("$.pending").value(3))
                .andExpect(jsonPath("$.declined").value(2));
    }

    @Test
    void getDashboard_EmptyEvent() throws Exception {
        mockGuestList.clear();
        when(guestRepository.findAll(testEvent.getId())).thenReturn(mockGuestList);
        
        mockMvc.perform(get("/api/events/" + testEvent.getId() + "/dashboard")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invited").value(0))
                .andExpect(jsonPath("$.confirmed").value(0))
                .andExpect(jsonPath("$.pending").value(0))
                .andExpect(jsonPath("$.declined").value(0));
    }
}

