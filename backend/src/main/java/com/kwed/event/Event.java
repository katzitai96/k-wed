package com.kwed.event;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 160)
    private String name;

    @Column
    private LocalDate date;

    @Column
    private LocalTime time;

    @Column(length = 255)
    private String location;

    @Column(length = 40)
    private String status = "ACTIVE";

    @Column(name = "template_id")
    private Long templateId;

    @Column(name = "wizard_status_json", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String wizardStatusJson;

    @Column(name = "planned_messages_timing", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String plannedMessagesTiming;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getWizardStatusJson() {
        return wizardStatusJson;
    }

    public void setWizardStatusJson(String wizardStatusJson) {
        this.wizardStatusJson = wizardStatusJson;
    }

    public String getPlannedMessagesTiming() {
        return plannedMessagesTiming;
    }

    public void setPlannedMessagesTiming(String plannedMessagesTiming) {
        this.plannedMessagesTiming = plannedMessagesTiming;
    }

}