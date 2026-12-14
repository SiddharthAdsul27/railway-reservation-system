package com.bandwagon.railway_reservation_system.dto;

import com.bandwagon.railway_reservation_system.enums.ScheduleStatus;

import java.time.LocalDate;

public record TrainScheduleResponse(
        String trainNumber,
        String trainName,
        LocalDate journeyDate,
        ScheduleStatus status
) {
}
