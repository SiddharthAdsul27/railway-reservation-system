package com.bandwagon.railway_reservation_system;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class RailwayReservationSystemApplicationTests {

	@Test
	void contextLoads() {
	}

}
