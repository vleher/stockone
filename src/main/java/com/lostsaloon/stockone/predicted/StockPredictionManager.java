package com.lostsaloon.stockone.predicted;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.lostsaloon.stockone.analyzer.StockAnalyzer;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockConstants;
import com.lostsaloon.stockone.utils.StockUtils;

public class StockPredictionManager {
	private static final Logger log = LogManager.getLogger();

	ScheduledExecutorService executor;

	public StockPredictionManager() {
		executor = Executors.newScheduledThreadPool(8);
	}

	public void runPrediction() {
		List<String> tickerList = DatabaseUtils.getTickerList();
		final LocalDate now = LocalDate.now();
		final LocalDate fromDate = now.minusDays(StockConstants.NO_OF_DAYS_DASH);

		log.info("Running all predictions from [{}] for {} tickers", fromDate, tickerList.size());

		tickerList.forEach(tickerName -> {
			fromDate.datesUntil(now.plusDays(StockConstants.DAYS_TO_ADD_DASH))
					.forEach(localDate -> {
						final Long marketDate = StockUtils.getInstantAtTimeUTC(localDate, StockUtils.END_OF_MARKET)
								.toEpochMilli();
						final StockAnalyzer stockAnalyzer = new StockAnalyzer(tickerName, marketDate);
						executor.submit(stockAnalyzer);
					});
		});
	}

	public void stop() {
		executor.shutdownNow();
	}
}
