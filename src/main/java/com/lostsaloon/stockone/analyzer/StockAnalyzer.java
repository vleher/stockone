package com.lostsaloon.stockone.analyzer;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

import org.apache.commons.configuration2.ex.ConfigurationException;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.StockApplication;
import com.lostsaloon.stockone.data.AnalyzedData;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.db.DailyTickerUtils;
import com.lostsaloon.stockone.event.EventHandler;
import com.lostsaloon.stockone.event.Events;
import com.lostsaloon.stockone.exception.StockApplicationException;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockConstants;

public class StockAnalyzer implements Runnable {

	private static final Logger log = Logger.getLogger(StockAnalyzer.class.getName());

	private final String tickerName;
	private final Long marketDate;

	public StockAnalyzer(final String tickerName, final Long marketDate) {
		this.tickerName = tickerName;
		this.marketDate = marketDate;
	}

	@Override
	public void run() {
		try {
			final BlackBox<AnalyzedData> analyzedDB = DatabaseUtils.getDatabaseBlackBox();
			final List<AnalyzedData> analyzedDataList = analyzedDB.fetch(new AnalyzedData(tickerName, marketDate));
			if (analyzedDataList.isEmpty() || shouldAnalyze(analyzedDataList.get(0))) {
				try {
					final BlackBox<DailyTicker> dailyTickerDB = DatabaseUtils.getDatabaseBlackBox();
					final List<DailyTicker> dailyTicker = dailyTickerDB.fetch(new DailyTicker(tickerName, marketDate));
					if (!dailyTicker.isEmpty()) {
						final AnalyzedData analyzedData = analyzeDataAndUpdate(dailyTicker.get(0));
						analyzedDB.update(analyzedData);
						final EventHandler eventHandler = StockApplication.getEventHandler();
						if (eventHandler != null) {
							eventHandler.fireEvent(Events.ANALYZED, analyzedData.getTicker(),
									analyzedData.getMarketDate());
						}

						log.fine("Analyzed Data for " + analyzedData.getTicker() + " on "
								+ Instant.ofEpochMilli(analyzedData.getMarketDate()));
						log.finer(analyzedData.toString());
					}
				} catch (StockApplicationException | ConfigurationException | BlackBoxException e) {
					log.warning(e.getMessage());
				}
			}
		} catch (BlackBoxException | StockApplicationException | ConfigurationException e) {
			log.warning(e.getMessage());
		}
	}

	private boolean shouldAnalyze(final AnalyzedData analyzedData) {
		final Instant marketDate = Instant.ofEpochMilli(analyzedData.getMarketDate());
		final Instant now = Instant.now();
		return marketDate.isAfter(now.minus(StockConstants.MAX_DAYS_TO_CLEANUP, ChronoUnit.DAYS));
	}

	private AnalyzedData analyzeDataAndUpdate(final DailyTicker dailyTicker)
			throws StockApplicationException, ConfigurationException, BlackBoxException {
		final AnalyzedData analyzedData = new AnalyzedData(dailyTicker.getSymbol(), dailyTicker.getMarketDate());
		final DailyTickerUtils dailyTickerUtils = new DailyTickerUtils();
		final Optional<DailyTicker> prevOne = dailyTickerUtils.getPreviousDailyTicker(dailyTicker, 1);
		analyzedData.setOneDayEndPrice(dailyTicker.getEndPrice());
		analyzedData.setVolume(dailyTicker.getVolume());

		if (prevOne.isEmpty()) {
			return analyzedData;
		}

		double change = 0;
		if ((prevOne.get().getEndPrice() != null) && (dailyTicker.getEndPrice() != null)) {
			change = dailyTicker.getEndPrice() / prevOne.get().getEndPrice();
			analyzedData.setPrevEndPrice(prevOne.get().getEndPrice());
		}
		if (Double.isFinite(change)) {
			analyzedData.setOneDayEndPriceChange(change);
		}

		final Optional<DailyTicker> highFutureDailyTicker = dailyTickerUtils.getFutureDailyTicker(dailyTicker, 1, true);
		if (highFutureDailyTicker.isPresent()) {
			double bestFuture = 0;
			if ((highFutureDailyTicker.get().getEndPrice() != null) && (prevOne.get().getEndPrice() != null)) {
				bestFuture = highFutureDailyTicker.get().getEndPrice() / prevOne.get().getEndPrice();
				analyzedData.setFutureHighEndPrice(highFutureDailyTicker.get().getEndPrice());
			}
			if (Double.isFinite(bestFuture)) {
				analyzedData.setFutureHigh(bestFuture);
			}
		}

		final Optional<DailyTicker> lowFutureDailyTicker = dailyTickerUtils.getFutureDailyTicker(dailyTicker, 1, false);
		if (lowFutureDailyTicker.isPresent()) {
			double lowFuture = 0;
			if ((lowFutureDailyTicker.get().getEndPrice() != null) && (prevOne.get().getEndPrice() != null)) {
				lowFuture = lowFutureDailyTicker.get().getEndPrice() / prevOne.get().getEndPrice();
				analyzedData.setFutureLowEndPrice(lowFutureDailyTicker.get().getEndPrice());
			}
			if (Double.isFinite(lowFuture)) {
				analyzedData.setFutureLow(lowFuture);
			}
		}

		return analyzedData;
	}

}
