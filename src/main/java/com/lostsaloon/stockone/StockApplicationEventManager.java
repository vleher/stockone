package com.lostsaloon.stockone;

import java.time.Instant;
import java.time.LocalDate;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.lostsaloon.stockone.analyzer.StockAnalyzer;
import com.lostsaloon.stockone.db.StockTickerDeleter;
import com.lostsaloon.stockone.event.StockOneEventListener;
import com.lostsaloon.stockone.event.Events;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;
import com.lostsaloon.stockone.list.StockListFetcher;
import com.lostsaloon.stockone.predicted.StockPredictorBase;
import com.lostsaloon.stockone.predicted.StockPredictorOne;
import com.lostsaloon.stockone.predicted.StockPredictorTwo;
import com.lostsaloon.stockone.utils.StockConstants;
import com.lostsaloon.stockone.utils.StockUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StockApplicationEventManager implements StockOneEventListener {

	private static final Logger log = LogManager.getLogger();
	private final ExecutorService executor;

	public StockApplicationEventManager() {
		executor = Executors.newWorkStealingPool(8);
	}

	@Override
	public void onEvent(final Events event, final String tickerName, final Long marketDate) {
		log.debug("Received event {}: {}: {}", event, tickerName, marketDate);
		if (Events.FETCHED_DAILY_DATA.equals(event)) {
			executor.submit(new StockAnalyzer(tickerName, marketDate));
		} else if (Events.ANALYZED.equals(event)) {
			executor.submit(new StockPredictorBase(tickerName, marketDate));
			executor.submit(new StockPredictorOne(tickerName, marketDate));
			executor.submit(new StockPredictorTwo(tickerName, marketDate));
			if (StockUtils.isDateToday(marketDate)) {
				LocalDate tommorow = LocalDate.now().plusDays(1);
				tommorow.datesUntil(tommorow.plusDays(StockConstants.DAYS_TO_ADD_DASH))
						.forEach(localDate -> {
							long futureDate = StockUtils
									.getInstantAtTimeUTC(localDate, StockUtils.END_OF_MARKET)
									.toEpochMilli();

							executor.submit(new StockPredictorOne(tickerName, futureDate));
							executor.submit(new StockPredictorTwo(tickerName, futureDate));
						});
			}
		} else if (Events.TICKER_NOT_PRESENT.equals(event) || Events.LOW_VOLUME_STOCK.equals(event)
				   || Events.STOCK_NOT_OF_INTEREST.equals(event) || Events.ENDPRICE_BELOW_THRESHOLD.equals(event)) {
			log.info("Firing Stockdeleter for {}", tickerName);
			executor.submit(new StockTickerDeleter(tickerName));
		} else if (Events.FETCH_STOCK_LIST.equals(event)) {
			executor.submit(() -> {
				try {
					return new StockListFetcher().fetchAndStoreStockList("US", "");
				} catch (final StockApplicationThrowable e) {
					log.warn(e.getMessage());
				}
				return false;
			});
		} else if (Events.DAILY_FETCH_FAILED.equals(event)) {
			log.info("Daily fetch failed: " + tickerName + " " + Instant.ofEpochMilli(marketDate));
		}
	}

	@Override
	public void stop() {
		executor.shutdownNow();
	}
}
