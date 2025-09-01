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
import com.lostsaloon.stockone.utils.StockConstants;


public class StockPredictorOne extends AbstractStockPredictor {

	private static final Logger log = LogManager.getLogger();


	public StockPredictorOne(final String tickerName, final Long marketDate) {
		super(tickerName, marketDate);
	}

	@Override
	public void run() {
		PredictedTicker predictedTicker = new PredictedTicker(tickerName, marketDate, PredictionName.ONE);
		double predictedChange = 1.0;

		try {
			final TickerMetrics tmThreeSeven =
				new TickerMetrics(tickerName, getPreviousDailyTickerData(3, 7));
			final TickerMetrics tmFiveSeven =
				new TickerMetrics(tickerName, getPreviousDailyTickerData(5, 7));

			final double diffThreeSeven =
				tmThreeSeven.getBandWidth() / tmThreeSeven.getSimpleMovingAverage();
			final double diffFiveSeven =
				tmFiveSeven.getBandWidth() / tmFiveSeven.getSimpleMovingAverage();

			if (isBetween(tmThreeSeven.getRateOfChange(), -0.05, 0.05)) {
				predictedChange *= 1.5;
			}

			if (isBetween(diffThreeSeven, -1, 1)) {
				predictedChange *= 1 + Math.abs(diffThreeSeven);
			}
			if (isBetween(diffFiveSeven, -1, 1)) {
				predictedChange *= 1 + Math.abs(diffFiveSeven);
			}

			if (tmThreeSeven.getNoOfBottoms() == 2 || tmThreeSeven.getNoOfBottoms() == 1) {
				predictedChange *= 1.5;
			}
			if (tmFiveSeven.getNoOfBottoms() == 2 || tmFiveSeven.getNoOfBottoms() == 1) {
				predictedChange *= 1.5;
			}

			if (tmThreeSeven.getSimpleMovingAverage() < StockConstants.ENDPRICE_THRESHOLD) {
				predictedChange *= 0.05;
			}
			if (tmThreeSeven.getAverageVolume() < StockConstants.VOLUME_THRESHOLD) {
				predictedChange *= 0.05;
			}

			final BlackBox<PredictedTicker> predictedTickerDB = DatabaseUtils.getDatabaseBlackBox();
			List<PredictedTicker> pTicker = predictedTickerDB.fetch(predictedTicker);
			if (!pTicker.isEmpty()) {
				predictedTicker = pTicker.get(0);
			}
			predictedTicker.setPredictedEndPriceChange(predictedChange);
			predictedTickerDB.update(predictedTicker);
			// Instant today = StockUtils.getInstantAtTimeUTC(Instant.now(), StockUtils.END_OF_MARKET);
			// if (today.toEpochMilli() > marketDate
			// 		&& isNotBetween(prevPredicted - predictedChange, -0.00001, 0.00001)) {
			// 	log.debug("Predicted One data for {} on {} change:{} -> {}", tickerName,
			// 			Instant.ofEpochMilli(marketDate), prevPredicted, predictedChange);
			// }
		} catch (StockApplicationThrowable | ConfigurationException | BlackBoxException e) {
			log.warn(e.getMessage());
		}
	}

}
