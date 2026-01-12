package com.tekion.leadmanagement.application;

import com.tekion.leadmanagement.application.service.LeadApplicationService;
import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.enums.LeadSource;
import com.tekion.leadmanagement.domain.enums.LeadState;
import com.tekion.leadmanagement.domain.enums.NotificationType;
import com.tekion.leadmanagement.domain.service.LeadScoringEngine;
import com.tekion.leadmanagement.domain.service.NotificationRouter;
import com.tekion.leadmanagement.domain.service.RateLimiter;
import com.tekion.leadmanagement.domain.service.rules.*;
import com.tekion.leadmanagement.domain.valueobject.Email;
import com.tekion.leadmanagement.domain.valueobject.PhoneCoordinate;
import com.tekion.leadmanagement.domain.valueobject.ScoringResult;
import com.tekion.leadmanagement.infrastructure.adapter.EmailNotificationAdapter;
import com.tekion.leadmanagement.infrastructure.adapter.InMemoryLeadRepository;
import com.tekion.leadmanagement.infrastructure.adapter.SmsNotificationAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for LeadApplicationService.
 */
class LeadApplicationServiceTest {

    private LeadApplicationService service;
    private InMemoryLeadRepository repository;
    private EmailNotificationAdapter emailAdapter;

    @BeforeEach
    void setUp() {
        repository = new InMemoryLeadRepository();
        repository.clear();

        LeadScoringEngine scoringEngine = new LeadScoringEngine(List.of(
                new SourceQualityRule(),
                new VehicleAgeRule(),
                new TradeInValueRule(),
                new EngagementRule(),
                new RecencyRule()
        ));

        emailAdapter = new EmailNotificationAdapter();
        emailAdapter.clearSentNotifications();
        SmsNotificationAdapter smsAdapter = new SmsNotificationAdapter();
        RateLimiter rateLimiter = new RateLimiter(5);
        NotificationRouter router = new NotificationRouter(
                List.of(emailAdapter, smsAdapter), rateLimiter);

        service = new LeadApplicationService(repository, scoringEngine, router);
    }

    private Lead createLead(String dealerId, String leadId) {
        return Lead.builder()
                .leadId(leadId)
                .dealerId(dealerId)
                .tenantId("tenant-1")
                .firstName("John")
                .lastName("Doe")
                .email(Email.of("john@example.com"))
                .phone(PhoneCoordinate.of("+1", "5551234567"))
                .source(LeadSource.WEBSITE)
                .engagementScore(75)
                .build();
    }

    @Test
    void shouldCreateAndRetrieveLead() {
        Lead lead = createLead("dealer-1", "lead-1");
        Lead saved = service.createLead(lead);

        assertNotNull(saved);
        assertEquals("lead-1", saved.getLeadId());

        Optional<Lead> found = service.getLead("dealer-1", "lead-1");
        assertTrue(found.isPresent());
        assertEquals(lead, found.get());
    }

    @Test
    void shouldGetLeadsByDealer() {
        service.createLead(createLead("dealer-1", "lead-1"));
        service.createLead(createLead("dealer-1", "lead-2"));
        service.createLead(createLead("dealer-2", "lead-3"));

        List<Lead> dealer1Leads = service.getLeadsByDealer("dealer-1");
        assertEquals(2, dealer1Leads.size());
    }

    @Test
    void shouldGetLeadsByState() {
        Lead lead1 = createLead("dealer-1", "lead-1");
        Lead lead2 = createLead("dealer-1", "lead-2");
        lead2.transitionTo(LeadState.CONTACTED);

        service.createLead(lead1);
        service.createLead(lead2);

        List<Lead> newLeads = service.getLeadsByState("dealer-1", LeadState.NEW);
        assertEquals(1, newLeads.size());

        List<Lead> contacted = service.getLeadsByState("dealer-1", LeadState.CONTACTED);
        assertEquals(1, contacted.size());
    }

    @Test
    void shouldTransitionLeadState() {
        service.createLead(createLead("dealer-1", "lead-1"));

        Optional<Lead> updated = service.transitionLeadState("dealer-1", "lead-1", LeadState.CONTACTED);

        assertTrue(updated.isPresent());
        assertEquals(LeadState.CONTACTED, updated.get().getState());
    }

    @Test
    void shouldScoreLead() {
        service.createLead(createLead("dealer-1", "lead-1"));

        Optional<ScoringResult> result = service.scoreLead("dealer-1", "lead-1");

        assertTrue(result.isPresent());
        assertTrue(result.get().getTotalScore() >= 0);
        assertTrue(result.get().getTotalScore() <= 100);
    }

    @Test
    void shouldScoreAllLeads() {
        service.createLead(createLead("dealer-1", "lead-1"));
        service.createLead(createLead("dealer-1", "lead-2"));

        List<ScoringResult> results = service.scoreAllLeads("dealer-1");

        assertEquals(2, results.size());
    }

    @Test
    void shouldSendNotification() {
        service.createLead(createLead("dealer-1", "lead-1"));

        var result = service.sendNotification(
                "dealer-1", "lead-1", "Hello!", NotificationType.EMAIL);

        assertTrue(result.isPresent());
        assertTrue(result.get().isSuccess());
        assertEquals(1, emailAdapter.getSentNotifications().size());
    }

    @Test
    void shouldDeleteLead() {
        service.createLead(createLead("dealer-1", "lead-1"));
        assertTrue(service.deleteLead("dealer-1", "lead-1"));
        assertTrue(service.getLead("dealer-1", "lead-1").isEmpty());
    }

    @Test
    void shouldCountLeads() {
        service.createLead(createLead("dealer-1", "lead-1"));
        service.createLead(createLead("dealer-1", "lead-2"));
        assertEquals(2, service.countLeads("dealer-1"));
    }
}

