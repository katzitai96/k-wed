package com.kwed.guest.dto;

import jakarta.validation.constraints.NotBlank;

public class AddGuestRequest {
    @NotBlank(message = "Guest name is required")
    private String name;

    @NotBlank(message = "Phone number is required")
    private String phone;

    private String groupName;
    private String notes;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

