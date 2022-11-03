package com.lostsaloon.stockone.fx.ui;

import java.text.DecimalFormat;

public class DashboardDecimalCell extends javafx.scene.control.TableCell<com.lostsaloon.stockone.fx.data.TickerPredictionStatus, Double> {

	private final DecimalFormat decimalFormat = new DecimalFormat("###0.00000");

	@Override
	protected void updateItem(Double item, boolean empty) {
		super.updateItem(item, empty);

		setText(item == null ? decimalFormat.format(0.0) : decimalFormat.format(item));
	}
}
