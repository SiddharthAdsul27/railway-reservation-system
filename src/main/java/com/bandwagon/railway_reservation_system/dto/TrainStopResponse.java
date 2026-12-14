package com.bandwagon.railway_reservation_system.dto;

import java.time.LocalTime;

public record TrainStopResponse(
        int stopOrder,
        String stationCode,
        String stationName,
        LocalTime arrivalTime,
        LocalTime departureTime
) {
}
