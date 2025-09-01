package com.lostsaloon.stockone.db;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.data.AnalyzedData;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.data.PredictedTicker;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockConstants;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DatabaseCleaner {

	private static final Logger log = LogManager.getLogger();

	private final ScheduledExecutorService executor;

	public DatabaseCleaner() {
		executor = Executors.newSingleThreadScheduledExecutor();
	}

	public void start() {
		log.info("Starting Database cleaner");

		executor.scheduleAtFixedRate(() -> {
			try {
				deleteDailyTickers(StockConstants.MAX_DAYS_TO_CLEANUP);
			} catch (StockApplicationThrowable | ConfigurationException | BlackBoxException e) {
				log.warn("Error trying to clean up database: " + e.getMessage());
			}
		}, 3, 40, TimeUnit.MINUTES);

		// executor.scheduleAtFixedRate(this::deleteLowVolumeTicker, 1, 600,
		// TimeUnit.MINUTES);

		executor.scheduleAtFixedRate(() -> {
			try {
				deleteAnalyzedData(StockConstants.MAX_DAYS_TO_CLEANUP);
			} catch (StockApplicationThrowable | ConfigurationException | BlackBoxException e) {
				log.warn("Error trying to clean up analyzed data: " + e.getMessage());
			}
		}, 12, 46, TimeUnit.MINUTES);

		executor.scheduleAtFixedRate(() -> {
			try {
				deletePredictedData(StockConstants.MAX_DAYS_TO_CLEANUP);
			} catch (StockApplicationThrowable | ConfigurationException | BlackBoxException e) {
				log.warn("Error trying to clean up analyzed data: " + e.getMessage());
			}
		}, 14, 51, TimeUnit.MINUTES);
	}

	private void deleteDailyTickers(int maxDays)
			throws StockApplicationThrowable, ConfigurationException, BlackBoxException {
		BlackBox<DailyTicker> dtDatabase = DatabaseUtils.getDatabaseBlackBox();
		LocalDate today = LocalDate.now();
		LocalDate toDate = today.minusDays(maxDays);
		log.debug("Cleanup: Searching for daily tickers {}", maxDays);

		List<DailyTicker> dailyTickers = dtDatabase.search(new DailyTicker());
		log.debug("Cleanup: Found {} daily tickers", dailyTickers.size());
		List<DailyTicker> tickersToDelete = dailyTickers.stream().filter(dt -> {
			Instant md = Instant.ofEpochMilli(dt.getMarketDate());
			return toDate.isAfter(LocalDate.ofInstant(md, ZoneOffset.UTC));
		}).collect(Collectors.toList());
		log.debug("Cleanup: Deleting {} daily tickers", tickersToDelete.size());
		if (!tickersToDelete.isEmpty()) {
			dtDatabase.delete(tickersToDelete);
		}
		log.info("Cleanup: Deleted " + tickersToDelete.size() + " daily tickers until " + toDate);
	}

	private void deleteAnalyzedData(int maxDays)
			throws StockApplicationThrowable, ConfigurationException, BlackBoxException {
		BlackBox<AnalyzedData> analyzedDB = DatabaseUtils.getDatabaseBlackBox();
		List<AnalyzedData> analyzedDataList = analyzedDB.search(new AnalyzedData());
		List<AnalyzedData> deleteList = analyzedDataList.stream().filter(analyzedData -> {
			Instant mDate = Instant.ofEpochMilli(analyzedData.getMarketDate());
			return mDate.isBefore(Instant.now().minus(maxDays, ChronoUnit.DAYS));
		}).collect(Collectors.toList());
		if (!deleteList.isEmpty()) {
			log.debug("Cleanup: Deleting " + deleteList.size() + " rows of analyzed data");
			analyzedDB.delete(deleteList);
			log.info("Cleanup: Deleted " + deleteList.size() + " rows of analyzed data");
		} else {
			log.debug("Cleanup: No analyzed data to delete");
		}
	}

	private void deletePredictedData(int maxDays)
			throws StockApplicationThrowable, ConfigurationException, BlackBoxException {
		BlackBox<PredictedTicker> predictedDB = DatabaseUtils.getDatabaseBlackBox();
		List<PredictedTicker> predictedTickers = predictedDB.search(new PredictedTicker());
		List<PredictedTicker> deleteList = predictedTickers.stream().filter(predictedTicker -> {
			Instant mDate = Instant.ofEpochMilli(predictedTicker.getMarketDate());
			return mDate.isBefore(Instant.now().minus(maxDays, ChronoUnit.DAYS));
		}).collect(Collectors.toList());
		if (!deleteList.isEmpty()) {
			log.debug("Cleanup: Deleting " + deleteList.size() + " rows of predicted data");
			predictedDB.delete(deleteList);
			log.info("Cleanup: Deleted " + deleteList.size() + " rows of predicted data");
		} else {
			log.debug("Cleanup: No predicted data to delete");
		}
	}

	public void deleteVeryLowVolumeTicker() {
		List<String> tickerList = DatabaseUtils.getTickerList();
		tickerList.forEach(s -> executor.submit(() -> {
			try {
				log.debug("Adding ticker {} to volume analysis", s);
				deleteNoVolumeTicker(s);
			} catch (StockApplicationThrowable | ConfigurationException | BlackBoxException e) {
				log.warn(e.getMessage());
			}
		}));
	}

	public void deleteNoVolumeTicker(String tickerName)
			throws StockApplicationThrowable, ConfigurationException, BlackBoxException {
		BlackBox<DailyTicker> dailyTickerBlackBox = DatabaseUtils.getDatabaseBlackBox();
		List<DailyTicker> dailyTickerList = dailyTickerBlackBox.fetch(new DailyTicker(tickerName));
		long count = dailyTickerList.stream()
				.filter(dailyTicker -> dailyTicker.getVolume() == null || dailyTicker.getVolume() < StockConstants.VOLUME_THRESHOLD).count();

		log.debug("Checking low volume ticker {} {} / {}", tickerName, count, dailyTickerList.size());
		if (dailyTickerList.size() > 10 && (count / dailyTickerList.size()) >= 0.5) {
			executor.submit(new StockTickerDeleter(tickerName));
		}
	}

	public void stop() {
		executor.shutdownNow();
	}
}
