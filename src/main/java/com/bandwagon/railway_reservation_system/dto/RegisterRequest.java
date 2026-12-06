package com.bandwagon.railway_reservation_system.dto;

public record RegisterRequest(
        String username,
        String email,
        String password,
        String fullName
){}
