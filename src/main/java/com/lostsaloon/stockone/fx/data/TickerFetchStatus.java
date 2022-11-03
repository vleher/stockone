package com.lostsaloon.stockone.fx.data;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;

public class TickerFetchStatus {

	private StringProperty ticker;
	private long lastUpdate;

	public void setTicker(String ticker) {
		this.ticker = new SimpleStringProperty(ticker);
	}

	public void setLastUpdate(Long lastUpdate) {
		this.lastUpdate = lastUpdate;
	}

	public ObservableValue<String> tickerProperty() {
		return ticker;
	}

	public ObservableValue<Long> lastUpdateProperty() {
		return new ReadOnlyObjectWrapper<>(lastUpdate);
	}
}
