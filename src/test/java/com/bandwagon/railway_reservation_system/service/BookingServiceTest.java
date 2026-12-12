package com.bandwagon.railway_reservation_system.service;

import com.bandwagon.railway_reservation_system.dto.BookingRequest;
import com.bandwagon.railway_reservation_system.entity.Booking;
import com.bandwagon.railway_reservation_system.entity.TrainSchedule;
import com.bandwagon.railway_reservation_system.entity.User;
import com.bandwagon.railway_reservation_system.entity.Booking;
import com.bandwagon.railway_reservation_system.enums.BookingStatus;
import com.bandwagon.railway_reservation_system.exception.ResourceNotFoundException;
import com.bandwagon.railway_reservation_system.repository.BookingRepository;
import com.bandwagon.railway_reservation_system.repository.TrainScheduleRepository;
import com.bandwagon.railway_reservation_system.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {

    @Mock
    private TrainScheduleRepository trainScheduleRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BookingRepository bookingRepository;
    @InjectMocks
    private BookingService bookingService;



    @Test
    void shouldRejectBookingForPastDate() {
        TrainSchedule pastSchedule = new TrainSchedule();
        pastSchedule.setJourneyDate(LocalDate.now().minusDays(1));

        User user=new User();
        when(trainScheduleRepository.findTrainByIdWithLock(1L))
                .thenReturn(Optional.of(pastSchedule));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        BookingRequest request = new BookingRequest(1L, 5L, 7L, "CC", List.of());

        IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
                () -> bookingService.createBooking(request, 1L)
        );

        assertEquals("Cannot book tickets for past dates",illegalStateException.getMessage());

        verify(bookingRepository, never()).save(any());verify(bookingRepository, never()).save(any());
    }
    @Test
    void shouldRejectAlreadyCancelled(){
        User user=new User();
        user.setId(1L);

        Booking booking=new Booking();
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setUser(user);

        when(bookingRepository.findByPnr("1"))
                .thenReturn(Optional.of(booking));

        IllegalStateException illegalStateException = assertThrows(IllegalStateException.class,
                () -> bookingService.cancelBooking("1", 1L)
        );
        assertEquals("Booking is already cancelled",illegalStateException.getMessage());
        verify(bookingRepository, never()).save(any());
    }
}
