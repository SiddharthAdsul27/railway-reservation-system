package com.bandwagon.railway_reservation_system.repository;

import com.bandwagon.railway_reservation_system.entity.Station;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StationRepository extends JpaRepository<Station, Long> {
    Optional<Station> findByCode(String code);
}
