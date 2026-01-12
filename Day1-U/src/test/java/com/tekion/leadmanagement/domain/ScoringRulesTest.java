package com.tekion.leadmanagement.domain;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.enums.LeadSource;
import com.tekion.leadmanagement.domain.service.rules.*;
import com.tekion.leadmanagement.domain.valueobject.VehicleInterest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for individual scoring rules.
 */
class ScoringRulesTest {

    private Lead.Builder createBaseLead() {
        return Lead.builder()
                .dealerId("dealer-1")
                .tenantId("tenant-1")
                .firstName("John")
                .lastName("Doe");
    }

    // Source Quality Rule Tests
    @Test
    void sourceQualityRule_shouldScoreWebsiteHighest() {
        SourceQualityRule rule = new SourceQualityRule();
        Lead lead = createBaseLead().source(LeadSource.WEBSITE).build();
        assertEquals(1.0, rule.evaluate(lead));
    }

    @Test
    void sourceQualityRule_shouldScoreOtherLowest() {
        SourceQualityRule rule = new SourceQualityRule();
        Lead lead = createBaseLead().source(LeadSource.OTHER).build();
        assertEquals(0.3, rule.evaluate(lead));
    }

    @Test
    void sourceQualityRule_shouldReturnZeroForNullLead() {
        SourceQualityRule rule = new SourceQualityRule();
        assertEquals(0.0, rule.evaluate(null));
    }

    // Vehicle Age Rule Tests
    @Test
    void vehicleAgeRule_shouldScoreOptimalAgeHighest() {
        VehicleAgeRule rule = new VehicleAgeRule();
        int optimalYear = LocalDate.now().getYear() - 5;
        Lead lead = createBaseLead()
                .vehicleInterest(VehicleInterest.of("Toyota", "Camry", optimalYear))
                .build();
        assertEquals(1.0, rule.evaluate(lead));
    }

    @Test
    void vehicleAgeRule_shouldScoreNewVehicleLower() {
        VehicleAgeRule rule = new VehicleAgeRule();
        int newYear = LocalDate.now().getYear() - 1;
        Lead lead = createBaseLead()
                .vehicleInterest(VehicleInterest.of("Toyota", "Camry", newYear))
                .build();
        assertEquals(0.3, rule.evaluate(lead));
    }

    @Test
    void vehicleAgeRule_shouldReturnNeutralForNoVehicle() {
        VehicleAgeRule rule = new VehicleAgeRule();
        Lead lead = createBaseLead().build();
        assertEquals(0.5, rule.evaluate(lead));
    }

    // Trade-In Value Rule Tests
    @Test
    void tradeInValueRule_shouldScoreHighValueHighest() {
        TradeInValueRule rule = new TradeInValueRule();
        Lead lead = createBaseLead()
                .vehicleInterest(VehicleInterest.of("Toyota", "Camry", 2020, new BigDecimal("20000")))
                .build();
        assertEquals(1.0, rule.evaluate(lead));
    }

    @Test
    void tradeInValueRule_shouldScoreMediumValue() {
        TradeInValueRule rule = new TradeInValueRule();
        Lead lead = createBaseLead()
                .vehicleInterest(VehicleInterest.of("Toyota", "Camry", 2020, new BigDecimal("10000")))
                .build();
        assertEquals(0.8, rule.evaluate(lead));
    }

    @Test
    void tradeInValueRule_shouldReturnLowScoreForNoTradeIn() {
        TradeInValueRule rule = new TradeInValueRule();
        Lead lead = createBaseLead()
                .vehicleInterest(VehicleInterest.of("Toyota", "Camry", 2020))
                .build();
        assertEquals(0.4, rule.evaluate(lead));
    }

    // Engagement Rule Tests
    @Test
    void engagementRule_shouldScaleCorrectly() {
        EngagementRule rule = new EngagementRule();
        
        Lead highEngagement = createBaseLead().engagementScore(100).build();
        assertEquals(1.0, rule.evaluate(highEngagement));
        
        Lead midEngagement = createBaseLead().engagementScore(50).build();
        assertEquals(0.5, rule.evaluate(midEngagement));
        
        Lead lowEngagement = createBaseLead().engagementScore(0).build();
        assertEquals(0.0, rule.evaluate(lowEngagement));
    }

    // Recency Rule Tests
    @Test
    void recencyRule_shouldScoreRecentLeadHighest() {
        RecencyRule rule = new RecencyRule();
        Lead lead = createBaseLead()
                .createdAt(Instant.now().minus(1, ChronoUnit.HOURS))
                .build();
        assertEquals(1.0, rule.evaluate(lead));
    }

    @Test
    void recencyRule_shouldScoreOldLeadLower() {
        RecencyRule rule = new RecencyRule();
        Lead lead = createBaseLead()
                .createdAt(Instant.now().minus(30, ChronoUnit.DAYS))
                .build();
        assertEquals(0.1, rule.evaluate(lead));
    }

    @Test
    void recencyRule_shouldUseLastContactIfAvailable() {
        RecencyRule rule = new RecencyRule();
        Lead lead = createBaseLead()
                .createdAt(Instant.now().minus(30, ChronoUnit.DAYS))
                .lastContactedAt(Instant.now().minus(1, ChronoUnit.HOURS))
                .build();
        assertEquals(1.0, rule.evaluate(lead));
    }
}

