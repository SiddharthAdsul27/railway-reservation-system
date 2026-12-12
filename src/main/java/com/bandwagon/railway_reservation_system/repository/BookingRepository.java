package com.bandwagon.railway_reservation_system.repository;

import com.bandwagon.railway_reservation_system.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking,Long> {
    Optional<Booking> findByPnr(String pnr);
    List<Booking> findByUserIdOrderByBookedAtDesc(Long userId);

    boolean existsByPnr(String pnr);


}
