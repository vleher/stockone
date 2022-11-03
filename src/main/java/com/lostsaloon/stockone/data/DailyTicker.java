/*
 *  Copyright 2020 viswadas leher <vleher@gmail.com>.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 *
 */
package com.lostsaloon.stockone.data;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.dydabo.blackbox.BlackBoxable;

public class DailyTicker implements BlackBoxable {

	private Long marketDate;
	private Long fetchTime;
	private String symbol;
	private Double startPrice;
	private Double endPrice;
	private Double highPrice;
	private Double lowPrice;
	private Long volume;
	private Double exDividend;

	public DailyTicker(String symbol, Long marketDate) {
		this.marketDate = Objects.requireNonNull(marketDate);
		this.symbol = Objects.requireNonNull(symbol);
	}

	public DailyTicker(String symbol) {
		this.symbol = Objects.requireNonNull(symbol);
	}

	public DailyTicker() {
	}

	@Override
	public List<Optional<Object>> getBBRowKeys() {
		return Arrays.asList(Optional.ofNullable(getSymbol()), Optional.ofNullable(getMarketDate()));
	}

	public String getSymbol() {
		return symbol;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public Long getMarketDate() {
		return marketDate;
	}

	public void setMarketDate(Long marketDate) {
		this.marketDate = marketDate;
	}

	public Double getEndPrice() {
		return endPrice;
	}

	public void setEndPrice(Double endPrice) {
		this.endPrice = endPrice;
	}

	public Double getExDividend() {
		return exDividend;
	}

	public void setExDividend(Double exDividend) {
		this.exDividend = exDividend;
	}

	public Double getHighPrice() {
		return highPrice;
	}

	public void setHighPrice(Double highPrice) {
		this.highPrice = highPrice;
	}

	public Double getLowPrice() {
		return lowPrice;
	}

	public void setLowPrice(Double lowPrice) {
		this.lowPrice = lowPrice;
	}

	public Double getStartPrice() {
		return startPrice;
	}

	public void setStartPrice(Double startPrice) {
		this.startPrice = startPrice;
	}

	public Long getVolume() {
		return volume;
	}

	public void setVolume(Long volume) {
		this.volume = volume;
	}

	public Long getFetchTime() {
		return fetchTime;
	}

	public void setFetchTime(Long fetchTime) {
		this.fetchTime = fetchTime;
	}

	@Override
	public String toString() {
		return "DailyTicker{" + "marketDate=" + marketDate + "(" + Instant.ofEpochMilli(marketDate).toString() + "), fetchTime=" + fetchTime + ", symbol='" + symbol
				+ '\'' + ", startPrice=" + startPrice + ", endPrice=" + endPrice + ", highPrice=" + highPrice + ", lowPrice=" + lowPrice + ", volume=" + volume
				+ ", exDividend=" + exDividend + '}';
	}
}
