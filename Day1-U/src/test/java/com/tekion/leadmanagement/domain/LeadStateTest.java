package com.tekion.leadmanagement.domain;

import com.tekion.leadmanagement.domain.enums.LeadState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for LeadState enum.
 */
class LeadStateTest {

    @Test
    void shouldReturnCorrectDisplayName() {
        assertEquals("New Lead", LeadState.NEW.getDisplayName());
        assertEquals("Contacted", LeadState.CONTACTED.getDisplayName());
        assertEquals("Qualified", LeadState.QUALIFIED.getDisplayName());
        assertEquals("Converted", LeadState.CONVERTED.getDisplayName());
        assertEquals("Lost", LeadState.LOST.getDisplayName());
    }

    @Test
    void shouldIdentifyTerminalStates() {
        assertFalse(LeadState.NEW.isTerminal());
        assertFalse(LeadState.CONTACTED.isTerminal());
        assertFalse(LeadState.QUALIFIED.isTerminal());
        assertTrue(LeadState.CONVERTED.isTerminal());
        assertTrue(LeadState.LOST.isTerminal());
    }

    @Test
    void shouldAllowValidTransitionFromNew() {
        assertTrue(LeadState.NEW.canTransitionTo(LeadState.CONTACTED));
        assertTrue(LeadState.NEW.canTransitionTo(LeadState.LOST));
        assertFalse(LeadState.NEW.canTransitionTo(LeadState.QUALIFIED));
        assertFalse(LeadState.NEW.canTransitionTo(LeadState.CONVERTED));
        assertFalse(LeadState.NEW.canTransitionTo(LeadState.NEW));
    }

    @Test
    void shouldAllowValidTransitionFromContacted() {
        assertTrue(LeadState.CONTACTED.canTransitionTo(LeadState.QUALIFIED));
        assertTrue(LeadState.CONTACTED.canTransitionTo(LeadState.LOST));
        assertFalse(LeadState.CONTACTED.canTransitionTo(LeadState.NEW));
        assertFalse(LeadState.CONTACTED.canTransitionTo(LeadState.CONVERTED));
    }

    @Test
    void shouldAllowValidTransitionFromQualified() {
        assertTrue(LeadState.QUALIFIED.canTransitionTo(LeadState.CONVERTED));
        assertTrue(LeadState.QUALIFIED.canTransitionTo(LeadState.LOST));
        assertFalse(LeadState.QUALIFIED.canTransitionTo(LeadState.NEW));
        assertFalse(LeadState.QUALIFIED.canTransitionTo(LeadState.CONTACTED));
    }

    @Test
    void shouldNotAllowTransitionsFromTerminalStates() {
        assertFalse(LeadState.CONVERTED.canTransitionTo(LeadState.NEW));
        assertFalse(LeadState.CONVERTED.canTransitionTo(LeadState.CONTACTED));
        assertFalse(LeadState.CONVERTED.canTransitionTo(LeadState.LOST));
        
        assertFalse(LeadState.LOST.canTransitionTo(LeadState.NEW));
        assertFalse(LeadState.LOST.canTransitionTo(LeadState.CONTACTED));
        assertFalse(LeadState.LOST.canTransitionTo(LeadState.CONVERTED));
    }

    @Test
    void shouldNotAllowTransitionToNull() {
        assertFalse(LeadState.NEW.canTransitionTo(null));
    }

    @Test
    void shouldReturnCorrectValidTransitions() {
        assertEquals(2, LeadState.NEW.getValidTransitions().size());
        assertEquals(2, LeadState.CONTACTED.getValidTransitions().size());
        assertEquals(2, LeadState.QUALIFIED.getValidTransitions().size());
        assertEquals(0, LeadState.CONVERTED.getValidTransitions().size());
        assertEquals(0, LeadState.LOST.getValidTransitions().size());
    }
}

