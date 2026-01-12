package com.tekion.leadmanagement.domain.valueobject;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable value object representing the result of lead scoring.
 */
public final class ScoringResult {
    private final double totalScore; // 0-100 scale
    private final List<RuleBreakdown> breakdown;
    private final String leadId;

    private ScoringResult(double totalScore, List<RuleBreakdown> breakdown, String leadId) {
        this.totalScore = totalScore;
        this.breakdown = Collections.unmodifiableList(breakdown);
        this.leadId = leadId;
    }

    public static ScoringResult of(double totalScore, List<RuleBreakdown> breakdown, String leadId) {
        return new ScoringResult(totalScore, breakdown, leadId);
    }

    public double getTotalScore() { return totalScore; }
    public List<RuleBreakdown> getBreakdown() { return breakdown; }
    public String getLeadId() { return leadId; }

    /**
     * Returns a category based on score.
     */
    public String getCategory() {
        if (totalScore >= 80) return "HOT";
        if (totalScore >= 60) return "WARM";
        if (totalScore >= 40) return "COOL";
        return "COLD";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ScoringResult that = (ScoringResult) o;
        return Double.compare(that.totalScore, totalScore) == 0 &&
                Objects.equals(leadId, that.leadId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(totalScore, leadId);
    }

    @Override
    public String toString() {
        return String.format("ScoringResult{leadId=%s, score=%.2f, category=%s}", 
                leadId, totalScore, getCategory());
    }

    /**
     * Represents the contribution of a single rule to the total score.
     */
    public static final class RuleBreakdown {
        private final String ruleName;
        private final double weight;
        private final double rawScore;
        private final double contribution;

        public RuleBreakdown(String ruleName, double weight, double rawScore, double contribution) {
            this.ruleName = ruleName;
            this.weight = weight;
            this.rawScore = rawScore;
            this.contribution = contribution;
        }

        public String getRuleName() { return ruleName; }
        public double getWeight() { return weight; }
        public double getRawScore() { return rawScore; }
        public double getContribution() { return contribution; }

        @Override
        public String toString() {
            return String.format("%s: raw=%.2f, weight=%.2f, contribution=%.2f", 
                    ruleName, rawScore, weight, contribution);
        }
    }
}

