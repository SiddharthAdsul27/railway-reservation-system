package com.bandwagon.railway_reservation_system.repository;

import com.bandwagon.railway_reservation_system.entity.Coach;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CoachRepository extends JpaRepository<Coach, Long> {
    List<Coach> findByTrainId(Long trainId);

    List<Coach> findByTrainIdAndCoachType(Long trainId, String coachType);
}
