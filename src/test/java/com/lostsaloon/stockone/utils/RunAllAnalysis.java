package com.lostsaloon.stockone.utils;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.analyzer.StockAnalyzer;
import com.lostsaloon.stockone.data.AnalyzedData;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.db.DatabaseCleaner;
import com.lostsaloon.stockone.exception.StockApplicationThrowable;
import com.lostsaloon.stockone.predicted.StockPredictorOne;
import com.lostsaloon.stockone.predicted.StockPredictorTwo;
import com.lostsaloon.stockone.predicted.TickerMetrics;

import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.commons.lang3.tuple.MutablePair;
import org.junit.jupiter.api.Test;

public class RunAllAnalysis {

	public static final double PERFORMANCE = 1.1;

	@Test
	public void runAllStockPrediction() throws Exception {
		final List<String> tickerList = DatabaseUtils.getTickerList();
		runPredictionFor(tickerList);
	}

	private void runPredictionFor(final List<String> tickerList) {
		final LocalDate now = LocalDate.now();
		final LocalDate fromDate = now.minusDays(StockConstants.NO_OF_DAYS_DASH);

		tickerList.stream().forEach(tickerName -> {
			fromDate.datesUntil(now.plusDays(StockConstants.DAYS_TO_ADD_DASH)).forEach(localDate -> {
				final Long marketDate = StockUtils
						.getInstantAtTimeUTC(localDate, StockUtils.END_OF_MARKET).toEpochMilli();
				// final StockAnalyzer stockAnalyzer = new StockAnalyzer(tickerName,
				// marketDate);
				// stockAnalyzer.run();
				// final StockPredictorOne stockPredictorOne =
				// new StockPredictorOne(tickerName, marketDate);
				// stockPredictorOne.run();
				final StockPredictorTwo stockPredictorTwo = new StockPredictorTwo(tickerName, marketDate);
				stockPredictorTwo.run();
			});
		});
	}

	@Test
	public void runStockPredictionFor() {
		final List<String> tickerList = Arrays.asList("ASRE");
		runPredictionFor(tickerList);
	}

	@Test
	public void cleanLowVolumeStock() throws InterruptedException {
		final DatabaseCleaner databaseCleaner = new DatabaseCleaner();
		final List<String> tickerList = DatabaseUtils.getTickerList();
		tickerList.parallelStream().forEach(s -> {
			try {
				databaseCleaner.deleteNoVolumeTicker(s);
			} catch (StockApplicationThrowable | ConfigurationException | BlackBoxException e) {
				e.printStackTrace();
			}
		});

		for (int i = 0; i < 200000; i++) {
			Thread.sleep(10);
		}
	}

	@Test
	public void printAverageMetrics() {
		//final List<String> tickerList = DatabaseUtils.getTickerList();
		List<String> tickerList = Arrays.asList("SOUN");
		final LocalDate now = LocalDate.now();
		final LocalDate fromDate = now.minusDays(StockConstants.NO_OF_DAYS_DASH);
		NumberFormat nf = NumberFormat.getInstance();

		final List<String> lines = new ArrayList<>();
		String headerText = "|ticker|date|SMA|WMA|UB|LB|BW|EPM|EPWM|HPM|HPWM|OPM|OPWM|MACD|ATR|VM|VWM|AV|LPM|LPWM|ROC|WROC|RSI|NOB|HPMA|";
		lines.add(headerText);
		tickerList.parallelStream().forEach(tickerName -> {
			fromDate.datesUntil(now.plusDays(StockConstants.DAYS_TO_ADD_DASH)).forEach(localDate -> {
				final Long marketDate = StockUtils
					.getInstantAtTimeUTC(localDate, StockUtils.END_OF_MARKET).toEpochMilli();
				try {
					List<DailyTicker> dailyTickerData = getDailyTickerData(tickerName, marketDate, 1,
						StockConstants.NO_OF_ROWS_TO_AVG);
					TickerMetrics tickerMetrics = new TickerMetrics(tickerName, dailyTickerData);
					StringBuilder lineString = new StringBuilder();
					if (tickerMetrics.getSimpleMovingAverage() > StockConstants.ENDPRICE_THRESHOLD && tickerMetrics.getAverageVolume() > StockConstants.VOLUME_THRESHOLD) {
						lineString.append("|").append(tickerName).append("|")
							.append(localDate).append("|")
							.append(nf.format(tickerMetrics.getSimpleMovingAverage())).append("|")
							.append(nf.format(tickerMetrics.getWeightedMovingAverage())).append("|")
							.append(nf.format(tickerMetrics.getUpperBand())).append("|")
							.append(nf.format(tickerMetrics.getLowerBand())).append("|")
							.append(nf.format(tickerMetrics.getBandWidth())).append("|")
							.append(nf.format(tickerMetrics.getEndPriceMomentum())).append("|")
							.append(nf.format(tickerMetrics.getEndPriceWeightedMomentum())).append("|")
							.append(nf.format(tickerMetrics.getHighPriceMomentum())).append("|")
							.append(nf.format(tickerMetrics.getHighPriceWeightedMomentum())).append("|")
							.append(nf.format(tickerMetrics.getOpenPriceMomentum())).append("|")
							.append(nf.format(tickerMetrics.getOpenPriceWeightedMomentum())).append("|")
							.append(nf.format(tickerMetrics.getMacd())).append("|")
							.append(nf.format(tickerMetrics.getAtr())).append("|")
							.append(nf.format(tickerMetrics.getVolumeMomentum())).append("|")
							.append(nf.format(tickerMetrics.getVolumeWeightedMomentum())).append("|")
							.append(nf.format(tickerMetrics.getAverageVolume())).append("|")
							.append(nf.format(tickerMetrics.getLowPriceMomentum())).append("|")
							.append(nf.format(tickerMetrics.getLowPriceWeightedMomentum())).append("|")
							.append(nf.format(tickerMetrics.getRateOfChange())).append("|")
							.append(nf.format(tickerMetrics.getWeightedRateOfChange())).append("|")
							.append(nf.format(tickerMetrics.getRelativeStrengthIndicator())).append("|")
							.append(nf.format(tickerMetrics.getNoOfBottoms())).append("|")
							.append(nf.format(tickerMetrics.getHighPriceMovingAverage())).append("|");
						lines.add(lineString.toString());
					}
				} catch (BlackBoxException | ConfigurationException | StockApplicationThrowable e) {
					e.printStackTrace();
				}
			});
		});
		writeToFile(lines, false);
	}

	private String fstr(final Double number) {
		return String.format("%.2f", number);
	}

	protected List<DailyTicker> getDailyTickerData(final String tickerName, final Long marketDate,
			final int days, final int daysAnalyzedForPrediction)
			throws BlackBoxException, StockApplicationThrowable, ConfigurationException {
		final List<DailyTicker> dailyTickerList = new ArrayList<>();
		// get the previous n days of daily ticker data
		for (int i = days; i <= (days + (daysAnalyzedForPrediction * 3)); i++) {
			final Optional<DailyTicker> dailyTickerData = getDailyTickerData(tickerName, marketDate, i);
			dailyTickerData.ifPresent(dailyTickerList::add);
			if (dailyTickerList.size() >= daysAnalyzedForPrediction) {
				break;
			}
		}
		// calculate metrics for the data
		return dailyTickerList.stream().sorted(Comparator.comparing(DailyTicker::getMarketDate))
				.limit(daysAnalyzedForPrediction).collect(Collectors.toList());
	}

	private Optional<DailyTicker> getDailyTickerData(final String tickerName, final Long marketDate,
			final int noOfDays)
			throws BlackBoxException, StockApplicationThrowable, ConfigurationException {
		final BlackBox<DailyTicker> dailyTickerBlackBox = DatabaseUtils.getDatabaseBlackBox();
		final Instant startDate = Instant.ofEpochMilli(marketDate).minus(noOfDays, ChronoUnit.DAYS);

		final DailyTicker row = new DailyTicker(tickerName, startDate.toEpochMilli());
		final List<DailyTicker> tickerList = dailyTickerBlackBox.fetch(row);
		if (tickerList.isEmpty()) {
			return Optional.empty();
		}
		return Optional.ofNullable(tickerList.get(0));
	}

	public static List<Double> generateSequenceBigDecimal(final BigDecimal start,
			final BigDecimal end, final BigDecimal step) {
		return Stream.iterate(start, d -> d.compareTo(end) <= 0, d -> d.add(step))
				.mapToDouble(BigDecimal::doubleValue).boxed().collect(Collectors.toList());
	}

	private String getKey(final double rsi, final int b) {
		return rsi + ":" + b;
	}

	private void writeToFile(final List<String> lines, final boolean append) {
		try (FileOutputStream fos = new FileOutputStream("./tickerdata.csv", append);
				BufferedOutputStream bos = new BufferedOutputStream(fos)) {
			// write byte array to file
			lines.stream().forEach(l -> {
				try {
					bos.write(l.getBytes());
					bos.write("\n".getBytes());
				} catch (final IOException e) {
					e.printStackTrace();
				}
			});
		} catch (final IOException e) {
			e.printStackTrace();
		}
	}

	private void addAndAverageLeft(final Map<Integer, MutablePair<Double, Double>> pairMap,
			final int floor, final Double additive) {
		pairMap.putIfAbsent(floor, new MutablePair<>(additive, 1.000000));
		pairMap.computeIfPresent(floor, (k, v) -> {
			v.setLeft((v.getLeft() + additive) / 2);
			v.setRight(v.getRight() + 1.0000);
			return v;
		});
	}

	protected boolean isBetween(final double openPriceMomentum, final double v, final double v2) {
		return (openPriceMomentum > v) && (openPriceMomentum < v2);
	}

	private void addBothLeftAndRight(final Map<Integer, MutablePair<Double, Double>> totalRsi,
			final Map.Entry<Integer, MutablePair<Double, Double>> e) {
		totalRsi.putIfAbsent(e.getKey(), new MutablePair<>(0.0, 0.0));
		totalRsi.computeIfPresent(e.getKey(), (k, v) -> {
			if ((v.getLeft() > 0) || (v.getRight() > 0)) {
				v.setLeft((v.getLeft() + e.getValue().getLeft()) / 2);
				v.setRight((v.getRight() + e.getValue().getRight()) / 2);
			} else {
				v.setLeft(v.getLeft() + e.getValue().getLeft());
				v.setRight(v.getRight() + e.getValue().getRight());
			}
			return v;
		});
	}

	private List<Map.Entry<Integer, MutablePair<Double, Double>>> getSortedList(
			final Map<Integer, MutablePair<Double, Double>> totalVol) {
		return totalVol.entrySet().stream().filter(o -> o.getValue().getLeft() > 0)
				.sorted(Comparator.comparing(o -> o.getValue().getLeft()))
				.collect(Collectors.toList());
	}

	private void addAndAverageRight(final Map<Integer, MutablePair<Double, Double>> pairMap,
			final int floor, final Double additive) {
		pairMap.putIfAbsent(floor, new MutablePair<>(0.0, additive));
		pairMap.computeIfPresent(floor, (k, v) -> {
			v.setRight((v.getRight() + additive) / 2);
			return v;
		});
	}

	private String getKey(final LocalDate localDate, final Double rsi, final int b) {
		return rsi + ":" + b + ":" + localDate.toString();
	}
}
