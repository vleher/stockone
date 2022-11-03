package com.lostsaloon.stockone.fx.controller;

import java.time.LocalDate;

import com.lostsaloon.stockone.fx.data.TickerPredictionStatus;

import javafx.scene.control.Label;
import javafx.scene.control.TableView;

public class DashboardModel {

	private Label label;
	private Label secondLabel;
    private TableView<TickerPredictionStatus> topPredictedOne;
	private TableView<TickerPredictionStatus> topPredictedTwo;
	private LocalDate localDate;

	public DashboardModel(final LocalDate localDate, final Label label, final Label secondLabel,
			final TableView<TickerPredictionStatus> topPredictedOne,
			final TableView<TickerPredictionStatus> topPredictedTwo) {
		this.localDate = localDate;
		this.label = label;
		this.secondLabel = secondLabel;
		this.topPredictedOne = topPredictedOne;
		this.topPredictedTwo = topPredictedTwo;
	}

    public Label getLabel() {
		return label;
	}

    public void setLabel(final Label label) {
		this.label = label;
	}

    public Label getSecondLabel() {
		return secondLabel;
	}

    public void setSecondLabel(final Label secondLabel) {
		this.secondLabel = secondLabel;
	}

    public TableView<TickerPredictionStatus> getTopPredictedOne() {
		return topPredictedOne;
	}

    public void setTopPredictedOne(final TableView<TickerPredictionStatus> topPredictedOne) {
		this.topPredictedOne = topPredictedOne;
	}

    public TableView<TickerPredictionStatus> getTopPredictedTwo() {
	return topPredictedTwo;
	}

    public void setTopPredictedTWo(final TableView<TickerPredictionStatus> topPredictedTwo) {
	this.topPredictedTwo = topPredictedTwo;
	}

    public LocalDate getLocalDate() {
		return localDate;
	}

	public void setLocalDate(final LocalDate localDate) {
		this.localDate = localDate;
	}

}
