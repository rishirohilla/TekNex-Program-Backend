package com.tekion.leadmanagement.infrastructure.web.dto;

import com.tekion.leadmanagement.domain.enums.LeadSource;
import com.tekion.leadmanagement.domain.enums.NotificationType;

import java.math.BigDecimal;

/**
 * DTO for creating a new lead.
 */
public class CreateLeadRequest {
    private String dealerId;
    private String tenantId;
    private String siteId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneCountryCode;
    private String phoneNumber;
    private LeadSource source;
    private NotificationType preferredChannel;
    private int engagementScore;
    // Vehicle interest
    private String vehicleMake;
    private String vehicleModel;
    private Integer vehicleYear;
    private BigDecimal tradeInValue;

    // Getters and setters
    public String getDealerId() { return dealerId; }
    public void setDealerId(String dealerId) { this.dealerId = dealerId; }
    
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    
    public String getSiteId() { return siteId; }
    public void setSiteId(String siteId) { this.siteId = siteId; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhoneCountryCode() { return phoneCountryCode; }
    public void setPhoneCountryCode(String phoneCountryCode) { this.phoneCountryCode = phoneCountryCode; }
    
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    
    public LeadSource getSource() { return source; }
    public void setSource(LeadSource source) { this.source = source; }
    
    public NotificationType getPreferredChannel() { return preferredChannel; }
    public void setPreferredChannel(NotificationType preferredChannel) { this.preferredChannel = preferredChannel; }
    
    public int getEngagementScore() { return engagementScore; }
    public void setEngagementScore(int engagementScore) { this.engagementScore = engagementScore; }
    
    public String getVehicleMake() { return vehicleMake; }
    public void setVehicleMake(String vehicleMake) { this.vehicleMake = vehicleMake; }
    
    public String getVehicleModel() { return vehicleModel; }
    public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }
    
    public Integer getVehicleYear() { return vehicleYear; }
    public void setVehicleYear(Integer vehicleYear) { this.vehicleYear = vehicleYear; }
    
    public BigDecimal getTradeInValue() { return tradeInValue; }
    public void setTradeInValue(BigDecimal tradeInValue) { this.tradeInValue = tradeInValue; }
}

