/*
 * Copyright 2020 viswadas leher <vleher@gmail.com>.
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

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Optional;
import org.apache.commons.configuration2.XMLConfiguration;
import org.apache.commons.configuration2.builder.fluent.Configurations;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;

public class StockUtils {

	public static final String END_OF_MARKET = "21:00:00"; // in UTC
	public static final String KEY_SEPARATOR = ":";
	public static final String MIDNIGHT = "23:59:59"; // in UTC
	public static final String START_OF_MARKET = "14:00:00"; // in UTC

	private static final String PAIR_REGEX = "[(),]";

	private static XMLConfiguration configuration;

	private StockUtils() {}

	public static synchronized XMLConfiguration getAppConfiguration() {
		if (configuration == null) {
			try {
				configuration = new Configurations().xml("configuration.xml");
			} catch (final ConfigurationException e) {
				e.printStackTrace();
			}
		}
		return configuration;
	}

	public static Instant getInstantAtTimeUTC(final Instant instant, final String timeString) {
		if (StringUtils.isBlank(timeString)) {
			return instant;
		}

		final LocalDate localDate = LocalDate.ofInstant(instant, ZoneOffset.UTC);
		return getInstantAtTimeUTC(localDate, timeString);
	}

	public static Instant getInstantAtTimeUTC(final LocalDate localDate, final String timeString) {
		final String[] t = timeString.concat(":00:00:00").split(":");
		return localDate
				.atTime(Integer.parseInt(t[0]), Integer.parseInt(t[1]), Integer.parseInt(t[2]))
				.toInstant(ZoneOffset.UTC);
	}

	public static Pair<String, String> getPairFromString(final String pairString) {
		final Optional<String> leftTicker =
				Arrays.stream(pairString.split(PAIR_REGEX)).skip(1).findFirst();
		final Optional<String> rightTicker =
				Arrays.stream(pairString.split(PAIR_REGEX)).skip(2).findFirst();

		return new ImmutablePair<>(leftTicker.orElse(""), rightTicker.orElse(""));
	}

	public static boolean isDateToday(final Long marketDate) {
		final LocalDate now = LocalDate.now();
		final LocalDate ofInstant =
				LocalDate.ofInstant(Instant.ofEpochMilli(marketDate), ZoneOffset.UTC);
		return (now.equals(ofInstant));
	}

}
