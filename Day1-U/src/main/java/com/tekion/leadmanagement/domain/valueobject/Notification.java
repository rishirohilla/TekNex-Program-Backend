package com.tekion.leadmanagement.domain.valueobject;

import com.tekion.leadmanagement.domain.enums.NotificationType;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable value object representing a notification to be sent.
 */
public final class Notification {
    private final NotificationType type;
    private final String recipient;
    private final String message;
    private final String subject;
    private final String leadId;
    private final String dealerId;
    private final Map<String, String> metadata;

    private Notification(Builder builder) {
        this.type = builder.type;
        this.recipient = builder.recipient;
        this.message = builder.message;
        this.subject = builder.subject;
        this.leadId = builder.leadId;
        this.dealerId = builder.dealerId;
        this.metadata = builder.metadata != null ? 
                Collections.unmodifiableMap(builder.metadata) : Collections.emptyMap();
    }

    public static Builder builder() {
        return new Builder();
    }

    public NotificationType getType() { return type; }
    public String getRecipient() { return recipient; }
    public String getMessage() { return message; }
    public String getSubject() { return subject; }
    public String getLeadId() { return leadId; }
    public String getDealerId() { return dealerId; }
    public Map<String, String> getMetadata() { return metadata; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Notification that = (Notification) o;
        return type == that.type &&
                Objects.equals(recipient, that.recipient) &&
                Objects.equals(message, that.message) &&
                Objects.equals(leadId, that.leadId) &&
                Objects.equals(dealerId, that.dealerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, recipient, message, leadId, dealerId);
    }

    public static class Builder {
        private NotificationType type;
        private String recipient;
        private String message;
        private String subject;
        private String leadId;
        private String dealerId;
        private Map<String, String> metadata;

        public Builder type(NotificationType type) { this.type = type; return this; }
        public Builder recipient(String recipient) { this.recipient = recipient; return this; }
        public Builder message(String message) { this.message = message; return this; }
        public Builder subject(String subject) { this.subject = subject; return this; }
        public Builder leadId(String leadId) { this.leadId = leadId; return this; }
        public Builder dealerId(String dealerId) { this.dealerId = dealerId; return this; }
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata; return this; }

        public Notification build() {
            Objects.requireNonNull(type, "Notification type is required");
            Objects.requireNonNull(recipient, "Recipient is required");
            Objects.requireNonNull(message, "Message is required");
            Objects.requireNonNull(dealerId, "DealerId is required");
            return new Notification(this);
        }
    }
}

