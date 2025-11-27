package com.kwed.dashboard.dto;

public class DashboardResponse {
    private final int invited;
    private final int confirmed;
    private final int pending;
    private final int declined;

    public DashboardResponse(int invited, int confirmed, int pending, int declined) {
        this.invited = invited;
        this.confirmed = confirmed;
        this.pending = pending;
        this.declined = declined;
    }

    public int getInvited() {
        return invited;
    }

    public int getConfirmed() {
        return confirmed;
    }

    public int getPending() {
        return pending;
    }

    public int getDeclined() {
        return declined;
    }
}

