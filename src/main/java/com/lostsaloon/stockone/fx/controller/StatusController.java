package com.lostsaloon.stockone.fx.controller;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;
import com.lostsaloon.stockone.fx.data.TickerFetchStatus;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class StatusController {

	private static final Logger log = LogManager.getLogger();

	private final TableView<TickerFetchStatus> statusTable;
	private final TableColumn<TickerFetchStatus, String> tickerName;
	private final TableColumn<TickerFetchStatus, String> lastUpdated;
	private final ObservableList<TickerFetchStatus> data;

	public StatusController(TableView<TickerFetchStatus> statusTable, TableColumn<TickerFetchStatus, String> tickerName,
			TableColumn<TickerFetchStatus, String> lastUpdated) {
		this.statusTable = statusTable;
		this.tickerName = tickerName;
		this.lastUpdated = lastUpdated;
		data = FXCollections.observableArrayList();
	}

	public void initialize() {
		try {
			buildTickerStatusData();
		} catch (StockApplicationThrowable | ConfigurationException e) {
			log.warn(e.getMessage());
		}
	}

	private void buildTickerStatusData() throws StockApplicationThrowable, ConfigurationException {
		log.info("Building Status Table Data");
		statusTable.setItems(data);
		DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("MM/dd HH:mm:ss").withZone(ZoneId.of("America/Chicago"));

		tickerName.setCellValueFactory(cellData -> cellData.getValue().tickerProperty());
		lastUpdated.setCellValueFactory(cellData -> {
			ObservableValue<Long> value = cellData.getValue().lastUpdateProperty();
			String instanceString = dtFormatter.format(Instant.ofEpochMilli(value.getValue()));
			return new ReadOnlyObjectWrapper<>(instanceString);
		});
	}

	public void populateStatusData() throws StockApplicationThrowable, ConfigurationException {
		log.info("Populating Status Data");
		List<String> tickerList = DatabaseUtils.getTickerList();
		BlackBox<TickerData> tickerDB = DatabaseUtils.getDatabaseBlackBox();
		data.clear();
		ArrayList<TickerFetchStatus> sortedList = new ArrayList<>();
		tickerList.forEach(s -> {
			try {
				List<TickerData> tickerData = tickerDB.fetch(new TickerData(s));
				if (!tickerData.isEmpty()) {
					TickerFetchStatus tickerFetchStatus = new TickerFetchStatus();
					tickerFetchStatus.setTicker(s);
					Long updateTime = tickerData.get(0).getLastFetchTime();
					if (updateTime == null) {
						updateTime = Instant.EPOCH.toEpochMilli();
					}
					tickerFetchStatus.setLastUpdate(updateTime);
					sortedList.add(tickerFetchStatus);
				}
			} catch (BlackBoxException e) {
				log.warn(e.getMessage());
			}
		});
		sortedList.sort(Comparator.comparing(o -> o.lastUpdateProperty().getValue()));
		data.addAll(sortedList);
		log.info("Updated the Status Table Data");
	}
}
