package com.lostsaloon.stockone.predicted;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.utils.StockUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TickerMetricsTest {

	private static final Logger log = LogManager.getLogger();

    @BeforeEach
	void setUp() {
	}

	@AfterEach
	void tearDown() {
	}

	@Test
	void testMetricsOne() {
		List<DailyTicker> dailyTickers = new ArrayList<>();
		LocalDate now = LocalDate.now();
		for (int i = 0; i < 100; i++) {
		    Instant testDate = StockUtils.getInstantAtTimeUTC(now.minusDays(i), StockUtils.END_OF_MARKET);
		    DailyTicker dt = new DailyTicker("test", testDate.getEpochSecond());
		    dt.setStartPrice(1.0);
		    dt.setEndPrice(1.0);
		    dt.setHighPrice(1.0);
		    dt.setLowPrice(1.0);
		    dailyTickers.add(dt);
		}
		TickerMetrics tickerMetrics = new TickerMetrics("test", dailyTickers);
		log.info(" " + tickerMetrics.getTicker() + " " + tickerMetrics.getAtr());
	}
}
