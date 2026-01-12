package com.tekion.leadmanagement.infrastructure.web.dto;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.enums.LeadSource;
import com.tekion.leadmanagement.domain.enums.LeadState;
import com.tekion.leadmanagement.domain.enums.NotificationType;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO for lead responses.
 */
public class LeadResponse {
    private String leadId;
    private String dealerId;
    private String tenantId;
    private String siteId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LeadSource source;
    private LeadState state;
    private NotificationType preferredChannel;
    private int engagementScore;
    private String vehicleInterest;
    private BigDecimal tradeInValue;
    private Instant createdAt;
    private Instant updatedAt;

    public static LeadResponse fromEntity(Lead lead) {
        LeadResponse response = new LeadResponse();
        response.leadId = lead.getLeadId();
        response.dealerId = lead.getDealerId();
        response.tenantId = lead.getTenantId();
        response.siteId = lead.getSiteId();
        response.firstName = lead.getFirstName();
        response.lastName = lead.getLastName();
        response.email = lead.getEmail() != null ? lead.getEmail().getValue() : null;
        response.phone = lead.getPhone() != null ? lead.getPhone().getFullNumber() : null;
        response.source = lead.getSource();
        response.state = lead.getState();
        response.preferredChannel = lead.getPreferredChannel();
        response.engagementScore = lead.getEngagementScore();
        if (lead.getVehicleInterest() != null) {
            response.vehicleInterest = lead.getVehicleInterest().toString();
            response.tradeInValue = lead.getVehicleInterest().getTradeInValue().orElse(null);
        }
        response.createdAt = lead.getCreatedAt();
        response.updatedAt = lead.getUpdatedAt();
        return response;
    }

    // Getters
    public String getLeadId() { return leadId; }
    public String getDealerId() { return dealerId; }
    public String getTenantId() { return tenantId; }
    public String getSiteId() { return siteId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public LeadSource getSource() { return source; }
    public LeadState getState() { return state; }
    public NotificationType getPreferredChannel() { return preferredChannel; }
    public int getEngagementScore() { return engagementScore; }
    public String getVehicleInterest() { return vehicleInterest; }
    public BigDecimal getTradeInValue() { return tradeInValue; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}

