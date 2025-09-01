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
package com.lostsaloon.stockone.data;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.dydabo.blackbox.BlackBoxable;

public class TickerData implements BlackBoxable {

	private String currency;
	private String description;
	private String displaySymbol;
	private String figi;
	private String mic;
	private String symbol;
	private String type;
	private Long lastFetchTime;

	public TickerData(String symbol) {
		this.symbol = symbol;
	}

	public TickerData() {

	}

	@Override
	public List<Optional<Object>> getBBRowKeys() {
		return Collections.singletonList(Optional.ofNullable(getSymbol()));
	}

	public String getSymbol() {
		return symbol;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getDisplaySymbol() {
		return displaySymbol;
	}

	public void setDisplaySymbol(String displaySymbol) {
		this.displaySymbol = displaySymbol;
	}

	public String getFigi() {
		return figi;
	}

	public void setFigi(String figi) {
		this.figi = figi;
	}

	public String getMic() {
		return mic;
	}

	public void setMic(String mic) {
		this.mic = mic;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Long getLastFetchTime() {
		return lastFetchTime;
	}

	public void setLastFetchTime(Long lastFetchTime) {
		this.lastFetchTime = lastFetchTime;
	}

	@Override
	public String toString() {
		return "TickerData{" + "currency=" + currency + ", description='" + description + '\'' + ", displaySymbol='"
				+ displaySymbol + '\'' + ", figi='" + figi
				+ '\'' + ", mic='" + mic + '\'' + ", symbol='" + symbol + '\'' + ", type='" + type + '\'' + '}';
	}
}
