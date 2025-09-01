package com.lostsaloon.stockone;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import com.lostsaloon.stockone.event.Events;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;
import com.lostsaloon.stockone.fx.controller.DashboardController;
import com.lostsaloon.stockone.fx.controller.StatusController;
import com.lostsaloon.stockone.fx.data.TickerFetchStatus;
import com.lostsaloon.stockone.predicted.StockPredictionManager;
import com.lostsaloon.stockone.utils.StockConstants;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class StockApplicationController {
	private static final Logger log = LogManager.getLogger();

	private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

	@FXML
	private TableView<TickerFetchStatus> statusTable;
	@FXML
	private TableColumn<TickerFetchStatus, String> stLastUpdated;
	@FXML
	private TableColumn<TickerFetchStatus, String> stTickerName;
	@FXML
	private GridPane dashboardGrid;
	@FXML
	private Button refreshDashboard;
	@FXML
	private VBox topPane;
	@FXML
	private Label mainHeader;
	@FXML
	private Button refreshStatus;
	@FXML
	private Button updateStockList;
	@FXML
	private Button runPrediction;

	@FXML
	void initialize() {
		Objects.requireNonNull(topPane);

		// Dashboard Controller
		final DashboardController dashboardController = new DashboardController(dashboardGrid, topPane, mainHeader);

		// build ticker status data
		final StatusController statusController = new StatusController(statusTable, stTickerName, stLastUpdated);
		statusController.initialize();

		// Refresh button action
		refreshDashboard.setOnAction(
				event -> Platform.runLater(() -> updateDashboard(dashboardController)));

		StockPredictionManager stockPredictionManager = new StockPredictionManager();
		runPrediction
				.setOnAction(event -> Platform.runLater(stockPredictionManager::runPrediction));

		// Status refresh button action
		refreshStatus.setOnAction(event -> Platform.runLater(() -> {
			try {
				statusController.populateStatusData();
			} catch (StockApplicationThrowable | ConfigurationException e) {
				log.warn(e.getMessage());
			}
		}));

		// Fetch stocklist button action
		updateStockList.setOnAction(event -> StockApplication.getEventHandler()
				.fireEvent(Events.FETCH_STOCK_LIST, "All", Instant.now().toEpochMilli()));

		// Periodic update of dashboard
		dashboardController.initializeDashboards(LocalDate.now().minusDays(StockConstants.NO_OF_DAYS_DASH),
				LocalDate.now().plusDays(StockConstants.DAYS_TO_ADD_DASH));
		executor.scheduleAtFixedRate(
				() -> Platform.runLater(() -> updateDashboard(dashboardController)), 10,
				StockConstants.DASH_UPDATE_MIN * 60, TimeUnit.SECONDS);
		// Periodic update of status data
		executor.scheduleAtFixedRate(() -> Platform.runLater(() -> {
			try {
				statusController.populateStatusData();
			} catch (StockApplicationThrowable | ConfigurationException e) {
				log.warn(e.getMessage());
			}
		}), 3, StockConstants.DASH_UPDATE_MIN, TimeUnit.MINUTES);
	}

	private void updateDashboard(final DashboardController dashboardController) {
		final LocalDate nowOne = LocalDate.now();
		final LocalDate fromDateOne = nowOne.minusDays(StockConstants.NO_OF_DAYS_DASH);
		final LocalDate toDateOne = nowOne.plusDays(StockConstants.DAYS_TO_ADD_DASH);

		dashboardController.updateAllDashboards(fromDateOne, toDateOne);
		log.info("Dashboard updated");
	}

	public VBox getTopPane() {
		return topPane;
	}

	public void setTopPane(VBox topPane) {
		this.topPane = topPane;
	}

	public TableView<TickerFetchStatus> getStatusTable() {
		return statusTable;
	}

	public void setStatusTable(TableView<TickerFetchStatus> statusTable) {
		this.statusTable = statusTable;
	}

	public TableColumn<TickerFetchStatus, String> getStLastUpdated() {
		return stLastUpdated;
	}

	public void setStLastUpdated(TableColumn<TickerFetchStatus, String> stLastUpdated) {
		this.stLastUpdated = stLastUpdated;
	}

	public TableColumn<TickerFetchStatus, String> getStTickerName() {
		return stTickerName;
	}

	public void setStTickerName(TableColumn<TickerFetchStatus, String> stTickerName) {
		this.stTickerName = stTickerName;
	}

	public GridPane getDashboardGrid() {
		return dashboardGrid;
	}

	public void setDashboardGrid(GridPane dashboardGrid) {
		this.dashboardGrid = dashboardGrid;
	}

	public Button getRefreshDashboard() {
		return refreshDashboard;
	}

	public void setRefreshDashboard(Button refreshDashboard) {
		this.refreshDashboard = refreshDashboard;
	}

	public Label getMainHeader() {
		return mainHeader;
	}

	public void setMainHeader(Label mainHeader) {
		this.mainHeader = mainHeader;
	}

	public Button getRefreshStatus() {
		return refreshStatus;
	}

	public void setRefreshStatus(Button refreshStatus) {
		this.refreshStatus = refreshStatus;
	}

	public Button getUpdateStockList() {
		return updateStockList;
	}

	public void setUpdateStockList(Button updateStockList) {
		this.updateStockList = updateStockList;
	}

	public Button getRunPrediction() {
		return runPrediction;
	}

	public void setRunPrediction(Button runPrediction) {
		this.runPrediction = runPrediction;
	}

}
