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

public class CurrentTradingPeriod {

	private final Map<String, Object> additionalProperties = new HashMap<>();
	private Pre pre;
	private Regular regular;
	private Post post;

	public Map<String, Object> getAdditionalProperties() {
		return additionalProperties;
	}

	public Post getPost() {
		return post;
	}

	public void setPost(Post post) {
		this.post = post;
	}

	public Pre getPre() {
		return pre;
	}

	public void setPre(Pre pre) {
		this.pre = pre;
	}

	public Regular getRegular() {
		return regular;
	}

	public void setRegular(Regular regular) {
		this.regular = regular;
	}

	public void setAdditionalProperty(String name, Object value) {
		additionalProperties.put(name, value);
	}
}
