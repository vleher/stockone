package com.lostsaloon.stockone.daily.provider;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.lostsaloon.stockone.StockApplication;
import com.lostsaloon.stockone.daily.DailyDataProvider;
import com.lostsaloon.stockone.daily.provider.yahoo.Quote;
import com.lostsaloon.stockone.daily.provider.yahoo.YahooChartMessage;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.event.Events;
import com.lostsaloon.stockone.utils.StockUtils;
import org.apache.commons.lang3.StringUtils;

public class YahooFinanceProvider implements DailyDataProvider {

	private static final Logger logger = Logger.getLogger(YahooFinanceProvider.class.getName());

	@Override
	public List<DailyTicker> fetchDailyTickerData(String tickerName) {
		logger.entering(getClass().getName(), "fetchTickerDataFromProvider");
		final String range = "1mo";
		final String interval = "1d";
		// URL : https://query1.finance.yahoo.com/v7/finance/chart/TSLA?interval=1d&range=1mo
		URI uri = URI.create(
				String.format("https://query1.finance.yahoo.com/v7/finance/chart/%s?interval=%s&range=%s", URLEncoder.encode(tickerName, StandardCharsets.UTF_8),
						interval, range));
		HttpRequest httpRequest = HttpRequest.newBuilder().uri(uri).timeout(Duration.ofSeconds(5)).GET().build();

		// transform data
		try {
			logger.finer("Query:" + uri);
			HttpClient httpClient = HttpClient.newHttpClient();
			HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
			logger.finest("Response:" + httpResponse);
			String body = httpResponse.body();
			logger.finest("Response Body: " + body);
			if (StringUtils.isBlank(body)) {
				logger.warning("Fetched " + tickerName + " ticker. Body is empty.");
				return Collections.emptyList();
			}

			YahooChartMessage chartMessage = new Gson().fromJson(body, YahooChartMessage.class);
			List<DailyTicker> dailyTickers = new ArrayList<>();
			logger.finer("Chart : " + chartMessage);
			if (chartMessage.getChart().getError() != null) {
				logger.warning(tickerName + " ticker has an error:" + chartMessage.getChart().getError());
				StockApplication.getEventHandler().fireEvent(Events.TICKER_NOT_PRESENT, tickerName, Instant.now().toEpochMilli());
				return Collections.emptyList();
			}
			chartMessage.getChart().getResult().forEach(result -> {
				List<Quote> quoteList = result.getIndicators().getQuote();
				if (quoteList.size() <= 0) {
					logger.warning(tickerName + " ticker quote list is empty");
					StockApplication.getEventHandler().fireEvent(Events.TICKER_NOT_PRESENT, tickerName, Instant.now().toEpochMilli());
					return;
				}

				Quote quote = quoteList.get(0);
				List<Integer> resultTimestamp = result.getTimestamp();
				if (quote == null || resultTimestamp == null) {
					logger.warning(tickerName + " ticker quote or timestamp is empty");
					StockApplication.getEventHandler().fireEvent(Events.TICKER_NOT_PRESENT, tickerName, Instant.now().toEpochMilli());
					return;
				}
				int size = resultTimestamp.size();
				for (int i = 0; i < size; i++) {
					DailyTicker dt = new DailyTicker(tickerName);
					Integer timestamp = resultTimestamp.get(i);
					dt.setMarketDate(StockUtils.getInstantAtTimeUTC(Instant.ofEpochSecond(timestamp), StockUtils.END_OF_MARKET).toEpochMilli());
					dt.setFetchTime(Instant.now().toEpochMilli());
					dt.setStartPrice(quote.getOpen().get(i));
					dt.setEndPrice(quote.getClose().get(i));
					dt.setHighPrice(quote.getHigh().get(i));
					dt.setLowPrice(quote.getLow().get(i));
					dt.setVolume(quote.getVolume().get(i));
					if (validateTickerData(dt)) {
						dailyTickers.add(dt);
					}
				}
			});
			logger.finest("Loaded tickers: " + dailyTickers);
			return dailyTickers;
		} catch (InterruptedException | IOException | JsonSyntaxException e) {
			logger.warning("Error while fetching stock data for " + tickerName + " :" + uri + "  :" + e.getMessage());
			logger.log(Level.FINE, "Fetching error for ticker " + tickerName, e);
			StockApplication.getEventHandler().fireEvent(Events.DAILY_FETCH_FAILED, tickerName, Instant.now().toEpochMilli());
		}

		return Collections.emptyList();
	}

	private boolean validateTickerData(DailyTicker dailyTicker) {

		if (dailyTicker.getStartPrice() == null) {
			return false;
		}
		if (dailyTicker.getEndPrice() == null) {
			return false;
		}
		if (dailyTicker.getHighPrice() == null) {
			return false;
		}
		return dailyTicker.getLowPrice() != null;
	}
}
