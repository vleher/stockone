package com.lostsaloon.stockone.db;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.exception.StockApplicationException;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockUtils;
import org.apache.commons.configuration2.ex.ConfigurationException;

public class DailyTickerUtils {

	private static final Logger log = Logger.getLogger(DailyTickerUtils.class.getName());

	public Optional<DailyTicker> getPreviousDailyTicker(DailyTicker dailyTicker, int days)
			throws StockApplicationException, ConfigurationException, BlackBoxException {
		BlackBox<DailyTicker> dailyTickerDB = DatabaseUtils.getDatabaseBlackBox();
		Instant marketDate = Instant.ofEpochMilli(dailyTicker.getMarketDate());

		for (int i = days; i < days + 10; i++) {
			Long prevDate = marketDate.minus(i, ChronoUnit.DAYS).toEpochMilli();
			List<DailyTicker> tickers = dailyTickerDB.fetch(new DailyTicker(dailyTicker.getSymbol(), prevDate));
			if (!tickers.isEmpty() && tickers.get(0).getStartPrice() != null) {
				return Optional.of(tickers.get(0));
			}
		}
		log.fine("No previous data found for " + dailyTicker.getSymbol() + " for " + days);
		return Optional.empty();
	}

	public Optional<DailyTicker> getFutureDailyTicker(DailyTicker dailyTicker, int days, boolean isHigh)
			throws StockApplicationException, ConfigurationException, BlackBoxException {
		BlackBox<DailyTicker> dailyTickerBlackBox = DatabaseUtils.getDatabaseBlackBox();
		Instant marketDate = Instant.ofEpochMilli(dailyTicker.getMarketDate());
		int noOfDays = Math.toIntExact(marketDate.until(StockUtils.getInstantAtTimeUTC(Instant.now(), StockUtils.END_OF_MARKET), ChronoUnit.DAYS));

		Optional<DailyTicker> result = Optional.empty();
		for (int i = days; i < noOfDays; i++) {
			long nextDate = marketDate.plus(i, ChronoUnit.DAYS).toEpochMilli();
			List<DailyTicker> dailyTickers = dailyTickerBlackBox.fetch(new DailyTicker(dailyTicker.getSymbol(), nextDate));
			if (!dailyTickers.isEmpty()) {
				DailyTicker dt = dailyTickers.get(0);
				if (result.isEmpty()) {
					if (dt.getEndPrice() != null) {
						log.finer("setting best end price:" + dt);
						result = Optional.of(dt);
					}
				} else if (isHigh && dt.getEndPrice() != null && dt.getEndPrice() > result.get().getEndPrice()) {
					log.finer("Updating high " + dt);
					result = Optional.of(dt);
				} else if (!isHigh && dt.getEndPrice() != null && dt.getEndPrice() < result.get().getEndPrice()) {
					log.finer("Updating low " + dt);
					result = Optional.of(dt);
				}
			}
		}
		return result;
	}

}
