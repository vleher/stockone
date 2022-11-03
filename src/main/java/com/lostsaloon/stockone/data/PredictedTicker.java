package com.lostsaloon.stockone.data;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.dydabo.blackbox.BlackBoxable;

public class PredictedTicker implements BlackBoxable {

	private String ticker;
	private Long marketDate;
	private Double predictedOneEndPriceChange;
	private Double predictedTwoEndPriceChange;

    public PredictedTicker(String ticker, Long marketDate) {
		this.ticker = ticker;
		this.marketDate = marketDate;
	}

    public PredictedTicker() {
	}

    @Override
    public List<Optional<Object>> getBBRowKeys() {
		return Arrays.asList(Optional.ofNullable(ticker), Optional.ofNullable(marketDate));
	}

 	public String getTicker() {
	    return ticker;
	}

	 public void setTicker(String ticker) {
	     this.ticker = ticker;
	}

	   public Long getMarketDate() {
	       return marketDate;
	   }

    public void setMarketDate(Long marketDate) {
		this.marketDate = marketDate;
    }

    public Double getPredictedOneEndPriceChange() {
		return predictedOneEndPriceChange;
    }

	public void setPredictedOneEndPriceChange(Double predictedEndPriceChange) {
		this.predictedOneEndPriceChange = predictedEndPriceChange;
	}

	public Double getPredictedTwoEndPriceChange() {
		return predictedTwoEndPriceChange;
	}

	public void setPredictedTwoEndPriceChange(Double predictedTwoEndPriceChange) {
		this.predictedTwoEndPriceChange = predictedTwoEndPriceChange;
	}

	@Override
	public String toString() {
		return "PredictedTicker{" + "ticker='" + ticker + '\'' + ", marketDate=" + marketDate
				+ ", predictedEndPriceChange=" + predictedOneEndPriceChange + '}';
	}
}
