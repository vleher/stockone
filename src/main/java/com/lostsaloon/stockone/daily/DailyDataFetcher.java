package com.lostsaloon.stockone.daily;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.StockApplication;
import com.lostsaloon.stockone.daily.provider.YahooFinanceProvider;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.event.Events;
import com.lostsaloon.stockone.exception.StockApplicationException;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockUtils;
import org.apache.commons.configuration2.ex.ConfigurationException;

public class DailyDataFetcher {

	private static final int LOW_VOLUME = 5000;

	private static final Logger log = Logger.getLogger(DailyDataFetcher.class.getName());

	private final ScheduledExecutorService executor;
	private final DailyDataProvider dataProvider;

	public DailyDataFetcher() {
		executor = Executors.newScheduledThreadPool(3);
		dataProvider = new YahooFinanceProvider();
	}

	public void start() {
		log.info("Starting Daily data fetcher");

		executor.scheduleAtFixedRate(this::fetchAllTickers, 1, 25, TimeUnit.MINUTES);
	}

	private void fetchAllTickers() {
		// for each ticker in the database, check if it has been updated recently, if
		// not then fetch...
		List<String> tickerList = DatabaseUtils.getTickerList(true);
		log.info("Starting daily data fetching for " + tickerList.size() + " tickers");
		tickerList.forEach(ticker -> {
			try {
				boolean stockofInterest = checkIfStockofInterest(ticker);
				if (!stockofInterest) {
					StockApplication.getEventHandler().fireEvent(Events.STOCK_NOT_OF_INTEREST, ticker,
							Instant.now().toEpochMilli());
					return;
				}
				if (shouldFetch(ticker)) {
					log.finer("Scheduling the fetch for " + ticker);
					executor.submit(() -> {
						try {
							fetchTickerFromProvider(ticker);
						} catch (StockApplicationException | ConfigurationException | BlackBoxException e) {
							log.warning("Could not update ticker " + ticker + " :" + e.getMessage());
						}
					});
					return;
				}
				log.info("Not fetching " + ticker + " as it has been fetched recently");
			} catch (StockApplicationException | ConfigurationException | BlackBoxException e) {
				log.warning("Could not get ticker " + ticker + " from database");
			}
		});
	}

	private boolean checkIfStockofInterest(String ticker) {
		if (ticker.length() > 4 && ticker.endsWith("F")) {
			return false;
		}
		if (ticker.length() > 4 && ticker.endsWith("Q")) {
			return false;
		}
		return ticker.length() <= 4 || !ticker.endsWith("W");
	}

	private boolean shouldFetch(String tickerName)
			throws StockApplicationException, ConfigurationException, BlackBoxException {
		Instant lastUpdate = getLastUpdate(tickerName);
		Instant now = Instant.now();
		// if the last update was with the last two hours, then donot fetch..
		log.finer(tickerName + " updated: " + lastUpdate + "  now:" + now + "  trading:" + isTradingHours(now));
		if (isTradingHours(now) && lastUpdate.isBefore(now.minus(1, ChronoUnit.HOURS))) {
			return true;
		}
		// if the day is not trading hours then fetch every eight hours or so
		return lastUpdate.isBefore(now.minus(8, ChronoUnit.HOURS));
	}

	private void fetchTickerFromProvider(String tickerName)
			throws StockApplicationException, ConfigurationException, BlackBoxException {
		log.finest("Fetching " + tickerName + " from provider");
		List<DailyTicker> dailyTickers = dataProvider.fetchDailyTickerData(tickerName);
		BlackBox<DailyTicker> tickerDatabase = DatabaseUtils.getDatabaseBlackBox();
		log.fine("Fetched " + dailyTickers.size() + " rows for ticker " + tickerName + " from provider");
		if (!dailyTickers.isEmpty()) {
			boolean updated = tickerDatabase.update(dailyTickers);
			if (updated) {
				log.info("Updated " + tickerName + " daily data with " + dailyTickers.size() + " rows");
				BlackBox<TickerData> listDB = DatabaseUtils.getDatabaseBlackBox();

				List<TickerData> tickerData = listDB.fetch(new TickerData(tickerName));
				if (!tickerData.isEmpty()) {
					TickerData td = tickerData.get(0);
					td.setLastFetchTime(Instant.now().toEpochMilli());
					listDB.update(td);
				}
				if (isLowVolumeStock(dailyTickers)) {
					StockApplication.getEventHandler().fireEvent(Events.LOW_VOLUME_STOCK,
							dailyTickers.get(0).getSymbol(), Instant.now().toEpochMilli());
				} else {
					dailyTickers.forEach(dailyTicker -> StockApplication.getEventHandler()
							.fireEvent(Events.FETCHED_DAILY_DATA, dailyTicker.getSymbol(),
									dailyTicker.getMarketDate()));
				}
			} else {
				log.warning("Database update failed");
			}
		}

		log.finest("Update complete");
	}

	private Instant getLastUpdate(String tickerName)
			throws StockApplicationException, ConfigurationException, BlackBoxException {
		BlackBox<TickerData> listDB = DatabaseUtils.getDatabaseBlackBox();
		List<TickerData> tickerData = listDB.fetch(new TickerData(tickerName));
		if (tickerData.isEmpty()) {
			return Instant.EPOCH;
		}

		Long instant = tickerData.get(0).getLastFetchTime();
		return instant != null ? Instant.ofEpochMilli(instant) : Instant.EPOCH;
	}

	private boolean isTradingHours(Instant instant) {
		if (instant.isBefore(
				StockUtils.getInstantAtTimeUTC(instant, StockUtils.START_OF_MARKET).plus(6, ChronoUnit.HOURS))) {
			return false;
		}
		if (instant
				.isAfter(StockUtils.getInstantAtTimeUTC(instant, StockUtils.END_OF_MARKET).plus(9, ChronoUnit.HOURS))) {
			return false;
		}

		ZonedDateTime zonedDateTime = instant.atZone(ZoneOffset.UTC);
		DayOfWeek dayOfWeek = zonedDateTime.getDayOfWeek();
		return !dayOfWeek.equals(DayOfWeek.SATURDAY) && !dayOfWeek.equals(DayOfWeek.SUNDAY);
	}

	private boolean isLowVolumeStock(List<DailyTicker> dailyTickerList) {
		if (dailyTickerList.size() < 10) {
			return false;
		}
		long count = dailyTickerList.stream()
				.filter(dailyTicker -> dailyTicker.getVolume() == null || dailyTicker.getVolume() < LOW_VOLUME).count();
		return count / dailyTickerList.size() > 0.5;
	}

	public void stop() {
		executor.shutdownNow();
	}
}
