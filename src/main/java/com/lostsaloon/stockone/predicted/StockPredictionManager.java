package com.lostsaloon.stockone.predicted;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockConstants;
import com.lostsaloon.stockone.utils.StockUtils;

public class StockPredictionManager {

	ScheduledExecutorService executor;

	public StockPredictionManager() {
		executor = Executors.newScheduledThreadPool(8);
	}

	public void start() {
		executor.scheduleAtFixedRate(this::predictFutureDates, 5, 23, TimeUnit.MINUTES);
	}

	private void predictFutureDates() {
		List<String> tickerList = DatabaseUtils.getTickerList();
		LocalDate now = LocalDate.now();
		now.datesUntil(now.plusDays(StockConstants.DAYS_TO_ADD_DASH)).forEach(localDate -> {
			long marketDate = StockUtils.getInstantAtTimeUTC(localDate, StockUtils.END_OF_MARKET).toEpochMilli();
			tickerList.forEach(s -> {
				executor.submit(new StockPredictorOne(s, marketDate));
				executor.submit(new StockPredictorTwo(s, marketDate));
			});

		});
	}

	public void stop() {
		executor.shutdownNow();
	}
}
