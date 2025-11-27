package com.kwed.guest;

import com.kwed.guest.dto.AddGuestRequest;
import com.kwed.guest.dto.ImportResult;
import com.kwed.guest.dto.UpdateGuestRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/events/{eventId}/guests")
public class GuestController {
    private final GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    @GetMapping
    public ResponseEntity<List<Guest>> getGuests(@PathVariable("eventId") Long eventId) {
        List<Guest> guests = guestService.getGuests(eventId);
        return ResponseEntity.ok(guests);
    }

    @PostMapping
    public ResponseEntity<Guest> addGuest(@PathVariable("eventId") Long eventId, 
                                          @Valid @RequestBody AddGuestRequest request) {
        Guest guest = guestService.addGuest(
                eventId,
                request.getName(),
                request.getPhone(),
                request.getGroupName(),
                request.getNotes()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(guest);
    }

    @PutMapping("/{guestId}")
    public ResponseEntity<Guest> updateGuest(@PathVariable("eventId") Long eventId,
                                             @PathVariable("guestId") Long guestId,
                                             @Valid @RequestBody UpdateGuestRequest request) {
        Guest guest = guestService.updateGuest(
                eventId,
                guestId,
                request.getName(),
                request.getPhone(),
                request.getGroupName(),
                request.getStatus(),
                request.getNotes()
        );
        return ResponseEntity.ok(guest);
    }

    @DeleteMapping("/{guestId}")
    public ResponseEntity<Void> deleteGuest(@PathVariable("eventId") Long eventId,
                                            @PathVariable("guestId") Long guestId) {
        guestService.deleteGuest(eventId, guestId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/import")
    public ResponseEntity<ImportResult> importGuests(@PathVariable("eventId") Long eventId,
                                                     @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        
        try {
            ImportResult result = guestService.importGuestsFromCsv(eventId, file.getInputStream());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to import guests: " + e.getMessage());
        }
    }
}

