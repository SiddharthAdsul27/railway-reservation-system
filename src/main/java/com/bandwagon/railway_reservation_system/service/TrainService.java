package com.bandwagon.railway_reservation_system.service;

import com.bandwagon.railway_reservation_system.dto.TrainResponse;
import com.bandwagon.railway_reservation_system.dto.TrainScheduleResponse;
import com.bandwagon.railway_reservation_system.dto.TrainStopResponse;
import com.bandwagon.railway_reservation_system.entity.Train;
import com.bandwagon.railway_reservation_system.entity.TrainSchedule;
import com.bandwagon.railway_reservation_system.entity.TrainStop;
import com.bandwagon.railway_reservation_system.exception.ResourceNotFoundException;
import com.bandwagon.railway_reservation_system.repository.TrainRepository;
import com.bandwagon.railway_reservation_system.repository.TrainScheduleRepository;
import com.bandwagon.railway_reservation_system.repository.TrainStopRepository;
import org.springframework.transaction.annotation.Transactional;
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
    @Transactional(readOnly = true)
    public List<TrainResponse> getAllTrains() {
        return trainRepository.findAll()
                .stream()
                .map(this::mapToTrainResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    private Train findTrainEntityByNumber(String number){
        return trainRepository.findByNumber(number)
                .orElseThrow(()->new ResourceNotFoundException("Train Not Found: " + number));
    }

    @Transactional(readOnly = true)
    public TrainResponse getTrainByNumber(String number) {
        Train train=findTrainEntityByNumber(number);
        return mapToTrainResponse(train);
    }
    private TrainResponse mapToTrainResponse(Train train){
        return new TrainResponse(train.getNumber(),train.getName());

    }

    @Transactional(readOnly = true)
    public List<TrainStopResponse> getTrainStops(String number) {

        return trainStopRepository.findByTrainIdOrderByStopOrderAsc(findTrainEntityByNumber(number).getId())
                .stream()
                .map(this::mapToTrainStopResponse)
                .toList();

    }
    private TrainStopResponse mapToTrainStopResponse(TrainStop trainStop){
        return new TrainStopResponse(trainStop.getStopOrder(),
                trainStop.getStation().getCode(),
                trainStop.getStation().getName(),
                trainStop.getArrivalTime(),
                trainStop.getDepartureTime()
        );
    }
    @Transactional(readOnly = true)
    public TrainScheduleResponse getTrainByNumberAndJourneyDate(String number, LocalDate journeyDate) {



        TrainSchedule trainSchedule = trainScheduleRepository
                .findByTrainIdAndJourneyDate(findTrainEntityByNumber(number)
                        .getId(), journeyDate)
                .orElseThrow(()->new ResourceNotFoundException("Train Not Found: " + journeyDate));

        return mapToTrainScheduleResponse(trainSchedule);
    }

    private TrainScheduleResponse mapToTrainScheduleResponse(TrainSchedule trainSchedule){
        return new TrainScheduleResponse(
                trainSchedule.getTrain().getNumber(),
                trainSchedule.getTrain().getName(),
                trainSchedule.getJourneyDate(),
                trainSchedule.getStatus()
        );
    }
    @Transactional(readOnly = true)
    public List<TrainResponse> searchTrains(String from, String to, LocalDate journeyDate) {
        return trainRepository.searchTrains(from.trim().toUpperCase(), to.trim().toUpperCase(), journeyDate)
                .stream()
                .map(this::mapToTrainResponse)
                .toList();
    }

}
