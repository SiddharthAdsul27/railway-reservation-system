package com.bandwagon.railway_reservation_system.repository;

import com.bandwagon.railway_reservation_system.entity.Coach;
import com.bandwagon.railway_reservation_system.entity.Seat;
import com.bandwagon.railway_reservation_system.enums.CoachType;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByCoachId(Long coachId);

    List<Seat> findByCoachTrainIdAndCoachCoachType(Long trainId, CoachType coachType);
}
