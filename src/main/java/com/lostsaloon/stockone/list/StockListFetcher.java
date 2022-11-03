package com.lostsaloon.stockone.list;

import java.io.IOException;
import java.io.StringReader;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import com.dydabo.blackbox.BlackBoxException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.exception.StockApplicationException;
import com.lostsaloon.stockone.list.provider.FinnHub;
import com.lostsaloon.stockone.list.provider.impl.FinnHubImpl;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockUtils;
import org.apache.commons.configuration2.ex.ConfigurationException;

public class StockListFetcher implements Runnable {

	private static final Logger log = Logger.getLogger(StockListFetcher.class.getName());

	private final ScheduledExecutorService executor;

	public StockListFetcher() {
		executor = Executors.newSingleThreadScheduledExecutor();
	}

	public void start() {
		log.info("Starting stock list fetcher");

		int delay = 240;
		if (DatabaseUtils.getTickerList().isEmpty()) {
			delay = 0;
		}

		executor.scheduleAtFixedRate(() -> {
			try {
				boolean status = fetchAndStoreStockList("US", "");
				if (status) {
					log.info("Successfully fetched and updated the stock ticker list");
				} else {
					log.warning("Failed to fetch the stock ticker list");
				}
			} catch (ConfigurationException | StockApplicationException | BlackBoxException | IOException e) {
				log.warning("Error updating stock ticker list: " + e);
			}
		}, delay, 240, TimeUnit.HOURS);

	}

	public boolean fetchAndStoreStockList(String exchange, String mic) throws ConfigurationException, StockApplicationException, BlackBoxException, IOException {
		log.finest("fetch and store stock list");
		FinnHub finnHub = new FinnHubImpl(StockUtils.getAppConfiguration().getString("finnhub.auth"));
		String symbolListString = finnHub.getStockSymbolList(exchange, mic);
		JsonReader symbolReader = new JsonReader(new StringReader(symbolListString));

		Gson gson = new GsonBuilder().create();
		boolean update = true;
		int numberOfTickers = 0;

		symbolReader.beginArray();
		while (symbolReader.hasNext()) {
			try {
				TickerData tickerData = gson.fromJson(symbolReader, TickerData.class);
				update &= DatabaseUtils.<TickerData>getDatabaseBlackBox().update(tickerData);
				numberOfTickers++;
			} catch (IllegalArgumentException e) {
				log.warning(e.getMessage());
			}
		}
		symbolReader.endArray();

		log.info("Fetched a list of " + numberOfTickers + " tickers for " + exchange + " and mic " + mic);
		return update;
	}

	@Override
	public void run() {
		executor.submit(() -> {
			try {
				return fetchAndStoreStockList("US", "");
			} catch (StockApplicationException e) {
				log.warning(e.getMessage());
			}
			return null;
		});
	}

	public void stop() {
		executor.shutdownNow();
	}
}
