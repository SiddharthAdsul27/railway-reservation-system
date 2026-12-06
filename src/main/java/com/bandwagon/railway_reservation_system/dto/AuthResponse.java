package com.bandwagon.railway_reservation_system.dto;

public record AuthResponse(
        String token,
        String email,
        String fullName,
        String role
) {
}
