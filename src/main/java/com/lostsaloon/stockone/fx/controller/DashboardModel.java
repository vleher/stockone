package com.lostsaloon.stockone.fx.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.lostsaloon.stockone.fx.data.TickerPredictionStatus;
import com.lostsaloon.stockone.predicted.PredictionName;

import javafx.scene.control.Label;
import javafx.scene.control.TableView;

public class DashboardModel {
	private LocalDate localDate;
	private Map<PredictionName, Label> labels = new HashMap<>();
	private Map<PredictionName, TableView<TickerPredictionStatus>> predictions = new HashMap<>();

	public DashboardModel(final LocalDate localDate) {
		this.localDate = localDate;
	}

	public void addOrUpdateLabel(PredictionName key, Label label) {
		labels.put(key, label);
	}

	public void addOrUpdatePrediction(PredictionName key, TableView<TickerPredictionStatus> prediction) {
		predictions.put(key, prediction);
	}

	public Label getLabel(PredictionName key) {
		return labels.get(key);
	}

	public TableView<TickerPredictionStatus> getPrediction(PredictionName key) {
		return predictions.get(key);
	}

	public Set<Entry<PredictionName, Label>> getLabels() {
		return labels.entrySet();
	}

	public Set<Entry<PredictionName, TableView<TickerPredictionStatus>>> getPredictions() {
		return predictions.entrySet();
	}

	public LocalDate getLocalDate() {
		return localDate;
	}

	public void setLocalDate(final LocalDate localDate) {
		this.localDate = localDate;
	}

}
