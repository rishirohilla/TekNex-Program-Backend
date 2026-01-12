package com.tekion.leadmanagement.domain.service;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.enums.NotificationType;
import com.tekion.leadmanagement.domain.port.NotificationPort;
import com.tekion.leadmanagement.domain.valueobject.Notification;
import com.tekion.leadmanagement.domain.valueobject.NotificationResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Domain service for routing notifications through appropriate adapters.
 * Supports channel preference, failover, and rate limiting.
 */
public class NotificationRouter {

    private final List<NotificationPort> adapters;
    private final RateLimiter rateLimiter;

    public NotificationRouter(List<NotificationPort> adapters, RateLimiter rateLimiter) {
        Objects.requireNonNull(adapters, "Adapters cannot be null");
        Objects.requireNonNull(rateLimiter, "RateLimiter cannot be null");
        
        // Sort adapters by priority (lower priority number = higher priority)
        this.adapters = new ArrayList<>(adapters);
        this.adapters.sort(Comparator.comparingInt(NotificationPort::getPriority));
        this.rateLimiter = rateLimiter;
    }

    /**
     * Routes a notification respecting lead preferences and rate limits.
     * Falls back to alternative channels if preferred channel fails.
     *
     * @param notification the notification to send
     * @param lead the lead receiving the notification
     * @return the result of the notification attempt
     */
    public NotificationResult route(Notification notification, Lead lead) {
        Objects.requireNonNull(notification, "Notification cannot be null");
        Objects.requireNonNull(lead, "Lead cannot be null");

        // Check rate limit
        if (!rateLimiter.canSend(lead.getDealerId(), lead.getLeadId())) {
            return NotificationResult.rateLimited(lead.getLeadId());
        }

        NotificationType preferredChannel = lead.getPreferredChannel();
        NotificationType requestedType = notification.getType();

        // Try preferred channel first if it matches the request
        if (preferredChannel != null && preferredChannel == requestedType) {
            NotificationResult result = tryAdaptersForType(notification, preferredChannel);
            if (result.isSuccess()) {
                rateLimiter.recordSend(lead.getDealerId(), lead.getLeadId());
                return result;
            }
        }

        // Try the requested type
        NotificationResult result = tryAdaptersForType(notification, requestedType);
        if (result.isSuccess()) {
            rateLimiter.recordSend(lead.getDealerId(), lead.getLeadId());
            return result;
        }

        // Failover to other channels
        for (NotificationPort adapter : adapters) {
            if (adapter.supports(notification.getType())) {
                continue; // Already tried
            }
            // Create notification for different type
            Notification fallbackNotification = Notification.builder()
                    .type(getTypeForAdapter(adapter))
                    .recipient(notification.getRecipient())
                    .message(notification.getMessage())
                    .subject(notification.getSubject())
                    .leadId(notification.getLeadId())
                    .dealerId(notification.getDealerId())
                    .metadata(notification.getMetadata())
                    .build();
            
            result = adapter.send(fallbackNotification);
            if (result.isSuccess()) {
                rateLimiter.recordSend(lead.getDealerId(), lead.getLeadId());
                return result;
            }
        }

        return NotificationResult.failure("ALL_CHANNELS_FAILED", 
                "All notification channels failed", "NotificationRouter");
    }

    private NotificationResult tryAdaptersForType(Notification notification, NotificationType type) {
        for (NotificationPort adapter : adapters) {
            if (adapter.supports(type)) {
                NotificationResult result = adapter.send(notification);
                if (result.isSuccess()) {
                    return result;
                }
            }
        }
        return NotificationResult.failure("NO_ADAPTER", 
                "No working adapter for type: " + type, "NotificationRouter");
    }

    private NotificationType getTypeForAdapter(NotificationPort adapter) {
        for (NotificationType type : NotificationType.values()) {
            if (adapter.supports(type)) {
                return type;
            }
        }
        return NotificationType.EMAIL; // Default
    }

    public List<NotificationPort> getAdapters() {
        return new ArrayList<>(adapters);
    }
}

