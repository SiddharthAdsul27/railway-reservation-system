package com.bandwagon.railway_reservation_system.service;

import com.bandwagon.railway_reservation_system.dto.RegisterRequest;
import com.bandwagon.railway_reservation_system.entity.User;
import com.bandwagon.railway_reservation_system.exception.DuplicateResourceException;
import com.bandwagon.railway_reservation_system.repository.UserRepository;
import com.bandwagon.railway_reservation_system.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRejectDuplicateEmailRegistration() {
        RegisterRequest request = new RegisterRequest("Siddharth", "sid@example.com", "secret123", "fullName");
        when(userRepository.existsByEmail("sid@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void shouldHashPasswordBeforeSavingUser() {
        RegisterRequest request = new RegisterRequest("Siddharth", "sid@example.com", "plainPassword123", "fullName");
        when(userRepository.existsByEmail("sid@example.com")).thenReturn(false);
        when(passwordEncoder.encode("plainPassword123")).thenReturn("$2a$10$hashedValue");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateToken(any(User.class))).thenReturn("mock-jwt-token");

        authService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(passwordEncoder).encode("plainPassword123");
        verify(userRepository).save(userCaptor.capture());
        verify(jwtService).generateToken(any(User.class));

        assertEquals("$2a$10$hashedValue", userCaptor.getValue().getPasswordHash());
        assertNotEquals("plainPassword123", userCaptor.getValue().getPasswordHash());
    }
}