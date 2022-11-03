package com.lostsaloon.stockone.db;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.data.AnalyzedData;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.data.PredictedTicker;
import com.lostsaloon.stockone.exception.StockApplicationException;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockConstants;
import com.lostsaloon.stockone.utils.StockUtils;
import org.apache.commons.configuration2.ex.ConfigurationException;

public class DatabaseCleaner {

	private static final Logger log = Logger.getLogger(DatabaseCleaner.class.getName());

	private final ScheduledExecutorService executor;

	public DatabaseCleaner() {
		executor = Executors.newSingleThreadScheduledExecutor();
	}

	public void start() {
		log.info("Starting Database cleaner");

		executor.scheduleAtFixedRate(() -> {
			try {
				deleteDailyTickers(StockConstants.MAX_DAYS_TO_CLEANUP);
			} catch (StockApplicationException | ConfigurationException | BlackBoxException e) {
				log.warning("Error trying to clean up database: " + e.getMessage());
			}
		}, 3, 40, TimeUnit.MINUTES);

		// executor.scheduleAtFixedRate(this::deleteLowVolumeTicker, 1, 600,
		// TimeUnit.MINUTES);

		executor.scheduleAtFixedRate(() -> {
			try {
				deleteAnalyzedData(StockConstants.MAX_DAYS_TO_CLEANUP);
			} catch (StockApplicationException | ConfigurationException | BlackBoxException e) {
				log.warning("Error trying to clean up analyzed data: " + e.getMessage());
			}
		}, 12, 46, TimeUnit.MINUTES);

		executor.scheduleAtFixedRate(() -> {
			try {
				deletePredictedData(StockConstants.MAX_DAYS_TO_CLEANUP);
			} catch (StockApplicationException | ConfigurationException | BlackBoxException e) {
				log.warning("Error trying to clean up analyzed data: " + e.getMessage());
			}
		}, 14, 51, TimeUnit.MINUTES);
	}

	private void deleteDailyTickers(int maxDays)
			throws StockApplicationException, ConfigurationException, BlackBoxException {
		BlackBox<DailyTicker> dtDatabase = DatabaseUtils.getDatabaseBlackBox();
		LocalDate today = LocalDate.now();
		LocalDate toDate = today.minusDays(maxDays);

		List<DailyTicker> dailyTickers = dtDatabase.search(new DailyTicker());
		List<DailyTicker> tickersToDelete = dailyTickers.stream().filter(dt -> {
			Instant md = Instant.ofEpochMilli(dt.getMarketDate());
			return toDate.isBefore(LocalDate.ofInstant(md, ZoneOffset.UTC));
		}).collect(Collectors.toList());

		if (!tickersToDelete.isEmpty()) {
			dtDatabase.delete(tickersToDelete);
		}
		log.info("Deleted " + tickersToDelete.size() + " daily tickers until "  + toDate);
	}

	private void deleteAnalyzedData(int maxDays)
			throws StockApplicationException, ConfigurationException, BlackBoxException {
		BlackBox<AnalyzedData> analyzedDB = DatabaseUtils.getDatabaseBlackBox();
		List<AnalyzedData> analyzedDataList = analyzedDB.search(new AnalyzedData());
		List<AnalyzedData> deleteList = analyzedDataList.stream().filter(analyzedData -> {
			Instant mDate = Instant.ofEpochMilli(analyzedData.getMarketDate());
			return mDate.isBefore(Instant.now().minus(maxDays, ChronoUnit.DAYS));
		}).collect(Collectors.toList());
		if (!deleteList.isEmpty()) {
			log.info("Cleanup: Deleting " + deleteList.size() + " rows of analyzed data");
			analyzedDB.delete(deleteList);
			log.info("Cleanup: Deleted " + deleteList.size() + " rows of analyzed data");
		} else {
			log.finer("Cleanup: No analyzed data to delete");
		}
	}

	private void deletePredictedData(int maxDays)
			throws StockApplicationException, ConfigurationException, BlackBoxException {
	    BlackBox<PredictedTicker> predictedDB = DatabaseUtils.getDatabaseBlackBox();
	    List<PredictedTicker> predictedTickers = predictedDB.search(new PredictedTicker());
		List<PredictedTicker> deleteList = predictedTickers.stream().filter(predictedTicker -> {
			Instant mDate = Instant.ofEpochMilli(predictedTicker.getMarketDate());
			return mDate.isBefore(Instant.now().minus(maxDays, ChronoUnit.DAYS));
		}).collect(Collectors.toList());
		if (!deleteList.isEmpty()) {
			log.info("Cleanup: Deleting " + deleteList.size() + " rows of predicted data");
			predictedDB.delete(deleteList);
			log.info("Cleanup: Deleted " + deleteList.size() + " rows of predicted data");
		} else {
			log.finer("Cleanup: No predicted data to delete");
		}
	}

	public void deleteLowVolumeTicker() {
		List<String> tickerList = DatabaseUtils.getTickerList();
		tickerList.parallelStream().forEach(s -> executor.submit(() -> {
			try {
				log.finer("Adding ticker " + s + " to volume analysis");
				deleteLowVolumeTicker(s);
			} catch (StockApplicationException | ConfigurationException | BlackBoxException e) {
				log.warning(e.getMessage());
			}
		}));
	}

	public void deleteLowVolumeTicker(String tickerName)
			throws StockApplicationException, ConfigurationException, BlackBoxException {
		BlackBox<DailyTicker> dailyTickerBlackBox = DatabaseUtils.getDatabaseBlackBox();
		List<DailyTicker> dailyTickerList = dailyTickerBlackBox.fetch(new DailyTicker(tickerName));
		long count = dailyTickerList.stream()
				.filter(dailyTicker -> dailyTicker.getVolume() == null || dailyTicker.getVolume() <= 1).count();

		log.finer("Checking low volume ticker " + tickerName + " " + count + " / " + dailyTickerList.size());
		if (dailyTickerList.size() > 10 && (count / dailyTickerList.size()) >= 0.5) {
			executor.submit(new StockTickerDeleter(tickerName));
		}
	}

	public void stop() {
		executor.shutdownNow();
	}
}
