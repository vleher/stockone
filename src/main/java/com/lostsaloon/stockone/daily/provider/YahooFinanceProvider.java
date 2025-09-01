package com.lostsaloon.stockone.daily.provider;

import static com.lostsaloon.stockone.StockApplication.getEventHandler;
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
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.lostsaloon.stockone.daily.DailyDataProvider;
import com.lostsaloon.stockone.daily.provider.yahoo.Quote;
import com.lostsaloon.stockone.daily.provider.yahoo.YahooChartMessage;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.event.Events;
import com.lostsaloon.stockone.utils.StockUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class YahooFinanceProvider implements DailyDataProvider {

	private static final Logger logger = LogManager.getLogger();

	@Override
	public List<DailyTicker> fetchDailyTickerData(String tickerName) {
		final String range = "6mo";
		final String interval = "1d";
		// URL : https://query1.finance.yahoo.com/v7/finance/chart/TSLA?interval=1d&range=1mo
		URI uri = URI.create(String.format(
				"https://query1.finance.yahoo.com/v7/finance/chart/%s?interval=%s&range=%s",
				URLEncoder.encode(tickerName, StandardCharsets.UTF_8), interval, range));
		HttpRequest httpRequest =
				HttpRequest.newBuilder().uri(uri).timeout(Duration.ofSeconds(5)).GET().build();

		String body = null;

		// transform data
		try {
			logger.debug("Query: {}", uri);
			HttpClient httpClient = HttpClient.newHttpClient();
			HttpResponse<String> httpResponse =
					httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
			body = httpResponse.body();
			if (StringUtils.isBlank(body)) {
				logger.warn("Fetched {} ticker. Body is empty.", tickerName);
				return Collections.emptyList();
			}

			YahooChartMessage chartMessage = new Gson().fromJson(body, YahooChartMessage.class);
			List<DailyTicker> dailyTickers = new ArrayList<>();

			if (chartMessage.getChart().getError() != null) {
				logger.warn("{} ticker has an error: {}", tickerName,
					chartMessage.getChart().getError().getDescription());
				String description = chartMessage.getChart().getError().getDescription();
				if (description.contains("No data found")) {
					logger.debug("{} ticker is not found. Remove this?", tickerName );
					getEventHandler().fireEvent(Events.TICKER_NOT_PRESENT, tickerName,
							Instant.now().toEpochMilli());
				} else {
					getEventHandler().fireEvent(Events.DAILY_FETCH_FAILED, tickerName,
							Instant.now().toEpochMilli());
				}
				return Collections.emptyList();
			}
			chartMessage.getChart().getResult().forEach(result -> {
				List<Quote> quoteList = result.getIndicators().getQuote();
				if (quoteList.size() <= 0) {
					logger.warn("{} ticker quote list is empty", tickerName);
					getEventHandler().fireEvent(Events.TICKER_NOT_PRESENT, tickerName,
							Instant.now().toEpochMilli());
					return;
				}

 				Quote quote = quoteList.get(0);
				List<Integer> resultTimestamp = result.getTimestamp();
				if (quote == null || resultTimestamp == null) {
					logger.warn("{} ticker quote or timestamp is empty", tickerName);
					getEventHandler().fireEvent(Events.TICKER_NOT_PRESENT, tickerName,
							Instant.now().toEpochMilli());
					return;
				}
				int size = resultTimestamp.size();
				for (int i = 0; i < size; i++) {
					DailyTicker dt = new DailyTicker(tickerName);
					Integer timestamp = resultTimestamp.get(i);
					dt.setMarketDate(
							StockUtils.getInstantAtTimeUTC(Instant.ofEpochSecond(timestamp),
									StockUtils.END_OF_MARKET).toEpochMilli());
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
			logger.debug("Loaded tickers: {}", dailyTickers);
			return dailyTickers;
		} catch (InterruptedException | IOException | JsonSyntaxException e) {
			logger.warn("Error while fetching stock data for {} : {} : {} : {}", tickerName, uri,
						e.getMessage(), body);
			logger.debug("Fetching error for ticker {}", tickerName, e);
			getEventHandler().fireEvent(Events.DAILY_FETCH_FAILED, tickerName,
					Instant.now().toEpochMilli());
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
