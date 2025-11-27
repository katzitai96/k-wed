package com.kwed.message;

public class MessageResponse {
    private final String message;
    private final Long guestId;

    public MessageResponse(String message, Long guestId) {
        this.message = message;
        this.guestId = guestId;
    }

    public String getMessage() {
        return message;
    }

    public Long getGuestId() {
        return guestId;
    }
}

