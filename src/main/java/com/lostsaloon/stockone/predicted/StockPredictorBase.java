package com.lostsaloon.stockone.predicted;

import java.util.List;

import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.data.PredictedTicker;
import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockConstants;

public class StockPredictorBase extends AbstractStockPredictor {
	private static final Logger log = LogManager.getLogger();

	public StockPredictorBase(final String tickerName, final Long marketDate) {
		super(tickerName, marketDate);
	}

	@Override
	public void run() {
		PredictedTicker predictedTicker = new PredictedTicker(tickerName, marketDate, PredictionName.BASE);
		double predictedChange = 1.0;
		try {
			final BlackBox<TickerData> tickerDataBlackBox = DatabaseUtils.getDatabaseBlackBox();
			final List<TickerData> tickerData = tickerDataBlackBox.fetch(new TickerData(tickerName));

			if (!tickerData.isEmpty()
					&& StockConstants.COMMON_STOCK.equals(tickerData.get(0).getType())) {
				predictedChange *= 1.20;
			} else {
				predictedChange *= 0.5;
			}

			if (!Double.isFinite(predictedChange)) {
				predictedChange = 1.0;
			}

			final BlackBox<PredictedTicker> predictedTickerDB = DatabaseUtils.getDatabaseBlackBox();
			final List<PredictedTicker> pTicker = predictedTickerDB.fetch(predictedTicker);

			if (!pTicker.isEmpty()) {
				predictedTicker = pTicker.get(0);
			}

			predictedTicker.setPredictedEndPriceChange(predictedChange);
			predictedTickerDB.update(predictedTicker);
		} catch (StockApplicationThrowable | ConfigurationException | BlackBoxException e) {
			log.warn(e.getMessage());
		}
	}
}
