package com.bandwagon.railway_reservation_system.service;

import com.bandwagon.railway_reservation_system.dto.BookingRequest;
import com.bandwagon.railway_reservation_system.dto.BookingResponse;
import com.bandwagon.railway_reservation_system.dto.PassengerRequest;
import com.bandwagon.railway_reservation_system.entity.*;
import com.bandwagon.railway_reservation_system.enums.BookingStatus;
import com.bandwagon.railway_reservation_system.enums.ScheduleStatus;
import com.bandwagon.railway_reservation_system.exception.InvalidRouteException;
import com.bandwagon.railway_reservation_system.exception.ResourceNotFoundException;
import com.bandwagon.railway_reservation_system.exception.SeatUnavailableException;
import com.bandwagon.railway_reservation_system.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class BookingService {

    private final TrainScheduleRepository trainScheduleRepository;
    private final TrainStopRepository trainStopRepository;
    private final UserRepository userRepository;
    private final PassengerRepository passengerRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final Clock clock;

    public BookingService(TrainScheduleRepository trainScheduleRepository, TrainStopRepository trainStopRepository, UserRepository userRepository, PassengerRepository passengerRepository, SeatRepository seatRepository, BookingRepository bookingRepository,Clock clock) {
        this.trainScheduleRepository = trainScheduleRepository;
        this.trainStopRepository = trainStopRepository;
        this.userRepository = userRepository;
        this.passengerRepository = passengerRepository;
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.clock = clock;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request,Long userId){

        TrainSchedule trainSchedule=trainScheduleRepository.findByTrainNumberAndJourneyDateWithLock(
                request.trainNumber(), request.journeyDate()
            ).orElseThrow(()->new ResourceNotFoundException("Train schedule not found"));

        if(trainSchedule.getStatus()== ScheduleStatus.CANCELLED){
            throw new IllegalStateException("Cannot book tickets for a cancelled train schedule");
        }

        User user=userRepository.findById(userId)
                .orElseThrow(()->new ResourceNotFoundException("User Not Found"));

        Long trainId=trainSchedule.getTrain().getId();
        List<TrainStop> stops=trainStopRepository.findByTrainIdOrderByStopOrderAsc(trainId);

        TrainStop fromStop=stops.stream()
                .filter(stop -> stop.getStation().getCode().equalsIgnoreCase(request.fromStationCode()))
                .findFirst()
                .orElseThrow(() -> new InvalidRouteException("Origin station is not on this train's route"));


        TrainStop toStop = stops.stream()
                .filter(stop -> stop.getStation().getCode().equalsIgnoreCase(request.toStationCode()))
                .findFirst()
                .orElseThrow(() -> new InvalidRouteException("Destination station is not on this train's route"));

        if (fromStop.getStopOrder() >= toStop.getStopOrder()) {
            throw new InvalidRouteException("Origin station must come before destination station");
        }
        LocalDateTime departureTime = LocalDateTime.of(
                trainSchedule.getJourneyDate(),
                fromStop.getDepartureTime()
        );
        LocalDateTime now = LocalDateTime.now(clock);

        if (!now.isBefore(departureTime)) {
            throw new IllegalStateException("Cannot book tickets for a train that has already departed");
        }

        Set<Long> bookedSeatIds = passengerRepository.findBookedSeatIds(
                trainSchedule.getId(),
                BookingStatus.CONFIRMED,
                fromStop.getStopOrder(),
                toStop.getStopOrder()
        );
        List<Seat> coachSeats = seatRepository.findByCoachTrainIdAndCoachCoachType(
                trainId,
                request.coachType()
        );
        List<Seat> availableSeats = coachSeats.stream()
                .filter(seat -> !bookedSeatIds.contains(seat.getId()))
                .toList();

        if (availableSeats.size() < request.passengers().size()) {
            throw new SeatUnavailableException("Not enough seats available");
        }

        int segments = toStop.getStopOrder() - fromStop.getStopOrder();


        BigDecimal ratePerSegment = getRatePerSegment(request.coachType());
        BigDecimal totalFare = ratePerSegment
                .multiply(BigDecimal.valueOf(segments))
                .multiply(BigDecimal.valueOf(request.passengers().size()));

        String pnr = generatePnr();
        while (bookingRepository.existsByPnr(pnr)) {
            pnr = generatePnr();
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setTrainSchedule(trainSchedule);
        booking.setFromStation(fromStop.getStation());
        booking.setToStation(toStop.getStation());
        booking.setFromStopOrder(fromStop.getStopOrder());
        booking.setToStopOrder(toStop.getStopOrder());
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTotalFare(totalFare);
        booking.setBookedAt(LocalDateTime.now(clock));
        booking.setPnr(pnr);

        for (int i = 0; i < request.passengers().size(); i++) {
            PassengerRequest pReq = request.passengers().get(i);
            Seat assignedSeat = availableSeats.get(i);

            Passenger passenger = new Passenger();
            passenger.setName(pReq.name());
            passenger.setAge(pReq.age());
            passenger.setGender(pReq.gender());
            passenger.setSeat(assignedSeat);

            booking.addPassenger(passenger);
        }
        Booking savedBooking = bookingRepository.save(booking);
        return mapToBookingResponse(savedBooking);
    }

    private BookingResponse mapToBookingResponse(Booking booking) {
        List<BookingResponse.PassengerSeatResponse> passengerResponses = booking.getPassengers().stream()
                .map(p -> new BookingResponse.PassengerSeatResponse(
                        p.getName(),
                        p.getAge(),
                        p.getGender(),
                        p.getSeat().getCoach().getCoachNumber(),
                        p.getSeat().getCoach().getCoachType(),
                        String.valueOf(p.getSeat().getSeatNumber())
                ))
                .toList();

        return new BookingResponse(
                booking.getPnr(),
                booking.getStatus(),
                booking.getFromStation().getCode(),
                booking.getFromStation().getName(),
                booking.getToStation().getCode(),
                booking.getToStation().getName(),
                booking.getTotalFare(),
                booking.getBookedAt(),
                passengerResponses
        );
    }

    @Transactional
    public BookingResponse getBookingByPnr(String pnr,Long userId){
        Booking booking=bookingRepository.findByPnr(pnr)
                .orElseThrow(()->new ResourceNotFoundException("Booking not found with PNR: " + pnr));
        if (!booking.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You are not authorized to view this booking");
        }
        return mapToBookingResponse(booking);
    }
    String generatePnr() {
        long number = ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);
        return String.valueOf(number);
    }
    private BigDecimal getRatePerSegment(String coachType) {
        return switch (coachType.toUpperCase()) {
            case "CC" -> BigDecimal.valueOf(50);
            case "2S" -> BigDecimal.valueOf(120);

            default -> throw new IllegalArgumentException("Invalid coach type: " + coachType);
        };
    }
    @Transactional
    public BookingResponse cancelBooking(String pnr, Long userId) {
        Booking booking = bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with PNR: " + pnr));

        if (!booking.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You are not authorized to cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled");
        }

        TrainSchedule schedule = booking.getTrainSchedule();
        LocalDateTime now = LocalDateTime.now(clock);

        BigDecimal refundAmount;
        if (schedule.getStatus() == ScheduleStatus.CANCELLED) {
            refundAmount = booking.getTotalFare().setScale(2, RoundingMode.HALF_UP);
        } else {
            TrainStop fromStop = trainStopRepository
                    .findByTrainIdAndStopOrder(schedule.getTrain().getId(), booking.getFromStopOrder())
                    .orElseThrow(() -> new ResourceNotFoundException("Boarding stop not found for this booking"));

            LocalDateTime departureTime = LocalDateTime.of(
                    schedule.getJourneyDate(),
                    fromStop.getDepartureTime()
            );

            if (!now.isBefore(departureTime)) {
                throw new IllegalStateException("Cannot cancel booking after train departure");
            }

            refundAmount = calculateRefund(booking.getTotalFare(), departureTime, now);
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(now);
        booking.setRefundAmount(refundAmount);
        Booking savedBooking = bookingRepository.save(booking);

        return mapToBookingResponse(savedBooking);
    }

    BigDecimal calculateRefund(BigDecimal totalFare, LocalDateTime departureTime, LocalDateTime cancelledAt) {
        long minutesBeforeDeparture = Duration.between(cancelledAt, departureTime).toMinutes();

        BigDecimal refundPercentage;
        if (minutesBeforeDeparture >= 48 * 60) {
            refundPercentage = new BigDecimal("0.90");
        } else if (minutesBeforeDeparture >= 12 * 60) {
            refundPercentage = new BigDecimal("0.75");
        } else if (minutesBeforeDeparture >= 4 * 60) {
            refundPercentage = new BigDecimal("0.50");
        } else {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        return totalFare.multiply(refundPercentage).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public List<BookingResponse> getMyBookings(Long userId){

        return bookingRepository.findByUserIdOrderByBookedAtDesc(userId).stream()
                .map(this::mapToBookingResponse)
                .toList();

    }




}
