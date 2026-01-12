package com.tekion.leadmanagement.domain.valueobject;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable value object representing the result of a notification attempt.
 */
public final class NotificationResult {
    private final boolean success;
    private final String errorCode;
    private final String errorMessage;
    private final Instant timestamp;
    private final String adapterName;

    private NotificationResult(boolean success, String errorCode, String errorMessage, String adapterName) {
        this.success = success;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.timestamp = Instant.now();
        this.adapterName = adapterName;
    }

    /**
     * Factory method for successful notification.
     */
    public static NotificationResult success(String adapterName) {
        return new NotificationResult(true, null, null, adapterName);
    }

    /**
     * Factory method for failed notification.
     */
    public static NotificationResult failure(String errorCode, String errorMessage, String adapterName) {
        return new NotificationResult(false, errorCode, errorMessage, adapterName);
    }

    /**
     * Factory method for rate-limited notification.
     */
    public static NotificationResult rateLimited(String leadId) {
        return new NotificationResult(false, "RATE_LIMITED", 
                "Rate limit exceeded for lead: " + leadId, "RateLimiter");
    }

    public boolean isSuccess() { return success; }
    public Optional<String> getErrorCode() { return Optional.ofNullable(errorCode); }
    public Optional<String> getErrorMessage() { return Optional.ofNullable(errorMessage); }
    public Instant getTimestamp() { return timestamp; }
    public String getAdapterName() { return adapterName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NotificationResult that = (NotificationResult) o;
        return success == that.success &&
                Objects.equals(errorCode, that.errorCode) &&
                Objects.equals(errorMessage, that.errorMessage);
    }

    @Override
    public int hashCode() {
        return Objects.hash(success, errorCode, errorMessage);
    }

    @Override
    public String toString() {
        if (success) {
            return "NotificationResult{success=true, adapter=" + adapterName + "}";
        }
        return "NotificationResult{success=false, errorCode=" + errorCode + 
                ", errorMessage=" + errorMessage + ", adapter=" + adapterName + "}";
    }
}

