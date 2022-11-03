package com.lostsaloon.stockone.daily.provider;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import com.lostsaloon.stockone.daily.DailyDataProvider;
import com.lostsaloon.stockone.data.DailyTicker;

public class AmeriTradeProvider implements DailyDataProvider {

	private static final Logger log = Logger.getLogger(AmeriTradeProvider.class.getName());

	@Override
	public List<DailyTicker> fetchDailyTickerData(String tickerName) {
		log.entering(getClass().getName(), "fetchDailyTickerData");
		List<DailyTicker> result = new ArrayList<>();
		return result;
	}
}
