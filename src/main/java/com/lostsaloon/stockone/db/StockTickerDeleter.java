package com.lostsaloon.stockone.db;

import java.util.logging.Logger;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.data.AnalyzedData;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.data.PredictedTicker;
import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.exception.StockApplicationException;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import org.apache.commons.configuration2.ex.ConfigurationException;

public class StockTickerDeleter implements Runnable {

	private static final Logger log = Logger.getLogger(StockTickerDeleter.class.getName());

	private final String ticker;

	public StockTickerDeleter(String ticker) {
		this.ticker = ticker;
	}

	@Override
	public void run() {
		try {
			BlackBox<TickerData> tickerListDB = DatabaseUtils.getDatabaseBlackBox();
			tickerListDB.delete(new TickerData(ticker));

			BlackBox<DailyTicker> dailyTickerBlackBox = DatabaseUtils.getDatabaseBlackBox();
			dailyTickerBlackBox.delete(new DailyTicker(ticker));

			BlackBox<AnalyzedData> analyzedDataBlackBox = DatabaseUtils.getDatabaseBlackBox();
			AnalyzedData row = new AnalyzedData();
			row.setTicker(ticker);
			analyzedDataBlackBox.delete(row);

			BlackBox<PredictedTicker> predictedTickerBlackBox = DatabaseUtils.getDatabaseBlackBox();
			PredictedTicker predictedTicker = new PredictedTicker();
			predictedTicker.setTicker(ticker);
			predictedTickerBlackBox.delete(predictedTicker);
			log.info("Deleted ticker " + ticker + " from database");
		} catch (BlackBoxException | StockApplicationException | ConfigurationException e) {
			log.warning(e.getMessage());
		}
	}
}
