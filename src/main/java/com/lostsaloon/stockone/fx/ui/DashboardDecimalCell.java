package com.lostsaloon.stockone.fx.ui;

import java.text.DecimalFormat;
import com.lostsaloon.stockone.fx.data.TickerPredictionStatus;
import javafx.scene.control.TableCell;

public class DashboardDecimalCell extends TableCell<TickerPredictionStatus, Double> {

	private final DecimalFormat decimalFormat = new DecimalFormat("###0.000");

	@Override
	protected void updateItem(Double item, boolean empty) {
		super.updateItem(item, empty);

		setText(item == null ? decimalFormat.format(0.0) : decimalFormat.format(item));
	}
}
