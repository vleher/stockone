package com.lostsaloon.stockone.fx.data;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.LongProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class TickerPredictionStatus {

	private final StringProperty ticker = new SimpleStringProperty();
	private final DoubleProperty predictedOneEndPriceChange = new SimpleDoubleProperty();
	private final DoubleProperty predictedTwoEndPriceChange = new SimpleDoubleProperty();
	private final DoubleProperty actualEndPriceChange = new SimpleDoubleProperty();
    private final DoubleProperty prevEndPrice = new SimpleDoubleProperty();
	private final DoubleProperty currEndPrice = new SimpleDoubleProperty();
	private final DoubleProperty fHighChange = new SimpleDoubleProperty();
	private final DoubleProperty fLowChange = new SimpleDoubleProperty();
	private final StringProperty tickerType = new SimpleStringProperty();
	private final StringProperty mic = new SimpleStringProperty();
	private final LongProperty volume = new SimpleLongProperty();
	private final LongProperty marketDate = new SimpleLongProperty();
	private final DoubleProperty bandwidth = new SimpleDoubleProperty();
	private final DoubleProperty prevBandwidth = new SimpleDoubleProperty();
	private final StringProperty lastUpdated = new SimpleStringProperty();

	public TickerPredictionStatus(String ticker, Long marketDate) {
		this.ticker.set(ticker);
		this.marketDate.set(marketDate);
	}

    public String getTicker() {
		return ticker.get();
	}

    public void setTicker(String ticker) {
		this.ticker.set(ticker);
	}

	public StringProperty tickerProperty() {
		return ticker;
	}

	public long getMarketDate() {
		return marketDate.get();
	}

	public void setMarketDate(long marketDate) {
		this.marketDate.set(marketDate);
	}

	public LongProperty marketDateProperty() {
	    return marketDate;
	}

	public double getPredictedOneEndPriceChange() {
	    return predictedOneEndPriceChange.get();
	}

	public void setPredictedOneEndPriceChange(double predictedOneEndPriceChange) {
	    this.predictedOneEndPriceChange.set(predictedOneEndPriceChange);
	}

	public double getPredictedTwoEndPriceChange() {
		return predictedTwoEndPriceChange.get();
	}

	public void setPredictedTwoEndPriceChange(double predictedTwoEndPriceChange) {
		this.predictedTwoEndPriceChange.set(predictedTwoEndPriceChange);
	}

	public DoubleProperty predictedOneEndPriceChangeProperty() {
		return predictedOneEndPriceChange;
	}

	public DoubleProperty predictedTwoEndPriceChangeProperty() {
		return predictedTwoEndPriceChange;
	}

	public double getActualEndPriceChange() {
		return actualEndPriceChange.get();
	}

	public void setActualEndPriceChange(double actualEndPriceChange) {
		this.actualEndPriceChange.set(actualEndPriceChange);
	}

	public DoubleProperty actualEndPriceChangeProperty() {
		return actualEndPriceChange;
	}

	public double getPrevEndPrice() {
		return prevEndPrice.get();
	}

	public void setPrevEndPrice(double prevEndPrice) {
		this.prevEndPrice.set(prevEndPrice);
	}

	public DoubleProperty prevEndPriceProperty() {
		return prevEndPrice;
	}

	public double getCurrEndPrice() {
		return currEndPrice.get();
	}

	public void setCurrEndPrice(double currEndPrice) {
		this.currEndPrice.set(currEndPrice);
	}

	public DoubleProperty currEndPriceProperty() {
		return currEndPrice;
	}

	public double getfHighChange() {
		return fHighChange.get();
	}

	public void setfHighChange(double fHighChange) {
		this.fHighChange.set(fHighChange);
	}

	public DoubleProperty fHighChangeProperty() {
		return fHighChange;
	}

	public double getfLowChange() {
		return fLowChange.get();
	}

	public void setfLowChange(double fLowChange) {
		this.fLowChange.set(fLowChange);
	}

	public DoubleProperty fLowChangeProperty() {
		return fLowChange;
	}

	public String getMic() {
		return mic.get();
	}

	public void setMic(String mic) {
		this.mic.set(mic);
	}

	public StringProperty micProperty() {
		return mic;
	}

	public String getTickerType() {
		return tickerType.get();
	}

	public void setTickerType(String tickerType) {
		this.tickerType.set(tickerType);
	}

	public StringProperty tickerTypeProperty() {
		return tickerType;
	}

	public long getVolume() {
		return volume.get();
	}

	public void setVolume(long volume) {
		this.volume.set(volume);
	}

	public LongProperty volumeProperty() {
		return volume;
	}

	public double getBandwidth() {
		return bandwidth.get();
	}

	public void setBandwidth(double bandwidth) {
		this.bandwidth.set(bandwidth);
	}

	public DoubleProperty bandwidthProperty() {
		return bandwidth;
	}

	public double getPrevBandwidth() {
		return prevBandwidth.get();
	}

	public void setPrevBandwidth(double prevBandwidth) {
		this.prevBandwidth.set(prevBandwidth);
	}

	public DoubleProperty prevBandwidthProperty() {
		return prevBandwidth;
	}

	public String getLastUpdated() {
		return lastUpdated.get();
	}

	public void setLastUpdated(String lastUpdated) {
		this.lastUpdated.set(lastUpdated);
	}

	public StringProperty lastUpdatedProperty() {
		return lastUpdated;
	}

	@Override
	public String toString() {
		return "TickerPredictionStatus{" + "ticker=" + ticker + ", predictedEndPriceChange="
				+ predictedOneEndPriceChange + ", actualEndPriceChange="
				+ actualEndPriceChange + ", marketDate=" + marketDate + '}';
	}
}
