package com.tekion.leadmanagement.domain;

import com.tekion.leadmanagement.domain.valueobject.VehicleInterest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for VehicleInterest value object.
 */
class VehicleInterestTest {

    @Test
    void shouldCreateVehicleInterestWithoutTradeIn() {
        VehicleInterest vi = VehicleInterest.of("Toyota", "Camry", 2020);
        assertEquals("Toyota", vi.getMake());
        assertEquals("Camry", vi.getModel());
        assertEquals(2020, vi.getYear());
        assertTrue(vi.getTradeInValue().isEmpty());
    }

    @Test
    void shouldCreateVehicleInterestWithTradeIn() {
        VehicleInterest vi = VehicleInterest.of("Honda", "Accord", 2019, new BigDecimal("15000"));
        assertEquals("Honda", vi.getMake());
        assertEquals("Accord", vi.getModel());
        assertEquals(2019, vi.getYear());
        assertTrue(vi.getTradeInValue().isPresent());
        assertEquals(new BigDecimal("15000"), vi.getTradeInValue().get());
    }

    @Test
    void shouldCalculateCurrentVehicleAge() {
        int currentYear = LocalDate.now().getYear();
        VehicleInterest vi = VehicleInterest.of("Ford", "F-150", currentYear - 5);
        assertEquals(5, vi.getCurrentVehicleAge());
    }

    @Test
    void shouldThrowOnNullMake() {
        assertThrows(IllegalArgumentException.class, 
                () -> VehicleInterest.of(null, "Model", 2020));
    }

    @Test
    void shouldThrowOnBlankMake() {
        assertThrows(IllegalArgumentException.class, 
                () -> VehicleInterest.of("", "Model", 2020));
    }

    @Test
    void shouldThrowOnNullModel() {
        assertThrows(IllegalArgumentException.class, 
                () -> VehicleInterest.of("Make", null, 2020));
    }

    @Test
    void shouldThrowOnBlankModel() {
        assertThrows(IllegalArgumentException.class, 
                () -> VehicleInterest.of("Make", "", 2020));
    }

    @Test
    void shouldThrowOnInvalidYear() {
        assertThrows(IllegalArgumentException.class, 
                () -> VehicleInterest.of("Make", "Model", 1800));
        
        int futureYear = LocalDate.now().getYear() + 5;
        assertThrows(IllegalArgumentException.class, 
                () -> VehicleInterest.of("Make", "Model", futureYear));
    }

    @Test
    void shouldThrowOnNegativeTradeInValue() {
        assertThrows(IllegalArgumentException.class, 
                () -> VehicleInterest.of("Make", "Model", 2020, new BigDecimal("-1000")));
    }

    @Test
    void shouldTrimMakeAndModel() {
        VehicleInterest vi = VehicleInterest.of("  Toyota  ", "  Camry  ", 2020);
        assertEquals("Toyota", vi.getMake());
        assertEquals("Camry", vi.getModel());
    }

    @Test
    void shouldImplementEqualsCorrectly() {
        VehicleInterest vi1 = VehicleInterest.of("Toyota", "Camry", 2020);
        VehicleInterest vi2 = VehicleInterest.of("Toyota", "Camry", 2020);
        VehicleInterest vi3 = VehicleInterest.of("Honda", "Civic", 2020);

        assertEquals(vi1, vi2);
        assertNotEquals(vi1, vi3);
        assertEquals(vi1.hashCode(), vi2.hashCode());
    }

    @Test
    void shouldFormatToStringCorrectly() {
        VehicleInterest vi = VehicleInterest.of("Toyota", "Camry", 2020);
        assertEquals("2020 Toyota Camry", vi.toString());

        VehicleInterest viWithTrade = VehicleInterest.of("Honda", "Accord", 2019, new BigDecimal("15000"));
        assertTrue(viWithTrade.toString().contains("Trade-in"));
    }
}

