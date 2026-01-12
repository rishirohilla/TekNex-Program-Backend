package com.tekion.leadmanagement.domain.service.rules;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.service.ScoringRule;

/**
 * Scoring rule based on the lead source quality.
 * Website and referral leads score highest.
 */
public class SourceQualityRule implements ScoringRule {

    private static final double WEIGHT = 0.20;

    @Override
    public String getName() {
        return "Source Quality";
    }

    @Override
    public double getWeight() {
        return WEIGHT;
    }

    @Override
    public double evaluate(Lead lead) {
        if (lead == null || lead.getSource() == null) {
            return 0.0;
        }
        return lead.getSource().getQualityScore();
    }

    @Override
    public String getDescription() {
        return "Evaluates lead quality based on acquisition source";
    }
}

