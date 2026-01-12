package com.tekion.leadmanagement.domain.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Represents the lifecycle states of a Lead in the system.
 * Encapsulates valid state transitions and terminal state logic.
 */
public enum LeadState {
    NEW("New Lead", false),
    CONTACTED("Contacted", false),
    QUALIFIED("Qualified", false),
    CONVERTED("Converted", true),
    LOST("Lost", true);

    private final String displayName;
    private final boolean terminal;

    LeadState(String displayName, boolean terminal) {
        this.displayName = displayName;
        this.terminal = terminal;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isTerminal() {
        return terminal;
    }

    /**
     * Determines if a transition from this state to the target state is valid.
     * Valid transitions:
     * - NEW -> CONTACTED, LOST
     * - CONTACTED -> QUALIFIED, LOST
     * - QUALIFIED -> CONVERTED, LOST
     * - Terminal states (CONVERTED, LOST) -> no transitions allowed
     */
    public boolean canTransitionTo(LeadState target) {
        if (this.terminal || target == null) {
            return false;
        }
        return getValidTransitions().contains(target);
    }

    /**
     * Returns the set of valid target states from this state.
     */
    public Set<LeadState> getValidTransitions() {
        return switch (this) {
            case NEW -> EnumSet.of(CONTACTED, LOST);
            case CONTACTED -> EnumSet.of(QUALIFIED, LOST);
            case QUALIFIED -> EnumSet.of(CONVERTED, LOST);
            case CONVERTED, LOST -> EnumSet.noneOf(LeadState.class);
        };
    }
}

