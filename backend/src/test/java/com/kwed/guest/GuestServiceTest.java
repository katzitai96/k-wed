package com.kwed.guest;

import com.kwed.event.Event;
import com.kwed.event.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GuestServiceTest {

    @Mock
    private GuestRepositoryImpl guestRepositoryImpl;

    @Mock
    private EventService eventService;

    @InjectMocks
    private GuestService guestService;

    private Event testEvent;
    private Guest testGuest;

    @BeforeEach
    void setUp() {
        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setName("Test Event");
        testEvent.setStatus("ACTIVE");

        testGuest = new Guest();
        testGuest.setId(1L);
        testGuest.setName("John Doe");
        testGuest.setPhone("+1234567890");
        testGuest.setStatus("PENDING");
    }

    @Test
    void addGuest_Success() {
        when(eventService.getEvent(testEvent.getId())).thenReturn(testEvent);
        when(guestRepositoryImpl.save(any(Guest.class), eq(testEvent.getId()))).thenAnswer(invocation -> {
            Guest guest = invocation.getArgument(0);
            guest.setId(1L);
            return guest;
        });

        Guest result = guestService.addGuest(testEvent.getId(), "John Doe", "+1234567890", "Group A", "VIP guest");

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getName());
        assertEquals("+1234567890", result.getPhone());
        assertEquals("Group A", result.getGroupName());
        assertEquals("VIP guest", result.getNotes());
        assertEquals("PENDING", result.getStatus());
        assertNotNull(result.getRsvpToken());
        verify(guestRepositoryImpl).save(any(Guest.class), eq(testEvent.getId()));
    }

    @Test
    void addGuest_EventNotFound() {
        when(eventService.getEvent(999L)).thenReturn(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            guestService.addGuest(999L, "John Doe", "+1234567890", "Group A", "VIP guest");
        });

        assertEquals("Event not found", exception.getMessage());
        verify(guestRepositoryImpl, never()).save(any(Guest.class), anyLong());
    }

    @Test
    void updateGuest_Success() {
        when(eventService.getEvent(testEvent.getId())).thenReturn(testEvent);
        when(guestRepositoryImpl.findById(testGuest.getId(), testEvent.getId())).thenReturn(Optional.of(testGuest));
        when(guestRepositoryImpl.save(any(Guest.class), eq(testEvent.getId()))).thenAnswer(invocation -> invocation.getArgument(0));

        Guest result = guestService.updateGuest(testEvent.getId(), testGuest.getId(), "Jane Doe", "+1234567891", "Group B", "CONFIRMED", "Updated notes");

        assertNotNull(result);
        assertEquals("Jane Doe", result.getName());
        assertEquals("+1234567891", result.getPhone());
        assertEquals("Group B", result.getGroupName());
        assertEquals("CONFIRMED", result.getStatus());
        assertEquals("Updated notes", result.getNotes());
        verify(guestRepositoryImpl).save(any(Guest.class), eq(testEvent.getId()));
    }

    @Test
    void updateGuest_GuestNotFound() {
        when(eventService.getEvent(testEvent.getId())).thenReturn(testEvent);
        when(guestRepositoryImpl.findById(999L, testEvent.getId())).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            guestService.updateGuest(testEvent.getId(), 999L, "Jane Doe", "+1234567891", "Group B", "CONFIRMED", "Updated notes");
        });

        assertEquals("Guest not found", exception.getMessage());
        verify(guestRepositoryImpl, never()).save(any(Guest.class), anyLong());
    }

    @Test
    void deleteGuest_Success() {
        when(eventService.getEvent(testEvent.getId())).thenReturn(testEvent);
        when(guestRepositoryImpl.findById(testGuest.getId(), testEvent.getId())).thenReturn(Optional.of(testGuest));

        guestService.deleteGuest(testEvent.getId(), testGuest.getId());

        verify(guestRepositoryImpl).delete(testGuest, testEvent.getId());
    }

    @Test
    void deleteGuest_GuestNotFound() {
        when(eventService.getEvent(testEvent.getId())).thenReturn(testEvent);
        when(guestRepositoryImpl.findById(999L, testEvent.getId())).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            guestService.deleteGuest(testEvent.getId(), 999L);
        });

        assertEquals("Guest not found", exception.getMessage());
        verify(guestRepositoryImpl, never()).delete(any(Guest.class), anyLong());
    }

    @Test
    void updateGuestStatusByPhone_Success() {
        when(eventService.getEvent(testEvent.getId())).thenReturn(testEvent);
        when(guestRepositoryImpl.findByPhone("+1234567890", testEvent.getId())).thenReturn(Optional.of(testGuest));
        when(guestRepositoryImpl.save(any(Guest.class), eq(testEvent.getId()))).thenAnswer(invocation -> invocation.getArgument(0));

        guestService.updateGuestStatusByPhone(testEvent.getId(), "+1234567890", "CONFIRMED");

        assertEquals("CONFIRMED", testGuest.getStatus());
        verify(guestRepositoryImpl).save(testGuest, testEvent.getId());
    }

    @Test
    void updateGuestStatusByPhone_EventNotFound() {
        when(eventService.getEvent(999L)).thenReturn(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            guestService.updateGuestStatusByPhone(999L, "+1234567890", "CONFIRMED");
        });

        assertEquals("Event not found", exception.getMessage());
        verify(guestRepositoryImpl, never()).save(any(Guest.class), anyLong());
    }

    @Test
    void updateGuestStatusByPhone_GuestNotFound() {
        when(eventService.getEvent(testEvent.getId())).thenReturn(testEvent);
        when(guestRepositoryImpl.findByPhone("+9999999999", testEvent.getId())).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            guestService.updateGuestStatusByPhone(testEvent.getId(), "+9999999999", "CONFIRMED");
        });

        assertEquals("Guest not found with phone: +9999999999", exception.getMessage());
        verify(guestRepositoryImpl, never()).save(any(Guest.class), anyLong());
    }

    @Test
    void getGuests_Success() {
        when(eventService.getEvent(testEvent.getId())).thenReturn(testEvent);
        when(guestRepositoryImpl.findAll(testEvent.getId())).thenReturn(java.util.List.of(testGuest));

        java.util.List<Guest> result = guestService.getGuests(testEvent.getId());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testGuest, result.get(0));
        verify(guestRepositoryImpl).findAll(testEvent.getId());
    }

    @Test
    void getGuests_EventNotFound() {
        when(eventService.getEvent(999L)).thenReturn(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            guestService.getGuests(999L);
        });

        assertEquals("Event not found", exception.getMessage());
        verify(guestRepositoryImpl, never()).findAll(anyLong());
    }
}

