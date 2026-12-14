package com.bandwagon.railway_reservation_system.dto;

import com.bandwagon.railway_reservation_system.enums.CoachType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record BookingRequest(
        @NotBlank(message = "Train number is required")
        @Size(max = 20, message = "Train number must not exceed 20 characters")
        String trainNumber,

        @NotNull(message = "Journey date is required")
        LocalDate journeyDate,

        @NotBlank(message = "Origin station code is required")
        @Size(max = 10, message = "Station code must not exceed 10 characters")
        String fromStationCode,

        @NotBlank(message = "Destination station code is required")
        @Size(max = 10, message = "Station code must not exceed 10 characters")
        String toStationCode,

        @NotNull(message = "Coach type is required")
        CoachType coachType,

        @NotEmpty(message = "At least one passenger is required")
        @Size(min = 1, max = 6, message = "You can book between 1 and 6 passengers per ticket")
        List<@NotNull(message = "Passenger details cannot be null") @Valid PassengerRequest> passengers
) {}