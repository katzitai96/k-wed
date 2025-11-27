package com.kwed.event;

import com.kwed.event.dto.CreateEventRequest;
import com.kwed.event.dto.UpdateEventRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<Event> createEvent(@Valid @RequestBody CreateEventRequest request) {
        Event event = eventService.createEvent(request.getUserId(), request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(event);
    }

    @GetMapping("/user")
    public ResponseEntity<java.util.List<Event>> getUserEvents() {
        java.util.List<Event> events = eventService.getUserEvents();
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Event> getEvent(@PathVariable("id") Long id) {
        Event event = eventService.getEvent(id);
        return ResponseEntity.ok(event);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Event> updateEvent(@PathVariable("id") Long id, 
                                              @Valid @RequestBody UpdateEventRequest request) {
        Event event = eventService.updateEvent(
                id, 
                request.getName(), 
                request.getDate(), 
                request.getTime(), 
                request.getLocation()
        );
        return ResponseEntity.ok(event);
    }
}

