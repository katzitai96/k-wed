package com.kwed.message.dto;

import java.time.LocalDateTime;

public class SendMessageResponse {
    private Long sentMessageId;
    private String whatsappMessageId;
    private String status;
    private LocalDateTime sentAt;

    public SendMessageResponse() {
    }

    public SendMessageResponse(Long sentMessageId, String whatsappMessageId, String status, LocalDateTime sentAt) {
        this.sentMessageId = sentMessageId;
        this.whatsappMessageId = whatsappMessageId;
        this.status = status;
        this.sentAt = sentAt;
    }

    public Long getSentMessageId() {
        return sentMessageId;
    }

    public void setSentMessageId(Long sentMessageId) {
        this.sentMessageId = sentMessageId;
    }

    public String getWhatsappMessageId() {
        return whatsappMessageId;
    }

    public void setWhatsappMessageId(String whatsappMessageId) {
        this.whatsappMessageId = whatsappMessageId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
}

