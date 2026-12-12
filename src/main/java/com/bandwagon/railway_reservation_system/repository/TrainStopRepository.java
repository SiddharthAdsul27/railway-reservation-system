package com.bandwagon.railway_reservation_system.repository;

import com.bandwagon.railway_reservation_system.entity.TrainStop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrainStopRepository extends JpaRepository<TrainStop, Long> {

    List<TrainStop> findByTrainIdOrderByStopOrderAsc(Long trainId);

    Optional<TrainStop> findByTrainIdAndStopOrder(Long trainId, Integer stopOrder);

}
