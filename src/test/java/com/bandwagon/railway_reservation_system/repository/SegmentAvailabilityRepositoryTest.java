package com.bandwagon.railway_reservation_system.repository;

import com.bandwagon.railway_reservation_system.TestcontainersConfiguration;
import com.bandwagon.railway_reservation_system.entity.*;
import com.bandwagon.railway_reservation_system.enums.BookingStatus;
import com.bandwagon.railway_reservation_system.enums.CoachType;
import com.bandwagon.railway_reservation_system.enums.Gender;
import com.bandwagon.railway_reservation_system.enums.ScheduleStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class SegmentAvailabilityRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private PassengerRepository passengerRepository;
    @Autowired
    private BookingRepository bookingRepository;

    private TrainSchedule schedule;
    private Seat seat;
    private User user;
    private Station stationA;
    private Station stationB;

    @BeforeEach
    void setUp() {
        user = new User();
        user = new User();
        user.setUsername("segtest_user");
        user.setFullName("Test User");
        user.setEmail("segtest@example.com");
        user.setPasswordHash("hashed");
        em.persist(user);

        stationA = new Station();
        stationA.setCode("ST1");
        stationA.setName("Station 1");
        stationA.setCity("City A");
        em.persist(stationA);

        stationB = new Station();
        stationB.setCode("ST5");
        stationB.setName("Station 5");
        stationB.setCity("City B");
        em.persist(stationB);

        Train train = new Train();
        train.setNumber("99999");
        train.setName("Test Express");
        em.persist(train);

        Coach coach = new Coach();
        coach.setTrain(train);
        coach.setCoachNumber("C1");
        coach.setCoachType(CoachType.CC);
        em.persist(coach);

        seat = new Seat();
        seat.setCoach(coach);
        seat.setSeatNumber(1);
        seat.setBerthType("WINDOW");
        em.persist(seat);

        schedule = new TrainSchedule();
        schedule.setTrain(train);
        schedule.setJourneyDate(LocalDate.now().plusDays(2));
        schedule.setStatus(ScheduleStatus.SCHEDULED);
        em.persist(schedule);

        em.flush();
    }

    private Booking persistBooking(String pnr, int fromOrder, int toOrder, BookingStatus status) {
        Booking booking = new Booking();
        booking.setPnr(pnr);
        booking.setUser(user);
        booking.setTrainSchedule(schedule);
        booking.setFromStation(stationA);
        booking.setToStation(stationB);
        booking.setFromStopOrder(fromOrder);
        booking.setToStopOrder(toOrder);
        booking.setStatus(status);
        booking.setTotalFare(BigDecimal.valueOf(100));
        booking.setBookedAt(LocalDateTime.of(2026, 12, 12, 10, 0));

        Passenger passenger = new Passenger();
        passenger.setName("Passenger");
        passenger.setAge(25);
        passenger.setGender(Gender.MALE);
        passenger.setSeat(seat);
        booking.addPassenger(passenger);

        em.persist(booking);
        em.flush();
        return booking;
    }

    @ParameterizedTest(name = "Booked {0}->{1}, requested {2}->{3} => available={4}")
    @CsvSource({
            "1, 3, 3, 5, true",   // Touching edges: available
            "1, 3, 2, 4, false",  // Partial overlap: not available
            "1, 5, 2, 3, false",  // Requested inside booked: not available
            "2, 3, 1, 5, false",  // Booked inside requested: not available
            "3, 5, 1, 3, true"    // Touching before booked: available
    })
    void shouldDetectSegmentOverlapCorrectly(
            int bookedFrom, int bookedTo, int reqFrom, int reqTo, boolean expectedAvailable) {

        persistBooking("1000000001", bookedFrom, bookedTo, BookingStatus.CONFIRMED);

        Set<Long> bookedSeatIds = passengerRepository.findBookedSeatIds(
                schedule.getId(), BookingStatus.CONFIRMED, reqFrom, reqTo
        );

        boolean actualAvailable = !bookedSeatIds.contains(seat.getId());
        assertEquals(expectedAvailable, actualAvailable);
    }

    @Test
    void shouldAllowTwoNonOverlappingBookingsOnSameSeat() {
        persistBooking("1000000001", 1, 3, BookingStatus.CONFIRMED);
        persistBooking("1000000002", 3, 5, BookingStatus.CONFIRMED);

        // Segment 5->6 is still free, segment 2->4 overlaps both
        Set<Long> freeRange = passengerRepository.findBookedSeatIds(
                schedule.getId(), BookingStatus.CONFIRMED, 5, 6);
        Set<Long> overlappingRange = passengerRepository.findBookedSeatIds(
                schedule.getId(), BookingStatus.CONFIRMED, 2, 4);

        assertFalse(freeRange.contains(seat.getId()));
        assertTrue(overlappingRange.contains(seat.getId()));
    }

    @Test
    void shouldFreeSeatSegmentsWhenBookingIsCancelled() {
        persistBooking("1000000003", 1, 3, BookingStatus.CANCELLED);

        Set<Long> bookedSeatIds = passengerRepository.findBookedSeatIds(
                schedule.getId(), BookingStatus.CONFIRMED, 1, 3);

        assertFalse(bookedSeatIds.contains(seat.getId()));
    }

    @Test
    void shouldThrowOptimisticLockingFailureOnConcurrentUpdate() {
        // 1. Save initial booking (version = 0)
        Booking booking = persistBooking("1000000009", 1, 3, BookingStatus.CONFIRMED);
        em.flush();
        em.clear();

        // 2. Load a copy and detach it (simulates Request B reading version = 0)
        Booking staleBooking = bookingRepository.findById(booking.getId()).orElseThrow();
        em.detach(staleBooking);

        // 3. Request A loads and cancels it (DB version becomes 1)
        Booking currentBooking = bookingRepository.findById(booking.getId()).orElseThrow();
        currentBooking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.saveAndFlush(currentBooking);

        // 4. Request B tries to save its stale version = 0 copy -> conflict
        staleBooking.setStatus(BookingStatus.CANCELLED);
        assertThrows(ObjectOptimisticLockingFailureException.class, () ->
                bookingRepository.saveAndFlush(staleBooking)
        );
    }
}
