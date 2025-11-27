package com.kwed.message.dto;

import jakarta.validation.constraints.NotNull;

public class SendMessageRequest {
    @NotNull(message = "Event ID is required")
    private Long eventId;

    @NotNull(message = "Guest ID is required")
    private Long guestId;

    private String message;

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Long getGuestId() {
        return guestId;
    }

    public void setGuestId(Long guestId) {
        this.guestId = guestId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

