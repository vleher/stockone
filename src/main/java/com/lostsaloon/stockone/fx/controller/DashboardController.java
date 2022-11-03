package com.lostsaloon.stockone.fx.controller;

import java.io.IOException;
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
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.data.AnalyzedData;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.data.PredictedTicker;
import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.db.DailyTickerUtils;
import com.lostsaloon.stockone.exception.StockApplicationException;
import com.lostsaloon.stockone.fx.data.TickerPredictionStatus;
import com.lostsaloon.stockone.fx.ui.DashboardCurrencyCell;
import com.lostsaloon.stockone.fx.ui.DashboardDecimalCell;
import com.lostsaloon.stockone.utils.DatabaseUtils;
import com.lostsaloon.stockone.utils.StockConstants;
import com.lostsaloon.stockone.utils.StockUtils;

import org.apache.commons.configuration2.ex.ConfigurationException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

public class DashboardController {
	private static final Logger log = Logger.getLogger(DashboardController.class.getName());

	private final GridPane dashboardGrid;
	private final Label mainHeader;

	final Map<LocalDate, DashboardModel> dashboardModelMap = new HashMap<>();

	public DashboardController(final GridPane dashboardGrid, final VBox topPane, final Label mainHeader) {
		this.dashboardGrid = dashboardGrid;
		this.mainHeader = mainHeader;

		ColumnConstraints cc = new ColumnConstraints(100, topPane.getWidth() / 2, Double.MAX_VALUE, Priority.ALWAYS,
				HPos.LEFT, true);
		cc.setPercentWidth(50.0);
		dashboardGrid.getColumnConstraints().addAll(cc, cc);
	}

	public void populateDashboard(final LocalDate fromDate, final LocalDate toDate) {
		AtomicInteger rowIndex = new AtomicInteger(0);

		fromDate.datesUntil(toDate).sorted(Comparator.reverseOrder()).forEach(localDate -> {
			if (dashboardModelMap.get(localDate) == null) {
				Label label = new Label(localDate.format(DateTimeFormatter.ISO_DATE));
				TableView<TickerPredictionStatus> topPredictedOne = generateDashboardTable();
				TableView<TickerPredictionStatus> topPredictedTwo = generateDashboardTable();
				Label secondLabel = new Label();

				RowConstraints rcLabel = new RowConstraints(30, 40, Double.MAX_VALUE, Priority.ALWAYS, VPos.CENTER,
						true);
				RowConstraints rcTable = new RowConstraints(
						32 * StockConstants.NUMBER_OF_ROWS,
						32 * StockConstants.NUMBER_OF_ROWS, Double.MAX_VALUE, Priority.ALWAYS,
						VPos.CENTER, true);
				dashboardGrid.getRowConstraints().addAll(rcLabel, rcTable);
				dashboardGrid.add(label, 0, rowIndex.get(), 1, 1);
				dashboardGrid.add(secondLabel, 1, rowIndex.getAndIncrement(), 1, 1);
				dashboardGrid.add(topPredictedOne, 0, rowIndex.get());
				dashboardGrid.add(topPredictedTwo, 1, rowIndex.getAndIncrement());

				dashboardModelMap.put(localDate,
						new DashboardModel(localDate, label, secondLabel, topPredictedOne,
								topPredictedTwo));
			}
		});
	}

	private TableView<TickerPredictionStatus> generateDashboardTable() {
		final List<TableColumn<TickerPredictionStatus, ?>> actualColumns = getDashboardTableColumns();

		final TableView<TickerPredictionStatus> tableRows = new TableView<>();
		tableRows.getColumns().addAll(actualColumns);

		tableRows.setOnMouseClicked(event -> {
			if (event.getClickCount() == 2) {
				openFidelityPage(tableRows.getSelectionModel().getSelectedItem());
			}
		});
		tableRows.setOnKeyReleased(event -> {
			if (KeyCode.ENTER.equals(event.getCode())) {
				openFidelityPage(tableRows.getSelectionModel().getSelectedItem());
			}
		});
		final List<TickerPredictionStatus> rowList = new ArrayList<>();
		final ObservableList<TickerPredictionStatus> rowData = FXCollections
				.observableArrayList(rowList);
		tableRows.setItems(rowData);

		return tableRows;
	}

	private List<TableColumn<TickerPredictionStatus, ?>> getDashboardTableColumns() {
		final TableColumn<TickerPredictionStatus, String> tickerColumn = new TableColumn<>("Ticker");
		final TableColumn<TickerPredictionStatus, Double> predOneEPChangeColumn = new TableColumn<>(
				"Pred 1");
		final TableColumn<TickerPredictionStatus, Double> predTwoEPChangeColumn = new TableColumn<>(
				"Pred 2");
		final TableColumn<TickerPredictionStatus, Double> actEPChangeColumn = new TableColumn<>(
				"Actual");
		final TableColumn<TickerPredictionStatus, Double> prevEPColumn = new TableColumn<>("Prev");
		final TableColumn<TickerPredictionStatus, Double> currEPColumn = new TableColumn<>("Curr");
		final TableColumn<TickerPredictionStatus, Double> fHighColumn = new TableColumn<>("High");
		final TableColumn<TickerPredictionStatus, Double> fLowColumn = new TableColumn<>("Low");
		final TableColumn<TickerPredictionStatus, String> typeColumn = new TableColumn<>("Type");
		final TableColumn<TickerPredictionStatus, String> micColumn = new TableColumn<>("Mic");
		final TableColumn<TickerPredictionStatus, Long> volumeColumn = new TableColumn<>("Vol");
		final TableColumn<TickerPredictionStatus, String> updateColumn = new TableColumn<>("Update");

		tickerColumn.setCellValueFactory(param -> param.getValue().tickerProperty());
		tickerColumn.setPrefWidth(60.0);
		predOneEPChangeColumn
				.setCellValueFactory(
						param -> param.getValue().predictedOneEndPriceChangeProperty().asObject());
		predOneEPChangeColumn.setCellFactory(param -> new DashboardDecimalCell());
		predOneEPChangeColumn.setPrefWidth(70.0);
		predTwoEPChangeColumn
				.setCellValueFactory(
						param -> param.getValue().predictedTwoEndPriceChangeProperty().asObject());
		predTwoEPChangeColumn.setCellFactory(param -> new DashboardDecimalCell());
		predTwoEPChangeColumn.setPrefWidth(70.0);
		actEPChangeColumn.setCellValueFactory(
				param -> param.getValue().actualEndPriceChangeProperty().asObject());
		actEPChangeColumn.setCellFactory(param -> new DashboardDecimalCell());
		actEPChangeColumn.setPrefWidth(70.0);
		prevEPColumn.setCellValueFactory(param -> param.getValue().prevEndPriceProperty().asObject());
		prevEPColumn.setCellFactory(param -> new DashboardCurrencyCell());
		prevEPColumn.setPrefWidth(70.0);
		currEPColumn.setCellValueFactory(param -> param.getValue().currEndPriceProperty().asObject());
		currEPColumn.setCellFactory(param -> new DashboardCurrencyCell());
		currEPColumn.setPrefWidth(70.0);
		typeColumn.setCellValueFactory(param -> param.getValue().tickerTypeProperty());
		micColumn.setCellValueFactory(param -> param.getValue().micProperty());
		micColumn.setPrefWidth(70.0);
		volumeColumn.setCellValueFactory(param -> param.getValue().volumeProperty().asObject());
		fHighColumn.setCellValueFactory(param -> param.getValue().fHighChangeProperty().asObject());
		fHighColumn.setCellFactory(param -> new DashboardDecimalCell());
		fHighColumn.setPrefWidth(70.0);
		fLowColumn.setCellValueFactory(param -> param.getValue().fLowChangeProperty().asObject());
		fLowColumn.setCellFactory(param -> new DashboardDecimalCell());
		fLowColumn.setPrefWidth(70.0);
		updateColumn.setCellValueFactory(param -> param.getValue().lastUpdatedProperty());
		updateColumn.setPrefWidth(100.0);

		return Arrays.asList(tickerColumn,
				predOneEPChangeColumn,
				predTwoEPChangeColumn,
				actEPChangeColumn, prevEPColumn, currEPColumn,
				fHighColumn, fLowColumn, typeColumn, micColumn, volumeColumn, updateColumn);
	}

	private void openFidelityPage(final TickerPredictionStatus selectedItem) {
		final Runtime runtime = Runtime.getRuntime();
		final String urlString = "https://screener.fidelity.com/ftgw/etf/gotoCL/snapshot/advancedChart.jhtml?symbols="
				+ selectedItem.getTicker();
		try {
			runtime.exec("xdg-open " + urlString);
		} catch (final IOException e) {
			log.warning(e.getMessage());
		}
	}

	public void updateDashboard(final LocalDate fromDate, final LocalDate toDate) {
		final AtomicReference<Double> totalPredOneOneDayReturn = new AtomicReference<>(0.0);
		final AtomicReference<Double> totalPredOneHighReturn = new AtomicReference<>(0.0);
		final AtomicReference<Double> totalPredOneLowReturn = new AtomicReference<>(0.0);
		final AtomicReference<Double> totalPredTwoOneDayReturn = new AtomicReference<>(0.0);
		final AtomicReference<Double> totalPredTwoHighReturn = new AtomicReference<>(0.0);
		final AtomicReference<Double> totalPredTwoLowReturn = new AtomicReference<>(0.0);
		final AtomicInteger totalOneCount = new AtomicInteger(0);
		final AtomicInteger totalHighCount = new AtomicInteger(0);
		final AtomicInteger totalLowCount = new AtomicInteger(0);

		final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		final NumberFormat numberFormat = NumberFormat.getNumberInstance();

		populateDashboard(fromDate, toDate);

		fromDate.datesUntil(toDate).sorted(Comparator.reverseOrder()).forEach(localDate -> {
			final StringBuilder headerOneText = new StringBuilder();
			final StringBuilder headerTwoText = new StringBuilder();

			DashboardModel dashboardModel = dashboardModelMap.get(localDate);
			final Label headerOne = dashboardModel.getLabel();
			final Label headerTwo = dashboardModel.getSecondLabel();
			headerOneText.append(localDate.format(DateTimeFormatter.ISO_DATE));

			final TableView<TickerPredictionStatus> topPredictedOne = dashboardModel
					.getTopPredictedOne();
			final List<TickerPredictionStatus> topPredictedOneList = getTopPredictedOneList(localDate);
			final ObservableList<TickerPredictionStatus> topPredictedOneData = FXCollections
					.observableArrayList(topPredictedOneList);
			log.fine("Top actual data for " + localDate + " is " + topPredictedOneData.size());
			topPredictedOne.setItems(topPredictedOneData);

			final TableView<TickerPredictionStatus> topPredictedTwo = dashboardModel
					.getTopPredictedTwo();
			final List<TickerPredictionStatus> topPredictedTwoList = getTopPredictedTwoList(localDate);
			final ObservableList<TickerPredictionStatus> topPredictedTwoData = FXCollections
					.observableArrayList(topPredictedTwoList);
			topPredictedTwo.setItems(topPredictedTwoData);
			log.fine("Top predicted data for " + localDate + " is " + topPredictedTwoData.size());

			final List<TickerPredictionStatus> predOneRowsToAvg = topPredictedOneList.stream()
					.sorted(Comparator
							.comparingDouble(TickerPredictionStatus::getPredictedOneEndPriceChange)
							.reversed())
					.filter(tickerPredictionStatus -> tickerPredictionStatus.getCurrEndPrice() > 0.0)
					.limit(StockConstants.NO_OF_ROWS_TO_AVG).collect(Collectors.toList());
			List<TickerPredictionStatus> predTwoRowsToAvg = topPredictedTwoList.stream()
					.sorted(Comparator
							.comparingDouble(TickerPredictionStatus::getPredictedTwoEndPriceChange)
							.reversed())
					.filter(tickerPredictionStatus -> tickerPredictionStatus.getCurrEndPrice() > 0.0)
					.limit(StockConstants.NO_OF_ROWS_TO_AVG).collect(Collectors.toList());
			final OptionalDouble avgPredictedOneReturn = calculateAverageReturn(predOneRowsToAvg);
			final OptionalDouble avgPredictedTwoReturn = calculateAverageReturn(predTwoRowsToAvg);
			headerOneText.append("   ");
			if (avgPredictedOneReturn.isPresent()) {
				headerOneText.append(" 1DR: ")
						.append(numberFormat.format(avgPredictedOneReturn.getAsDouble()));
				totalPredOneOneDayReturn.updateAndGet(v -> v + avgPredictedOneReturn.getAsDouble());
			}
			if (avgPredictedTwoReturn.isPresent()) {
				headerTwoText.append(" 1DR: ")
						.append(numberFormat.format(avgPredictedTwoReturn.getAsDouble()));
				totalPredTwoOneDayReturn.updateAndGet(v -> v + avgPredictedTwoReturn.getAsDouble());
				if (avgPredictedTwoReturn.getAsDouble() > 0.000001) {
					totalOneCount.incrementAndGet();
				}
			}

			final OptionalDouble avgPredOneHighDay = calculateAverageHighReturn(predOneRowsToAvg);
			final OptionalDouble avgPredTwoHighDay = calculateAverageHighReturn(predTwoRowsToAvg);
			if (avgPredOneHighDay.isPresent()) {
				headerOneText.append(" High: ")
						.append(numberFormat.format(avgPredOneHighDay.getAsDouble()));
				totalPredOneHighReturn.updateAndGet(v -> v + avgPredOneHighDay.getAsDouble());
			}
			if (avgPredTwoHighDay.isPresent()) {
				headerTwoText.append(" High: ")
						.append(numberFormat.format(avgPredTwoHighDay.getAsDouble()));
				totalPredTwoHighReturn.updateAndGet(v -> v + avgPredTwoHighDay.getAsDouble());
				if (avgPredTwoHighDay.getAsDouble() > 0.000001) {
					totalHighCount.incrementAndGet();
				}
			}

			final OptionalDouble avgPredOneLowDay = calculateAverageLowReturn(predOneRowsToAvg);
			final OptionalDouble avgPredTwoLowDay = calculateAverageLowReturn(predTwoRowsToAvg);
			if (avgPredOneLowDay.isPresent()) {
				headerOneText.append(" Low: ")
						.append(numberFormat.format(avgPredOneLowDay.getAsDouble()));
				totalPredOneLowReturn.updateAndGet(v -> v + avgPredOneLowDay.getAsDouble());
			}
			if (avgPredTwoLowDay.isPresent()) {
				headerTwoText.append("  Low: ")
						.append(numberFormat.format(avgPredTwoLowDay.getAsDouble()));
				totalPredTwoLowReturn.updateAndGet(v -> v + avgPredTwoLowDay.getAsDouble());
				if (avgPredTwoLowDay.getAsDouble() > 0.000001) {
					totalLowCount.incrementAndGet();
				}
			}

			buildHeaderText(headerOneText, predOneRowsToAvg);
			buildHeaderText(headerTwoText, predTwoRowsToAvg);

			headerOne.setText(headerOneText.toString());
			headerTwo.setText(headerTwoText.toString());
			log.fine("Updating dashboard data for " + localDate);
		});

		final String mainHeader = formatter.format(LocalDateTime.now()) + " One: " + " 1DR ("
				+ totalOneCount.get()
				+ ") " + numberFormat.format(totalPredOneOneDayReturn.get() / totalOneCount.get())
				+ " High ("
				+ totalHighCount.get() + ") "
				+ numberFormat.format(totalPredOneHighReturn.get() / totalHighCount.get())
				+ " Low (" + totalLowCount.get() + ") "
				+ numberFormat.format(totalPredOneLowReturn.get() / totalLowCount.get())
				+ "      Two:  1DR("
				+ totalOneCount.get() + "): "
				+ numberFormat.format(totalPredTwoOneDayReturn.get() / totalOneCount.get()) + " High ("
				+ totalHighCount.get() + "): "
				+ numberFormat.format(totalPredTwoHighReturn.get() / totalHighCount.get()) + " Low ("
				+ totalLowCount.get() + "): "
				+ numberFormat.format(totalPredTwoLowReturn.get() / totalLowCount.get());
		log.info("Stats: Rows:" + StockConstants.NUMBER_OF_ROWS + " Days:"
				+ StockConstants.DAYS_ANALYZED_FOR_PREDICTION
				+ "  " + mainHeader);
		this.mainHeader.setText(mainHeader);
	}

	private List<TickerPredictionStatus> getTopPredictedOneList(final LocalDate localDate) {
		List<TickerPredictionStatus> result = new ArrayList<>();
		try {
			final List<String> tickerList = DatabaseUtils.getTickerList();
			final BlackBox<PredictedTicker> predictedDB = DatabaseUtils.getDatabaseBlackBox();

			final List<PredictedTicker> rowList = new ArrayList<>();
			tickerList.forEach(s -> {
				final PredictedTicker row = new PredictedTicker(s,
						StockUtils.getInstantAtTimeUTC(localDate, StockUtils.END_OF_MARKET)
								.toEpochMilli());
				rowList.add(row);
			});
			final List<PredictedTicker> predictedTickerList = predictedDB.fetch(rowList);
			result = getTopPredictedList(predictedTickerList, 1);
		} catch (StockApplicationException | ConfigurationException | BlackBoxException e) {
			log.warning(e.getMessage());
		}

		return result;
	}

	private List<TickerPredictionStatus> getTopPredictedTwoList(final LocalDate localDate) {
		List<TickerPredictionStatus> result = new ArrayList<>();
		try {
			final List<String> tickerList = DatabaseUtils.getTickerList();
			final BlackBox<PredictedTicker> predictedDB = DatabaseUtils.getDatabaseBlackBox();

			final List<PredictedTicker> rowList = new ArrayList<>();
			tickerList.forEach(s -> {
				final PredictedTicker row = new PredictedTicker(s,
						StockUtils.getInstantAtTimeUTC(localDate, StockUtils.END_OF_MARKET)
								.toEpochMilli());
				rowList.add(row);
			});
			final List<PredictedTicker> predictedTickerList = predictedDB.fetch(rowList);
			result = getTopPredictedList(predictedTickerList, 2);
		} catch (StockApplicationException | ConfigurationException | BlackBoxException e) {
			log.warning(e.getMessage());
		}
		return result;
	}

	private OptionalDouble calculateAverageReturn(final List<TickerPredictionStatus> statusList) {
		return statusList.stream().mapToDouble(TickerPredictionStatus::getActualEndPriceChange)
				.average();
	}

	private OptionalDouble calculateAverageHighReturn(final List<TickerPredictionStatus> statusList) {
		return statusList.stream().mapToDouble(TickerPredictionStatus::getfHighChange).average();
	}

	private OptionalDouble calculateAverageLowReturn(final List<TickerPredictionStatus> statusList) {
		return statusList.stream().mapToDouble(TickerPredictionStatus::getfLowChange).average();
	}

	private void buildHeaderText(final StringBuilder headerString,
			final List<TickerPredictionStatus> predictionStatusList) {
		List<TickerPredictionStatus> topList = predictionStatusList.stream()
				.filter(tickerPredictionStatus -> tickerPredictionStatus
						.getActualEndPriceChange() > 1.033)
				.collect(Collectors.toList());
		headerString.append(" [ ");
		topList.forEach(tickerPredictionStatus -> headerString
				.append(tickerPredictionStatus.getTicker()).append(" "));
		headerString.append("] ");

		topList = predictionStatusList.stream()
				.filter(tickerPredictionStatus -> tickerPredictionStatus.getfHighChange() > 1.033)
				.collect(Collectors.toList());
		headerString.append(" [ ");
		topList.forEach(tickerPredictionStatus -> headerString
				.append(tickerPredictionStatus.getTicker()).append(" "));
		headerString.append("] ");

		topList = predictionStatusList.stream()
				.filter(tickerPredictionStatus -> tickerPredictionStatus.getfLowChange() > 1.033)
				.collect(Collectors.toList());
		headerString.append(" [ ");
		topList.forEach(tickerPredictionStatus -> headerString
				.append(tickerPredictionStatus.getTicker()).append(" "));
		headerString.append("]");
	}

	private List<TickerPredictionStatus> getTopPredictedList(
			final List<PredictedTicker> predictedTickerList,
			int prediction)
			throws StockApplicationException, ConfigurationException {
		final List<TickerPredictionStatus> result = new ArrayList<>();
		List<PredictedTicker> topList;

		if (prediction == 1) {
			topList = predictedTickerList.stream()
					.filter(predictedTicker -> predictedTicker.getPredictedOneEndPriceChange() != null)
					.sorted(Comparator.comparingDouble(PredictedTicker::getPredictedOneEndPriceChange)
							.reversed())
					.limit(StockConstants.NUMBER_OF_ROWS).collect(Collectors.toList());
		} else {
			topList = predictedTickerList.stream()
					.filter(predictedTicker -> predictedTicker.getPredictedTwoEndPriceChange() != null)
					.sorted(Comparator.comparingDouble(PredictedTicker::getPredictedTwoEndPriceChange)
							.reversed())
					.limit(StockConstants.NUMBER_OF_ROWS).collect(Collectors.toList());
		}

		final BlackBox<AnalyzedData> analyzedDB = DatabaseUtils.getDatabaseBlackBox();
		final BlackBox<TickerData> tickerDB = DatabaseUtils.getDatabaseBlackBox();
		final DailyTickerUtils dailyTickerUtils = new DailyTickerUtils();
		topList.forEach(predictedTicker -> {
			try {
				final List<AnalyzedData> analyzedDataList = analyzedDB
						.fetch(new AnalyzedData(predictedTicker.getTicker(),
								predictedTicker.getMarketDate()));
				final TickerPredictionStatus status = new TickerPredictionStatus(
						predictedTicker.getTicker(),
						predictedTicker.getMarketDate());
				if (predictedTicker.getPredictedOneEndPriceChange() != null)
					status.setPredictedOneEndPriceChange(
							predictedTicker.getPredictedOneEndPriceChange());
				if (predictedTicker.getPredictedTwoEndPriceChange() != null)
					status.setPredictedTwoEndPriceChange(
							predictedTicker.getPredictedTwoEndPriceChange());

				analyzedDataList.stream().findFirst().ifPresent(analyzedData -> {
					if (analyzedData.getOneDayEndPriceChange() != null) {
						status.setActualEndPriceChange(analyzedData.getOneDayEndPriceChange());
					}

					if (analyzedData.getFutureHigh() != null) {
						status.setfHighChange(analyzedData.getFutureHigh());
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

				final List<TickerData> tickerData = tickerDB
						.fetch(new TickerData(predictedTicker.getTicker()));
				final DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("MM/dd HH:mm:ss")
						.withZone(ZoneId.of("America/Chicago"));
				if (!tickerData.isEmpty()) {
					status.setTickerType(tickerData.get(0).getType());
					status.setMic(tickerData.get(0).getMic());
					final Long lastFetchTime = Optional.ofNullable(tickerData.get(0).getLastFetchTime())
							.orElse(0L);
					final Instant instant = Instant.ofEpochMilli(lastFetchTime);
					status.setLastUpdated(dtFormatter.format(instant));
				}

				final Optional<DailyTicker> dailyTicker = dailyTickerUtils.getPreviousDailyTicker(
						new DailyTicker(predictedTicker.getTicker(), predictedTicker.getMarketDate()),
						0);
				if (dailyTicker.isPresent()) {
					final Optional<Long> volume = Optional.ofNullable(dailyTicker.get().getVolume());
					status.setVolume(volume.orElse(0L));
					if (analyzedDataList.isEmpty() && (dailyTicker.get().getEndPrice() != null)) {
						status.setPrevEndPrice(dailyTicker.get().getEndPrice());
					}
				}

				if (tickerData.isEmpty()) {
					log.info("Ticker " + predictedTicker.getTicker()
							+ " not added as it is missing ticker data.");
				} else {
					result.add(status);
				}
			} catch (BlackBoxException | StockApplicationException | ConfigurationException e) {
				log.warning(e.getMessage());
			}

		});
		return result;
	}

}
