package com.bandwagon.railway_reservation_system.exception;

import com.bandwagon.railway_reservation_system.dto.ErrorResponse;
import com.bandwagon.railway_reservation_system.entity.Booking;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    @Test
    void shouldReturn409OnOptimisticLockingFailure() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ObjectOptimisticLockingFailureException ex =
                new ObjectOptimisticLockingFailureException(Booking.class, 1L);

        ResponseEntity<ErrorResponse> response = handler.handleObjectOptimisticLockingFailure(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
    }
}