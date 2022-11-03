package com.lostsaloon.stockone.daily;

import java.util.List;

import com.lostsaloon.stockone.data.DailyTicker;

public interface DailyDataProvider {

	List<DailyTicker> fetchDailyTickerData(String tickerName);
}
