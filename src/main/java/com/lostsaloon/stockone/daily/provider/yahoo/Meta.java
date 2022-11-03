/*
 *  Copyright 2021 viswadas leher <vleher@gmail.com>.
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

package com.lostsaloon.stockone.daily.provider.yahoo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Meta {

	private final Map<String, Object> additionalProperties = new HashMap<>();
	private String currency;
	private String symbol;
	private String exchangeName;
	private String instrumentType;
	private Integer firstTradeDate;
	private Integer regularMarketTime;
	private Integer gmtoffset;
	private String timezone;
	private String exchangeTimezoneName;
	private Double regularMarketPrice;
	private Double chartPreviousClose;
	private Integer priceHint;
	private CurrentTradingPeriod currentTradingPeriod;
	private String dataGranularity;
	private String range;
	private List<String> validRanges = null;

	public Map<String, Object> getAdditionalProperties() {
		return additionalProperties;
	}

	public Double getChartPreviousClose() {
		return chartPreviousClose;
	}

	public void setChartPreviousClose(Double chartPreviousClose) {
		this.chartPreviousClose = chartPreviousClose;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public CurrentTradingPeriod getCurrentTradingPeriod() {
		return currentTradingPeriod;
	}

	public void setCurrentTradingPeriod(CurrentTradingPeriod currentTradingPeriod) {
		this.currentTradingPeriod = currentTradingPeriod;
	}

	public String getDataGranularity() {
		return dataGranularity;
	}

	public void setDataGranularity(String dataGranularity) {
		this.dataGranularity = dataGranularity;
	}

	public String getExchangeName() {
		return exchangeName;
	}

	public void setExchangeName(String exchangeName) {
		this.exchangeName = exchangeName;
	}

	public String getExchangeTimezoneName() {
		return exchangeTimezoneName;
	}

	public void setExchangeTimezoneName(String exchangeTimezoneName) {
		this.exchangeTimezoneName = exchangeTimezoneName;
	}

	public Integer getFirstTradeDate() {
		return firstTradeDate;
	}

	public void setFirstTradeDate(Integer firstTradeDate) {
		this.firstTradeDate = firstTradeDate;
	}

	public Integer getGmtoffset() {
		return gmtoffset;
	}

	public void setGmtoffset(Integer gmtoffset) {
		this.gmtoffset = gmtoffset;
	}

	public String getInstrumentType() {
		return instrumentType;
	}

	public void setInstrumentType(String instrumentType) {
		this.instrumentType = instrumentType;
	}

	public Integer getPriceHint() {
		return priceHint;
	}

	public void setPriceHint(Integer priceHint) {
		this.priceHint = priceHint;
	}

	public String getRange() {
		return range;
	}

	public void setRange(String range) {
		this.range = range;
	}

	public Double getRegularMarketPrice() {
		return regularMarketPrice;
	}

	public void setRegularMarketPrice(Double regularMarketPrice) {
		this.regularMarketPrice = regularMarketPrice;
	}

	public Integer getRegularMarketTime() {
		return regularMarketTime;
	}

	public void setRegularMarketTime(Integer regularMarketTime) {
		this.regularMarketTime = regularMarketTime;
	}

	public String getSymbol() {
		return symbol;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public String getTimezone() {
		return timezone;
	}

	public void setTimezone(String timezone) {
		this.timezone = timezone;
	}

	public List<String> getValidRanges() {
		return validRanges;
	}

	public void setValidRanges(List<String> validRanges) {
		this.validRanges = validRanges;
	}

	public void setAdditionalProperty(String name, Object value) {
		additionalProperties.put(name, value);
	}
}
