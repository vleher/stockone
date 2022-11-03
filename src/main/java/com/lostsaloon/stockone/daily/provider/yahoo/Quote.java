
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

public class Quote {

	private final Map<String, Object> additionalProperties = new HashMap<>();
	private List<Double> open = null;
	private List<Long> volume = null;
	private List<Double> low = null;
	private List<Double> close = null;
	private List<Double> high = null;

	public Map<String, Object> getAdditionalProperties() {
		return additionalProperties;
	}

	public List<Double> getClose() {
		return close;
	}

	public void setClose(List<Double> close) {
		this.close = close;
	}

	public List<Double> getHigh() {
		return high;
	}

	public void setHigh(List<Double> high) {
		this.high = high;
	}

	public List<Double> getLow() {
		return low;
	}

	public void setLow(List<Double> low) {
		this.low = low;
	}

	public List<Double> getOpen() {
		return open;
	}

	public void setOpen(List<Double> open) {
		this.open = open;
	}

	public List<Long> getVolume() {
		return volume;
	}

	public void setVolume(List<Long> volume) {
		this.volume = volume;
	}

	public void setAdditionalProperty(String name, Object value) {
		additionalProperties.put(name, value);
	}

	@Override
	public String toString() {
		return "Quote{" + "open=" + open + ", volume=" + volume + ", low=" + low + ", close=" + close + ", high=" + high + ", additionalProperties="
				+ additionalProperties + '}';
	}
}
