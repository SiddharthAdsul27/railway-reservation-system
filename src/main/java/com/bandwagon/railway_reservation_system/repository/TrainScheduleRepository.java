package com.bandwagon.railway_reservation_system.repository;

import com.bandwagon.railway_reservation_system.entity.TrainSchedule;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface TrainScheduleRepository extends JpaRepository<TrainSchedule, Long> {
    Optional<TrainSchedule> findByTrainIdAndJourneyDate(Long trainId, LocalDate journeyDate);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ts
        FROM TrainSchedule ts
        WHERE ts.train.number = :trainNumber
          AND ts.journeyDate = :journeyDate
        """)
    Optional<TrainSchedule> findByTrainNumberAndJourneyDateWithLock(
            @Param("trainNumber") String trainNumber,
            @Param("journeyDate") LocalDate journeyDate
    );
}
