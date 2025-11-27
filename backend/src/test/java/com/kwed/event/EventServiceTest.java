package com.kwed.event;

import com.kwed.schema.EventSchemaService;
import com.kwed.user.User;
import com.kwed.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserService userService;

    @Mock
    private EventSchemaService eventSchemaService;

    @InjectMocks
    private EventService eventService;

    private User testUser;
    private Event testEvent;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("user@test.com");
        testUser.setPhone("+1234567890");
        testUser.setRole("USER");

        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setUserId(testUser.getId());
        testEvent.setName("Test Event");
        testEvent.setStatus("ACTIVE");
    }

    @Test
    void createEvent_Success() {
        Long userId = testUser.getId();
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> {
            Event event = invocation.getArgument(0);
            event.setId(1L);
            return event;
        });
        // when(userService.getCurrentUser()).thenReturn(testUser);
        Event result = eventService.createEvent(userId, "Wedding Celebration");

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Wedding Celebration", result.getName());
        assertEquals(userId, result.getUserId());
        assertEquals("ACTIVE", result.getStatus());
        verify(eventSchemaService).createEventSchema("event_1");
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void getEvent_Success() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));

        Event result = eventService.getEvent(1L);

        assertNotNull(result);
        assertEquals(testEvent.getId(), result.getId());
        assertEquals(testEvent.getName(), result.getName());
        verify(eventRepository).findById(1L);
    }

    @Test
    void getEvent_NotFound() {
        when(eventRepository.findById(999L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            eventService.getEvent(999L);
        });

        assertEquals("Event not found", exception.getMessage());
    }

    @Test
    void getEvent_NullId() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            eventService.getEvent(null);
        });

        assertEquals("Event ID is required", exception.getMessage());
        verify(eventRepository, never()).findById(any());
    }

    @Test
    void updateEvent_Success() {
        LocalDate date = LocalDate.of(2024, 12, 25);
        LocalTime time = LocalTime.of(18, 0);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventService.updateEvent(1L, "Updated Event Name", date, time, "Grand Ballroom");

        assertNotNull(result);
        assertEquals("Updated Event Name", result.getName());
        assertEquals(date, result.getDate());
        assertEquals(time, result.getTime());
        assertEquals("Grand Ballroom", result.getLocation());
        verify(eventRepository).save(testEvent);
    }

    @Test
    void updateEvent_PartialUpdate() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(testEvent));
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventService.updateEvent(1L, "New Name", null, null, null);

        assertNotNull(result);
        assertEquals("New Name", result.getName());
        assertNull(result.getDate());
        assertNull(result.getTime());
        assertNull(result.getLocation());
        verify(eventRepository).save(testEvent);
    }

    @Test
    void getUserEvents_Success() {
        Event event2 = new Event();
        event2.setId(2L);
        event2.setUserId(testUser.getId());
        event2.setName("Second Event");
        event2.setStatus("ACTIVE");

        when(userService.getCurrentUser()).thenReturn(testUser);
        when(eventRepository.findByUserId(testUser.getId())).thenReturn(List.of(testEvent, event2));

        List<Event> result = eventService.getUserEvents();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(testEvent.getId(), result.get(0).getId());
        assertEquals(event2.getId(), result.get(1).getId());
        verify(eventRepository).findByUserId(testUser.getId());
    }

    @Test
    void getUserEvents_EmptyList() {
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(eventRepository.findByUserId(testUser.getId())).thenReturn(List.of());

        List<Event> result = eventService.getUserEvents();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(eventRepository).findByUserId(testUser.getId());
    }

    @Test
    void getAllEvents_Success() {
        Event event2 = new Event();
        event2.setId(2L);
        event2.setUserId(2L);
        event2.setName("Another User's Event");
        event2.setStatus("ACTIVE");

        when(eventRepository.findAll()).thenReturn(List.of(testEvent, event2));

        List<Event> result = eventService.getAllEvents();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(testEvent.getId(), result.get(0).getId());
        assertEquals(event2.getId(), result.get(1).getId());
        verify(eventRepository).findAll();
    }

    @Test
    void getAllEvents_EmptyList() {
        when(eventRepository.findAll()).thenReturn(List.of());

        List<Event> result = eventService.getAllEvents();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(eventRepository).findAll();
    }
}

