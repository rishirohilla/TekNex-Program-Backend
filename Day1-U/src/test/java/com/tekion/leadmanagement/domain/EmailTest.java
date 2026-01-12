package com.tekion.leadmanagement.domain;

import com.tekion.leadmanagement.domain.valueobject.Email;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Email value object.
 */
class EmailTest {

    @Test
    void shouldCreateValidEmail() {
        Email email = Email.of("test@example.com");
        assertEquals("test@example.com", email.getValue());
    }

    @Test
    void shouldNormalizeEmailToLowercase() {
        Email email = Email.of("Test@EXAMPLE.COM");
        assertEquals("test@example.com", email.getValue());
    }

    @Test
    void shouldTrimWhitespace() {
        Email email = Email.of("  test@example.com  ");
        assertEquals("test@example.com", email.getValue());
    }

    @Test
    void shouldThrowOnNullEmail() {
        assertThrows(IllegalArgumentException.class, () -> Email.of(null));
    }

    @Test
    void shouldThrowOnBlankEmail() {
        assertThrows(IllegalArgumentException.class, () -> Email.of(""));
        assertThrows(IllegalArgumentException.class, () -> Email.of("   "));
    }

    @Test
    void shouldThrowOnInvalidFormat() {
        assertThrows(IllegalArgumentException.class, () -> Email.of("invalid"));
        assertThrows(IllegalArgumentException.class, () -> Email.of("@example.com"));
        assertThrows(IllegalArgumentException.class, () -> Email.of("test@"));
        assertThrows(IllegalArgumentException.class, () -> Email.of("test@example"));
    }

    @Test
    void shouldAcceptValidEmailFormats() {
        assertDoesNotThrow(() -> Email.of("user@domain.com"));
        assertDoesNotThrow(() -> Email.of("user.name@domain.com"));
        assertDoesNotThrow(() -> Email.of("user+tag@domain.co.uk"));
        assertDoesNotThrow(() -> Email.of("user_name@sub.domain.org"));
    }

    @Test
    void shouldImplementEqualsCorrectly() {
        Email email1 = Email.of("test@example.com");
        Email email2 = Email.of("test@example.com");
        Email email3 = Email.of("other@example.com");

        assertEquals(email1, email2);
        assertNotEquals(email1, email3);
        assertEquals(email1.hashCode(), email2.hashCode());
    }

    @Test
    void shouldReturnValueAsToString() {
        Email email = Email.of("test@example.com");
        assertEquals("test@example.com", email.toString());
    }
}

