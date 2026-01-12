package com.tekion.leadmanagement.domain.enums;

/**
 * Represents the source/origin of a Lead.
 * Used for scoring and analytics.
 */
public enum LeadSource {
    WEBSITE("Website", 1.0),
    REFERRAL("Referral", 0.9),
    WALK_IN("Walk-in", 0.85),
    PHONE("Phone Inquiry", 0.8),
    SOCIAL_MEDIA("Social Media", 0.7),
    THIRD_PARTY("Third Party", 0.5),
    OTHER("Other", 0.3);

    private final String displayName;
    private final double qualityScore;

    LeadSource(String displayName, double qualityScore) {
        this.displayName = displayName;
        this.qualityScore = qualityScore;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns a quality score between 0.0 and 1.0 for scoring purposes.
     */
    public double getQualityScore() {
        return qualityScore;
    }
}

