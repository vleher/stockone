package com.lostsaloon.stockone.predicted;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.data.PredictedTicker;
import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.exception.StockApplicationException;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockConstants;

import org.apache.commons.configuration2.ex.ConfigurationException;

public class StockPredictorOne implements Runnable {

	private static final Logger log = Logger.getLogger(StockPredictorOne.class.getName());

	protected final String tickerName;
	protected final Long marketDate;

	public StockPredictorOne(final String tickerName, final Long marketDate) {
		this.tickerName = tickerName;
		this.marketDate = marketDate;
	}

	@Override
	public void run() {
		PredictedTicker predictedTicker = new PredictedTicker(tickerName, marketDate);
		double predictedChange = 1.0;
		try {
			final List<DailyTicker> dailyTickerData = getDailyTickerData(1, 7);
			final TickerMetrics tickerMetrics = new TickerMetrics(tickerName, dailyTickerData);

			if ((tickerMetrics.getSimpleMovingAverage() > StockConstants.ENDPRICE_THRESHOLD)
					&& Double.isFinite(tickerMetrics.getRateOfChange())) {
			    predictedChange *= 1 / Math.abs(tickerMetrics.getSimpleMovingAverage() - tickerMetrics
							    .getWeightedMovingAverage());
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
			predictedTicker.setPredictedOneEndPriceChange(predictedChange);
			predictedTickerDB.update(predictedTicker);
			log.fine("Predicted One data for " + tickerName + " on " + Instant.ofEpochMilli(marketDate) + " "
					+ predictedChange);
		} catch (StockApplicationException | ConfigurationException | BlackBoxException e) {
			log.warning(e.getMessage());
		}
	}

	protected List<DailyTicker> getDailyTickerData(final int days, final int daysAnalyzedForPrediction)
			throws BlackBoxException, StockApplicationException, ConfigurationException {
		final List<DailyTicker> dailyTickerList = new ArrayList<>();
		// get the previous n days of daily ticker data
		for (int i = days; i <= (days + (daysAnalyzedForPrediction * 3)); i++) {
			final Optional<DailyTicker> dailyTickerData = getDailyTickerData(tickerName, marketDate, i);
			dailyTickerData.ifPresent(dailyTickerList::add);
			if (dailyTickerList.size() >= daysAnalyzedForPrediction) {
				break;
			}
		}
		// calculate metrics for the data
		return dailyTickerList.stream().sorted(Comparator.comparing(DailyTicker::getMarketDate))
				.limit(daysAnalyzedForPrediction).collect(Collectors.toList());
	}

	protected Optional<DailyTicker> getDailyTickerData(final String tickerName, final Long marketDate,
			final int noOfDays) throws BlackBoxException, StockApplicationException, ConfigurationException {
		final BlackBox<DailyTicker> dailyTickerBlackBox = DatabaseUtils.getDatabaseBlackBox();
		final Instant startDate = Instant.ofEpochMilli(marketDate).minus(noOfDays, ChronoUnit.DAYS);

		final DailyTicker row = new DailyTicker(tickerName, startDate.toEpochMilli());
		final List<DailyTicker> tickerList = dailyTickerBlackBox.fetch(row);
		if (tickerList.isEmpty() || (tickerList.get(0).getStartPrice() == null)) {
			return Optional.empty();
		}
		log.fine(tickerName + " " + Instant.ofEpochMilli(marketDate).toString() + " " + noOfDays + " " + tickerList);
		return Optional.ofNullable(tickerList.get(0));
	}

	protected boolean isBetween(final double openPriceMomentum, final double v, final double v2) {
		return (openPriceMomentum > v) && (openPriceMomentum < v2);
	}
}
