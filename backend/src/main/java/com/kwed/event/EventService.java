package com.kwed.event;

import com.kwed.schema.EventSchemaService;
import com.kwed.user.User;
import com.kwed.user.UserService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class EventService {
    private final EventRepository eventRepository;
    private final UserService userService;
    private final EventSchemaService eventSchemaService;

    public EventService(EventRepository eventRepository, 
                       @Lazy UserService userService, 
                       EventSchemaService eventSchemaService) {
        this.eventRepository = eventRepository;
        this.userService = userService;
        this.eventSchemaService = eventSchemaService;
    }

    @Transactional
    public Event createEvent(Long userId, String name) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("User ID is required");
        }
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Event name is required");
        }
        Event event = new Event();
        event.setUserId(userId);
        event.setName(name);
        event.setDate(LocalDate.now());
        event.setTime(LocalTime.now());
        event.setLocation("Unknown");
        event.setTemplateId(1L);
        event.setWizardStatusJson("{}");
        event.setPlannedMessagesTiming("{}");
        event.setStatus("ACTIVE");

        event = eventRepository.save(event);
        
        String schemaName = "event_" + event.getId();
        
        eventSchemaService.createEventSchema(schemaName);
        
        return event;
    }

    public Event getEvent(Long eventId) {
        if(eventId == null) {
            throw new IllegalArgumentException("Event ID is required");
        }
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));
    }

    @Transactional
    public Event updateEvent(Long eventId, String name, java.time.LocalDate date, 
                            java.time.LocalTime time, String location) {
        Event event = getEvent(eventId);
        if (name != null) {
            event.setName(name);
        }
        if (date != null) {
            event.setDate(date);
        }
        if (time != null) {
            event.setTime(time);
        }
        if (location != null) {
            event.setLocation(location);
        }
        return eventRepository.save(event);
    }

    public List<Event> getUserEvents() {
        User currentUser = userService.getCurrentUser();
        if ("ADMIN".equals(currentUser.getRole())) {
            return eventRepository.findAll();
        }
        return eventRepository.findByUserId(currentUser.getId());
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }
}

