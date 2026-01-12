package com.tekion.leadmanagement.domain.service.rules;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.service.ScoringRule;

import java.math.BigDecimal;

/**
 * Scoring rule based on trade-in value.
 * Higher trade-in values indicate serious buyers.
 */
public class TradeInValueRule implements ScoringRule {

    private static final double WEIGHT = 0.20;
    private static final BigDecimal HIGH_VALUE = new BigDecimal("15000");
    private static final BigDecimal MEDIUM_VALUE = new BigDecimal("8000");
    private static final BigDecimal LOW_VALUE = new BigDecimal("3000");

    @Override
    public String getName() {
        return "Trade-In Value";
    }

    @Override
    public double getWeight() {
        return WEIGHT;
    }

    @Override
    public double evaluate(Lead lead) {
        if (lead == null || lead.getVehicleInterest() == null) {
            return 0.3; // No vehicle interest, lower score
        }

        return lead.getVehicleInterest().getTradeInValue()
                .map(this::scoreTradeInValue)
                .orElse(0.4); // No trade-in specified, neutral-low score
    }

    private double scoreTradeInValue(BigDecimal value) {
        if (value.compareTo(HIGH_VALUE) >= 0) {
            return 1.0; // High value trade-in, very motivated buyer
        }
        if (value.compareTo(MEDIUM_VALUE) >= 0) {
            return 0.8; // Good trade-in value
        }
        if (value.compareTo(LOW_VALUE) >= 0) {
            return 0.6; // Moderate trade-in
        }
        if (value.compareTo(BigDecimal.ZERO) > 0) {
            return 0.5; // Has some trade-in value
        }
        return 0.3; // No value
    }

    @Override
    public String getDescription() {
        return "Evaluates buyer seriousness based on trade-in vehicle value";
    }
}

