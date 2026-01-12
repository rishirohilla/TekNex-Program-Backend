package com.tekion.leadmanagement.infrastructure.web;

import com.tekion.leadmanagement.application.service.LeadApplicationService;
import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.enums.LeadState;
import com.tekion.leadmanagement.domain.valueobject.Email;
import com.tekion.leadmanagement.domain.valueobject.PhoneCoordinate;
import com.tekion.leadmanagement.domain.valueobject.VehicleInterest;
import com.tekion.leadmanagement.infrastructure.web.dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST controller for lead management operations.
 */
@RestController
@RequestMapping("/api/dealers/{dealerId}/leads")
@CrossOrigin(origins = "*")
public class LeadController {

    private final LeadApplicationService leadService;

    public LeadController(LeadApplicationService leadService) {
        this.leadService = leadService;
    }

    @PostMapping
    public ResponseEntity<?> createLead(
            @PathVariable String dealerId,
            @RequestBody CreateLeadRequest request) {
        try {
            Lead.Builder builder = Lead.builder()
                    .dealerId(dealerId)
                    .tenantId(request.getTenantId() != null ? request.getTenantId() : dealerId)
                    .siteId(request.getSiteId())
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .source(request.getSource())
                    .preferredChannel(request.getPreferredChannel())
                    .engagementScore(request.getEngagementScore());

            if (request.getEmail() != null) {
                builder.email(Email.of(request.getEmail()));
            }
            if (request.getPhoneCountryCode() != null && request.getPhoneNumber() != null) {
                builder.phone(PhoneCoordinate.of(request.getPhoneCountryCode(), request.getPhoneNumber()));
            }
            if (request.getVehicleMake() != null && request.getVehicleModel() != null && request.getVehicleYear() != null) {
                builder.vehicleInterest(VehicleInterest.of(
                        request.getVehicleMake(),
                        request.getVehicleModel(),
                        request.getVehicleYear(),
                        request.getTradeInValue()
                ));
            }

            Lead lead = leadService.createLead(builder.build());
            return ResponseEntity.ok(LeadResponse.fromEntity(lead));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{leadId}")
    public ResponseEntity<?> getLead(
            @PathVariable String dealerId,
            @PathVariable String leadId) {
        return leadService.getLead(dealerId, leadId)
                .map(lead -> ResponseEntity.ok(LeadResponse.fromEntity(lead)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<LeadResponse>> getAllLeads(
            @PathVariable String dealerId,
            @RequestParam(required = false) LeadState state) {
        List<Lead> leads = state != null
                ? leadService.getLeadsByState(dealerId, state)
                : leadService.getLeadsByDealer(dealerId);
        
        List<LeadResponse> responses = leads.stream()
                .map(LeadResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/{leadId}/transition")
    public ResponseEntity<?> transitionState(
            @PathVariable String dealerId,
            @PathVariable String leadId,
            @RequestBody TransitionStateRequest request) {
        try {
            return leadService.transitionLeadState(dealerId, leadId, request.getNewState())
                    .map(lead -> ResponseEntity.ok(LeadResponse.fromEntity(lead)))
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{leadId}/score")
    public ResponseEntity<?> scoreLead(
            @PathVariable String dealerId,
            @PathVariable String leadId) {
        return leadService.scoreLead(dealerId, leadId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/scores")
    public ResponseEntity<?> scoreAllLeads(@PathVariable String dealerId) {
        return ResponseEntity.ok(leadService.scoreAllLeads(dealerId));
    }

    @PostMapping("/{leadId}/notify")
    public ResponseEntity<?> sendNotification(
            @PathVariable String dealerId,
            @PathVariable String leadId,
            @RequestBody SendNotificationRequest request) {
        return leadService.sendNotification(dealerId, leadId, request.getMessage(), request.getType())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{leadId}")
    public ResponseEntity<?> deleteLead(
            @PathVariable String dealerId,
            @PathVariable String leadId) {
        boolean deleted = leadService.deleteLead(dealerId, leadId);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> countLeads(@PathVariable String dealerId) {
        return ResponseEntity.ok(Map.of("count", leadService.countLeads(dealerId)));
    }
}

