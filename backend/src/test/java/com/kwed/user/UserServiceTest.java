package com.kwed.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.kwed.event.Event;
import com.kwed.event.EventService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EventService eventService;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("user@test.com");
        testUser.setPhone("+1234567890");
        testUser.setRole("ADMIN");
    }

    @Test
    void createUser_Success() {
        // Before: Empty database, no existing users
        String name = "John Doe";
        String email = "john@example.com";
        String phone = "+1234567890";
        String password = "password123";
        String role = "USER";

        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });
        when(eventService.createEvent(anyLong(), anyString())).thenReturn(new Event());

        // Action: Call createUser() with valid data
        User result = userService.createUser(name, email, phone, password, role);

        // Intended Outcome:
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(name, result.getName());
        assertEquals(email, result.getEmail());
        assertEquals(phone, result.getPhone());
        assertEquals(role, result.getRole());
        assertEquals("hashedPassword", result.getPasswordHash()); // Password is hashed
        verify(passwordEncoder).encode(password);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_DefaultRole_WhenRoleIsNull() {
        // Before: Empty database
        String name = "Jane Doe";
        String email = "jane@example.com";
        String phone = "+1234567891";
        String password = "password123";

        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(2L);
            return user;
        });

        // Action: Call createUser() with null role
        User result = userService.createUser(name, email, phone, password, null);

        // Intended Outcome: Role defaults to "USER"
        assertNotNull(result);
        assertEquals("USER", result.getRole());
    }

    @Test
    void createUser_DuplicateEmail_ThrowsException() {
        // Before: Database contains user with email "test@example.com"
        String email = "test@example.com";

        when(userRepository.existsByEmail(email)).thenReturn(true);

        // Action: Call createUser() with same email
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser("Test User", email, "+1234567890", "password", "USER");
        });

        // Intended Outcome: Throws IllegalArgumentException with message "Email already in use"
        assertEquals("Email already in use", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }
}

