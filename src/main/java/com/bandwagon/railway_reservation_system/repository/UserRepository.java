package com.bandwagon.railway_reservation_system.repository;

import com.bandwagon.railway_reservation_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String Email);

    Boolean existsByEmail(String email);

    Boolean existsByUsername(String username);
}
