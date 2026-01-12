package com.tekion.leadmanagement.domain.entity;

import com.tekion.leadmanagement.domain.enums.LeadSource;
import com.tekion.leadmanagement.domain.enums.LeadState;
import com.tekion.leadmanagement.domain.enums.NotificationType;
import com.tekion.leadmanagement.domain.valueobject.Email;
import com.tekion.leadmanagement.domain.valueobject.PhoneCoordinate;
import com.tekion.leadmanagement.domain.valueobject.VehicleInterest;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Lead entity representing a potential customer in the multi-tenant system.
 * Contains tenant-awareness through dealerId, tenantId, and siteId.
 */
public class Lead {
    private final String leadId;
    private final String dealerId;  // Primary tenant identifier
    private final String tenantId;
    private final String siteId;
    private String firstName;
    private String lastName;
    private Email email;
    private PhoneCoordinate phone;
    private LeadSource source;
    private LeadState state;
    private VehicleInterest vehicleInterest;
    private NotificationType preferredChannel;
    private int engagementScore; // 0-100, for scoring
    private Instant createdAt;
    private Instant updatedAt;
    private Instant lastContactedAt;

    private Lead(Builder builder) {
        this.leadId = builder.leadId;
        this.dealerId = builder.dealerId;
        this.tenantId = builder.tenantId;
        this.siteId = builder.siteId;
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.email = builder.email;
        this.phone = builder.phone;
        this.source = builder.source;
        this.state = builder.state;
        this.vehicleInterest = builder.vehicleInterest;
        this.preferredChannel = builder.preferredChannel;
        this.engagementScore = builder.engagementScore;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.lastContactedAt = builder.lastContactedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Transitions the lead to a new state if the transition is valid.
     * @throws IllegalStateException if transition is not allowed
     */
    public void transitionTo(LeadState newState) {
        if (!state.canTransitionTo(newState)) {
            throw new IllegalStateException(
                    String.format("Cannot transition from %s to %s", state, newState));
        }
        this.state = newState;
        this.updatedAt = Instant.now();
        if (newState == LeadState.CONTACTED) {
            this.lastContactedAt = Instant.now();
        }
    }

    public void updateEngagementScore(int score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Engagement score must be between 0 and 100");
        }
        this.engagementScore = score;
        this.updatedAt = Instant.now();
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Getters
    public String getLeadId() { return leadId; }
    public String getDealerId() { return dealerId; }
    public String getTenantId() { return tenantId; }
    public String getSiteId() { return siteId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public Email getEmail() { return email; }
    public PhoneCoordinate getPhone() { return phone; }
    public LeadSource getSource() { return source; }
    public LeadState getState() { return state; }
    public VehicleInterest getVehicleInterest() { return vehicleInterest; }
    public NotificationType getPreferredChannel() { return preferredChannel; }
    public int getEngagementScore() { return engagementScore; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getLastContactedAt() { return lastContactedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Lead lead = (Lead) o;
        return Objects.equals(leadId, lead.leadId) && Objects.equals(dealerId, lead.dealerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(leadId, dealerId);
    }

    public static class Builder {
        private String leadId = UUID.randomUUID().toString();
        private String dealerId;
        private String tenantId;
        private String siteId;
        private String firstName;
        private String lastName;
        private Email email;
        private PhoneCoordinate phone;
        private LeadSource source = LeadSource.OTHER;
        private LeadState state = LeadState.NEW;
        private VehicleInterest vehicleInterest;
        private NotificationType preferredChannel = NotificationType.EMAIL;
        private int engagementScore = 0;
        private Instant createdAt = Instant.now();
        private Instant updatedAt = Instant.now();
        private Instant lastContactedAt;

        public Builder leadId(String leadId) { this.leadId = leadId; return this; }
        public Builder dealerId(String dealerId) { this.dealerId = dealerId; return this; }
        public Builder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public Builder siteId(String siteId) { this.siteId = siteId; return this; }
        public Builder firstName(String firstName) { this.firstName = firstName; return this; }
        public Builder lastName(String lastName) { this.lastName = lastName; return this; }
        public Builder email(Email email) { this.email = email; return this; }
        public Builder phone(PhoneCoordinate phone) { this.phone = phone; return this; }
        public Builder source(LeadSource source) { this.source = source; return this; }
        public Builder state(LeadState state) { this.state = state; return this; }
        public Builder vehicleInterest(VehicleInterest vi) { this.vehicleInterest = vi; return this; }
        public Builder preferredChannel(NotificationType ch) { this.preferredChannel = ch; return this; }
        public Builder engagementScore(int score) { this.engagementScore = score; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(Instant updatedAt) { this.updatedAt = updatedAt; return this; }
        public Builder lastContactedAt(Instant at) { this.lastContactedAt = at; return this; }

        public Lead build() {
            Objects.requireNonNull(dealerId, "dealerId is required");
            Objects.requireNonNull(tenantId, "tenantId is required");
            Objects.requireNonNull(firstName, "firstName is required");
            Objects.requireNonNull(lastName, "lastName is required");
            return new Lead(this);
        }
    }
}

