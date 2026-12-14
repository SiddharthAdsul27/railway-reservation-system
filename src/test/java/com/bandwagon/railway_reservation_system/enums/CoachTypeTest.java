package com.bandwagon.railway_reservation_system.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CoachTypeTest {

    @ParameterizedTest
    @CsvSource({
            "CC, CC",
            "cc, CC",
            " 2s , SECOND_SEATING",
            "3A, AC_3_TIER"
    })
    void shouldParseValidCoachCodesCaseInsensitively(String input, CoachType expected) {
        assertEquals(expected, CoachType.fromCode(input));
    }

    @Test
    void shouldRejectUnknownCoachCode() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> CoachType.fromCode("XYZ")
        );
        assertEquals("Invalid coach type: XYZ", ex.getMessage());
    }

    @Test
    void shouldReturnNullForNullOrBlankInput() {
        assertNull(CoachType.fromCode(null));
        assertNull(CoachType.fromCode("   "));
    }
}
