package com.tekion.leadmanagement.domain.service;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.valueobject.ScoringResult;
import com.tekion.leadmanagement.domain.valueobject.ScoringResult.RuleBreakdown;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Domain service for scoring leads based on configurable rules.
 * Combines weighted scores from all rules into a final score.
 */
public class LeadScoringEngine {

    private final List<ScoringRule> rules;

    public LeadScoringEngine(List<ScoringRule> rules) {
        Objects.requireNonNull(rules, "Scoring rules cannot be null");
        if (rules.isEmpty()) {
            throw new IllegalArgumentException("At least one scoring rule is required");
        }
        this.rules = new ArrayList<>(rules);
    }

    /**
     * Scores a lead using all configured rules.
     * @param lead the lead to score
     * @return scoring result with total score and breakdown
     */
    public ScoringResult score(Lead lead) {
        Objects.requireNonNull(lead, "Lead cannot be null");

        List<RuleBreakdown> breakdowns = new ArrayList<>();
        double totalWeightedScore = 0.0;
        double totalWeight = 0.0;

        for (ScoringRule rule : rules) {
            double rawScore = rule.evaluate(lead);
            double weight = rule.getWeight();
            double contribution = rawScore * weight;

            breakdowns.add(new RuleBreakdown(
                    rule.getName(),
                    weight,
                    rawScore,
                    contribution
            ));

            totalWeightedScore += contribution;
            totalWeight += weight;
        }

        // Normalize to 0-100 scale
        double normalizedScore = (totalWeight > 0) 
                ? (totalWeightedScore / totalWeight) * 100 
                : 0.0;

        // Round to 2 decimal places
        normalizedScore = Math.round(normalizedScore * 100.0) / 100.0;

        return ScoringResult.of(normalizedScore, breakdowns, lead.getLeadId());
    }

    /**
     * Scores multiple leads efficiently.
     * @param leads the leads to score
     * @return list of scoring results
     */
    public List<ScoringResult> scoreBatch(List<Lead> leads) {
        Objects.requireNonNull(leads, "Leads list cannot be null");
        return leads.stream()
                .map(this::score)
                .toList();
    }

    /**
     * Returns the configured rules.
     */
    public List<ScoringRule> getRules() {
        return new ArrayList<>(rules);
    }
}

