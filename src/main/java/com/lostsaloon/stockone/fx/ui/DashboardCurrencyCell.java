package com.lostsaloon.stockone.fx.ui;

import static java.text.NumberFormat.getCurrencyInstance;

import java.text.NumberFormat;

public class DashboardCurrencyCell extends javafx.scene.control.TableCell<com.lostsaloon.stockone.fx.data.TickerPredictionStatus, Double> {

	@Override
	protected void updateItem(Double item, boolean empty) {
		super.updateItem(item, empty);

		NumberFormat currencyInstance = getCurrencyInstance();
		setText(item == null ? currencyInstance.format(0.0) : currencyInstance.format(item));
	}
}
