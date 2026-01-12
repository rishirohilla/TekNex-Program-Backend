package com.tekion.leadmanagement.application.service;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.enums.LeadState;
import com.tekion.leadmanagement.domain.enums.NotificationType;
import com.tekion.leadmanagement.domain.port.LeadPersistencePort;
import com.tekion.leadmanagement.domain.service.LeadScoringEngine;
import com.tekion.leadmanagement.domain.service.NotificationRouter;
import com.tekion.leadmanagement.domain.valueobject.Notification;
import com.tekion.leadmanagement.domain.valueobject.NotificationResult;
import com.tekion.leadmanagement.domain.valueobject.ScoringResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Application service orchestrating lead operations.
 * Acts as the main entry point for use cases.
 */
@Service
public class LeadApplicationService {

    private final LeadPersistencePort leadRepository;
    private final LeadScoringEngine scoringEngine;
    private final NotificationRouter notificationRouter;

    public LeadApplicationService(
            LeadPersistencePort leadRepository,
            LeadScoringEngine scoringEngine,
            NotificationRouter notificationRouter) {
        this.leadRepository = leadRepository;
        this.scoringEngine = scoringEngine;
        this.notificationRouter = notificationRouter;
    }

    public Lead createLead(Lead lead) {
        return leadRepository.save(lead);
    }

    public Optional<Lead> getLead(String dealerId, String leadId) {
        return leadRepository.findByDealerIdAndLeadId(dealerId, leadId);
    }

    public List<Lead> getLeadsByDealer(String dealerId) {
        return leadRepository.findAllByDealerId(dealerId);
    }

    public List<Lead> getLeadsByState(String dealerId, LeadState state) {
        return leadRepository.findByDealerIdAndState(dealerId, state);
    }

    public Optional<Lead> transitionLeadState(String dealerId, String leadId, LeadState newState) {
        return leadRepository.findByDealerIdAndLeadId(dealerId, leadId)
                .map(lead -> {
                    lead.transitionTo(newState);
                    return leadRepository.save(lead);
                });
    }

    public Optional<ScoringResult> scoreLead(String dealerId, String leadId) {
        return leadRepository.findByDealerIdAndLeadId(dealerId, leadId)
                .map(scoringEngine::score);
    }

    public List<ScoringResult> scoreAllLeads(String dealerId) {
        List<Lead> leads = leadRepository.findAllByDealerId(dealerId);
        return scoringEngine.scoreBatch(leads);
    }

    public Optional<NotificationResult> sendNotification(
            String dealerId, 
            String leadId, 
            String message,
            NotificationType type) {
        return leadRepository.findByDealerIdAndLeadId(dealerId, leadId)
                .map(lead -> {
                    String recipient = type == NotificationType.EMAIL 
                            ? lead.getEmail().getValue() 
                            : lead.getPhone().getFullNumber();
                    
                    Notification notification = Notification.builder()
                            .type(type)
                            .recipient(recipient)
                            .message(message)
                            .subject("Lead Update")
                            .leadId(leadId)
                            .dealerId(dealerId)
                            .build();
                    
                    return notificationRouter.route(notification, lead);
                });
    }

    public boolean deleteLead(String dealerId, String leadId) {
        return leadRepository.delete(dealerId, leadId);
    }

    public long countLeads(String dealerId) {
        return leadRepository.countByDealerId(dealerId);
    }
}

