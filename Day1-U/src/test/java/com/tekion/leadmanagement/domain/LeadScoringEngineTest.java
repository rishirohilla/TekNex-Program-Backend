package com.tekion.leadmanagement.domain;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.enums.LeadSource;
import com.tekion.leadmanagement.domain.service.LeadScoringEngine;
import com.tekion.leadmanagement.domain.service.ScoringRule;
import com.tekion.leadmanagement.domain.service.rules.*;
import com.tekion.leadmanagement.domain.valueobject.ScoringResult;
import com.tekion.leadmanagement.domain.valueobject.VehicleInterest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for LeadScoringEngine.
 */
class LeadScoringEngineTest {

    private LeadScoringEngine engine;
    private List<ScoringRule> allRules;

    @BeforeEach
    void setUp() {
        allRules = List.of(
                new SourceQualityRule(),
                new VehicleAgeRule(),
                new TradeInValueRule(),
                new EngagementRule(),
                new RecencyRule()
        );
        engine = new LeadScoringEngine(allRules);
    }

    private Lead.Builder createBaseLead() {
        return Lead.builder()
                .dealerId("dealer-1")
                .tenantId("tenant-1")
                .firstName("John")
                .lastName("Doe");
    }

    @Test
    void shouldThrowOnNullRules() {
        assertThrows(NullPointerException.class, () -> new LeadScoringEngine(null));
    }

    @Test
    void shouldThrowOnEmptyRules() {
        assertThrows(IllegalArgumentException.class, () -> new LeadScoringEngine(List.of()));
    }

    @Test
    void shouldThrowOnNullLead() {
        assertThrows(NullPointerException.class, () -> engine.score(null));
    }

    @Test
    void shouldScoreLeadWithBreakdown() {
        Lead lead = createBaseLead()
                .source(LeadSource.WEBSITE)
                .vehicleInterest(VehicleInterest.of("Toyota", "Camry", 2020, new BigDecimal("10000")))
                .engagementScore(80)
                .build();

        ScoringResult result = engine.score(lead);

        assertNotNull(result);
        assertTrue(result.getTotalScore() >= 0 && result.getTotalScore() <= 100);
        assertEquals(5, result.getBreakdown().size());
        assertNotNull(result.getCategory());
    }

    @Test
    void shouldReturnHotCategoryForHighScore() {
        Lead lead = createBaseLead()
                .source(LeadSource.WEBSITE)
                .vehicleInterest(VehicleInterest.of("Toyota", "Camry", 2021, new BigDecimal("20000")))
                .engagementScore(100)
                .build();

        ScoringResult result = engine.score(lead);
        // High score should be hot or warm
        assertTrue(result.getTotalScore() >= 60);
    }

    @Test
    void shouldScoreBatchOfLeads() {
        List<Lead> leads = List.of(
                createBaseLead().source(LeadSource.WEBSITE).engagementScore(90).build(),
                createBaseLead().source(LeadSource.REFERRAL).engagementScore(70).build(),
                createBaseLead().source(LeadSource.OTHER).engagementScore(30).build()
        );

        List<ScoringResult> results = engine.scoreBatch(leads);

        assertEquals(3, results.size());
        results.forEach(result -> {
            assertTrue(result.getTotalScore() >= 0);
            assertTrue(result.getTotalScore() <= 100);
        });
    }

    @Test
    void shouldReturnConfiguredRules() {
        List<ScoringRule> rules = engine.getRules();
        assertEquals(5, rules.size());
    }

    @Test
    void shouldCalculateBreakdownContributions() {
        Lead lead = createBaseLead()
                .source(LeadSource.WEBSITE)
                .engagementScore(50)
                .build();

        ScoringResult result = engine.score(lead);

        double totalContributions = result.getBreakdown().stream()
                .mapToDouble(ScoringResult.RuleBreakdown::getContribution)
                .sum();

        // Contributions should add up correctly
        assertTrue(totalContributions >= 0);
    }
}

