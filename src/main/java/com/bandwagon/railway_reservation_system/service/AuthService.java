package com.bandwagon.railway_reservation_system.service;

import com.bandwagon.railway_reservation_system.dto.AuthResponse;
import com.bandwagon.railway_reservation_system.dto.LoginRequest;
import com.bandwagon.railway_reservation_system.dto.RegisterRequest;
import com.bandwagon.railway_reservation_system.entity.User;
import com.bandwagon.railway_reservation_system.repository.UserRepository;
import com.bandwagon.railway_reservation_system.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(JwtService jwtService, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse register(RegisterRequest request){
        if(userRepository.existsByEmail(request.email())){
            throw new RuntimeException("Email Already Registered.");
        }
        if(userRepository.existsByUsername(request.username())){
            throw new RuntimeException("Username Already Talen.");
        }

        User user =new User();
        user.setEmail(request.email());
        user.setUsername(request.username());
        user.setFullName(request.fullName());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole("USER");

        User savedUser=userRepository.save(user);
        String token= jwtService.generateToken(savedUser);

        return new AuthResponse(token,savedUser.getEmail(), savedUser.getFullName(), savedUser.getRole());

    }
    public AuthResponse login(LoginRequest request){
        User user=userRepository.findByEmail(request.email()).orElseThrow(() -> new RuntimeException("Invalid Email or Password"));

        if(!passwordEncoder.matches(request.password(), user.getPasswordHash())){
            throw new RuntimeException("Invalid Email or Password");
        }
        String token= jwtService.generateToken(user);
        return new AuthResponse(token,user.getEmail(), user.getFullName(), user.getRole());
    }
}
