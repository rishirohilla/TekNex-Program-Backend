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
 * Push notification adapter implementation.
 * For testing purposes, collects sent notifications in memory.
 */
@Component
public class PushNotificationAdapter implements NotificationPort {

    private final List<Notification> sentNotifications = new ArrayList<>();
    private final AtomicBoolean simulateFailure = new AtomicBoolean(false);

    @Override
    public NotificationResult send(Notification notification) {
        if (simulateFailure.get()) {
            return NotificationResult.failure("PUSH_SEND_FAILED", 
                    "Simulated push notification failure", getName());
        }

        // Simulate sending push notification
        sentNotifications.add(notification);
        System.out.println("[PUSH] Sent to: " + notification.getRecipient() + 
                " | Message: " + notification.getMessage());
        
        return NotificationResult.success(getName());
    }

    @Override
    public boolean supports(NotificationType type) {
        return type == NotificationType.PUSH;
    }

    @Override
    public String getName() {
        return "PushAdapter";
    }

    @Override
    public int getPriority() {
        return 3;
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

