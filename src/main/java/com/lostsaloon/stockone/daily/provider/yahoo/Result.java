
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

public class Result {

	private final Map<String, Object> additionalProperties = new HashMap<>();
	private Meta meta;
	private List<Integer> timestamp = null;
	private Indicators indicators;

	public Map<String, Object> getAdditionalProperties() {
		return additionalProperties;
	}

	public Indicators getIndicators() {
		return indicators;
	}

	public void setIndicators(Indicators indicators) {
		this.indicators = indicators;
	}

	public Meta getMeta() {
		return meta;
	}

	public void setMeta(Meta meta) {
		this.meta = meta;
	}

	public List<Integer> getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(List<Integer> timestamp) {
		this.timestamp = timestamp;
	}

	public void setAdditionalProperty(String name, Object value) {
		additionalProperties.put(name, value);
	}

	@Override
	public String toString() {
		return "Result{" + "meta=" + meta + ", timestamp=" + timestamp + ", indicators=" + indicators + ", additionalProperties=" + additionalProperties + '}';
	}
}
