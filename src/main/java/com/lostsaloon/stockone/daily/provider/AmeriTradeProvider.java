package com.lostsaloon.stockone.daily.provider;

import java.util.ArrayList;
import java.util.List;
import com.lostsaloon.stockone.daily.DailyDataProvider;
import com.lostsaloon.stockone.data.DailyTicker;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AmeriTradeProvider implements DailyDataProvider {

	private static final Logger log = LogManager.getLogger();

	@Override
	public List<DailyTicker> fetchDailyTickerData(String tickerName) {
		List<DailyTicker> result = new ArrayList<>();
		return result;
	}
}
