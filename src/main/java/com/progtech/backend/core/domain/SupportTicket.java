package com.progtech.backend.core.domain;

import java.time.Instant;

public class SupportTicket {

    public enum Status {
        OPEN,
        IN_PROGRESS,
        RESOLVED,
        CLOSED
    }

    public enum Priority {
        LOW,
        MEDIUM,
        HIGH
    }

    private Long id;
    private Long requesterId;
    private String requesterRole;
    private Long orderId;
    private String subject;
    private String message;
    private Priority priority;
    private Status status;
    private String adminResponse;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant resolvedAt;

    public SupportTicket() {}

    public SupportTicket(
            Long id,
            Long requesterId,
            String requesterRole,
            Long orderId,
            String subject,
            String message,
            Priority priority,
            Status status,
            String adminResponse,
            Instant createdAt,
            Instant updatedAt,
            Instant resolvedAt
    ) {
        this.id = id;
        this.requesterId = requesterId;
        this.requesterRole = requesterRole;
        this.orderId = orderId;
        this.subject = subject;
        this.message = message;
        this.priority = priority != null ? priority : Priority.MEDIUM;
        this.status = status != null ? status : Status.OPEN;
        this.adminResponse = adminResponse;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.updatedAt = updatedAt;
        this.resolvedAt = resolvedAt;
    }

    public void updateByAdmin(Status nextStatus, String responseText) {
        if (nextStatus != null) {
            this.status = nextStatus;
        }
        if (responseText != null && !responseText.isBlank()) {
            this.adminResponse = responseText.trim();
            if (this.status == Status.OPEN) {
                this.status = Status.IN_PROGRESS;
            }
        }
        this.updatedAt = Instant.now();
        if (this.status == Status.RESOLVED || this.status == Status.CLOSED) {
            if (this.resolvedAt == null) {
                this.resolvedAt = Instant.now();
            }
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRequesterId() { return requesterId; }
    public void setRequesterId(Long requesterId) { this.requesterId = requesterId; }
    public String getRequesterRole() { return requesterRole; }
    public void setRequesterRole(String requesterRole) { this.requesterRole = requesterRole; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getAdminResponse() { return adminResponse; }
    public void setAdminResponse(String adminResponse) { this.adminResponse = adminResponse; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }
}