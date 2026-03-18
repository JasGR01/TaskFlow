package com.example.taskmanagement.dto;

public class StatusUpdateRequest {
    private String status; // PENDING | IN_PROGRESS | COMPLETED

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

