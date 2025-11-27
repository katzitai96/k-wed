package com.kwed.guest;

import com.kwed.event.Event;
import com.kwed.event.EventService;
import com.kwed.guest.dto.ImportResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
public class GuestService {
    private final GuestRepositoryImpl guestRepositoryImpl;
    private final EventService eventService;
    private final SecureRandom secureRandom = new SecureRandom();

    public GuestService(GuestRepositoryImpl guestRepositoryImpl, EventService eventService) {
        this.guestRepositoryImpl = guestRepositoryImpl;
        this.eventService = eventService;
    }

    public List<Guest> getGuests(Long eventId) {
        Event event = eventService.getEvent(eventId);
        if(event == null) {
            throw new IllegalArgumentException("Event not found");
        }
        return guestRepositoryImpl.findAll(event.getId());
    }

    @Transactional
    public Guest addGuest(Long eventId, String name, String phone, String groupName, String notes) {
        Event event = eventService.getEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found");
        }
        Guest guest = new Guest();
        guest.setName(name);
        guest.setPhone(phone);
        guest.setGroupName(groupName);
        guest.setNotes(notes);
        guest.setStatus("PENDING");
        guest.setRsvpToken(generateRsvpToken());
        return guestRepositoryImpl.save(guest, event.getId());
    }

    @Transactional
    public Guest updateGuest(Long eventId, Long guestId, String name, String phone, 
                            String groupName, String status, String notes) {
        Event event = eventService.getEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found");
        }
        Guest guest = guestRepositoryImpl.findById(guestId, event.getId())
                .orElseThrow(() -> new IllegalArgumentException("Guest not found"));
        if (name != null) {
            guest.setName(name);
        }
        if (phone != null) {
            guest.setPhone(phone);
        }
        if (groupName != null) {
            guest.setGroupName(groupName);
        }
        if (status != null) {
            guest.setStatus(status);
        }
        if (notes != null) {
            guest.setNotes(notes);
        }
        return guestRepositoryImpl.save(guest, event.getId());
    }

    @Transactional
    public void deleteGuest(Long eventId, Long guestId) {
        Event event = eventService.getEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found");
        }
        Guest guest = guestRepositoryImpl.findById(guestId, event.getId())
                .orElseThrow(() -> new IllegalArgumentException("Guest not found"));
        guestRepositoryImpl.delete(guest, event.getId());
    }

    @Transactional
    public ImportResult importGuestsFromCsv(Long eventId, InputStream csvInputStream) {
        Event event = eventService.getEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found");
        }
        List<Guest> importedGuests = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(csvInputStream, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                String[] parts = line.split(",");
                if (parts.length < 2) {
                    errors.add("Line " + lineNumber + ": Invalid format, expected at least name and phone");
                    continue;
                }
                
                try {
                    String name = parts[0].trim();
                    String phone = parts[1].trim();
                    String groupName = parts.length > 2 ? parts[2].trim() : null;
                    String notes = parts.length > 3 ? parts[3].trim() : null;
                    
                    if (name.isEmpty() || phone.isEmpty()) {
                        errors.add("Line " + lineNumber + ": Name and phone are required");
                        continue;
                    }
                    
                    Guest guest = new Guest();
                    guest.setName(name);
                    guest.setPhone(phone);
                    guest.setGroupName(groupName);
                    guest.setNotes(notes);
                    guest.setStatus("PENDING");
                    guest.setRsvpToken(generateRsvpToken());
                    importedGuests.add(guestRepositoryImpl.save(guest, event.getId()));
                } catch (Exception e) {
                    errors.add("Line " + lineNumber + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse CSV: " + e.getMessage());
        }
        
        return new ImportResult(importedGuests.size(), errors);
    }

    @Transactional
    public void updateGuestStatusByPhone(Long eventId, String phone, String newStatus) {
        Event event = eventService.getEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found");
        }
        Guest guest = guestRepositoryImpl.findByPhone(phone, event.getId())
                .orElseThrow(() -> new IllegalArgumentException("Guest not found with phone: " + phone));
        guest.setStatus(newStatus);
        guestRepositoryImpl.save(guest, event.getId());
    }

    private String generateRsvpToken() {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}

