package com.lostsaloon.stockone.utils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.time.Duration;
import java.time.Instant;
import org.apache.commons.configuration2.XMLConfiguration;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StockUtilsTest {

	private static final Logger log = LogManager.getLogger();

	@BeforeEach
	void setUp() {}

	@AfterEach
	void tearDown() {}

	@Test
	void getAppConfiguration() throws ConfigurationException {
		XMLConfiguration configuration = StockUtils.getAppConfiguration();
		assertNotNull(configuration);
		assertNotNull(configuration.getString("finnhub.auth"));

		log.info(configuration.getString("finnhub.auth"));
	}

	@Test
	void getInstantAtTime() {
		Instant testInstance = Instant.parse("2020-01-01T11:00:00Z");
		Instant instantAtTimeUTC =
				StockUtils.getInstantAtTimeUTC(testInstance, StockUtils.END_OF_MARKET);
		Instant instantAtTimeUTC2 =
				StockUtils.getInstantAtTimeUTC(Instant.now(), StockUtils.END_OF_MARKET);
		log.info(testInstance + "  " + instantAtTimeUTC + "  " + instantAtTimeUTC2);
		log.info("" + Duration.between(instantAtTimeUTC, instantAtTimeUTC2));
	}


	@ParameterizedTest
	@ValueSource(strings = {"2020-01-01T08:55:44Z", "2022-12-04T04:21:22Z"})
	void testIsDateToday(String timeStamp) {
		Instant testInstant = Instant.parse(timeStamp);
		assertFalse(StockUtils.isDateToday(testInstant.toEpochMilli()));
	}

	@Test
	void testIsDateTodayTwo() {
		assertTrue(StockUtils.isDateToday(Instant.now().toEpochMilli()));
	}

	@Test
	void testGetInstantAtTime() {}

	@Test
	void getPairFromString() {}

}
