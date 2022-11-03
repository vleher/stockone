package com.lostsaloon.stockone;

import java.time.Instant;
import java.time.LocalDate;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import com.lostsaloon.stockone.event.Events;
import com.lostsaloon.stockone.exception.StockApplicationException;
import com.lostsaloon.stockone.fx.controller.DashboardController;
import com.lostsaloon.stockone.fx.controller.StatusController;
import com.lostsaloon.stockone.fx.data.TickerFetchStatus;
import com.lostsaloon.stockone.utils.StockConstants;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import org.apache.commons.configuration2.ex.ConfigurationException;

public class StockApplicationController {
	private static final Logger log = Logger.getLogger(StockApplicationController.class.getName());

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
	public TableView<TickerFetchStatus> statusTable;
	public TableColumn<TickerFetchStatus, String> stLastUpdated;
	public TableColumn<TickerFetchStatus, String> stTickerName;
	public GridPane dashboardGrid;
	public Button refreshDashboard;
	public TabPane tabPane;
	public VBox topPane;
	public Label mainHeader;
	public Button refreshStatus;
	public Button updateStockList;

	@FXML
	void initialize() {
		// Dashboard Controller
		DashboardController dashboardController = new DashboardController(dashboardGrid, topPane, mainHeader);

		// build ticker status data
		StatusController statusController = new StatusController(statusTable, stTickerName, stLastUpdated);
		statusController.initialize();

		// Refresh button action
		refreshDashboard.setOnAction(event -> Platform.runLater(() -> {
			updateDashboard(dashboardController);
		}));

		// Status refresh button action
		refreshStatus.setOnAction(event -> {
			Platform.runLater(() -> {
				try {
					statusController.populateStatusData();
				} catch (StockApplicationException | ConfigurationException e) {
					log.warning(e.getMessage());
				}
			});
		});

		// Fetch stocklist button action
		updateStockList.setOnAction(event -> {
			StockApplication.getEventHandler().fireEvent(Events.FETCH_STOCK_LIST, "All", Instant.now().toEpochMilli());
		});

		// Periodic update of dashboard
		executor.scheduleAtFixedRate(() -> {
			Platform.runLater(() -> {
				updateDashboard(dashboardController);
			    });
		    }, 1, 15 * 60, TimeUnit.SECONDS);
		// Periodic update of status data
		executor.scheduleAtFixedRate(() -> {
			Platform.runLater(() -> {
				try {
					statusController.populateStatusData();
				} catch (StockApplicationException | ConfigurationException e) {
					log.warning(e.getMessage());
				}
			});
		}, 3, 60, TimeUnit.MINUTES);
	}

	private void updateDashboard(DashboardController dashboardController) {
		LocalDate nowOne = LocalDate.now();
		LocalDate fromDateOne = nowOne.minusDays(StockConstants.NO_OF_DAYS_DASH);
		LocalDate toDateOne = nowOne.plusDays(StockConstants.DAYS_TO_ADD_DASH);

		dashboardController.updateDashboard(fromDateOne, toDateOne);
		log.info("Dashboard updated");
	}
}
