package com.tekion.leadmanagement.domain.valueobject;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Immutable value object representing a phone number with country code.
 */
public final class PhoneCoordinate {
    private static final Pattern COUNTRY_CODE_PATTERN = Pattern.compile("^\\+?[1-9]\\d{0,2}$");
    private static final Pattern PHONE_NUMBER_PATTERN = Pattern.compile("^\\d{7,15}$");

    private final String countryCode;
    private final String number;

    private PhoneCoordinate(String countryCode, String number) {
        this.countryCode = countryCode;
        this.number = number;
    }

    /**
     * Factory method to create a validated PhoneCoordinate.
     * @param countryCode the country code (e.g., "+1", "91")
     * @param number the phone number (digits only, 7-15 characters)
     * @return a new PhoneCoordinate instance
     * @throws IllegalArgumentException if validation fails
     */
    public static PhoneCoordinate of(String countryCode, String number) {
        if (countryCode == null || countryCode.isBlank()) {
            throw new IllegalArgumentException("Country code cannot be null or blank");
        }
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be null or blank");
        }

        String normalizedCode = countryCode.trim();
        if (!normalizedCode.startsWith("+")) {
            normalizedCode = "+" + normalizedCode;
        }

        String cleanNumber = number.replaceAll("[\\s\\-().]", "");

        if (!COUNTRY_CODE_PATTERN.matcher(normalizedCode).matches()) {
            throw new IllegalArgumentException("Invalid country code format: " + countryCode);
        }
        if (!PHONE_NUMBER_PATTERN.matcher(cleanNumber).matches()) {
            throw new IllegalArgumentException("Invalid phone number format: " + number);
        }

        return new PhoneCoordinate(normalizedCode, cleanNumber);
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getNumber() {
        return number;
    }

    public String getFullNumber() {
        return countryCode + number;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PhoneCoordinate that = (PhoneCoordinate) o;
        return Objects.equals(countryCode, that.countryCode) && Objects.equals(number, that.number);
    }

    @Override
    public int hashCode() {
        return Objects.hash(countryCode, number);
    }

    @Override
    public String toString() {
        return getFullNumber();
    }
}

