/*
 * Copyright 2021 viswadas leher <vleher@gmail.com>.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 *
 */

package com.lostsaloon.stockone.predicted;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.stream.Collectors;
import com.lostsaloon.stockone.data.DailyTicker;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TickerMetrics {
	private static final Logger log = LogManager.getLogger();

	private String ticker;
	private List<DailyTicker> dailyTickers;
	private double simpleMovingAverage;
	private double weightedMovingAverage;
	private double upperBand;
	private double lowerBand;
	private double bandWidth;
	private double endPriceMomentum;
	private double endPriceWeightedMomentum;
	private double highPriceMovingAverage;
	private double highPriceMomentum;
	private double highPriceWeightedMomentum;
	private double openPriceMomentum;
	private double openPriceWeightedMomentum;
	private double macd;
	private double atr;
	private double volumeMomentum;
	private double volumeWeightedMomentum;
	private double averageVolume;
	private double lowPriceMomentum;
	private double lowPriceWeightedMomentum;
	private double rateOfChange;
	private double weightedRateOfChange;
	private double relativeStrengthIndicator;
	private int noOfBottoms;
	private double priceFluctuation;
	private double adaptiveEMA;

	public double getAdaptiveEMA() {
		return adaptiveEMA;
	}

	public void setAdaptiveEMA(double adaptiveEMA) {
		this.adaptiveEMA = adaptiveEMA;
	}

	public TickerMetrics(final String ticker, final List<DailyTicker> dailyTickers) {
		this.ticker = ticker;
		this.dailyTickers = dailyTickers.stream().filter(dailyTicker -> ticker.equals(dailyTicker.getSymbol()))
				.sorted(Comparator.comparingLong(DailyTicker::getMarketDate))
				.collect(Collectors.toList());

		calculateMetrics();
	}

	private void calculateMetrics() {
		simpleMovingAverage = calculateSimpleMovingAverage();

		final OptionalDouble deviation = dailyTickers.stream().filter(dailyTicker -> dailyTicker.getEndPrice() != null)
				.mapToDouble(dailyTicker -> {
					final double v = dailyTicker.getEndPrice() - simpleMovingAverage;
					return v * v;
				}).average();
		upperBand = simpleMovingAverage + (2 * Math.sqrt(deviation.orElse(0.0)));
		lowerBand = simpleMovingAverage - (2 * Math.sqrt(deviation.orElse(0.0)));

		bandWidth = upperBand - lowerBand;

		weightedMovingAverage = calculateWeightedAverage(dailyTickers.stream()
				.filter(dailyTicker -> dailyTicker.getEndPrice() != null)
				.mapToDouble(DailyTicker::getEndPrice).boxed().collect(Collectors.toList()));

		endPriceMomentum = calculateEndPriceMomentum();
		endPriceWeightedMomentum = calculateEndPriceWeightedMomentum();
		openPriceMomentum = calculateOpenPriceMomentum();
		openPriceWeightedMomentum = calculateOpenPriceWeightedMomentum();
		highPriceMovingAverage = calculateHighPriceMovingAverage();
		highPriceMomentum = calculateHighPriceMomentum();
		highPriceWeightedMomentum = calculateHighPriceWeightedMomentum();
		lowPriceMomentum = calculateLowPriceMomentum();
		lowPriceWeightedMomentum = calculateLowPriceWeightedMomentum();
		volumeMomentum = calculateVolumeMomentum();
		volumeWeightedMomentum = calculateVolumeWeightedMomentum();
		averageVolume = calculateAverageVolume().orElse(0.0);
		macd = calculateMACD();
		atr = calculateATR();
		rateOfChange = calculateRateOfChange();
		weightedRateOfChange = calculateWeightedRateOfChange();
		relativeStrengthIndicator = calculateRSI();
		noOfBottoms = calculateNoOfBottoms();
		priceFluctuation = calculatePriceFluctuation();
		adaptiveEMA = calculateAdaptiveEMA();
	}

	private double calculateAdaptiveEMA() {
		if (dailyTickers.isEmpty()) {
			return 0;
		}
		int size = dailyTickers.size();
		double multiplierOne = 2.0 / (size + 1);

		OptionalDouble highestHigh = dailyTickers.stream().filter(d -> d.getHighPrice() != null)
				.mapToDouble(d -> d.getHighPrice()).max();
		OptionalDouble lowestLow = dailyTickers.stream().filter(d -> d.getLowPrice() != null)
				.mapToDouble(d -> d.getLowPrice()).min();

		double denom = highestHigh.getAsDouble() - lowestLow.getAsDouble();

		double aema = 0.0;

		for (int i = 0; i < size; i++) {
			double multiplierTwo = 1;
			DailyTicker t = dailyTickers.get(i);
			if (denom != 0) {
				multiplierTwo = Math.abs(
						(t.getEndPrice() - lowestLow.getAsDouble()) - (highestHigh.getAsDouble() - t.getEndPrice()))
						/ denom;
			}
			double alpha = multiplierOne * (1 + multiplierTwo);
			aema = aema + (alpha * (t.getStartPrice() - aema));
		}
		;
		return aema;
	}

	private double calculateHighPriceMovingAverage() {
		OptionalDouble average = dailyTickers.stream().filter(d -> d.getHighPrice() != null)
				.mapToDouble(d -> d.getHighPrice()).average();
		return average.orElse(0.0);
	}

	private double calculateSimpleMovingAverage() {
		final OptionalDouble average = dailyTickers.stream()
				.filter(value -> value.getEndPrice() != null)
				.mapToDouble(value -> value.getEndPrice())
				.average();
		return average.orElse(0.0);
	}

	private double calculateWeightedAverage(final List<Double> values) {
		double sum = 0.0;
		final int size = values.size();
		int count = 0;
		for (int i = 0; i < size; i++) {
			if (values.get(i) != null) {
				sum += values.get(i) * (i + 1);
				count += (i + 1);
			}
		}
		return count > 0 ? sum / count : 0.0;
	}

	private double calculateEndPriceMomentum() {
		if (dailyTickers.isEmpty()) {
			return 0;
		}
		int count = 0;
		for (int i = 1; i < dailyTickers.size(); i++) {
			if (dailyTickers.get(i - 1).getEndPrice() != null
					&& dailyTickers.get(i).getEndPrice() != null) {
				if (dailyTickers.get(i - 1).getEndPrice() < dailyTickers.get(i).getEndPrice()) {
					count++;
				}
			}
		}
		return 1.0 * count / dailyTickers.size();
	}

	private double calculateEndPriceWeightedMomentum() {
		double sum = 0;
		final int size = dailyTickers.size();
		for (int i = 1; i < size; i++) {
			if (dailyTickers.get(i - 1).getEndPrice() != null
					&& dailyTickers.get(i).getEndPrice() != null) {
				if (dailyTickers.get(i - 1).getEndPrice() < dailyTickers.get(i).getEndPrice()) {
					sum += (i * 1.0);
				}
			}
		}
		return size > 0 ? sum / size : 1.0;
	}

	private double calculateOpenPriceMomentum() {
		if (dailyTickers.isEmpty()) {
			return 0;
		}
		int count = 0;
		for (int i = 1; i < dailyTickers.size(); i++) {
			if (dailyTickers.get(i - 1).getStartPrice() != null
					&& dailyTickers.get(i).getStartPrice() != null) {
				if (dailyTickers.get(i - 1).getStartPrice() < dailyTickers.get(i).getStartPrice()) {
					count++;
				}
			}
		}
		return 1.0 * count / dailyTickers.size();
	}

	private double calculateOpenPriceWeightedMomentum() {
		double sum = 0;
		final int size = dailyTickers.size();
		for (int i = 1; i < size; i++) {
			if (dailyTickers.get(i - 1).getStartPrice() != null
					&& dailyTickers.get(i).getStartPrice() != null) {
				if (dailyTickers.get(i - 1).getStartPrice() < dailyTickers.get(i).getStartPrice()) {
					sum += (i * 1.0);
				}
			}
		}
		return size > 0 ? sum / size : 1.0;
	}

	private double calculateHighPriceMomentum() {
		if (dailyTickers.isEmpty()) {
			return 0;
		}
		int count = 0;
		for (int i = 1; i < dailyTickers.size(); i++) {
			if (dailyTickers.get(i - 1).getHighPrice() != null
					&& dailyTickers.get(i).getHighPrice() != null) {
				if (dailyTickers.get(i - 1).getHighPrice() < dailyTickers.get(i).getHighPrice()) {
					count++;
				}
			}
		}
		return 1.0 * count / dailyTickers.size();
	}

	private double calculateHighPriceWeightedMomentum() {
		double sum = 0;
		final int size = dailyTickers.size();
		for (int i = 1; i < size; i++) {
			if (dailyTickers.get(i - 1).getHighPrice() != null
					&& dailyTickers.get(i).getHighPrice() != null) {
				if (dailyTickers.get(i - 1).getHighPrice() < dailyTickers.get(i).getHighPrice()) {
					sum += (i * 1.0);
				}
			}
		}
		return size > 0 ? sum / size : 1.0;
	}

	private double calculateLowPriceMomentum() {
		if (dailyTickers.isEmpty()) {
			return 0;
		}
		int count = 0;
		for (int i = 1; i < dailyTickers.size(); i++) {
			if (dailyTickers.get(i - 1).getLowPrice() != null
					&& dailyTickers.get(i).getLowPrice() != null) {
				if (dailyTickers.get(i - 1).getLowPrice() < dailyTickers.get(i).getLowPrice()) {
					count++;
				}
			}
		}
		return 1.0 * count / dailyTickers.size();
	}

	private double calculateLowPriceWeightedMomentum() {
		double sum = 0;
		final int size = dailyTickers.size();
		for (int i = 1; i < size; i++) {
			if (dailyTickers.get(i - 1).getLowPrice() != null
					&& dailyTickers.get(i).getLowPrice() != null) {
				if (dailyTickers.get(i - 1).getLowPrice() < dailyTickers.get(i).getLowPrice()) {
					sum += (i * 1.0);
				}
			}
		}
		return size > 0 ? sum / size : 1.0;
	}

	private double calculateVolumeMomentum() {
		if (dailyTickers.isEmpty()) {
			return 0;
		}
		int count = 0;
		for (int i = 1; i < dailyTickers.size(); i++) {
			if (dailyTickers.get(i - 1).getVolume() != null
					&& dailyTickers.get(i).getVolume() != null) {
				if (dailyTickers.get(i - 1).getVolume() < dailyTickers.get(i).getVolume()) {
					count++;
				}
			}
		}
		return 1.0 * count / dailyTickers.size();
	}

	private double calculateVolumeWeightedMomentum() {
		double sum = 0;
		final int size = dailyTickers.size();
		for (int i = 1; i < size; i++) {
			if (dailyTickers.get(i - 1).getVolume() != null
					&& dailyTickers.get(i).getVolume() != null) {
				if (dailyTickers.get(i - 1).getVolume() < dailyTickers.get(i).getVolume()) {
					sum += (i * 1.0);
				}
			}
		}
		return size > 0 ? sum / size : 1.0;
	}

	private OptionalDouble calculateAverageVolume() {
		return dailyTickers.stream()
				.mapToDouble(value -> value.getVolume() == null ? 0.0 : value.getVolume())
				.average();
	}

	private double calculateMACD() {
		final int n = dailyTickers.size() / 2;
		final int k = 2 / (n + 1);
		// ema = (calculateEMA() * (1 - k)) + (closePrice * k);
		return 0;
	}

	private double calculateATR() {
		double sum = 0.0;
		for (int i = 1; i < dailyTickers.size(); i++) {
			final DailyTicker dti = dailyTickers.get(i);
			final DailyTicker dti1 = dailyTickers.get(i - 1);
			if (dti.getEndPrice() != null && dti1.getEndPrice() != null) {
				final double hl = dti.getHighPrice() - dti.getLowPrice();

				final double hc = Math.abs(dti.getHighPrice() - dti1.getEndPrice());
				final double lc = Math.abs(dti.getLowPrice() - dti1.getEndPrice());
				final double tr = Math.max(lc, Math.max(hl, hc));
				sum += tr;
			}
		}
		if (dailyTickers.size() > 1) {
			return sum / (dailyTickers.size() - 1);
		}
		return 0.0;
	}

	private double calculateRateOfChange() {
		if (dailyTickers.isEmpty()) {
			return 0.0;
		}
		final Double firstEndPrice = dailyTickers.get(0).getEndPrice();
		final Double lastEndPrice = dailyTickers.get(dailyTickers.size() - 1).getEndPrice();
		if (firstEndPrice != null && lastEndPrice != null && Double.isFinite(firstEndPrice)
				&& Double.isFinite(lastEndPrice)) {
			return (lastEndPrice - firstEndPrice) / firstEndPrice;
		}
		return 0.0;
	}

	private double calculateWeightedRateOfChange() {
		if (dailyTickers.isEmpty()) {
			return 0.0;
		}

		final Double firstEndPrice = dailyTickers.get(0).getEndPrice();
		double totalRate = 0.0;
		for (int i = 1; i < dailyTickers.size(); i++) {
			final Double currEndPrice = dailyTickers.get(i).getEndPrice();
			if (currEndPrice != null && firstEndPrice != null && Double.isFinite(firstEndPrice)
					&& Double.isFinite(currEndPrice)) {
				final double cRate = (currEndPrice - firstEndPrice) / firstEndPrice;
				totalRate = cRate * i;
			}
		}
		return totalRate / dailyTickers.size();
	}

	private double calculateRSI() {
		if (dailyTickers.isEmpty()) {
			return 0.0;
		}

		final double averageUp = calculateSMMAUp();
		double averageDown = calculateSMMADown();
		if (averageDown - 0.0 < 0.00000001) {
			averageDown = 100000000;
		}
		return 100.0 - (100 / (1 + (averageUp / averageDown)));
	}

	private int calculateNoOfBottoms() {
		final LinkedList<DailyTicker> linkedList = new LinkedList<>(dailyTickers);
		int bottom = 0;
		for (int i = 1; i < linkedList.size() - 1; i++) {
			if (linkedList.get(i - 1).getEndPrice() != null
					&& linkedList.get(i).getEndPrice() != null
					&& linkedList.get(i + 1).getEndPrice() != null) {
				if (linkedList.get(i - 1).getEndPrice() > linkedList.get(i).getEndPrice()
						&& linkedList.get(i + 1).getEndPrice() > linkedList.get(i).getEndPrice()) {
					bottom++;
				}
			}
		}
		return bottom;
	}

	private double calculatePriceFluctuation() {
		dailyTickers.forEach(dailyTicker -> {

		});
		return 0;
	}

	private double calculateSMMAUp() {
		final OptionalDouble average = dailyTickers.stream()
				.filter(dailyTicker -> dailyTicker.getEndPrice() != null
						&& dailyTicker.getStartPrice() != null)
				.filter(dailyTicker -> dailyTicker.getEndPrice() > dailyTicker.getStartPrice())
				.mapToDouble(value -> value.getEndPrice() - value.getStartPrice()).average();
		return average.orElse(0.0);
	}

	private double calculateSMMADown() {
		final OptionalDouble average = dailyTickers.stream()
				.filter(dailyTicker -> dailyTicker.getEndPrice() != null
						&& dailyTicker.getStartPrice() != null)
				.filter(dailyTicker -> dailyTicker.getStartPrice() > dailyTicker.getEndPrice())
				.mapToDouble(value -> value.getStartPrice() - value.getEndPrice()).average();
		return average.orElse(0.0);
	}

	@Override
	public String toString() {
		return "atr=" + atr + ", averageVolume=" + averageVolume + ", bandWidth=" + bandWidth
				+ ", endPriceMomentum=" + endPriceMomentum + ", endPriceWeightedMomentum="
				+ endPriceWeightedMomentum + ", highPriceMomentum=" + highPriceMomentum
				+ ", highPriceWeightedMomentum=" + highPriceWeightedMomentum + ", lowPriceMomentum="
				+ lowPriceMomentum + ", lowPriceWeightedMomentum=" + lowPriceWeightedMomentum
				+ ", lowerBand=" + lowerBand + ", macd=" + macd + ", noOfBottoms=" + noOfBottoms
				+ ", openPriceMomentum=" + openPriceMomentum + ", openPriceWeightedMomentum="
				+ openPriceWeightedMomentum + ", priceFluctuation=" + priceFluctuation
				+ ", rateOfChange=" + rateOfChange + ", relativeStrengthIndicator="
				+ relativeStrengthIndicator + ", simpleMovingAverage=" + simpleMovingAverage
				+ ", ticker=" + ticker + ", upperBand=" + upperBand + ", volumeMomentum="
				+ volumeMomentum + ", volumeWeightedMomentum=" + volumeWeightedMomentum
				+ ", weightedMovingAverage=" + weightedMovingAverage;
	}

	public String asCSV() {
		return atr + "," + averageVolume + "," + bandWidth;
	}

	public double getOpenPriceWeightedMomentum() {
		return openPriceWeightedMomentum;
	}

	public double getVolumeWeightedMomentum() {
		return volumeWeightedMomentum;
	}

	public double getLowPriceWeightedMomentum() {
		return lowPriceWeightedMomentum;
	}

	public double getPriceFluctuation() {
		return priceFluctuation;
	}

	public double getEndPriceWeightedMomentum() {
		return endPriceWeightedMomentum;
	}

	public String getTicker() {
		return ticker;
	}

	public void setTicker(final String ticker) {
		this.ticker = ticker;
	}

	public Double getLowPrice(final int days) {
		if (dailyTickers.size() > 0 && days > 0 && days <= dailyTickers.size()) {
			return Optional.ofNullable(dailyTickers.get(dailyTickers.size() - days).getLowPrice())
					.orElse(0.0);
		}
		return 0.0;
	}

	public double getAverageVolume() {
		return averageVolume;
	}

	public void setAverageVolume(final double averageVolume) {
		this.averageVolume = averageVolume;
	}

	public double getHighPriceMovingAverage() {
		return highPriceMovingAverage;
	}

	private long getVolume(final int days) {
		if (dailyTickers.size() > 0 && days > 0 && days <= dailyTickers.size()) {
			return Optional.ofNullable(dailyTickers.get(dailyTickers.size() - days).getVolume())
					.orElse(0L);
		}
		return 0L;
	}

	public Double getHighPrice(final int days) {
		if (dailyTickers.size() > 0 && days > 0 && days <= dailyTickers.size()) {
			return Optional.ofNullable(dailyTickers.get(dailyTickers.size() - days).getHighPrice())
					.orElse(0.0);
		}
		return 0.0;
	}

	public double getAtr() {
		return atr;
	}

	public void setAtr(final double atr) {
		this.atr = atr;
	}

	public double getBandWidth() {
		return bandWidth;
	}

	public void setBandWidth(final double bandWidth) {
		this.bandWidth = bandWidth;
	}

	public List<DailyTicker> getDailyTickers() {
		return dailyTickers;
	}

	public void setDailyTickers(final List<DailyTicker> dailyTickers) {
		this.dailyTickers = dailyTickers;
	}

	public double getEndPriceMomentum() {
		return endPriceMomentum;
	}

	public void setEndPriceMomentum(final double endPriceMomentum) {
		this.endPriceMomentum = endPriceMomentum;
	}

	public double getHighPriceMomentum() {
		return highPriceMomentum;
	}

	public void setHighPriceMomentum(final double highPriceMomentum) {
		this.highPriceMomentum = highPriceMomentum;
	}

	public int getNoOfBottoms() {
		return noOfBottoms;
	}

	public void setNoOfBottoms(final int noOfBottoms) {
		this.noOfBottoms = noOfBottoms;
	}

	public double getLowPriceMomentum() {
		return lowPriceMomentum;
	}

	public void setLowPriceMomentum(final double lowPriceMomentum) {
		this.lowPriceMomentum = lowPriceMomentum;
	}

	public double getLowerBand() {
		return lowerBand;
	}

	public void setLowerBand(final double lowerBand) {
		this.lowerBand = lowerBand;
	}

	public double getMacd() {
		return macd;
	}

	public void setMacd(final double macd) {
		this.macd = macd;
	}

	public double getOpenPriceMomentum() {
		return openPriceMomentum;
	}

	public void setOpenPriceMomentum(final double openPriceMomentum) {
		this.openPriceMomentum = openPriceMomentum;
	}

	public double getRateOfChange() {
		return rateOfChange;
	}

	public void setRateOfChange(final double rateOfChange) {
		this.rateOfChange = rateOfChange;
	}

	public double getRelativeStrengthIndicator() {
		return relativeStrengthIndicator;
	}

	public void setRelativeStrengthIndicator(final double relativeStrengthIndicator) {
		this.relativeStrengthIndicator = relativeStrengthIndicator;
	}

	public double getSimpleMovingAverage() {
		return simpleMovingAverage;
	}

	public void setSimpleMovingAverage(final double simpleMovingAverage) {
		this.simpleMovingAverage = simpleMovingAverage;
	}

	public double getUpperBand() {
		return upperBand;
	}

	public void setUpperBand(final double upperBand) {
		this.upperBand = upperBand;
	}

	public double getVolumeMomentum() {
		return volumeMomentum;
	}

	public void setVolumeMomentum(final double volumeMomentum) {
		this.volumeMomentum = volumeMomentum;
	}

	public double getWeightedMovingAverage() {
		return weightedMovingAverage;
	}

	public void setWeightedMovingAverage(final double weightedMovingAverage) {
		this.weightedMovingAverage = weightedMovingAverage;
	}

	public void setEndPriceWeightedMomentum(final double endPriceWeightedMomentum) {
		this.endPriceWeightedMomentum = endPriceWeightedMomentum;
	}

	public double getHighPriceWeightedMomentum() {
		return highPriceWeightedMomentum;
	}

	public void setHighPriceWeightedMomentum(final double highPriceWeightedMomentum) {
		this.highPriceWeightedMomentum = highPriceWeightedMomentum;
	}

	public void setOpenPriceWeightedMomentum(final double openPriceWeightedMomentum) {
		this.openPriceWeightedMomentum = openPriceWeightedMomentum;
	}

	public void setVolumeWeightedMomentum(final double volumeWeightedMomentum) {
		this.volumeWeightedMomentum = volumeWeightedMomentum;
	}

	public void setLowPriceWeightedMomentum(final double lowPriceWeightedMomentum) {
		this.lowPriceWeightedMomentum = lowPriceWeightedMomentum;
	}

	public void setPriceFluctuation(final double priceFluctuation) {
		this.priceFluctuation = priceFluctuation;
	}

	public double getWeightedRateOfChange() {
		return weightedRateOfChange;
	}

	public void setWeightedRateOfChange(final double weightedRateOfChange) {
		this.weightedRateOfChange = weightedRateOfChange;
	}

}
