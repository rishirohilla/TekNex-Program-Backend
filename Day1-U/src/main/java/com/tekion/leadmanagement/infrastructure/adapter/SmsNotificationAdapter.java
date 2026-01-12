package com.tekion.leadmanagement.infrastructure.adapter;

import com.tekion.leadmanagement.domain.enums.NotificationType;
import com.tekion.leadmanagement.domain.port.NotificationPort;
import com.tekion.leadmanagement.domain.valueobject.Notification;
import com.tekion.leadmanagement.domain.valueobject.NotificationResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * SMS notification adapter implementation.
 * For testing purposes, collects sent notifications in memory.
 */
@Component
public class SmsNotificationAdapter implements NotificationPort {

    private final List<Notification> sentNotifications = new ArrayList<>();
    private final AtomicBoolean simulateFailure = new AtomicBoolean(false);

    @Override
    public NotificationResult send(Notification notification) {
        if (simulateFailure.get()) {
            return NotificationResult.failure("SMS_SEND_FAILED", 
                    "Simulated SMS failure", getName());
        }

        // Simulate sending SMS
        sentNotifications.add(notification);
        System.out.println("[SMS] Sent to: " + notification.getRecipient() + 
                " | Message: " + notification.getMessage());
        
        return NotificationResult.success(getName());
    }

    @Override
    public boolean supports(NotificationType type) {
        return type == NotificationType.SMS;
    }

    @Override
    public String getName() {
        return "SmsAdapter";
    }

    @Override
    public int getPriority() {
        return 2;
    }

    // Test helpers
    public List<Notification> getSentNotifications() {
        return new ArrayList<>(sentNotifications);
    }

    public void clearSentNotifications() {
        sentNotifications.clear();
    }

    public void setSimulateFailure(boolean simulate) {
        simulateFailure.set(simulate);
    }
}

