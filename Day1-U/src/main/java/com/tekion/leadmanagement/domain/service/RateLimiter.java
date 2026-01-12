package com.tekion.leadmanagement.domain.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simple rate limiter for notifications.
 * Limits notifications per lead per day.
 */
public class RateLimiter {

    private final int maxNotificationsPerLeadPerDay;
    private final Map<String, RateLimitEntry> entries = new ConcurrentHashMap<>();

    public RateLimiter(int maxNotificationsPerLeadPerDay) {
        this.maxNotificationsPerLeadPerDay = maxNotificationsPerLeadPerDay;
    }

    /**
     * Checks if a notification can be sent for the given lead.
     * @param dealerId the dealer identifier
     * @param leadId the lead identifier
     * @return true if within rate limit
     */
    public boolean canSend(String dealerId, String leadId) {
        String key = createKey(dealerId, leadId);
        RateLimitEntry entry = entries.compute(key, (k, existing) -> {
            if (existing == null || existing.isExpired()) {
                return new RateLimitEntry();
            }
            return existing;
        });
        return entry.getCount() < maxNotificationsPerLeadPerDay;
    }

    /**
     * Records a sent notification.
     * @param dealerId the dealer identifier
     * @param leadId the lead identifier
     */
    public void recordSend(String dealerId, String leadId) {
        String key = createKey(dealerId, leadId);
        entries.compute(key, (k, existing) -> {
            if (existing == null || existing.isExpired()) {
                RateLimitEntry entry = new RateLimitEntry();
                entry.increment();
                return entry;
            }
            existing.increment();
            return existing;
        });
    }

    /**
     * Gets remaining notifications allowed for a lead today.
     */
    public int getRemainingQuota(String dealerId, String leadId) {
        String key = createKey(dealerId, leadId);
        RateLimitEntry entry = entries.get(key);
        if (entry == null || entry.isExpired()) {
            return maxNotificationsPerLeadPerDay;
        }
        return Math.max(0, maxNotificationsPerLeadPerDay - entry.getCount());
    }

    private String createKey(String dealerId, String leadId) {
        return dealerId + ":" + leadId;
    }

    /**
     * Clears all rate limit entries - useful for testing.
     */
    public void clear() {
        entries.clear();
    }

    private static class RateLimitEntry {
        private final AtomicInteger count = new AtomicInteger(0);
        private final Instant createdAt = Instant.now();

        boolean isExpired() {
            return Instant.now().isAfter(createdAt.plus(1, ChronoUnit.DAYS));
        }

        int getCount() {
            return count.get();
        }

        void increment() {
            count.incrementAndGet();
        }
    }
}

