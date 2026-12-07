package com.bandwagon.railway_reservation_system.dto;

import com.bandwagon.railway_reservation_system.enums.Role;

public record AuthResponse(
        String token,
        String email,
        String fullName,
        Role role
) {
}
