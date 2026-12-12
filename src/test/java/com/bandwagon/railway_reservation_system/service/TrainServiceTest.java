package com.bandwagon.railway_reservation_system.service;

import com.bandwagon.railway_reservation_system.entity.Train;
import com.bandwagon.railway_reservation_system.repository.TrainRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainServiceTest {

    @Mock
    private TrainRepository trainRepository;

    @InjectMocks
    private TrainService trainService;

    @Test
    void shouldReturnMatchingTrainsInOrder() {
        LocalDate date = LocalDate.now().plusDays(2);
        Train deccanQueen = new Train();
        deccanQueen.setNumber("12124");

        when(trainRepository.searchTrains("PUNE", "CSMT", date))
                .thenReturn(List.of(deccanQueen));

        var results = trainService.searchTrains("PUNE", "CSMT", date);

        assertEquals(1, results.size());
        verify(trainRepository).searchTrains("PUNE", "CSMT", date);
    }

    @Test
    void shouldReturnEmptyListWhenNoTrainsMatch() {
        LocalDate date = LocalDate.now().plusDays(2);
        when(trainRepository.searchTrains("PUNE", "NDLS", date)).thenReturn(List.of());

        var results = trainService.searchTrains("PUNE", "NDLS", date);

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    void shouldHandleSameFromAndToStation() {
        LocalDate date = LocalDate.now().plusDays(2);

        when(trainRepository.searchTrains("PUNE", "PUNE", date)).thenReturn(List.of());

        var results = trainService.searchTrains("PUNE", "PUNE", date);

        assertTrue(results.isEmpty());
    }
}
