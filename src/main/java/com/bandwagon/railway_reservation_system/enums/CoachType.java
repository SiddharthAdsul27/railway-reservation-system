package com.bandwagon.railway_reservation_system.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.math.BigDecimal;
import java.util.Arrays;

public enum CoachType {
    CC("CC", BigDecimal.valueOf(50)),
    SECOND_SEATING("2S", BigDecimal.valueOf(120)),
    SL("SL", BigDecimal.valueOf(100)),
    AC_3_TIER("3A", BigDecimal.valueOf(200)),
    AC_2_TIER("2A", BigDecimal.valueOf(300)),
    AC_1_TIER("1A", BigDecimal.valueOf(500));

    private final String code;
    private final BigDecimal ratePerSegment;


    CoachType(String code, BigDecimal ratePerSegment) {
        this.code=code;
        this.ratePerSegment=ratePerSegment;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    public BigDecimal getRatePerSegment() {
        return ratePerSegment;
    }

    @JsonCreator
    public static CoachType fromCode(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase();
        return Arrays.stream(values())
                .filter(type -> type.code.equals(normalized) || type.name().equals(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid coach type: " + value));
    }
}
