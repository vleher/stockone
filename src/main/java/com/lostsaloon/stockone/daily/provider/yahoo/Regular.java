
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
import java.util.Map;

public class Regular {

	private final Map<String, Object> additionalProperties = new HashMap<>();
	private String timezone;
	private Integer start;
	private Integer end;
	private Integer gmtoffset;

	public Map<String, Object> getAdditionalProperties() {
		return additionalProperties;
	}

	public Integer getEnd() {
		return end;
	}

	public void setEnd(Integer end) {
		this.end = end;
	}

	public Integer getGmtoffset() {
		return gmtoffset;
	}

	public void setGmtoffset(Integer gmtoffset) {
		this.gmtoffset = gmtoffset;
	}

	public Integer getStart() {
		return start;
	}

	public void setStart(Integer start) {
		this.start = start;
	}

	public String getTimezone() {
		return timezone;
	}

	public void setTimezone(String timezone) {
		this.timezone = timezone;
	}

	public void setAdditionalProperty(String name, Object value) {
		additionalProperties.put(name, value);
	}
}
