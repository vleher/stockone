package com.lostsaloon.stockone.data;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.dydabo.blackbox.BlackBoxable;

public class AnalyzedData implements BlackBoxable {

	private static final long serialVersionUID = 1L;
	private String ticker;
	private Long marketDate;
	private Double oneDayEndPriceChange;
	private Double futureHigh;
	private Double futureLow;
	private Long futureHighDay;
	private Double prevEndPrice;
	private Double oneDayEndPrice;
	private Double futureHighEndPrice;
	private Double futureLowEndPrice;
	private Long volume;

	public AnalyzedData(final String ticker, final Long marketDate) {
		this.ticker = ticker;
		this.marketDate = marketDate;
	}

	public AnalyzedData() {

	}

	@Override
	public List<Optional<Object>> getBBRowKeys() {
		return Arrays.asList(Optional.ofNullable(ticker), Optional.ofNullable(marketDate));
	}

	public String getTicker() {
		return ticker;
	}

	public void setTicker(final String ticker) {
		this.ticker = ticker;
	}

	public Long getMarketDate() {
		return marketDate;
	}

	public void setMarketDate(final Long marketDate) {
		this.marketDate = marketDate;
	}

	public Double getOneDayEndPriceChange() {
		return oneDayEndPriceChange;
	}

	public void setOneDayEndPriceChange(final Double oneDayEndPriceChange) {
		this.oneDayEndPriceChange = oneDayEndPriceChange;
	}

	public Double getPrevEndPrice() {
		return prevEndPrice;
	}

	public void setPrevEndPrice(final Double prevEndPrice) {
		this.prevEndPrice = prevEndPrice;
	}

	public Double getOneDayEndPrice() {
		return oneDayEndPrice;
	}

	public void setOneDayEndPrice(final Double oneDayEndPrice) {
		this.oneDayEndPrice = oneDayEndPrice;
	}

	public Double getFutureHigh() {
		return futureHigh;
	}

	public void setFutureHigh(final Double futureHigh) {
		this.futureHigh = futureHigh;
	}

	public Double getFutureLow() {
		return futureLow;
	}

	public void setFutureLow(final Double futureLow) {
		this.futureLow = futureLow;
	}

	public Long getFutureHighDay() {
		return futureHighDay;
	}

	public void setFutureHighDay(Long futureHighDay) {
		this.futureHighDay = futureHighDay;
	}


	@Override
	public String toString() {
		return "AnalyzedData{" + "ticker='" + ticker + '\'' + ", marketDate=" + marketDate + ", oneDayEndPriceChange="
				+ oneDayEndPriceChange + ", futureHigh=" + futureHigh + ", futureLow=" + futureLow + ", prevEndPrice="
				+ prevEndPrice + ", oneDayEndPrice=" + oneDayEndPrice + ", futureHighEndPrice=" + futureHighEndPrice
				+ ", futureLowEndPrice=" + futureLowEndPrice + ", volume=" + volume + '}';
	}

	public Double getFutureHighEndPrice() {
		return futureHighEndPrice;
	}

	public void setFutureHighEndPrice(final Double futureHighEndPrice) {
		this.futureHighEndPrice = futureHighEndPrice;
	}

	public Double getFutureLowEndPrice() {
		return futureLowEndPrice;
	}

	public void setFutureLowEndPrice(final Double futureLowEndPrice) {
		this.futureLowEndPrice = futureLowEndPrice;
	}

	public Long getVolume() {
		return volume;
	}

	public void setVolume(final Long volume) {
		this.volume = volume;
	}

}
