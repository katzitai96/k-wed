package com.kwed.message;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "planned_messages")
public class PlannedMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "guest_id", nullable = false)
    private Long guestId;

    @Column(name = "status_to_send_to", length = 20)
    private String statusToSendTo;

    @Column(name = "planned_time", nullable = false)
    private LocalDateTime plannedTime;

    @Column(name = "message_id")
    private Long messageId;

    @Column(name = "sent", nullable = false)
    private Boolean sent = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGuestId() {
        return guestId;
    }

    public void setGuestId(Long guestId) {
        this.guestId = guestId;
    }

    public String getStatusToSendTo() {
        return statusToSendTo;
    }

    public void setStatusToSendTo(String statusToSendTo) {
        this.statusToSendTo = statusToSendTo;
    }

    public LocalDateTime getPlannedTime() {
        return plannedTime;
    }

    public void setPlannedTime(LocalDateTime plannedTime) {
        this.plannedTime = plannedTime;
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public Boolean getSent() {
        return sent;
    }

    public void setSent(Boolean sent) {
        this.sent = sent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

