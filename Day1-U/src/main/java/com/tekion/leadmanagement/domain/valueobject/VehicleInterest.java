package com.tekion.leadmanagement.domain.valueobject;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable value object representing a customer's vehicle interest.
 */
public final class VehicleInterest {
    private final String make;
    private final String model;
    private final int year;
    private final BigDecimal tradeInValue; // nullable

    private VehicleInterest(String make, String model, int year, BigDecimal tradeInValue) {
        this.make = make;
        this.model = model;
        this.year = year;
        this.tradeInValue = tradeInValue;
    }

    /**
     * Factory method to create a VehicleInterest without trade-in.
     */
    public static VehicleInterest of(String make, String model, int year) {
        return of(make, model, year, null);
    }

    /**
     * Factory method to create a VehicleInterest with optional trade-in value.
     */
    public static VehicleInterest of(String make, String model, int year, BigDecimal tradeInValue) {
        if (make == null || make.isBlank()) {
            throw new IllegalArgumentException("Make cannot be null or blank");
        }
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Model cannot be null or blank");
        }
        int currentYear = LocalDate.now().getYear();
        if (year < 1900 || year > currentYear + 2) {
            throw new IllegalArgumentException("Invalid vehicle year: " + year);
        }
        if (tradeInValue != null && tradeInValue.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Trade-in value cannot be negative");
        }
        return new VehicleInterest(make.trim(), model.trim(), year, tradeInValue);
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    /**
     * Returns the trade-in value as an Optional.
     */
    public Optional<BigDecimal> getTradeInValue() {
        return Optional.ofNullable(tradeInValue);
    }

    /**
     * Computes the current age of the vehicle based on the current year.
     */
    public int getCurrentVehicleAge() {
        return LocalDate.now().getYear() - year;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VehicleInterest that = (VehicleInterest) o;
        return year == that.year &&
                Objects.equals(make, that.make) &&
                Objects.equals(model, that.model) &&
                Objects.equals(tradeInValue, that.tradeInValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(make, model, year, tradeInValue);
    }

    @Override
    public String toString() {
        return String.format("%d %s %s%s", year, make, model,
                tradeInValue != null ? " (Trade-in: $" + tradeInValue + ")" : "");
    }
}

