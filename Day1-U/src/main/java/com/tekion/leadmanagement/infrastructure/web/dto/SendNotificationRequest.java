package com.tekion.leadmanagement.infrastructure.web.dto;

import com.tekion.leadmanagement.domain.enums.NotificationType;

/**
 * DTO for sending notifications.
 */
public class SendNotificationRequest {
    private String message;
    private NotificationType type;

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }
}

