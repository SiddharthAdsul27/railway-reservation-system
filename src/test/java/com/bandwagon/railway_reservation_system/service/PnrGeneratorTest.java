package com.bandwagon.railway_reservation_system.service;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PnrGeneratorTest {

    private final BookingService bookingService =
            new BookingService(null, null, null, null, null, null, Clock.system(ZoneId.of("Asia/Kolkata")));

    @Test
    void shouldGenerateTenDigitNumericPnrWithNoCollisionsInTenThousandRuns() {
        int batchSize = 10_000;
        Set<String> generated = new HashSet<>(batchSize);

        for (int i = 0; i < batchSize; i++) {
            String pnr = bookingService.generatePnr();
            assertNotNull(pnr);
            assertTrue(pnr.matches("^[1-9]\\d{9}$"), "Invalid PNR format: " + pnr);
            generated.add(pnr);
        }

        assertEquals(batchSize, generated.size(), "Collision detected across 10,000 generated PNRs");
    }
}