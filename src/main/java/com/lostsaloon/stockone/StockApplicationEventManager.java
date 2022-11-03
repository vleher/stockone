package com.lostsaloon.stockone;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

import com.lostsaloon.stockone.analyzer.StockAnalyzer;
import com.lostsaloon.stockone.db.StockTickerDeleter;
import com.lostsaloon.stockone.event.EventListener;
import com.lostsaloon.stockone.event.Events;
import com.lostsaloon.stockone.exception.StockApplicationException;
import com.lostsaloon.stockone.list.StockListFetcher;
import com.lostsaloon.stockone.predicted.StockPredictorOne;
import com.lostsaloon.stockone.predicted.StockPredictorTwo;

public class StockApplicationEventManager implements EventListener {

	private static final Logger log = Logger.getLogger(StockApplicationEventManager.class.getName());
	private final ExecutorService executor;

	public StockApplicationEventManager() {
		executor = Executors.newWorkStealingPool(8);
	}

	@Override
	public void onEvent(final Events event, final String tickerName, final Long marketDate) {
		if (Events.FETCHED_DAILY_DATA.equals(event)) {
			executor.submit(new StockAnalyzer(tickerName, marketDate));
		} else if (Events.ANALYZED.equals(event)) {
			executor.submit(new StockPredictorOne(tickerName, marketDate));
			executor.submit(new StockPredictorTwo(tickerName, marketDate));
		} else if (Events.TICKER_NOT_PRESENT.equals(event) || Events.LOW_VOLUME_STOCK.equals(event)
				|| Events.STOCK_NOT_OF_INTEREST.equals(event)) {
			executor.submit(new StockTickerDeleter(tickerName));
		} else if (Events.FETCH_STOCK_LIST.equals(event)) {
			executor.submit(() -> {
				try {
					return new StockListFetcher().fetchAndStoreStockList("US", "");
				} catch (final StockApplicationException e) {
					log.warning(e.getMessage());
				}
				return false;
			});
		} else if (Events.DAILY_FETCH_FAILED.equals(event)) {
			// TODO
		}
	}

	@Override
	public void stop() {
	    executor.shutdownNow();
	}
}
