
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

public class Indicators {

	private final Map<String, Object> additionalProperties = new HashMap<>();
	private List<Quote> quote = null;
	private List<Adjclose> adjclose = null;

	public Map<String, Object> getAdditionalProperties() {
		return additionalProperties;
	}

	public List<Adjclose> getAdjclose() {
		return adjclose;
	}

	public void setAdjclose(List<Adjclose> adjclose) {
		this.adjclose = adjclose;
	}

	public List<Quote> getQuote() {
		return quote;
	}

	public void setQuote(List<Quote> quote) {
		this.quote = quote;
	}

	public void setAdditionalProperty(String name, Object value) {
		additionalProperties.put(name, value);
	}

	@Override
	public String toString() {
		return "Indicators{" + "quote=" + quote + ", adjclose=" + adjclose + ", additionalProperties=" + additionalProperties + '}';
	}
}
