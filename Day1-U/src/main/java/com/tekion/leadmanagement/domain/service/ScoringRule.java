package com.tekion.leadmanagement.domain.service;

import com.tekion.leadmanagement.domain.entity.Lead;

/**
 * Interface for lead scoring rules.
 * Each rule evaluates a specific aspect of a lead.
 */
public interface ScoringRule {

    /**
     * Returns the name of this scoring rule.
     */
    String getName();

    /**
     * Returns the weight of this rule in the overall score (0.0 to 1.0).
     */
    double getWeight();

    /**
     * Evaluates the lead and returns a score between 0.0 and 1.0.
     * @param lead the lead to evaluate
     * @return score between 0.0 (lowest) and 1.0 (highest)
     */
    double evaluate(Lead lead);

    /**
     * Returns a description of this rule.
     */
    default String getDescription() {
        return getName();
    }
}

