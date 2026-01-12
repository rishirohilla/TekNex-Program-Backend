package com.tekion.leadmanagement.domain.port;

import com.tekion.leadmanagement.domain.enums.NotificationType;
import com.tekion.leadmanagement.domain.valueobject.Notification;
import com.tekion.leadmanagement.domain.valueobject.NotificationResult;

/**
 * Output port for sending notifications.
 * Each adapter implements this for a specific channel.
 */
public interface NotificationPort {

    /**
     * Sends a notification.
     * @param notification the notification to send
     * @return the result of the send attempt
     */
    NotificationResult send(Notification notification);

    /**
     * Checks if this adapter supports the given notification type.
     * @param type the notification type
     * @return true if supported
     */
    boolean supports(NotificationType type);

    /**
     * Returns the name of this adapter for logging/debugging.
     */
    String getName();

    /**
     * Returns the priority of this adapter (lower = higher priority).
     */
    default int getPriority() {
        return 100;
    }
}

