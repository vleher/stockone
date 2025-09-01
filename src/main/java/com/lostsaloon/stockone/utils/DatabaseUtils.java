/*
 * Copyright 2021 viswadas leher <vleher@gmail.com>.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 *
 */
package com.lostsaloon.stockone.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.dydabo.blackbox.BlackBoxable;
import com.dydabo.blackbox.redis.RedisBlackBox;
import com.dydabo.blackbox.redis.db.RedisConnectionManager;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;
import org.apache.commons.configuration2.XMLConfiguration;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Database Utility Methods
 *
 * author: viswadas leher
 */
public class DatabaseUtils {

	private static final Database defaultDatabase = Database.REDIS;
	private static final Logger log = LogManager.getLogger();
	private static final Object lockObject = new Object();

	private static final Map<String, DailyTicker> tickerData = new ConcurrentHashMap<>();
	private static final List<String> tickerList = new ArrayList<>();
	private static Set<Pair<String, String>> pairs = Collections.emptySet();

	public static Set<Pair<String, String>> getLeftInPair(final String ticker) {
		return getPairs().stream().filter(pair -> pair.getLeft().equals(ticker))
				.collect(Collectors.toSet());
	}

	public static Set<Pair<String, String>> getPairs() {
		if ((pairs == null) || pairs.isEmpty()) {
			synchronized (lockObject) {
				if ((pairs == null) || pairs.isEmpty()) {
					pairs = new HashSet<>();
					final List<String> currentList = getTickerList();
					currentList.forEach(
							s -> currentList.forEach(t -> pairs.add(new ImmutablePair<>(s, t))));
				}
			}
		}
		return new HashSet<>(pairs);
	}

	public static List<String> getTickerList() {
		return getTickerList(false);
	}

	public static List<String> getTickerList(final boolean clear) {
		if (clear) {
			synchronized (lockObject) {
				tickerList.clear();
			}
		}

		if (tickerList.isEmpty()) {
			synchronized (lockObject) {
				if (tickerList.isEmpty()) {
					try {
						final List<TickerData> listOfStocks = DatabaseUtils
								.<TickerData>getDatabaseBlackBox().search(new TickerData());
						final Set<String> tickerSet = listOfStocks.stream().map(TickerData::getSymbol)
								.filter(s -> (!s.contains("=") && !s.contains("-")
										&& !s.contains(".") && !s.contains("+")
										&& !s.contains("^")))
								.collect(Collectors.toSet());
						tickerList.addAll(tickerSet);
						log.info("Fetched ticker list : {}", tickerList.size());
					} catch (BlackBoxException | StockApplicationThrowable
							| ConfigurationException e) {
						log.warn(e.getMessage());
					}
				}
			}
			Collections.shuffle(tickerList);
		}
		// Return a new/copy of the list
		return new ArrayList<>(tickerList);
	}

	public static <T extends BlackBoxable> BlackBox<T> getDatabaseBlackBox()
			throws StockApplicationThrowable, ConfigurationException {
		return getDatabaseBlackBox(StockUtils.getAppConfiguration());
	}

	public static <T extends BlackBoxable> BlackBox<T> getDatabaseBlackBox(
			final XMLConfiguration configuration) throws StockApplicationThrowable {
		return getDatabaseBlackBox(configuration, defaultDatabase);
	}

	public static <T extends BlackBoxable> BlackBox<T> getDatabaseBlackBox(
			final XMLConfiguration configuration, final Database currentDatabase)
			throws StockApplicationThrowable {
		Objects.requireNonNull(currentDatabase);

		if (Database.REDIS.equals(currentDatabase)) {
			final RedisConnectionManager connectionManager = new RedisConnectionManager(
					configuration.getString("redis.host"), configuration.getInt("redis.port"),
					configuration.getInt("redis.database"));
			return new RedisBlackBox<>(connectionManager);
		}

		throw new StockApplicationThrowable("No Database configured");
	}

	public static Set<Pair<String, String>> getRightInPair(final String ticker) {
		final List<String> currentList = getTickerList();
		final HashSet<Pair<String, String>> rightInPair = new HashSet<>();
		currentList.forEach(s -> currentList.forEach(t -> {
			if (ticker.equals(t)) {
				rightInPair.add(new ImmutablePair<>(s, t));
			}
		}));

		return rightInPair;
	}

	public static Map<String, DailyTicker> getTickerData() {
		return tickerData;
	}

	public enum Database {
		HBASE, CASSANDRA, MONGODB, REDIS
	}
}
