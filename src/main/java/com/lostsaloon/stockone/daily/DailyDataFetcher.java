package com.lostsaloon.stockone.daily;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.StockApplication;
import com.lostsaloon.stockone.daily.provider.YahooFinanceProvider;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.event.Events;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockConstants;
import com.lostsaloon.stockone.utils.StockUtils;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DailyDataFetcher {

	private static final Logger log = LogManager.getLogger();

	private final ScheduledExecutorService executor;
	private final ExecutorService fetchExecutor;
	private final DailyDataProvider dataProvider;

	public DailyDataFetcher() {
		executor = Executors.newScheduledThreadPool(3);
		fetchExecutor = Executors.newSingleThreadExecutor();
		dataProvider = new YahooFinanceProvider();
	}

	public void start() {
		log.info("Starting Daily data fetcher");

		executor.scheduleAtFixedRate(this::fetchAllTickers, 1, StockConstants.STOCK_SCHEDULE_INTERVAL,
				TimeUnit.SECONDS);
	}

	private void fetchAllTickers() {
		// for each ticker in the database, check if it has been updated recently, if
		// not then fetch...
		final List<String> tickerList = DatabaseUtils.getTickerList(true);
		log.info("Starting daily data fetching from {} tickers", tickerList.size());

		final List<String> filteredList = tickerList.stream().filter(ticker -> {
			final boolean stockofInterest = checkIfStockofInterest(ticker);
			if (!stockofInterest) {
				StockApplication.getEventHandler().fireEvent(Events.STOCK_NOT_OF_INTEREST, ticker,
						Instant.now().toEpochMilli());
			}
			return stockofInterest;
		}).filter(ticker -> {
			try {
				return shouldFetch(ticker);
			} catch (StockApplicationThrowable | ConfigurationException | BlackBoxException e) {
				return false;
			}
		}).limit(StockConstants.STOCK_FETCH_BATCH_SIZE).collect(Collectors.toList());

		log.info("Fetching daily data for {} tickers", filteredList.size());
		filteredList.forEach(ticker -> {
			fetchExecutor.submit(() -> {
				try {
					fetchTickerFromProvider(ticker);
				} catch (StockApplicationThrowable | ConfigurationException | BlackBoxException e) {
					log.warn("Could not update ticker {} {}", ticker, e.getMessage());
				}
			});
		});
	}

	private boolean checkIfStockofInterest(final String ticker) {
		if (ticker.length() > 4 && ticker.endsWith("F")) {
			return false;
		}
		if (ticker.length() > 4 && ticker.endsWith("Q")) {
			return false;
		}
		return ticker.length() <= 4 || !ticker.endsWith("W");
	}

	private boolean shouldFetch(final String tickerName)
			throws StockApplicationThrowable, ConfigurationException, BlackBoxException {
		final Instant lastUpdate = getLastUpdate(tickerName);
		final Instant now = Instant.now();

		int minutesToFetch = getMinutesToFetch(now);
		log.debug(tickerName + " last updated:" + lastUpdate + "  mins to fetch:" + minutesToFetch);
		return (lastUpdate.isBefore(now.minus(minutesToFetch, ChronoUnit.MINUTES)));
	}

	private void fetchTickerFromProvider(final String tickerName)
			throws StockApplicationThrowable, ConfigurationException, BlackBoxException {
		log.debug("Fetching {} from provider", tickerName);
		final List<DailyTicker> dailyTickers = dataProvider.fetchDailyTickerData(tickerName);
		final BlackBox<DailyTicker> tickerDatabase = DatabaseUtils.getDatabaseBlackBox();
		log.debug("Fetched {} rows for ticker {}", dailyTickers.size(), tickerName);
		if (!dailyTickers.isEmpty()) {
			final boolean updated = tickerDatabase.update(dailyTickers);
			if (updated) {
				log.debug("Updated " + tickerName + " daily data with " + dailyTickers.size()
						+ " rows");
				final BlackBox<TickerData> listDB = DatabaseUtils.getDatabaseBlackBox();

				final List<TickerData> tickerData = listDB.fetch(new TickerData(tickerName));
				if (!tickerData.isEmpty()) {
					final TickerData td = tickerData.get(0);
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
				log.warn("Database update failed");
			}
		}

		log.debug("Fetching Ticker Update complete");
	}

	private Instant getLastUpdate(final String tickerName)
			throws StockApplicationThrowable, ConfigurationException, BlackBoxException {
		final BlackBox<TickerData> listDB = DatabaseUtils.getDatabaseBlackBox();
		final List<TickerData> tickerData = listDB.fetch(new TickerData(tickerName));
		if (tickerData.isEmpty()) {
			return Instant.EPOCH;
		}

		final Long instant = tickerData.get(0).getLastFetchTime();
		return instant != null ? Instant.ofEpochMilli(instant) : Instant.EPOCH;
	}

	private int getMinutesToFetch(final Instant instant) {
		final ZonedDateTime zonedDateTime = instant.atZone(ZoneOffset.UTC);
		final DayOfWeek dayOfWeek = zonedDateTime.getDayOfWeek();
		final boolean isWeekEnd = dayOfWeek.equals(DayOfWeek.SATURDAY) || dayOfWeek.equals(DayOfWeek.SUNDAY);

		if (isWeekEnd) {
			return 8 * 60; // 8 hours in mins
		}

		final Instant endOfMarketUTC = StockUtils
				.getInstantAtTimeUTC(instant, StockUtils.END_OF_MARKET).plusSeconds(1 * 60 * 60);

		final Duration timeDiff = Duration.between(instant, endOfMarketUTC);
		final long minutes = timeDiff.toMinutes();

		log.debug("Minutes: {} : {}", minutes, Math.max((int) Math.abs(minutes / 3), 20));
		return Math.min(Math.max((int) Math.abs(minutes / 3), 60), StockConstants.STOCK_MIN_FETCH_INTERVAL);
		// return Math.max((int) minutes, StockConstants.STOCK_MIN_FETCH_INTERVAL);
	}

	private boolean isLowVolumeStock(final List<DailyTicker> dailyTickerList) {
		if (dailyTickerList.size() < 10) {
			return false;
		}
		final long count = dailyTickerList.stream().filter(dailyTicker -> dailyTicker.getVolume() == null
				|| dailyTicker.getVolume() < StockConstants.VOLUME_THRESHOLD).count();
		return count / dailyTickerList.size() > 0.5;
	}

	public void stop() {
		executor.shutdownNow();
	}
}
