package com.bandwagon.railway_reservation_system.service;

import com.bandwagon.railway_reservation_system.entity.Train;
import com.bandwagon.railway_reservation_system.entity.TrainSchedule;
import com.bandwagon.railway_reservation_system.entity.TrainStop;
import com.bandwagon.railway_reservation_system.exception.ResourceNotFoundException;
import com.bandwagon.railway_reservation_system.repository.TrainRepository;
import com.bandwagon.railway_reservation_system.repository.TrainScheduleRepository;
import com.bandwagon.railway_reservation_system.repository.TrainStopRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TrainService {

    private final TrainRepository trainRepository;
    private final TrainStopRepository trainStopRepository;
    private final TrainScheduleRepository trainScheduleRepository;

    public TrainService(TrainRepository trainRepository, TrainStopRepository trainStopRepository, TrainScheduleRepository trainScheduleRepository) {
        this.trainRepository = trainRepository;
        this.trainStopRepository = trainStopRepository;
        this.trainScheduleRepository = trainScheduleRepository;
    }

    public List<Train> getAllTrains() {
        return trainRepository.findAll();
    }

    public Train getTrainByNumber(String number) {
        Optional<Train> optionalTrain = trainRepository.findByNumber(number);
        if (optionalTrain.isEmpty()) {
            throw new ResourceNotFoundException("Train Not Found: " + number);
        }
        return optionalTrain.get();
    }

    public List<TrainStop> getTrainStops(String number) {

        return trainStopRepository.findByTrainIdOrderByStopOrderAsc(getTrainByNumber(number).getId());
    }

    public TrainSchedule getTrainByNumberAndJourneyDate(String number, LocalDate journeyDate) {
        Optional<TrainSchedule> optionalTrainSchedule = trainScheduleRepository
                .findByTrainIdAndJourneyDate(getTrainByNumber(number)
                        .getId(), journeyDate);
        if (optionalTrainSchedule.isEmpty()) {
            throw new ResourceNotFoundException("Train Not Found: " + journeyDate);
        }
        return optionalTrainSchedule.get();
    }

    public List<Train> searchTrains(String from, String to, LocalDate journeyDate) {
        return trainRepository.searchTrains(from.trim().toUpperCase(), to.trim().toUpperCase(), journeyDate);
    }
}
