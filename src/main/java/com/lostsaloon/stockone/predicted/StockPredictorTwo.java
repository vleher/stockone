package com.lostsaloon.stockone.predicted;

import java.util.List;

import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.data.PredictedTicker;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;
import com.lostsaloon.stockone.utils.DatabaseUtils;

public class StockPredictorTwo extends AbstractStockPredictor {

	private static final Logger log = LogManager.getLogger();

	public StockPredictorTwo(final String tickerName, final Long marketDate) {
		super(tickerName, marketDate);
	}

	@Override
	public void run() {
		PredictedTicker predictedTicker = new PredictedTicker(tickerName, marketDate, PredictionName.TWO);
		double predictedChange = 1.0;
		try {
			final TickerMetrics tmFive = new TickerMetrics(tickerName,
					getPreviousDailyTickerData(1, 5));
			final TickerMetrics tmTen = new TickerMetrics(tickerName,
					getPreviousDailyTickerData(1, 10));
			final TickerMetrics tmFifty = new TickerMetrics(tickerName,
					getPreviousDailyTickerData(1, 50));
			final TickerMetrics tmHundred = new TickerMetrics(tickerName,
					getPreviousDailyTickerData(1, 100));

			if (tmFive.getLowPrice(1) > tmHundred.getSimpleMovingAverage()) {
				predictedChange = predictedChange * 1.2;
			}

			if (tmTen.getAdaptiveEMA() / tmFifty.getAdaptiveEMA() > 1.0) {
				predictedChange = predictedChange * 1.2;
			}

			if (tmFive.getAdaptiveEMA() / tmTen.getAdaptiveEMA() > 1.0) {
				predictedChange = predictedChange * 1.2;
			}

			if (!Double.isFinite(predictedChange)) {
				predictedChange = 1.0;
			}

			final BlackBox<PredictedTicker> predictedTickerDB = DatabaseUtils.getDatabaseBlackBox();
			final List<PredictedTicker> pTicker = predictedTickerDB.fetch(predictedTicker);

			if (!pTicker.isEmpty()) {
				predictedTicker = pTicker.get(0);
			}
			log.debug("{} Prediction:{}", tickerName, predictedChange);
			predictedTicker.setPredictedEndPriceChange(predictedChange);
			predictedTickerDB.update(predictedTicker);
		} catch (StockApplicationThrowable | ConfigurationException | BlackBoxException e) {
			log.warn(e.getMessage());
		}
	}
}
