package com.lostsaloon.stockone.data;

import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DailyTickerTest {

	@BeforeEach
	void setUp() {

	}

	@AfterEach
	void tearDown() {
	}

	@Test
	void testGson() {
		DailyTicker dt = new DailyTicker();
		dt.getBBJson();

		dt = new DailyTicker("eeee", Instant.now().toEpochMilli());
		dt.getBBJson();
	}
}
