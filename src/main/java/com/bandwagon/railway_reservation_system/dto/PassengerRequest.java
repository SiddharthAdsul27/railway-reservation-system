package com.bandwagon.railway_reservation_system.dto;

import com.bandwagon.railway_reservation_system.enums.Gender;
import jakarta.validation.constraints.*;

public record PassengerRequest(
        @NotBlank(message = "Passenger name is required")
        @Size(min = 2, max = 100, message = "Passenger name must be between 2 and 100 characters")
        String name,

        @NotNull(message = "Passenger age is required")
        @Min(value = 1, message = "Passenger age must be at least 1")
        @Max(value = 120, message = "Passenger age must not exceed 120")
        Integer age,

        @NotNull(message = "Passenger gender is required")
        Gender gender
) {}