package com.bandwagon.railway_reservation_system.repository;

import com.bandwagon.railway_reservation_system.entity.TrainSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface TrainScheduleRepository extends JpaRepository<TrainSchedule, Long> {
    Optional<TrainSchedule> findByTrainIdAndJourneyDate(Long trainId, LocalDate journeyDate);
}
