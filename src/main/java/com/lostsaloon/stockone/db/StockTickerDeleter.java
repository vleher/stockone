package com.lostsaloon.stockone.db;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.data.AnalyzedData;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.data.PredictedTicker;
import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StockTickerDeleter implements Runnable {

	private static final Logger log = LogManager.getLogger();

	private final String ticker;

	public StockTickerDeleter(final String ticker) {
		this.ticker = ticker;
	}

	@Override
	public void run() {
		try {
			log.debug("Running StockTickerDeleter for {}", ticker);

			deleteAnalyzedData();
			deletePredictedTicker();
			deleteDailyTicker();
			deleteTickerList();

			log.info("Deleted ticker {} from the database", ticker);
		} catch (BlackBoxException | StockApplicationThrowable | ConfigurationException e) {
			log.warn(e.getMessage());
		}
	}

	private void deleteTickerList() throws StockApplicationThrowable, ConfigurationException, BlackBoxException {
		final BlackBox<TickerData> tickerListDB = DatabaseUtils.getDatabaseBlackBox();
		tickerListDB.delete(new TickerData(ticker));
		log.debug("Deleted tickerdata for {}", ticker);
	}

	void deleteDailyTicker() throws StockApplicationThrowable, ConfigurationException, BlackBoxException {
		final BlackBox<DailyTicker> dailyTickerBlackBox = DatabaseUtils.getDatabaseBlackBox();
		dailyTickerBlackBox.delete(new DailyTicker(ticker));
		log.debug("Deleted dailyticker for {}", ticker);
	}

	private void deletePredictedTicker() throws StockApplicationThrowable, ConfigurationException, BlackBoxException {
		final BlackBox<PredictedTicker> predictedTickerBlackBox =
				DatabaseUtils.getDatabaseBlackBox();
		final PredictedTicker predictedTicker = new PredictedTicker();
		predictedTicker.setTicker(ticker);
		predictedTickerBlackBox.delete(predictedTicker);
		log.debug("Deleted predicted ticker data for {}", ticker);
	}

	private void deleteAnalyzedData() throws StockApplicationThrowable, ConfigurationException, BlackBoxException {
		final BlackBox<AnalyzedData> analyzedDataBlackBox = DatabaseUtils.getDatabaseBlackBox();
		final AnalyzedData row = new AnalyzedData();
		row.setTicker(ticker);
		analyzedDataBlackBox.delete(row);
		log.debug("Deleted analyzed data for {}", ticker);
	}
}
