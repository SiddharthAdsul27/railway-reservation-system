package com.bandwagon.railway_reservation_system.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record BookingRequest (
        @NotBlank String trainNumber,
        @NotNull LocalDate journeyDate,
        @NotBlank String fromStationCode,
        @NotBlank String toStationCode,
        @NotBlank String coachType,
        @NotEmpty @Valid @Size(max = 6, message = "Maximum 6 passengers allowed per booking")
        List<PassengerRequest> passengers
){}
