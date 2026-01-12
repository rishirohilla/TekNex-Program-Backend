package com.tekion.leadmanagement.domain.service.rules;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.service.ScoringRule;

/**
 * Scoring rule based on lead engagement level.
 * Uses the engagement score stored on the lead (0-100).
 */
public class EngagementRule implements ScoringRule {

    private static final double WEIGHT = 0.25;

    @Override
    public String getName() {
        return "Engagement";
    }

    @Override
    public double getWeight() {
        return WEIGHT;
    }

    @Override
    public double evaluate(Lead lead) {
        if (lead == null) {
            return 0.0;
        }

        int engagementScore = lead.getEngagementScore();
        
        // Convert 0-100 score to 0.0-1.0 scale
        return Math.min(1.0, Math.max(0.0, engagementScore / 100.0));
    }

    @Override
    public String getDescription() {
        return "Evaluates lead engagement level based on interactions";
    }
}

