package com.tekion.leadmanagement.domain.service.rules;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.service.ScoringRule;

import java.time.Duration;
import java.time.Instant;

/**
 * Scoring rule based on lead recency.
 * Newer leads score higher as they're more likely to convert.
 */
public class RecencyRule implements ScoringRule {

    private static final double WEIGHT = 0.15;

    @Override
    public String getName() {
        return "Recency";
    }

    @Override
    public double getWeight() {
        return WEIGHT;
    }

    @Override
    public double evaluate(Lead lead) {
        if (lead == null || lead.getCreatedAt() == null) {
            return 0.5;
        }

        Instant referenceTime = lead.getLastContactedAt() != null ? 
                lead.getLastContactedAt() : lead.getCreatedAt();
        
        long hoursSinceActivity = Duration.between(referenceTime, Instant.now()).toHours();
        
        // Very recent (< 24 hours): Highest score
        if (hoursSinceActivity < 24) {
            return 1.0;
        }
        
        // Recent (1-3 days): High score
        if (hoursSinceActivity < 72) {
            return 0.85;
        }
        
        // Moderate (3-7 days): Good score
        if (hoursSinceActivity < 168) {
            return 0.7;
        }
        
        // Older (1-2 weeks): Declining score
        if (hoursSinceActivity < 336) {
            return 0.5;
        }
        
        // Stale (2-4 weeks): Low score
        if (hoursSinceActivity < 672) {
            return 0.3;
        }
        
        // Very stale (> 4 weeks): Very low score
        return 0.1;
    }

    @Override
    public String getDescription() {
        return "Evaluates lead freshness based on creation/contact time";
    }
}

