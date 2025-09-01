package com.lostsaloon.stockone.fx.controller;

import java.text.NumberFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.dydabo.blackbox.BlackBox;
import com.lostsaloon.stockone.data.AnalyzedData;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.data.PredictedTicker;
import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.db.DailyTickerUtils;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;
import com.lostsaloon.stockone.fx.data.TickerPredictionStatus;
import com.lostsaloon.stockone.fx.ui.DashboardCurrencyCell;
import com.lostsaloon.stockone.fx.ui.DashboardDecimalCell;
import com.lostsaloon.stockone.predicted.PredictionName;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockConstants;
import com.lostsaloon.stockone.utils.StockUtils;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

public class DashboardController {
	private static final Logger log = LogManager.getLogger();

	private final GridPane dashboardGrid;
	private final Label mainHeader;
	private ExecutorService executor = Executors.newSingleThreadScheduledExecutor();

	final Map<LocalDate, DashboardModel> dashboardModelMap = new HashMap<>();

	public DashboardController(final GridPane dashboardGrid, final VBox topPane,
			final Label mainHeader) {
		this.dashboardGrid = dashboardGrid;
		this.mainHeader = mainHeader;

		final ColumnConstraints cc = new ColumnConstraints(100, topPane.getWidth() / 2, Double.MAX_VALUE,
				Priority.ALWAYS, HPos.LEFT, true);
		cc.setPercentWidth(50.0);
		dashboardGrid.getColumnConstraints().addAll(cc, cc);
	}

	public void populateDashboardModelMap(final LocalDate fromDate, final LocalDate toDate) {
		final AtomicInteger rowIndex = new AtomicInteger(0);
		dashboardModelMap.clear();
		mainHeader.setText("Computing .....");

		fromDate.datesUntil(toDate).sorted(Comparator.reverseOrder()).forEach(localDate -> {
			if (dashboardModelMap.get(localDate) == null) {
				final Label label = new Label(localDate.format(DateTimeFormatter.ISO_DATE));
				final TableView<TickerPredictionStatus> topPredictedOne = generateDashboardTable(PredictionName.ONE);
				final TableView<TickerPredictionStatus> topPredictedTwo = generateDashboardTable(PredictionName.TWO);
				final Label secondLabel = new Label();

				final RowConstraints rcLabel = new RowConstraints(30, 40, Double.MAX_VALUE,
						Priority.ALWAYS, VPos.CENTER, true);
				final int minRow = Math.max(StockConstants.NUMBER_OF_ROWS, 1) + 1;
				final RowConstraints rcTable = new RowConstraints(26 * minRow, 28 * minRow,
						Double.MAX_VALUE, Priority.ALWAYS, VPos.CENTER, true);
				dashboardGrid.getRowConstraints().addAll(rcLabel, rcTable);
				dashboardGrid.add(label, 0, rowIndex.get(), 1, 1);
				dashboardGrid.add(secondLabel, 1, rowIndex.getAndIncrement(), 1, 1);
				dashboardGrid.add(topPredictedOne, 0, rowIndex.get());
				dashboardGrid.add(topPredictedTwo, 1, rowIndex.getAndIncrement());

				final DashboardModel model = new DashboardModel(localDate);
				model.addOrUpdateLabel(PredictionName.ONE, label);
				model.addOrUpdateLabel(PredictionName.TWO, secondLabel);
				model.addOrUpdatePrediction(PredictionName.ONE, topPredictedOne);
				model.addOrUpdatePrediction(PredictionName.TWO, topPredictedTwo);

				dashboardModelMap.put(localDate, model);

				topPredictedOne.setItems(FXCollections.observableArrayList());
				topPredictedTwo.setItems(FXCollections.observableArrayList());
			}
		});
	}

	private TableView<TickerPredictionStatus> generateDashboardTable(PredictionName predictionName) {
		final List<TableColumn<TickerPredictionStatus, ?>> actualColumns = getDashboardTableColumns(predictionName);

		final TableView<TickerPredictionStatus> tableRows = new TableView<>();
		tableRows.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
		tableRows.getColumns().addAll(actualColumns);

		tableRows.setOnMouseClicked(event -> {
			if (event.getClickCount() == 2) {
				printTickerInformation(tableRows.getSelectionModel().getSelectedItem());
			}
		});
		tableRows.setOnKeyReleased(event -> {
			if (KeyCode.ENTER.equals(event.getCode())) {
				printTickerInformation(tableRows.getSelectionModel().getSelectedItem());
			}
		});
		tableRows.setRowFactory(row -> new TableRow<TickerPredictionStatus>() {
			@Override
			protected void updateItem(final TickerPredictionStatus status, final boolean empty) {
				super.updateItem(status, empty);
				if (status != null) {
					if (status.getfHighChange() > 1.05 && (status.getfHighChange()
							- status.getActualEndPriceChange() > 0.1)) {
						setStyle("-fx-background-color: #335533");
					} else if (status.getfHighChange() > 1.1) {
						setStyle("-fx-background-color: #333355");
					}
				}
			}
		});

		return tableRows;
	}

	private List<TableColumn<TickerPredictionStatus, ?>> getDashboardTableColumns(PredictionName predictionName) {
		final TableColumn<TickerPredictionStatus, String> tickerColumn = new TableColumn<>("Ticker");
		final TableColumn<TickerPredictionStatus, Double> predictionColumn = new TableColumn<>("Pred");
		final TableColumn<TickerPredictionStatus, Double> actEPChangeColumn = new TableColumn<>("Actual");
		final TableColumn<TickerPredictionStatus, Double> prevEPColumn = new TableColumn<>("Prev");
		final TableColumn<TickerPredictionStatus, Double> todayEPColumn = new TableColumn<>("End");
		final TableColumn<TickerPredictionStatus, Double> fHighColumn = new TableColumn<>("High");
		final TableColumn<TickerPredictionStatus, String> highDayColumn = new TableColumn<>("Date");
		final TableColumn<TickerPredictionStatus, Double> fLowColumn = new TableColumn<>("Low");
		final TableColumn<TickerPredictionStatus, String> typeColumn = new TableColumn<>("Type");
		final TableColumn<TickerPredictionStatus, String> micColumn = new TableColumn<>("Mic");
		final TableColumn<TickerPredictionStatus, Long> volumeColumn = new TableColumn<>("Vol");
		final TableColumn<TickerPredictionStatus, String> updateColumn = new TableColumn<>("Update");

		tickerColumn.setCellValueFactory(param -> param.getValue().tickerProperty());
		tickerColumn.setPrefWidth(60.0);

		predictionColumn.setCellValueFactory(
				param -> param.getValue().getPredictedEndPriceChangeProperty(predictionName).asObject());
		predictionColumn.setCellFactory(param -> new DashboardDecimalCell());
		predictionColumn.setPrefWidth(70.0);

		actEPChangeColumn.setCellValueFactory(
				param -> param.getValue().actualEndPriceChangeProperty().asObject());
		actEPChangeColumn.setCellFactory(param -> new DashboardDecimalCell());
		actEPChangeColumn.setPrefWidth(70.0);

		prevEPColumn
				.setCellValueFactory(param -> param.getValue().prevEndPriceProperty().asObject());
		prevEPColumn.setCellFactory(param -> new DashboardCurrencyCell());
		prevEPColumn.setPrefWidth(70.0);

		todayEPColumn
				.setCellValueFactory(param -> param.getValue().currEndPriceProperty().asObject());
		todayEPColumn.setCellFactory(param -> new DashboardCurrencyCell());
		todayEPColumn.setPrefWidth(70.0);

		typeColumn.setCellValueFactory(param -> param.getValue().tickerTypeProperty());

		micColumn.setCellValueFactory(param -> param.getValue().micProperty());
		micColumn.setPrefWidth(70.0);

		volumeColumn.setCellValueFactory(param -> param.getValue().volumeProperty().asObject());

		fHighColumn.setCellValueFactory(param -> param.getValue().fHighChangeProperty().asObject());
		fHighColumn.setCellFactory(param -> new DashboardDecimalCell());
		fHighColumn.setPrefWidth(70.0);

		highDayColumn.setCellValueFactory(param -> param.getValue().getHighDayPropertyAsDate());

		fLowColumn.setCellValueFactory(param -> param.getValue().fLowChangeProperty().asObject());
		fLowColumn.setCellFactory(param -> new DashboardDecimalCell());
		fLowColumn.setPrefWidth(70.0);

		updateColumn.setCellValueFactory(param -> param.getValue().lastUpdatedProperty());
		updateColumn.setPrefWidth(100.0);

		return Arrays.asList(tickerColumn, predictionColumn, actEPChangeColumn, prevEPColumn, todayEPColumn,
				fHighColumn, highDayColumn, fLowColumn, typeColumn, micColumn, volumeColumn, updateColumn);
	}

	private void printTickerInformation(final TickerPredictionStatus selectedItem) {
		log.info("TickerStatus : {}", selectedItem);
	}

	public void initializeDashboards(final LocalDate fromDate, final LocalDate toDate) {
		populateDashboardModelMap(fromDate, toDate);
	}

	public void updateAllDashboards(final LocalDate fromDate, final LocalDate toDate) {
		log.info("Updating All dashboards from {} to {}", fromDate, toDate);
		final AtomicReference<Double> totalOneDayReturn = new AtomicReference<>(0.0);
		Map<PredictionName, List<TickerPredictionStatus>> allStatusList = new ConcurrentHashMap<>();

		final List<String> tickerList = DatabaseUtils.getTickerList();
		fromDate.datesUntil(toDate).sorted(Comparator.reverseOrder()).forEach(localDate -> {
			if (dashboardModelMap.get(localDate) == null) {
				initializeDashboards(fromDate, toDate);
			}
		});
		fromDate.datesUntil(toDate).sorted(Comparator.reverseOrder()).forEach(localDate -> {
			Executors.newSingleThreadExecutor().submit(() -> {
				final DashboardModel dashboardModel = dashboardModelMap.get(localDate);
				dashboardModel.getPredictions().stream().forEach(v -> {
					try {
						List<TickerPredictionStatus> updateTopPredictedData = updateTopPredictedData(localDate,
								tickerList, dashboardModel, v);
						allStatusList.computeIfAbsent(v.getKey(), t -> new ArrayList<>())
								.addAll(updateTopPredictedData);
						updateMainHeader(allStatusList);
					} catch (ConfigurationException | StockApplicationThrowable | InterruptedException
							| ExecutionException e) {
						e.printStackTrace();
					}
				});
			});

		});

	}

	private void updateMainHeader(Map<PredictionName, List<TickerPredictionStatus>> allStatusList) {
		NumberFormat nf = NumberFormat.getInstance();
		StringBuilder headerText = new StringBuilder();
		// Compute the overall stats for all dates and for each prediction
		allStatusList.entrySet().forEach(e -> {
			OptionalDouble average = e.getValue().stream()
					.filter(a -> a.getActualEndPriceChange() > 0)
					.mapToDouble(TickerPredictionStatus::getActualEndPriceChange).average();
			OptionalDouble highAverage = e.getValue().stream()
					.filter(a -> a.getfHighChange() > 0)
					.mapToDouble(TickerPredictionStatus::getfHighChange).average();
			OptionalDouble lowAverage = e.getValue().stream()
					.filter(a -> a.getfLowChange() > 0)
					.mapToDouble(TickerPredictionStatus::getfLowChange).average();
			headerText.append(
					"   " + e.getKey() + " : " + nf.format(average.getAsDouble()) + " / "
							+ nf.format(highAverage.getAsDouble()) + " / "
							+ nf.format(lowAverage.getAsDouble()));
		});
		Platform.runLater(() -> mainHeader
				.setText(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME) + "  " + headerText.toString()));
	}

	private List<TickerPredictionStatus> updateTopPredictedData(final LocalDate date, final List<String> tickerList,
			final DashboardModel dashboardModel,
			Entry<PredictionName, TableView<TickerPredictionStatus>> v)
			throws ConfigurationException, StockApplicationThrowable, InterruptedException, ExecutionException {
		final NumberFormat numberFormat = NumberFormat.getInstance();
		List<TickerPredictionStatus> updatedTable = updatePredictedTableByDate(v.getKey(), date, tickerList);

		// Filter only the top tickers for this prediction
		final List<TickerPredictionStatus> topTickerList = updatedTable.stream()
				.filter(t -> t.getPredictedEndPriceChange(v.getKey()) != null)
				.sorted((t1, t2) -> t2.getPredictedEndPriceChange(v.getKey())
						.compareTo(t1.getPredictedEndPriceChange(v.getKey())))
				.limit(StockConstants.NO_OF_ROWS_TO_AVG).collect(Collectors.toList());

		// Calculate the Average Returns
		final OptionalDouble average = topTickerList.stream()
				.mapToDouble(TickerPredictionStatus::getActualEndPriceChange).average();
		final OptionalDouble highAverage = topTickerList.stream()
				.mapToDouble(TickerPredictionStatus::getfHighChange)
				.average();
		final OptionalDouble lowAverage = topTickerList.stream()
				.mapToDouble(TickerPredictionStatus::getfLowChange)
				.average();

		final StringBuilder headerText = new StringBuilder();
		headerText.append(date.format(DateTimeFormatter.ISO_DATE))
				.append(" [").append(v.getKey() + " : ")
				.append(numberFormat.format(average.getAsDouble()))
				.append(" / ").append(numberFormat.format(highAverage.getAsDouble()))
				.append(" / ").append(numberFormat.format(lowAverage.getAsDouble()))
				.append("] ");

		final ObservableList<TickerPredictionStatus> topPredictedData = FXCollections
				.observableArrayList(topTickerList);
		log.debug("Top actual data for {} is {} => {}", date, updatedTable.size(), topTickerList.size());
		Platform.runLater(() -> {
			v.getValue().setItems(topPredictedData);
			dashboardModel.getLabel(v.getKey()).setText(headerText.toString());
		});
		return topTickerList;
	}

	public List<TickerPredictionStatus> updatePredictedTableByDate(final PredictionName key,
			final LocalDate date, final List<String> tickerList)
			throws ConfigurationException, StockApplicationThrowable {
		log.info("Updating prediction table [{}] for [{}]", key, date);

		final List<TickerPredictionStatus> result = new ArrayList<>();
		final DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("MM/dd HH:mm:ss")
				.withZone(ZoneId.of("America/Chicago"));
		final long marketDate = StockUtils.getInstantAtTimeUTC(date, StockUtils.END_OF_MARKET).toEpochMilli();
		final DailyTickerUtils dailyTickerUtils = new DailyTickerUtils();

		BlackBox<PredictedTicker> predictedDB = DatabaseUtils.getDatabaseBlackBox();
		BlackBox<AnalyzedData> analyzedDB = DatabaseUtils.getDatabaseBlackBox();
		BlackBox<TickerData> tickerDB = DatabaseUtils.getDatabaseBlackBox();

		tickerList.forEach(ticker -> {
			log.debug("Updating {} for {}", ticker, date);
			try {
				final TickerPredictionStatus status = new TickerPredictionStatus(ticker, marketDate);

				// Predicted Ticker
				PredictedTicker pt = new PredictedTicker(ticker, marketDate, key);
				List<PredictedTicker> predictedTickers = predictedDB.fetch(pt);
				predictedTickers.stream().findFirst().ifPresent(predTicker -> {
					log.debug("Predicted Ticker {} {} : {}", ticker, key, predTicker);
					status.setPredictedEndPriceChange(key, predTicker.getPredictedEndPriceChange());
				});

				// Analyzed Data
				final List<AnalyzedData> analyzedDataList = analyzedDB.fetch(new AnalyzedData(ticker, marketDate));
				analyzedDataList.stream().findFirst().ifPresent(analyzedData -> {
					if (analyzedData.getOneDayEndPriceChange() != null) {
						status.setActualEndPriceChange(analyzedData.getOneDayEndPriceChange());
					}
					if (analyzedData.getFutureHigh() != null) {
						status.setfHighChange(analyzedData.getFutureHigh());
						if (analyzedData.getFutureHighDay() != null) {
							status.setHighDay(analyzedData.getFutureHighDay());
						}
					}
					if (analyzedData.getFutureLow() != null) {
						status.setfLowChange(analyzedData.getFutureLow());
					}
					if (analyzedData.getPrevEndPrice() != null) {
						status.setPrevEndPrice(analyzedData.getPrevEndPrice());
					}
					if (analyzedData.getOneDayEndPrice() != null) {
						status.setCurrEndPrice(analyzedData.getOneDayEndPrice());
					}
				});

				final List<TickerData> tickerData = tickerDB.fetch(new TickerData(ticker));
				if (!tickerData.isEmpty()) {
					status.setTickerType(tickerData.get(0).getType());
					status.setMic(tickerData.get(0).getMic());
					final Long lastFetchTime = Optional.ofNullable(tickerData.get(0).getLastFetchTime()).orElse(0L);
					final Instant instant = Instant.ofEpochMilli(lastFetchTime);
					status.setLastUpdated(dtFormatter.format(instant));
				}

				final Optional<DailyTicker> dailyTicker = dailyTickerUtils.getPreviousDailyTicker(new DailyTicker(
						ticker, marketDate), 0);
				if (dailyTicker.isPresent()) {
					final Optional<Long> volume = Optional.ofNullable(dailyTicker.get().getVolume());
					status.setVolume(volume.orElse(0L));
					if (analyzedDataList.isEmpty() && (dailyTicker.get().getEndPrice() != null)) {
						status.setPrevEndPrice(dailyTicker.get().getEndPrice());
					}
				}

				if (tickerData.isEmpty()) {
					log.info("Ticker {} not added as it is missing ticker data.",
							ticker);
				} else {
					// log.info("Updated {} for {} : {}", ticker, date, status);
					result.add(status);
				}

			} catch (Throwable e) {
				e.printStackTrace();
			}
		});
		log.info("Updated prediction table [{}] for [{}]", key, date);
		return result;
	}
}
