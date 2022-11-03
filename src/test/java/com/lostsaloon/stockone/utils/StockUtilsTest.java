package com.lostsaloon.stockone.utils;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.logging.Logger;

import org.apache.commons.configuration2.XMLConfiguration;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StockUtilsTest {

	private static final Logger log = Logger.getLogger(StockUtilsTest.class.getName());

	@BeforeEach
	void setUp() {
	}

	@AfterEach
	void tearDown() {
	}

	@Test
	void getAppConfiguration() throws ConfigurationException {
		XMLConfiguration configuration = StockUtils.getAppConfiguration();
		assertNotNull(configuration);
		assertNotNull(configuration.getString("finnhub.auth"));

		log.info(configuration.getString("finnhub.auth"));
	}

	@Test
	void getInstantAtTime() {
	}

	@Test
	void testGetInstantAtTime() {
	}

	@Test
	void getPairFromString() {
	}
}
