package com.lostsaloon.stockone.fx.data;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.StringJoiner;

import com.lostsaloon.stockone.predicted.PredictionName;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.LongProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class TickerPredictionStatus {

	private final StringProperty ticker = new SimpleStringProperty();
	private final DoubleProperty actualEndPriceChange = new SimpleDoubleProperty();
	private final DoubleProperty prevEndPrice = new SimpleDoubleProperty();
	private final DoubleProperty currEndPrice = new SimpleDoubleProperty();
	private final DoubleProperty fHighChange = new SimpleDoubleProperty();
	private final LongProperty highDay = new SimpleLongProperty();
	private final DoubleProperty fLowChange = new SimpleDoubleProperty();
	private final StringProperty tickerType = new SimpleStringProperty();
	private final StringProperty mic = new SimpleStringProperty();
	private final LongProperty volume = new SimpleLongProperty();
	private final LongProperty marketDate = new SimpleLongProperty();
	private final DoubleProperty bandwidth = new SimpleDoubleProperty();
	private final DoubleProperty prevBandwidth = new SimpleDoubleProperty();
	private final StringProperty lastUpdated = new SimpleStringProperty();
	private final Map<PredictionName, DoubleProperty> predicted = new HashMap<>();

	public TickerPredictionStatus(final String ticker, final Long marketDate) {
		this.ticker.set(ticker);
		this.marketDate.set(marketDate);
	}

	public String getTicker() {
		return ticker.get();
	}

	public void setTicker(final String ticker) {
		this.ticker.set(ticker);
	}

	public StringProperty tickerProperty() {
		return ticker;
	}

	public long getMarketDate() {
		return marketDate.get();
	}

	public void setMarketDate(final long marketDate) {
		this.marketDate.set(marketDate);
	}

	public LongProperty marketDateProperty() {
		return marketDate;
	}

	public Double getPredictedEndPriceChange(final PredictionName key) {
		return predicted.getOrDefault(key, new SimpleDoubleProperty(0.0)).doubleValue();
	}

	public void setPredictedEndPriceChange(final PredictionName key, final double predictedEndPriceChange) {
		final DoubleProperty prop = new SimpleDoubleProperty(predictedEndPriceChange);
		this.predicted.put(key, prop);
	}

	public DoubleProperty getPredictedEndPriceChangeProperty(final PredictionName key) {
		return predicted.getOrDefault(key, new SimpleDoubleProperty(0.0));
	}

	public double getActualEndPriceChange() {
		return actualEndPriceChange.get();
	}

	public void setActualEndPriceChange(final double actualEndPriceChange) {
		this.actualEndPriceChange.set(actualEndPriceChange);
	}

	public DoubleProperty actualEndPriceChangeProperty() {
		return actualEndPriceChange;
	}

	public double getPrevEndPrice() {
		return prevEndPrice.get();
	}

	public void setPrevEndPrice(final double prevEndPrice) {
		this.prevEndPrice.set(prevEndPrice);
	}

	public DoubleProperty prevEndPriceProperty() {
		return prevEndPrice;
	}

	public double getCurrEndPrice() {
		return currEndPrice.get();
	}

	public void setCurrEndPrice(final double currEndPrice) {
		this.currEndPrice.set(currEndPrice);
	}

	public DoubleProperty currEndPriceProperty() {
		return currEndPrice;
	}

	public double getfHighChange() {
		return fHighChange.get();
	}

	public void setfHighChange(final double fHighChange) {
		this.fHighChange.set(fHighChange);
	}

	public DoubleProperty fHighChangeProperty() {
		return fHighChange;
	}

	public long getHighDay() {
		return highDay.get();
	}

	public void setHighDay(final long days) {
		this.highDay.set(days);
	}

	public StringProperty getHighDayPropertyAsDate() {
		final Instant day = Instant.ofEpochMilli(getHighDay());
		final DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("MM/dd")
				.withZone(ZoneId.of("America/Chicago"));

		return new SimpleStringProperty(dtFormatter.format(day));
	}

	public double getfLowChange() {
		return fLowChange.get();
	}

	public void setfLowChange(final double fLowChange) {
		this.fLowChange.set(fLowChange);
	}

	public DoubleProperty fLowChangeProperty() {
		return fLowChange;
	}

	public String getMic() {
		return mic.get();
	}

	public void setMic(final String mic) {
		this.mic.set(mic);
	}

	public StringProperty micProperty() {
		return mic;
	}

	public String getTickerType() {
		return tickerType.get();
	}

	public void setTickerType(final String tickerType) {
		this.tickerType.set(tickerType);
	}

	public StringProperty tickerTypeProperty() {
		return tickerType;
	}

	public long getVolume() {
		return volume.get();
	}

	public void setVolume(final long volume) {
		this.volume.set(volume);
	}

	public LongProperty volumeProperty() {
		return volume;
	}

	public double getBandwidth() {
		return bandwidth.get();
	}

	public void setBandwidth(final double bandwidth) {
		this.bandwidth.set(bandwidth);
	}

	public DoubleProperty bandwidthProperty() {
		return bandwidth;
	}

	public double getPrevBandwidth() {
		return prevBandwidth.get();
	}

	public void setPrevBandwidth(final double prevBandwidth) {
		this.prevBandwidth.set(prevBandwidth);
	}

	public DoubleProperty prevBandwidthProperty() {
		return prevBandwidth;
	}

	public String getLastUpdated() {
		return lastUpdated.get();
	}

	public void setLastUpdated(final String lastUpdated) {
		this.lastUpdated.set(lastUpdated);
	}

	public StringProperty lastUpdatedProperty() {
		return lastUpdated;
	}

	public String toString() {
		StringJoiner printString = new StringJoiner(", ");
		printString.add(getTicker())
			.add(getMic())
			.add("Actual:" + getActualEndPriceChange())
			.add("PrevEndPrice:" + getPrevEndPrice())
			.add("EndPrice:"+getCurrEndPrice())
			.add("FutureHigh:"+getfHighChange())
			.add("FutureLow:"+getfLowChange())
			.add("Volume:"+getVolume())
			.add("HighDay:"+getHighDay())
			.add("Bandwidth:"+getBandwidth())
			.add("PrevBandwidth:"+getPrevBandwidth());

		return printString.toString();
	}
}
