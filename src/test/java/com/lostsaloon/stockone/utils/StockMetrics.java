package com.lostsaloon.stockone.utils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StockMetrics {

	private final double rsi;
	private final int b;
	private final LocalDate localDate;
	private double oneDay;
	private double threeDay;
	private double fiveDay;
	private List<String> oneDayList = new ArrayList<>();
	private List<String> threeDayList = new ArrayList<>();
	private List<String> fiveDayList = new ArrayList<>();

	public StockMetrics(LocalDate localDate, Double rsi, int b) {
		this.localDate = localDate;
		this.rsi = rsi;
		this.b = b;

	}

	public double getRsi() {
		return rsi;
	}

	public int getB() {
		return b;
	}

	public LocalDate getLocalDate() {
		return localDate;
	}

	public double getOneDay() {
		return oneDay;
	}

	public void setOneDay(double oneDay) {
		this.oneDay = oneDay;
	}

	public double getThreeDay() {
		return threeDay;
	}

	public void setThreeDay(double threeDay) {
		this.threeDay = threeDay;
	}

	public double getFiveDay() {
		return fiveDay;
	}

	public void setFiveDay(double fiveDay) {
		this.fiveDay = fiveDay;
	}

	public List<String> getOneDayList() {
		return oneDayList;
	}

	public void setOneDayList(List<String> oneDayList) {
		this.oneDayList = oneDayList;
	}

	public List<String> getThreeDayList() {
		return threeDayList;
	}

	public void setThreeDayList(List<String> threeDayList) {
		this.threeDayList = threeDayList;
	}

	public List<String> getFiveDayList() {
		return fiveDayList;
	}

	public void setFiveDayList(List<String> fiveDayList) {
		this.fiveDayList = fiveDayList;
	}

	@Override
	public int hashCode() {
		return Objects.hash(rsi, b);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		StockMetrics that = (StockMetrics) o;
		return Double.compare(that.rsi, rsi) == 0 && b == that.b;
	}

	@Override
	public String toString() {
		return "StockMetrics{" + "rsi=" + rsi + ", b=" + b + ", localDate=" + localDate + ", oneDay=" + oneDay + ", threeDay=" + threeDay + ", fiveDay=" + fiveDay
				+ ", oneDayList=" + oneDayList + ", threeDayList=" + threeDayList + ", fiveDayList=" + fiveDayList + '}';
	}

}
