package com.bandwagon.railway_reservation_system.dto;

import com.bandwagon.railway_reservation_system.dto.PassengerRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record BookingRequest (
        @NotNull Long trainScheduleId,
        @NotNull Long fromStationId,
        @NotNull Long toStationId,
        @NotBlank String coachType,
        @NotEmpty @Valid List<PassengerRequest> passengers
){}
