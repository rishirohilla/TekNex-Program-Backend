package com.tekion.leadmanagement.domain;

import com.tekion.leadmanagement.domain.service.RateLimiter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RateLimiter.
 */
class RateLimiterTest {

    private RateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter = new RateLimiter(3);
        rateLimiter.clear();
    }

    @Test
    void shouldAllowSendWithinLimit() {
        assertTrue(rateLimiter.canSend("dealer-1", "lead-1"));
        rateLimiter.recordSend("dealer-1", "lead-1");
        
        assertTrue(rateLimiter.canSend("dealer-1", "lead-1"));
        rateLimiter.recordSend("dealer-1", "lead-1");
        
        assertTrue(rateLimiter.canSend("dealer-1", "lead-1"));
        rateLimiter.recordSend("dealer-1", "lead-1");
    }

    @Test
    void shouldBlockWhenLimitExceeded() {
        rateLimiter.recordSend("dealer-1", "lead-1");
        rateLimiter.recordSend("dealer-1", "lead-1");
        rateLimiter.recordSend("dealer-1", "lead-1");

        assertFalse(rateLimiter.canSend("dealer-1", "lead-1"));
    }

    @Test
    void shouldTrackDifferentLeadsSeparately() {
        rateLimiter.recordSend("dealer-1", "lead-1");
        rateLimiter.recordSend("dealer-1", "lead-1");
        rateLimiter.recordSend("dealer-1", "lead-1");

        assertFalse(rateLimiter.canSend("dealer-1", "lead-1"));
        assertTrue(rateLimiter.canSend("dealer-1", "lead-2"));
    }

    @Test
    void shouldTrackDifferentDealersSeparately() {
        rateLimiter.recordSend("dealer-1", "lead-1");
        rateLimiter.recordSend("dealer-1", "lead-1");
        rateLimiter.recordSend("dealer-1", "lead-1");

        assertFalse(rateLimiter.canSend("dealer-1", "lead-1"));
        assertTrue(rateLimiter.canSend("dealer-2", "lead-1"));
    }

    @Test
    void shouldReturnCorrectRemainingQuota() {
        assertEquals(3, rateLimiter.getRemainingQuota("dealer-1", "lead-1"));
        
        rateLimiter.recordSend("dealer-1", "lead-1");
        assertEquals(2, rateLimiter.getRemainingQuota("dealer-1", "lead-1"));
        
        rateLimiter.recordSend("dealer-1", "lead-1");
        assertEquals(1, rateLimiter.getRemainingQuota("dealer-1", "lead-1"));
        
        rateLimiter.recordSend("dealer-1", "lead-1");
        assertEquals(0, rateLimiter.getRemainingQuota("dealer-1", "lead-1"));
    }

    @Test
    void shouldClearAllEntries() {
        rateLimiter.recordSend("dealer-1", "lead-1");
        rateLimiter.recordSend("dealer-1", "lead-1");
        rateLimiter.recordSend("dealer-1", "lead-1");

        rateLimiter.clear();
        
        assertTrue(rateLimiter.canSend("dealer-1", "lead-1"));
        assertEquals(3, rateLimiter.getRemainingQuota("dealer-1", "lead-1"));
    }
}

