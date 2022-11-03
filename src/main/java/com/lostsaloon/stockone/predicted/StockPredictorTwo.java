package com.lostsaloon.stockone.predicted;

import java.time.Instant;
import java.util.List;
import java.util.logging.Logger;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.data.PredictedTicker;

import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.exception.StockApplicationException;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockConstants;

import org.apache.commons.configuration2.ex.ConfigurationException;

public class StockPredictorTwo extends StockPredictorOne implements Runnable {

	private static final Logger log = Logger.getLogger(StockPredictorTwo.class.getName());

	public StockPredictorTwo(final String tickerName, final Long marketDate) {
		super(tickerName, marketDate);
	}

	@Override
	public void run() {
		PredictedTicker predictedTicker = new PredictedTicker(tickerName, marketDate);
		double predictedChange = 1.0;
		try {
			final List<DailyTicker> dailyTickerDataOne = getDailyTickerData(1, 7);
			final TickerMetrics tickerMetrics = new TickerMetrics(tickerName, dailyTickerDataOne);
			List<DailyTicker> dailyTickerDataTwo = getDailyTickerData(1, 5);
			TickerMetrics tickerMetricsTwo = new TickerMetrics(tickerName,
					dailyTickerDataTwo);

			if ((tickerMetrics.getSimpleMovingAverage() > StockConstants.ENDPRICE_THRESHOLD)
					&& Double.isFinite(tickerMetrics.getRateOfChange())) {
				predictedChange *= 1 / (Math.abs(tickerMetrics.getSimpleMovingAverage() - tickerMetrics
						.getWeightedMovingAverage()) + Math.abs(0.9 - tickerMetrics.getRateOfChange()));
			}

			if ((tickerMetrics.getSimpleMovingAverage() > StockConstants.ENDPRICE_THRESHOLD)) {
				if (Double.isFinite(tickerMetrics.getEndPriceWeightedMomentum())) {
					if (tickerMetrics.getEndPriceMomentum() < 0.6) {
						predictedChange *= tickerMetrics.getEndPriceWeightedMomentum()
								+ tickerMetrics.getHighPriceWeightedMomentum()
						    + tickerMetrics
										.getLowPriceWeightedMomentum()
						    + tickerMetrics.getOpenPriceWeightedMomentum()
						    + tickerMetrics.getVolumeWeightedMomentum();
					}
				}
				if (Double.isFinite(tickerMetricsTwo.getRateOfChange())) {
					predictedChange *= 1 / (1 + tickerMetricsTwo.getRateOfChange());
				}
			}

			final BlackBox<TickerData> tickerDataBlackBox = DatabaseUtils.getDatabaseBlackBox();
			final List<TickerData> tickerData = tickerDataBlackBox.fetch(new TickerData(tickerName));

			if (!tickerData.isEmpty() && "Common Stock".equals(tickerData.get(0).getType())) {
				predictedChange *= 1.20;
			} else {
				predictedChange *= 0.5;
			}

			if (!Double.isFinite(predictedChange)) {
				predictedChange = 1.0;
			}
			if (tickerMetrics.getAverageVolume() < StockConstants.VOLUME_THRESHOLD)
				predictedChange = 1.0;

			final BlackBox<PredictedTicker> predictedTickerDB = DatabaseUtils.getDatabaseBlackBox();
			List<PredictedTicker> pTicker = predictedTickerDB.fetch(predictedTicker);
			if (!pTicker.isEmpty()) {
				predictedTicker = pTicker.get(0);
			}
			predictedTicker.setPredictedTwoEndPriceChange(predictedChange);
			predictedTickerDB.update(predictedTicker);
			log.fine("Predicted Two data for " + tickerName + " on " + Instant.ofEpochMilli(marketDate) + " "
					+ predictedChange);
		} catch (StockApplicationException | ConfigurationException | BlackBoxException e) {
			log.warning(e.getMessage());
		}
	}
}
