package com.bandwagon.railway_reservation_system.service;

import com.bandwagon.railway_reservation_system.dto.BookingRequest;
import com.bandwagon.railway_reservation_system.dto.BookingResponse;
import com.bandwagon.railway_reservation_system.dto.PassengerRequest;
import com.bandwagon.railway_reservation_system.entity.*;
import com.bandwagon.railway_reservation_system.enums.BookingStatus;
import com.bandwagon.railway_reservation_system.enums.CoachType;
import com.bandwagon.railway_reservation_system.enums.Gender;
import com.bandwagon.railway_reservation_system.enums.ScheduleStatus;
import com.bandwagon.railway_reservation_system.exception.InvalidRouteException;
import com.bandwagon.railway_reservation_system.exception.ResourceNotFoundException;
import com.bandwagon.railway_reservation_system.exception.SeatUnavailableException;
import com.bandwagon.railway_reservation_system.repository.*;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final LocalDateTime FIXED_NOW = LocalDateTime.of(2026, 12, 12, 14, 24);

    @Mock private TrainScheduleRepository trainScheduleRepository;
    @Mock private TrainStopRepository trainStopRepository;
    @Mock private UserRepository userRepository;
    @Mock private PassengerRepository passengerRepository;
    @Mock private SeatRepository seatRepository;
    @Mock private BookingRepository bookingRepository;

    private Clock clock;
    private BookingService bookingService;

    private Validator validator;
    private LocalDate futureDate;
    private User user;
    private Train train;
    private TrainSchedule schedule;
    private List<TrainStop> routeStops;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(FIXED_NOW.atZone(IST).toInstant(), IST);
        bookingService = new BookingService(
                trainScheduleRepository,
                trainStopRepository,
                userRepository,
                passengerRepository,
                seatRepository,
                bookingRepository,
                clock
        );

        validator = Validation.buildDefaultValidatorFactory().getValidator();
        futureDate = LocalDate.now(clock).plusDays(3);

        user = new User();
        user.setId(1L);

        train = new Train();
        train.setId(10L);
        train.setNumber("12124");

        schedule = new TrainSchedule();
        schedule.setId(100L);
        schedule.setTrain(train);
        schedule.setJourneyDate(futureDate);
        schedule.setStatus(ScheduleStatus.SCHEDULED);

        routeStops = List.of(
                createStop("PUNE", "Pune Junction", 1),
                createStop("LNL", "Lonavala", 2),
                createStop("KYN", "Kalyan", 3),
                createStop("CSMT", "Mumbai CSMT", 4)
        );
    }

    private TrainStop createStop(String code, String name, int order) {
        Station station = new Station();
        station.setCode(code);
        station.setName(name);

        TrainStop stop = new TrainStop();
        stop.setStation(station);
        stop.setStopOrder(order);
        stop.setDepartureTime(LocalTime.of(16, 0));
        return stop;
    }

    private Seat createSeat(Long id, String coachNumber, CoachType coachType, int seatNumber) {
        Coach coach = new Coach();
        coach.setCoachNumber(coachNumber);
        coach.setCoachType(coachType);

        Seat seat = new Seat();
        seat.setId(id);
        seat.setCoach(coach);
        seat.setSeatNumber(seatNumber);
        return seat;
    }

    private Booking createConfirmedBooking(TrainSchedule targetSchedule, BigDecimal totalFare) {
        Booking booking = new Booking();
        booking.setPnr("1234567890");
        booking.setUser(user);
        booking.setTrainSchedule(targetSchedule);
        booking.setFromStation(routeStops.get(0).getStation());
        booking.setToStation(routeStops.get(3).getStation());
        booking.setFromStopOrder(1);
        booking.setToStopOrder(4);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTotalFare(totalFare);
        return booking;
    }

    // --- BOOKING SERVICE TESTS ---

    @Test
    void shouldCreateBookingAssignDistinctSeatsAndCalculateFare() {
        List<PassengerRequest> passengers = List.of(
                new PassengerRequest("Aarav", 24, Gender.MALE),
                new PassengerRequest("Meera", 22, Gender.FEMALE)
        );
        BookingRequest request = new BookingRequest("12124", futureDate, "pune", "csmt", CoachType.CC, passengers);

        Seat bookedSeat = createSeat(1L, "C1", CoachType.CC, 1);
        Seat freeSeat1 = createSeat(2L, "C1", CoachType.CC, 2);
        Seat freeSeat2 = createSeat(3L, "C1", CoachType.CC, 3);

        when(trainScheduleRepository.findByTrainNumberAndJourneyDateWithLock("12124", futureDate))
                .thenReturn(Optional.of(schedule));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(trainStopRepository.findByTrainIdOrderByStopOrderAsc(10L)).thenReturn(routeStops);
        when(passengerRepository.findBookedSeatIds(100L, BookingStatus.CONFIRMED, 1, 4))
                .thenReturn(Set.of(1L));
        when(seatRepository.findByCoachTrainIdAndCoachCoachType(10L, CoachType.CC))
                .thenReturn(List.of(bookedSeat, freeSeat1, freeSeat2));
        when(bookingRepository.existsByPnr(anyString())).thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingResponse response = bookingService.createBooking(request, 1L);

        ArgumentCaptor<Booking> captor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(captor.capture());
        Booking saved = captor.getValue();

        assertNotNull(response.pnr());
        assertEquals(10, response.pnr().length());
        assertEquals(BookingStatus.CONFIRMED, response.status());
        assertEquals(2, saved.getPassengers().size());
        assertEquals(LocalDateTime.now(clock), saved.getBookedAt());
        assertEquals("2", response.passengers().get(0).seatNumber());
        assertEquals("3", response.passengers().get(1).seatNumber());
        assertEquals("CC", response.passengers().get(0).coachType());
        assertEquals("C1", response.passengers().get(0).coachNumber());

        // 3 segments (4 - 1) * 50 (CC rate) * 2 passengers = 300
        assertEquals(0, BigDecimal.valueOf(300).compareTo(response.totalFare()));
    }

    @ParameterizedTest(name = "coach={0}, from={1}, to={2}, pax={3} => fare={4}")
    @CsvSource({
            "CC, PUNE, LNL, 1, 50",
            "CC, PUNE, CSMT, 2, 300",
            "2S, PUNE, KYN, 3, 720"
    })
    void shouldCalculateFareForCoachDistanceAndPassengerCount(
            String coachCode, String from, String to, int paxCount, int expectedFare) {

        CoachType coachType = CoachType.fromCode(coachCode);
        List<PassengerRequest> passengers = IntStream.range(0, paxCount)
                .mapToObj(i -> new PassengerRequest("Pax" + i, 25, Gender.MALE))
                .toList();
        List<Seat> seats = IntStream.range(0, paxCount)
                .mapToObj(i -> createSeat((long) (i + 1), "C1", coachType, i + 1))
                .toList();

        BookingRequest request = new BookingRequest("12124", futureDate, from, to,coachType, passengers);

        when(trainScheduleRepository.findByTrainNumberAndJourneyDateWithLock("12124", futureDate))
                .thenReturn(Optional.of(schedule));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(trainStopRepository.findByTrainIdOrderByStopOrderAsc(10L)).thenReturn(routeStops);
        when(passengerRepository.findBookedSeatIds(eq(100L), eq(BookingStatus.CONFIRMED), anyInt(), anyInt()))
                .thenReturn(Set.of());
        when(seatRepository.findByCoachTrainIdAndCoachCoachType(10L, coachType)).thenReturn(seats);
        when(bookingRepository.existsByPnr(anyString())).thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingResponse response = bookingService.createBooking(request, 1L);

        assertEquals(0, BigDecimal.valueOf(expectedFare).compareTo(response.totalFare()));
    }

    @Test
    void shouldRejectWhenNotEnoughSeatsAvailable() {
        List<PassengerRequest> passengers = List.of(
                new PassengerRequest("Aarav", 24, Gender.MALE),
                new PassengerRequest("Meera", 22, Gender.FEMALE)
        );
        BookingRequest request = new BookingRequest("12124", futureDate, "PUNE", "CSMT", CoachType.CC, passengers);

        Seat onlySeat = createSeat(1L, "C1", CoachType.CC, 1);

        when(trainScheduleRepository.findByTrainNumberAndJourneyDateWithLock("12124", futureDate))
                .thenReturn(Optional.of(schedule));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(trainStopRepository.findByTrainIdOrderByStopOrderAsc(10L)).thenReturn(routeStops);
        when(passengerRepository.findBookedSeatIds(100L, BookingStatus.CONFIRMED, 1, 4))
                .thenReturn(Set.of());
        when(seatRepository.findByCoachTrainIdAndCoachCoachType(10L, CoachType.CC))
                .thenReturn(List.of(onlySeat));

        assertThrows(SeatUnavailableException.class, () -> bookingService.createBooking(request, 1L));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldRejectWhenTrainScheduleNotFound() {
        BookingRequest request = new BookingRequest("99999", futureDate, "PUNE", "CSMT", CoachType.CC, List.of());

        when(trainScheduleRepository.findByTrainNumberAndJourneyDateWithLock("99999", futureDate))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookingService.createBooking(request, 1L));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldRejectBookingForCancelledSchedule() {
        schedule.setStatus(ScheduleStatus.CANCELLED);

        when(trainScheduleRepository.findByTrainNumberAndJourneyDateWithLock("12124", futureDate))
                .thenReturn(Optional.of(schedule));

        BookingRequest request = new BookingRequest("12124", futureDate, "PUNE", "CSMT", CoachType.CC, List.of());

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bookingService.createBooking(request, 1L));

        assertEquals("Cannot book tickets for a cancelled train schedule", ex.getMessage());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldRejectBookingForPastDate() {
        LocalDate pastDate = LocalDate.now(clock).minusDays(1);
        schedule.setJourneyDate(pastDate);
        routeStops.get(0).setDepartureTime(LocalTime.of(10, 0));

        List<PassengerRequest> passengers = List.of(new PassengerRequest("Aarav", 24, Gender.MALE));
        BookingRequest request = new BookingRequest("12124", pastDate, "PUNE", "CSMT", CoachType.CC, passengers);

        when(trainScheduleRepository.findByTrainNumberAndJourneyDateWithLock("12124", pastDate))
                .thenReturn(Optional.of(schedule));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(trainStopRepository.findByTrainIdOrderByStopOrderAsc(10L)).thenReturn(routeStops);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bookingService.createBooking(request, 1L));

        assertEquals("Cannot book tickets for a train that has already departed", ex.getMessage());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldRejectWhenStationNotOnTrainRoute() {
        BookingRequest request = new BookingRequest("12124", futureDate, "NDLS", "CSMT", CoachType.CC, List.of());

        when(trainScheduleRepository.findByTrainNumberAndJourneyDateWithLock("12124", futureDate))
                .thenReturn(Optional.of(schedule));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(trainStopRepository.findByTrainIdOrderByStopOrderAsc(10L)).thenReturn(routeStops);

        assertThrows(InvalidRouteException.class, () -> bookingService.createBooking(request, 1L));
        verify(bookingRepository, never()).save(any());
    }

    @ParameterizedTest(name = "Invalid route {0} -> {1}")
    @CsvSource({
            "PUNE, PUNE",  // from == to
            "CSMT, PUNE",  // from > to
            "KYN, LNL"     // reverse intermediate segment
    })
    void shouldRejectInvalidStationOrder(String fromCode, String toCode) {
        BookingRequest request = new BookingRequest("12124", futureDate, fromCode, toCode, CoachType.CC, List.of());

        when(trainScheduleRepository.findByTrainNumberAndJourneyDateWithLock("12124", futureDate))
                .thenReturn(Optional.of(schedule));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(trainStopRepository.findByTrainIdOrderByStopOrderAsc(10L)).thenReturn(routeStops);

        InvalidRouteException ex = assertThrows(InvalidRouteException.class,
                () -> bookingService.createBooking(request, 1L));

        assertEquals("Origin station must come before destination station", ex.getMessage());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldFailValidationWhenPassengerListIsEmptyOrExceedsMax() {
        BookingRequest emptyPax = new BookingRequest("12124", futureDate, "PUNE", "CSMT", CoachType.CC, List.of());
        Set<ConstraintViolation<BookingRequest>> emptyViolations = validator.validate(emptyPax);
        assertFalse(emptyViolations.isEmpty());

        List<PassengerRequest> sevenPax = IntStream.range(0, 7)
                .mapToObj(i -> new PassengerRequest("Pax" + i, 25, Gender.MALE))
                .toList();
        BookingRequest tooManyPax = new BookingRequest("12124", futureDate, "PUNE", "CSMT", CoachType.CC, sevenPax);
        Set<ConstraintViolation<BookingRequest>> maxViolations = validator.validate(tooManyPax);
        assertFalse(maxViolations.isEmpty());
    }

    // --- CANCELLATION & REFUND TESTS ---

    @Test
    void shouldCancelConfirmedBookingWithNinetyPercentRefundWhenMoreThan48HoursLeft() {
        TrainStop boardingStop = routeStops.get(0);
        boardingStop.setDepartureTime(LocalTime.of(10, 0)); // 3 days ahead => >= 48h => 90%

        Booking booking = createConfirmedBooking(schedule, new BigDecimal("300.00"));

        when(bookingRepository.findByPnr("1234567890")).thenReturn(Optional.of(booking));
        when(trainStopRepository.findByTrainIdAndStopOrder(10L, 1)).thenReturn(Optional.of(boardingStop));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingResponse response = bookingService.cancelBooking("1234567890", 1L);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(BookingStatus.CANCELLED, response.status());
        assertNotNull(booking.getCancelledAt());
        assertEquals(0, new BigDecimal("270.00").compareTo(booking.getRefundAmount()));
        verify(bookingRepository).save(booking);
    }

    @Test
    void shouldCancelWithZeroRefundWhenLessThanFourHoursBeforeDeparture() {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime soonDeparture = now.plusHours(2);

        TrainSchedule soonSchedule = new TrainSchedule();
        soonSchedule.setId(102L);
        soonSchedule.setTrain(train);
        soonSchedule.setJourneyDate(soonDeparture.toLocalDate());
        soonSchedule.setStatus(ScheduleStatus.SCHEDULED);

        TrainStop boardingStop = createStop("PUNE", "Pune Junction", 1);
        boardingStop.setDepartureTime(soonDeparture.toLocalTime());

        Booking booking = createConfirmedBooking(soonSchedule, new BigDecimal("500.00"));

        when(bookingRepository.findByPnr("1234567890")).thenReturn(Optional.of(booking));
        when(trainStopRepository.findByTrainIdAndStopOrder(10L, 1)).thenReturn(Optional.of(boardingStop));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingResponse response = bookingService.cancelBooking("1234567890", 1L);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(BookingStatus.CANCELLED, response.status());
        assertEquals(now, booking.getCancelledAt());
        assertEquals(0, BigDecimal.ZERO.compareTo(booking.getRefundAmount()));
        verify(bookingRepository).save(booking);
    }

    @ParameterizedTest(name = "{0} min before departure on fare 1000 => refund {1}")
    @CsvSource({
            "4320, 900.00", // 72h: 90%
            "2880, 900.00", // exact 48h boundary: 90%
            "2879, 750.00", // 47h 59m: 75%
            "720,  750.00", // exact 12h boundary: 75%
            "719,  500.00", // 11h 59m: 50%
            "240,  500.00", // exact 4h boundary: 50%
            "239,  0.00",   // 3h 59m: 0%
            "120,  0.00",   // 2h: 0%
            "1,    0.00"    // 1m before departure: 0%
    })
    void shouldCalculateRefundCorrectlyAtSlabBoundaries(long minutesBeforeDeparture, String expectedRefund) {
        LocalDateTime departure = LocalDateTime.of(2026, 12, 20, 10, 0);
        LocalDateTime cancelledAt = departure.minusMinutes(minutesBeforeDeparture);

        BigDecimal actual = bookingService.calculateRefund(new BigDecimal("1000.00"), departure, cancelledAt);

        assertEquals(new BigDecimal(expectedRefund), actual);
    }

    @ParameterizedTest(name = "fare={0}, {1} min before departure => rounded refund={2}")
    @CsvSource({
            "333.33, 2880, 300.00", // 333.33 * 0.90 = 299.997 -> 300.00
            "333.33, 720,  250.00", // 333.33 * 0.75 = 249.9975 -> 250.00
            "100.01, 240,  50.01",  // 100.01 * 0.50 = 50.005 -> 50.01 (HALF_UP)
            "125.00, 120,  0.00"    // < 4h -> 0.00
    })
    void shouldRoundRefundHalfUpToTwoDecimalPlaces(String fare, long minutesBeforeDeparture, String expectedRefund) {
        LocalDateTime departure = LocalDateTime.of(2026, 12, 20, 10, 0);
        LocalDateTime cancelledAt = departure.minusMinutes(minutesBeforeDeparture);

        BigDecimal actual = bookingService.calculateRefund(new BigDecimal(fare), departure, cancelledAt);

        assertEquals(new BigDecimal(expectedRefund), actual);
    }

    @Test
    void shouldRejectCancellationAfterDeparture() {
        LocalDateTime departedTime = LocalDateTime.now(clock).minusMinutes(1);

        TrainSchedule departedSchedule = new TrainSchedule();
        departedSchedule.setId(101L);
        departedSchedule.setTrain(train);
        departedSchedule.setJourneyDate(departedTime.toLocalDate());
        departedSchedule.setStatus(ScheduleStatus.SCHEDULED);

        TrainStop boardingStop = createStop("PUNE", "Pune Junction", 1);
        boardingStop.setDepartureTime(departedTime.toLocalTime());

        Booking booking = createConfirmedBooking(departedSchedule, new BigDecimal("300.00"));

        when(bookingRepository.findByPnr("1234567890")).thenReturn(Optional.of(booking));
        when(trainStopRepository.findByTrainIdAndStopOrder(10L, 1)).thenReturn(Optional.of(boardingStop));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bookingService.cancelBooking("1234567890", 1L));

        assertEquals("Cannot cancel booking after train departure", ex.getMessage());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(0, BigDecimal.ZERO.compareTo(booking.getRefundAmount()));
        assertNull(booking.getCancelledAt());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldRejectCancellationWhenPnrNotFound() {
        when(bookingRepository.findByPnr("0000000000")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> bookingService.cancelBooking("0000000000", 1L));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldRejectCancellationWhenBoardingStopNotFound() {
        Booking booking = createConfirmedBooking(schedule, new BigDecimal("300.00"));

        when(bookingRepository.findByPnr("1234567890")).thenReturn(Optional.of(booking));
        when(trainStopRepository.findByTrainIdAndStopOrder(10L, 1)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> bookingService.cancelBooking("1234567890", 1L));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldRejectAlreadyCancelled() {
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setStatus(BookingStatus.CANCELLED);

        when(bookingRepository.findByPnr("1234567890")).thenReturn(Optional.of(booking));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bookingService.cancelBooking("1234567890", 1L));

        assertEquals("Booking is already cancelled", ex.getMessage());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldRejectCancellingAnotherUsersBooking() {
        Booking booking = new Booking();
        booking.setUser(user); // Owned by user 1L
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findByPnr("1234567890")).thenReturn(Optional.of(booking));

        assertThrows(AccessDeniedException.class,
                () -> bookingService.cancelBooking("1234567890", 2L));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldReturnBookingWhenOwnerRequestsByPnr() {
        Booking booking = createConfirmedBooking(schedule, new BigDecimal("300.00"));

        when(bookingRepository.findByPnr("1234567890")).thenReturn(Optional.of(booking));

        BookingResponse response = bookingService.getBookingByPnr("1234567890", 1L);

        assertEquals("1234567890", response.pnr());
        assertEquals(BookingStatus.CONFIRMED, response.status());
        assertEquals("PUNE", response.fromStationCode());
        assertEquals("CSMT", response.toStationCode());
        assertEquals(0, new BigDecimal("300.00").compareTo(response.totalFare()));
    }

    @Test
    void shouldRejectViewingAnotherUsersBookingByPnr() {
        Booking booking = createConfirmedBooking(schedule, new BigDecimal("300.00")); // owned by user 1L

        when(bookingRepository.findByPnr("1234567890")).thenReturn(Optional.of(booking));

        assertThrows(AccessDeniedException.class,
                () -> bookingService.getBookingByPnr("1234567890", 2L));
    }

    @Test
    void shouldThrowNotFoundWhenPnrDoesNotExist() {
        when(bookingRepository.findByPnr("9999999999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> bookingService.getBookingByPnr("9999999999", 1L));
    }

    @Test
    void shouldRejectBookingWhenBoardingTrainHasAlreadyDepartedToday() {
        LocalDate today = LocalDate.now(clock);
        schedule.setJourneyDate(today);

        TrainStop boardingStop = routeStops.get(0);
        boardingStop.setDepartureTime(LocalTime.now(clock).minusMinutes(15));

        List<PassengerRequest> passengers = List.of(new PassengerRequest("Aarav", 24, Gender.MALE));
        BookingRequest request = new BookingRequest("12124", today, "PUNE", "CSMT", CoachType.CC, passengers);

        when(trainScheduleRepository.findByTrainNumberAndJourneyDateWithLock("12124", today))
                .thenReturn(Optional.of(schedule));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(trainStopRepository.findByTrainIdOrderByStopOrderAsc(10L)).thenReturn(routeStops);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bookingService.createBooking(request, 1L));

        assertEquals("Cannot book tickets for a train that has already departed", ex.getMessage());
        verify(bookingRepository, never()).save(any());
    }
    @Test
    void shouldGrantFullRefundWhenTrainScheduleIsCancelledEvenAfterDeparture() {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime pastDeparture = now.minusHours(2);

        TrainSchedule cancelledSchedule = new TrainSchedule();
        cancelledSchedule.setId(103L);
        cancelledSchedule.setTrain(train);
        cancelledSchedule.setJourneyDate(pastDeparture.toLocalDate());
        cancelledSchedule.setStatus(ScheduleStatus.CANCELLED);

        Booking booking = createConfirmedBooking(cancelledSchedule, new BigDecimal("500.00"));

        when(bookingRepository.findByPnr("1234567890")).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingResponse response = bookingService.cancelBooking("1234567890", 1L);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(BookingStatus.CANCELLED, response.status());
        assertEquals(now, booking.getCancelledAt());
        assertEquals(0, new BigDecimal("500.00").compareTo(booking.getRefundAmount()));
        verify(trainStopRepository, never()).findByTrainIdAndStopOrder(anyLong(), anyInt());
        verify(bookingRepository).save(booking);
    }
}