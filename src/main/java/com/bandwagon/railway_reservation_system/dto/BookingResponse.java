package com.bandwagon.railway_reservation_system.dto;

import com.bandwagon.railway_reservation_system.enums.BookingStatus;
import com.bandwagon.railway_reservation_system.enums.Gender;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(
        String pnr,
        BookingStatus status,
        String fromStationCode,
        String fromStationName,
        String toStationCode,
        String toStationName,
        BigDecimal totalFare,
        LocalDateTime bookedAt,
        List<PassengerSeatResponse> passengers
) {
    public record PassengerSeatResponse(
            String name,
            Integer age,
            Gender gender,
            String coachNumber,
            String coachType,
            String seatNumber
    ) {}
}
