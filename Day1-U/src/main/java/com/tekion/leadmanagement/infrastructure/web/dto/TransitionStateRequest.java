package com.tekion.leadmanagement.infrastructure.web.dto;

import com.tekion.leadmanagement.domain.enums.LeadState;

/**
 * DTO for transitioning lead state.
 */
public class TransitionStateRequest {
    private LeadState newState;

    public LeadState getNewState() { return newState; }
    public void setNewState(LeadState newState) { this.newState = newState; }
}

