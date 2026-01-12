package com.tekion.leadmanagement.domain.service.rules;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.service.ScoringRule;

/**
 * Scoring rule based on the age of the vehicle of interest.
 * Newer vehicles or older vehicles ready for replacement score higher.
 */
public class VehicleAgeRule implements ScoringRule {

    private static final double WEIGHT = 0.20;
    private static final int OPTIMAL_AGE_LOW = 3;
    private static final int OPTIMAL_AGE_HIGH = 7;

    @Override
    public String getName() {
        return "Vehicle Age";
    }

    @Override
    public double getWeight() {
        return WEIGHT;
    }

    @Override
    public double evaluate(Lead lead) {
        if (lead == null || lead.getVehicleInterest() == null) {
            return 0.5; // Neutral score if no vehicle interest
        }

        int age = lead.getVehicleInterest().getCurrentVehicleAge();
        
        // New vehicles (0-2 years): Lower priority, owner likely satisfied
        if (age <= 2) {
            return 0.3;
        }
        
        // Sweet spot (3-7 years): Prime time for vehicle replacement
        if (age >= OPTIMAL_AGE_LOW && age <= OPTIMAL_AGE_HIGH) {
            return 1.0;
        }
        
        // Older vehicles (8-12 years): Good prospects
        if (age > OPTIMAL_AGE_HIGH && age <= 12) {
            return 0.8;
        }
        
        // Very old vehicles (13+ years): May be budget constrained
        return 0.5;
    }

    @Override
    public String getDescription() {
        return "Evaluates readiness based on current vehicle age";
    }
}

