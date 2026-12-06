package com.bandwagon.railway_reservation_system.controller;

import com.bandwagon.railway_reservation_system.entity.Train;
import com.bandwagon.railway_reservation_system.entity.TrainSchedule;
import com.bandwagon.railway_reservation_system.entity.TrainStop;
import com.bandwagon.railway_reservation_system.service.TrainService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/trains")
public class TrainController {
    private final TrainService trainService;

    public TrainController(TrainService trainService) {
        this.trainService = trainService;
    }

    @GetMapping
    public List<Train> getAllTrains() {
        return trainService.getAllTrains();
    }

    @GetMapping(("/{number}"))
    public Train getTrainByNumber(@PathVariable String number) {
        return trainService.getTrainByNumber(number);
    }

    @GetMapping("/{number}/stops")
    public List<TrainStop> getTrainStops(@PathVariable String number) {
        return trainService.getTrainStops(number);
    }

    @GetMapping("/{number}/schedule")
    public TrainSchedule getTrainByNumberAndJourneyDate(@PathVariable String number, @RequestParam LocalDate journeyDate) {
        return trainService.getTrainByNumberAndJourneyDate(number, journeyDate);
    }

    @GetMapping("/search")
    public List<Train> searchTrains(@RequestParam String from, @RequestParam String to, @RequestParam LocalDate journeyDate) {
        return trainService.searchTrains(from, to, journeyDate);
    }
}
