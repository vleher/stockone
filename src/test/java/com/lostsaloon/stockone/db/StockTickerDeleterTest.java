package com.lostsaloon.stockone.db;

import org.apache.commons.configuration2.ex.ConfigurationException;
import org.junit.jupiter.api.Assertions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;

public class StockTickerDeleterTest {

	@ParameterizedTest
	@ValueSource(strings = {"OFSI"})
	void testDeleteDailyTicker(String ticker) throws ConfigurationException, BlackBoxException, StockApplicationThrowable {
  		StockTickerDeleter stockTickerDeleter = new StockTickerDeleter(ticker);
		stockTickerDeleter.deleteDailyTicker();
	}
}
