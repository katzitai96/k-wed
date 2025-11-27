package com.kwed.dashboard;

import com.kwed.dashboard.dto.DashboardResponse;
import com.kwed.event.Event;
import com.kwed.event.EventService;
import com.kwed.guest.Guest;
import com.kwed.guest.GuestRepositoryImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    private final GuestRepositoryImpl guestRepositoryImpl;
    private final EventService eventService;

    public DashboardService(GuestRepositoryImpl guestRepositoryImpl, EventService eventService) {
        this.guestRepositoryImpl = guestRepositoryImpl;
        this.eventService = eventService;
    }

    public DashboardResponse getDashboard(Long eventId) {
        Event event = eventService.getEvent(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found");
        }
        List<Guest> guests = guestRepositoryImpl.findAll(event.getId());
        
        Map<String, Long> counts = guests.stream()
                .collect(Collectors.groupingBy(
                        guest -> guest.getStatus() != null ? guest.getStatus() : "PENDING",
                        Collectors.counting()
                ));
        
        return new DashboardResponse(
                guests.size(),
                counts.getOrDefault("CONFIRMED", 0L).intValue(),
                counts.getOrDefault("PENDING", 0L).intValue(),
                counts.getOrDefault("DECLINED", 0L).intValue()
        );
    }
}

