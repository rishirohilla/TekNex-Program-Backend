package com.tekion.leadmanagement.domain;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.enums.LeadSource;
import com.tekion.leadmanagement.domain.enums.LeadState;
import com.tekion.leadmanagement.domain.valueobject.Email;
import com.tekion.leadmanagement.domain.valueobject.PhoneCoordinate;
import com.tekion.leadmanagement.domain.valueobject.VehicleInterest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Lead entity.
 */
class LeadTest {

    private Lead createTestLead() {
        return Lead.builder()
                .dealerId("dealer-1")
                .tenantId("tenant-1")
                .siteId("site-1")
                .firstName("John")
                .lastName("Doe")
                .email(Email.of("john@example.com"))
                .phone(PhoneCoordinate.of("+1", "5551234567"))
                .source(LeadSource.WEBSITE)
                .vehicleInterest(VehicleInterest.of("Toyota", "Camry", 2020, new BigDecimal("10000")))
                .engagementScore(75)
                .build();
    }

    @Test
    void shouldCreateLeadWithBuilder() {
        Lead lead = createTestLead();
        
        assertNotNull(lead.getLeadId());
        assertEquals("dealer-1", lead.getDealerId());
        assertEquals("tenant-1", lead.getTenantId());
        assertEquals("John", lead.getFirstName());
        assertEquals("Doe", lead.getLastName());
        assertEquals("John Doe", lead.getFullName());
        assertEquals(LeadState.NEW, lead.getState());
        assertEquals(75, lead.getEngagementScore());
    }

    @Test
    void shouldRequireDealerId() {
        assertThrows(NullPointerException.class, () -> 
                Lead.builder()
                        .tenantId("tenant-1")
                        .firstName("John")
                        .lastName("Doe")
                        .build());
    }

    @Test
    void shouldRequireTenantId() {
        assertThrows(NullPointerException.class, () -> 
                Lead.builder()
                        .dealerId("dealer-1")
                        .firstName("John")
                        .lastName("Doe")
                        .build());
    }

    @Test
    void shouldTransitionStateSuccessfully() {
        Lead lead = createTestLead();
        assertEquals(LeadState.NEW, lead.getState());
        
        lead.transitionTo(LeadState.CONTACTED);
        assertEquals(LeadState.CONTACTED, lead.getState());
        assertNotNull(lead.getLastContactedAt());
        
        lead.transitionTo(LeadState.QUALIFIED);
        assertEquals(LeadState.QUALIFIED, lead.getState());
        
        lead.transitionTo(LeadState.CONVERTED);
        assertEquals(LeadState.CONVERTED, lead.getState());
    }

    @Test
    void shouldThrowOnInvalidStateTransition() {
        Lead lead = createTestLead();
        
        assertThrows(IllegalStateException.class, () -> 
                lead.transitionTo(LeadState.CONVERTED));
        
        assertThrows(IllegalStateException.class, () -> 
                lead.transitionTo(LeadState.QUALIFIED));
    }

    @Test
    void shouldNotAllowTransitionFromTerminalState() {
        Lead lead = createTestLead();
        lead.transitionTo(LeadState.LOST);
        
        assertThrows(IllegalStateException.class, () -> 
                lead.transitionTo(LeadState.NEW));
    }

    @Test
    void shouldUpdateEngagementScore() {
        Lead lead = createTestLead();
        lead.updateEngagementScore(90);
        assertEquals(90, lead.getEngagementScore());
    }

    @Test
    void shouldThrowOnInvalidEngagementScore() {
        Lead lead = createTestLead();
        assertThrows(IllegalArgumentException.class, () -> 
                lead.updateEngagementScore(-1));
        assertThrows(IllegalArgumentException.class, () -> 
                lead.updateEngagementScore(101));
    }

    @Test
    void shouldImplementEqualsBasedOnIdAndDealer() {
        Lead lead1 = Lead.builder()
                .leadId("lead-1")
                .dealerId("dealer-1")
                .tenantId("tenant-1")
                .firstName("John")
                .lastName("Doe")
                .build();
        
        Lead lead2 = Lead.builder()
                .leadId("lead-1")
                .dealerId("dealer-1")
                .tenantId("tenant-1")
                .firstName("Jane")
                .lastName("Smith")
                .build();
        
        Lead lead3 = Lead.builder()
                .leadId("lead-2")
                .dealerId("dealer-1")
                .tenantId("tenant-1")
                .firstName("John")
                .lastName("Doe")
                .build();
        
        assertEquals(lead1, lead2);
        assertNotEquals(lead1, lead3);
        assertEquals(lead1.hashCode(), lead2.hashCode());
    }
}

