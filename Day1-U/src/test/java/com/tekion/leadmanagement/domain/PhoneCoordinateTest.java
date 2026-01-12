package com.tekion.leadmanagement.domain;

import com.tekion.leadmanagement.domain.valueobject.PhoneCoordinate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PhoneCoordinate value object.
 */
class PhoneCoordinateTest {

    @Test
    void shouldCreateValidPhoneCoordinate() {
        PhoneCoordinate phone = PhoneCoordinate.of("+1", "5551234567");
        assertEquals("+1", phone.getCountryCode());
        assertEquals("5551234567", phone.getNumber());
        assertEquals("+15551234567", phone.getFullNumber());
    }

    @Test
    void shouldNormalizeCountryCodeWithoutPlus() {
        PhoneCoordinate phone = PhoneCoordinate.of("1", "5551234567");
        assertEquals("+1", phone.getCountryCode());
    }

    @Test
    void shouldCleanPhoneNumber() {
        PhoneCoordinate phone = PhoneCoordinate.of("+1", "555-123-4567");
        assertEquals("5551234567", phone.getNumber());

        PhoneCoordinate phone2 = PhoneCoordinate.of("+1", "(555) 123.4567");
        assertEquals("5551234567", phone2.getNumber());
    }

    @Test
    void shouldThrowOnNullCountryCode() {
        assertThrows(IllegalArgumentException.class, () -> PhoneCoordinate.of(null, "5551234567"));
    }

    @Test
    void shouldThrowOnBlankCountryCode() {
        assertThrows(IllegalArgumentException.class, () -> PhoneCoordinate.of("", "5551234567"));
    }

    @Test
    void shouldThrowOnNullPhoneNumber() {
        assertThrows(IllegalArgumentException.class, () -> PhoneCoordinate.of("+1", null));
    }

    @Test
    void shouldThrowOnBlankPhoneNumber() {
        assertThrows(IllegalArgumentException.class, () -> PhoneCoordinate.of("+1", ""));
    }

    @Test
    void shouldThrowOnTooShortPhoneNumber() {
        assertThrows(IllegalArgumentException.class, () -> PhoneCoordinate.of("+1", "123456"));
    }

    @Test
    void shouldThrowOnTooLongPhoneNumber() {
        assertThrows(IllegalArgumentException.class, () -> PhoneCoordinate.of("+1", "1234567890123456"));
    }

    @Test
    void shouldAcceptValidPhoneNumbers() {
        assertDoesNotThrow(() -> PhoneCoordinate.of("+1", "5551234567"));
        assertDoesNotThrow(() -> PhoneCoordinate.of("+91", "9876543210"));
        assertDoesNotThrow(() -> PhoneCoordinate.of("+44", "7911123456"));
    }

    @Test
    void shouldImplementEqualsCorrectly() {
        PhoneCoordinate phone1 = PhoneCoordinate.of("+1", "5551234567");
        PhoneCoordinate phone2 = PhoneCoordinate.of("+1", "5551234567");
        PhoneCoordinate phone3 = PhoneCoordinate.of("+1", "5559876543");

        assertEquals(phone1, phone2);
        assertNotEquals(phone1, phone3);
        assertEquals(phone1.hashCode(), phone2.hashCode());
    }

    @Test
    void shouldReturnFullNumberAsToString() {
        PhoneCoordinate phone = PhoneCoordinate.of("+1", "5551234567");
        assertEquals("+15551234567", phone.toString());
    }
}

