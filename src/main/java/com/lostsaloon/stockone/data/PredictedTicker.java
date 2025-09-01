package com.lostsaloon.stockone.data;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.dydabo.blackbox.BlackBoxable;
import com.lostsaloon.stockone.predicted.PredictionName;

public class PredictedTicker implements BlackBoxable {

	private String ticker;
	private Long marketDate;
	private PredictionName predictionName;
	private Double predictedEndPriceChange;

	public PredictedTicker(final String ticker, final Long marketDate, PredictionName predictionName) {
		this.ticker = ticker;
		this.marketDate = marketDate;
		this.predictionName = predictionName;
	}

	public PredictedTicker() {
	}

	@Override
	public List<Optional<Object>> getBBRowKeys() {
		return Arrays.asList(Optional.ofNullable(ticker), Optional.ofNullable(marketDate), Optional.ofNullable(predictionName));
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


	public PredictionName getPredictionName() {
		return predictionName;
	}

	public void setPredictionName(final PredictionName predictionName) {
		this.predictionName = predictionName;
	}

	public Double getPredictedEndPriceChange() {
		return predictedEndPriceChange;
	}

	public void setPredictedEndPriceChange(final Double predictedEndPriceChange) {
		this.predictedEndPriceChange = predictedEndPriceChange;
	}

	public String toString() {
		return "PredictedTicker[" + getTicker() + ":" + getMarketDate() + ":" + getPredictionName() + ":"
				+ getPredictedEndPriceChange() + "]";
	}

}
