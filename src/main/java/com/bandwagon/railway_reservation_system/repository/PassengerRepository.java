package com.bandwagon.railway_reservation_system.repository;

import com.bandwagon.railway_reservation_system.entity.Passenger;
import com.bandwagon.railway_reservation_system.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface PassengerRepository extends JpaRepository<Passenger, Long> {

    @Query("""
        SELECT p.seat.id
        FROM Passenger p
        WHERE p.booking.trainSchedule.id = :scheduleId
          AND p.booking.status = :status
          AND p.booking.fromStopOrder < :requestedTo
          AND p.booking.toStopOrder > :requestedFrom
        """)
    Set<Long> findBookedSeatIds(
            @Param("scheduleId") Long scheduleId,
            @Param("status") BookingStatus status,
            @Param("requestedFrom") Integer requestedFrom,
            @Param("requestedTo") Integer requestedTo
    );
}
