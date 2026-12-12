package com.bandwagon.railway_reservation_system.repository;

import com.bandwagon.railway_reservation_system.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TrainRepository extends JpaRepository<Train, Long> {
    Optional<Train> findByNumber(String number);

    @Query("""
                SELECT ts.train
                FROM TrainSchedule ts
                JOIN TrainStop fromStop ON fromStop.train = ts.train
                JOIN TrainStop toStop ON toStop.train = ts.train
                WHERE fromStop.station.code = :fromCode
                  AND toStop.station.code = :toCode
                  AND fromStop.stopOrder < toStop.stopOrder
                  AND ts.journeyDate = :journeyDate
                  AND ts.status IN ('SCHEDULED', 'DELAYED')
            """)
    List<Train> searchTrains(
            @Param("fromCode") String fromCode,
            @Param("toCode") String toCode,
            @Param("journeyDate") LocalDate journeyDate
    );
}
