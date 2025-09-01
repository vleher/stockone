package com.lostsaloon.stockone.predicted;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.configuration2.ex.ConfigurationException;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;
import com.lostsaloon.stockone.utils.DatabaseUtils;

public abstract class AbstractStockPredictor implements Runnable {
	protected final String tickerName;
	protected final Long marketDate;

	protected AbstractStockPredictor(final String tickerName, final Long marketDate) {
		this.tickerName = tickerName;
		this.marketDate = marketDate;
	}

	protected List<DailyTicker> getPreviousDailyTickerData(final int days,
			final int daysAnalyzedForPrediction)
			throws BlackBoxException, StockApplicationThrowable, ConfigurationException {
		final List<DailyTicker> dailyTickerList = new ArrayList<>();
		// get the previous n days of daily ticker data
		for (int i = days; i <= (days + (daysAnalyzedForPrediction * 3)); i++) {
			final Optional<DailyTicker> dailyTickerData = getPreviousDailyTickerData(tickerName, marketDate, i);
			dailyTickerData.ifPresent(dailyTickerList::add);
			if (dailyTickerList.size() >= daysAnalyzedForPrediction) {
				break;
			}
		}
		// calculate metrics for the data
		return dailyTickerList.stream()
				.sorted(Comparator.comparing(DailyTicker::getMarketDate).reversed())
				.limit(daysAnalyzedForPrediction).collect(Collectors.toList());
	}

	protected Optional<DailyTicker> getPreviousDailyTickerData(final String tickerName,
			final Long marketDate, final int noOfDays)
			throws BlackBoxException, StockApplicationThrowable, ConfigurationException {
		final BlackBox<DailyTicker> dailyTickerBlackBox = DatabaseUtils.getDatabaseBlackBox();
		final Instant startDate = Instant.ofEpochMilli(marketDate).minus(noOfDays, ChronoUnit.DAYS);

		final DailyTicker row = new DailyTicker(tickerName, startDate.toEpochMilli());
		final List<DailyTicker> tickerList = dailyTickerBlackBox.fetch(row);
		if (tickerList.isEmpty() || (tickerList.get(0).getStartPrice() == null)) {
			return Optional.empty();
		}

		return Optional.ofNullable(tickerList.get(0));
	}

	protected boolean isBetween(final double value, final double v1, final double v2) {
		return (value > v1) && (value < v2);
	}

	protected boolean isNotBetween(final double value, final double v1, final double v2) {
		return !isBetween(value, v1, v2);
	}
}
