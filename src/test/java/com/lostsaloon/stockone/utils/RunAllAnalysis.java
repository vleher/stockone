package com.lostsaloon.stockone.utils;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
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
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.dydabo.blackbox.BlackBox;
import com.dydabo.blackbox.BlackBoxException;
import com.lostsaloon.stockone.analyzer.StockAnalyzer;
import com.lostsaloon.stockone.data.AnalyzedData;
import com.lostsaloon.stockone.data.DailyTicker;
import com.lostsaloon.stockone.data.TickerData;
import com.lostsaloon.stockone.db.DatabaseCleaner;
import com.lostsaloon.stockone.exception.StockApplicationException;
import com.lostsaloon.stockone.predicted.StockPredictorOne;
import com.lostsaloon.stockone.predicted.StockPredictorTwo;
import com.lostsaloon.stockone.predicted.TickerMetrics;

import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.commons.lang3.tuple.MutablePair;
import org.junit.jupiter.api.Test;

public class RunAllAnalysis {

	public static final double PERFORMANCE = 1.1;
	private static final Logger log = Logger.getLogger(RunAllAnalysis.class.getName());

	@Test
	public void runAllStockPrediction() throws Exception {
		final List<String> tickerList = DatabaseUtils.getTickerList();
		runPredictionFor(tickerList);
	}

	private void runPredictionFor(final List<String> tickerList) {
		final LocalDate now = LocalDate.now();
		final LocalDate fromDate = now.minusDays(StockConstants.NO_OF_DAYS_DASH);

		tickerList.parallelStream().forEach(tickerName -> {
			fromDate.datesUntil(now.plusDays(2)).forEach(localDate -> {
				final Long marketDate = StockUtils.getInstantAtTimeUTC(localDate, StockUtils.END_OF_MARKET)
						.toEpochMilli();
				final StockAnalyzer stockAnalyzer = new StockAnalyzer(tickerName, marketDate);
				stockAnalyzer.run();
				final StockPredictorOne stockPredictorOne = new StockPredictorOne(tickerName, marketDate);
				stockPredictorOne.run();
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
				databaseCleaner.deleteLowVolumeTicker(s);
			} catch (StockApplicationException | ConfigurationException | BlackBoxException e) {
				e.printStackTrace();
			}
		});

		for (int i = 0; i < 200000; i++) {
			Thread.sleep(10);
		}

	}

	@Test
	public void printTickersByMetrics() throws StockApplicationException, ConfigurationException {
		final BlackBox<TickerData> tickerDataBlackBox = DatabaseUtils.getDatabaseBlackBox();
		// get all tickers and get all daily ticker data
		final List<String> tickerList = DatabaseUtils.getTickerList();
		final LocalDate fromDate = LocalDate.now().minusDays(StockConstants.NO_OF_DAYS_DASH);

		final StringBuilder fileContent = new StringBuilder();
		final List<StockMetrics> stockMetricsList = new ArrayList<>();
		final DateTimeFormatter df = DateTimeFormatter.ofPattern("MM/dd");

		final Map<LocalDate, List<StockMetrics>> prevHigh = new HashMap<>();
		final Map<String, StockMetrics> totalMetrics = new HashMap<>();

		fromDate.datesUntil(LocalDate.now()).forEach(localDate -> {
			stockMetricsList.clear();

			final long marketDate = StockUtils.getInstantAtTimeUTC(localDate, StockUtils.END_OF_MARKET).toEpochMilli();
			final Map<String, TickerMetrics> allMetrics = new HashMap<>();
			tickerList.parallelStream().filter(s -> {
				try {
					final List<TickerData> tickerData = tickerDataBlackBox.fetch(new TickerData(s));
					return !tickerData.isEmpty();
				} catch (final BlackBoxException e) {
					e.printStackTrace();
				}
				return false;
			}).forEach(tickerName -> {
				try {
					final List<DailyTicker> dailyTickerList = new ArrayList<>();
					// get the previous n days of daily ticker data
					for (int i = 1; i <= StockConstants.DAYS_ANALYZED_FOR_PREDICTION; i++) {
						final Optional<DailyTicker> dailyTickerData = getDailyTickerData(tickerName, marketDate, i);
						dailyTickerData.ifPresent(dailyTickerList::add);
					}
					// calculate metrics for the data
					final TickerMetrics tickerMetrics = new TickerMetrics(tickerName, dailyTickerList);
					allMetrics.put(tickerName, tickerMetrics);
				} catch (Exception | StockApplicationException e) {
					e.printStackTrace();
				}
			});

			final double range = 10.0;
			generateSequenceBigDecimal(new BigDecimal(range), new BigDecimal(100), new BigDecimal("" + range))
					.parallelStream().forEach(rsi -> {
						IntStream.range(0, 5).parallel().forEach(b -> {
							final List<TickerMetrics> list = allMetrics.values().stream()
									.filter(tickerMetrics -> (tickerMetrics.getRelativeStrengthIndicator() < rsi)
											&& (tickerMetrics.getRelativeStrengthIndicator() >= (rsi - range)))
									.filter(tickerMetrics -> tickerMetrics.getNoOfBottoms() == b)
									.filter(tickerMetrics -> tickerMetrics.getAverageVolume() > 10000).collect(Collectors.toList());
							try {
								final StockMetrics stm = new StockMetrics(localDate, rsi, b);
								calculateStats(list, marketDate, stm);
								stockMetricsList.add(stm);
							} catch (StockApplicationException | ConfigurationException e) {
								e.printStackTrace();
							}
						});
					});

			// prevHigh.stream().forEach(st -> {
			// stockMetricsList.stream().filter(st::equals).forEach(m -> {
			// fileContent.append(m).append("\n");
			// });
			// });
			// fileContent.append("- - - - - - ").append("\n");
			// prevHigh.clear();
			stockMetricsList.forEach(sm -> {
				final StockMetrics exMetrics = totalMetrics.get(getKey(sm.getRsi(), sm.getB()));

				if (exMetrics == null) {
					totalMetrics.put(getKey(sm.getRsi(), sm.getB()), sm);
				} else {
					// fileContent.append("\n").append(exMetrics.toString()).append(" repeated
					// again.").append("\n");
					exMetrics.setOneDay(exMetrics.getOneDay() + sm.getOneDay());
					exMetrics.setThreeDay(exMetrics.getThreeDay() + sm.getThreeDay());
					exMetrics.setFiveDay(exMetrics.getFiveDay() + sm.getFiveDay());
					totalMetrics.put(getKey(sm.getRsi(), sm.getB()), exMetrics);
				}
			});
			final List<StockMetrics> topList = stockMetricsList.stream()
			 			.sorted(Comparator.comparingDouble(StockMetrics::getOneDay).reversed()).limit(50).collect(Collectors.toList());
			prevHigh.put(localDate, topList);
			topList.stream().limit(10).forEach(st -> {
				fileContent.append("TOP: ").append(st.toString()).append("\n");
			});
			fileContent.append("- - - - -").append("\n");

			// check all the previous date and eliminate as needed
			final List<StockMetrics> filteredList = new ArrayList<>(stockMetricsList);
			fromDate.datesUntil(localDate).forEach(ld -> {
				final List<StockMetrics> phList = prevHigh.get(ld);
				stockMetricsList.forEach(stockMetrics -> {
					if (phList.contains(stockMetrics)) {
						filteredList.remove(stockMetrics);
					}
					if (stockMetrics.getB() > 3) {
						filteredList.remove(stockMetrics);
					}
					if (stockMetrics.getRsi() < 1) {
						filteredList.remove(stockMetrics);
					}
					if (stockMetrics.getOneDayList().size() > 2) {
						filteredList.remove(stockMetrics);
					}
					if (stockMetrics.getOneDayList().isEmpty()) {
						filteredList.remove(stockMetrics);
					}

				});
			});
			fileContent.append(localDate).append(" filtered list:").append(filteredList.size()).append("\n");
			filteredList.stream().sorted(Comparator.comparingDouble(StockMetrics::getRsi))
					.forEach(st -> fileContent.append("PRE: ").append(st).append("\n"));

			fileContent.append("\n\n");
		});

		totalMetrics.values().stream().sorted(Comparator.comparingDouble(StockMetrics::getOneDay).reversed()).limit(5)
				.forEach(st -> fileContent.append(st).append("\n"));
		fileContent.append("\n");
		totalMetrics.values().stream().sorted(Comparator.comparingDouble(StockMetrics::getThreeDay).reversed()).limit(5)
				.forEach(st -> fileContent.append(st).append("\n"));
		fileContent.append("\n");
		totalMetrics.values().stream().sorted(Comparator.comparingDouble(StockMetrics::getFiveDay).reversed()).limit(5)
				.forEach(st -> fileContent.append(st).append("\n"));
		fileContent.append("\n");
		try (FileOutputStream fos = new FileOutputStream("./tickerdata.txt");
				BufferedOutputStream bos = new BufferedOutputStream(fos)) {
			// write byte array to file
			bos.write(fileContent.toString().getBytes());
		} catch (final IOException e) {
			e.printStackTrace();
		}

	}

	private Optional<DailyTicker> getDailyTickerData(final String tickerName, final Long marketDate, final int noOfDays)
			throws BlackBoxException, StockApplicationException, ConfigurationException {
		final BlackBox<DailyTicker> dailyTickerBlackBox = DatabaseUtils.getDatabaseBlackBox();
		final Instant startDate = Instant.ofEpochMilli(marketDate).minus(noOfDays, ChronoUnit.DAYS);

		final DailyTicker row = new DailyTicker(tickerName, startDate.toEpochMilli());
		final List<DailyTicker> tickerList = dailyTickerBlackBox.fetch(row);
		if (tickerList.isEmpty()) {
			return Optional.empty();
		}
		return Optional.ofNullable(tickerList.get(0));
	}

	public static List<Double> generateSequenceBigDecimal(final BigDecimal start, final BigDecimal end,
			final BigDecimal step) {
		return Stream
		    .iterate(start, d -> d.compareTo(end) <= 0, d -> d.add(step))
		    .mapToDouble(BigDecimal::doubleValue).boxed().collect(Collectors.toList());
	}

	private void calculateStats(final List<TickerMetrics> tickerMetricsList, final Long marketDate,
				    final StockMetrics stm) throws StockApplicationException, ConfigurationException {
		final BlackBox<AnalyzedData> analyzedDataBlackBox = DatabaseUtils.getDatabaseBlackBox();
		final List<AnalyzedData> allAnalyzedData = new ArrayList<>();
		final List<String> tickerList = tickerMetricsList.stream().map(TickerMetrics::getTicker).collect(Collectors.toList());
		tickerList.forEach(s -> {
			try {
				allAnalyzedData.addAll(analyzedDataBlackBox.fetch(new AnalyzedData(s, marketDate)));
			} catch (final BlackBoxException e) {
				e.printStackTrace();
			}
		});

		final List<AnalyzedData> oneDayList = allAnalyzedData.stream()
				.filter(analyzedData -> (analyzedData.getOneDayEndPrice() != null)
						&& (analyzedData.getOneDayEndPrice() > StockConstants.ENDPRICE_THRESHOLD))
				.filter(analyzedData -> analyzedData.getOneDayEndPriceChange() != null).collect(Collectors.toList());
		final OptionalDouble oneDayAverage = oneDayList.stream().mapToDouble(AnalyzedData::getOneDayEndPriceChange)
		    .average();
		stm.getOneDayList().addAll(oneDayList.stream().map(AnalyzedData::getTicker).collect(Collectors.toList()));

		final List<AnalyzedData> threeDayList = allAnalyzedData.stream()
		    .filter(analyzedData -> (analyzedData.getOneDayEndPrice() != null)
						&& (analyzedData.getOneDayEndPrice() > StockConstants.ENDPRICE_THRESHOLD))
				.filter(analyzedData -> analyzedData.getFutureHigh() != null).collect(Collectors.toList());
					   final OptionalDouble threeDayAverage = threeDayList.stream().mapToDouble(AnalyzedData::getFutureHigh).average();
						stm.getThreeDayList().addAll(threeDayList.stream().map(AnalyzedData::getTicker).collect(Collectors.toList()));

						final List<AnalyzedData> fiveDayList = allAnalyzedData.stream()
		    .filter(analyzedData -> (analyzedData.getOneDayEndPrice() != null)
						&& (analyzedData.getOneDayEndPrice() > StockConstants.ENDPRICE_THRESHOLD))
		    .filter(analyzedData -> analyzedData.getFutureLow() != null).collect(Collectors.toList());
					     final OptionalDouble fiveDayAverage = fiveDayList.stream().mapToDouble(AnalyzedData::getFutureLow).average();
		stm.getFiveDayList().addAll(fiveDayList.stream().map(AnalyzedData::getTicker).collect(Collectors.toList()));

					     stm.setOneDay(oneDayAverage.orElse(0.0));
		stm.setThreeDay(threeDayAverage.orElse(0.0));
		stm.setFiveDay(fiveDayAverage.orElse(0.0));

	}

	private String getKey(final double rsi, final int b) {
		return rsi + ":" + b;
	}

	@Test
	void calculateAllMetrics() throws StockApplicationException, ConfigurationException {
		final BlackBox<TickerData> tickerDataBlackBox = DatabaseUtils.getDatabaseBlackBox();
		final BlackBox<AnalyzedData> analyzedDataBlackBox = DatabaseUtils.getDatabaseBlackBox();
		// get all tickers and get all daily ticker data
		final List<String> tickerList = DatabaseUtils.getTickerList();
		final LocalDate fromDate = LocalDate.now().minusDays(StockConstants.NO_OF_DAYS_DASH);
		writeToFile("", false);
		final Map<Integer, MutablePair<Double, Double>> totalRoc = new HashMap<>();
		final Map<Integer, MutablePair<Double, Double>> totalRsi = new HashMap<>();
		final Map<Integer, MutablePair<Double, Double>> totalBw = new HashMap<>();
		final Map<Integer, MutablePair<Double, Double>> totalLp = new HashMap<>();
		final Map<Integer, MutablePair<Double, Double>> totalHp = new HashMap<>();
		final Map<Integer, MutablePair<Double, Double>> totalEp = new HashMap<>();
		final Map<Integer, MutablePair<Double, Double>> totalOp = new HashMap<>();
		final Map<Integer, MutablePair<Double, Double>> totalVol = new HashMap<>();

		fromDate.datesUntil(LocalDate.now()).forEach(localDate -> {
			writeToFile("\n" + localDate.toString() + "\n", true);
			final long marketDate = StockUtils.getInstantAtTimeUTC(localDate, StockUtils.END_OF_MARKET).toEpochMilli();
			final Map<Integer, MutablePair<Double, Double>> bottCount = new HashMap<>();
			final Map<Integer, MutablePair<Double, Double>> rocCount = new HashMap<>();
			final Map<Integer, MutablePair<Double, Double>> rsiCount = new HashMap<>();
			final Map<Integer, MutablePair<Double, Double>> bwCount = new HashMap<>();
			final Map<Integer, MutablePair<Double, Double>> hpCount = new HashMap<>();
			final Map<Integer, MutablePair<Double, Double>> lpCount = new HashMap<>();
			final Map<Integer, MutablePair<Double, Double>> epCount = new HashMap<>();
			final Map<Integer, MutablePair<Double, Double>> opCount = new HashMap<>();
			final Map<Integer, MutablePair<Double, Double>> volCount = new HashMap<>();

			final AtomicInteger negativeCount = new AtomicInteger();
			final AtomicInteger positiveCount = new AtomicInteger();
			final List<String> positiveTicker = new ArrayList<>();
			final AtomicReference<Double> totalPerformance = new AtomicReference<>((double) 0);
			tickerList.stream().filter(s -> {
				try {
					final List<TickerData> tickerData = tickerDataBlackBox.fetch(new TickerData(s));
					if (tickerData.isEmpty()) {
						return false;
					}
					if ("Common Stock".equals(tickerData.get(0).getType())) {
						return true;
					}
				} catch (final BlackBoxException e) {
					e.printStackTrace();
				}
				return false;
			}).forEach(tickerName -> {
				try {
					final List<AnalyzedData> analyzedDataList = analyzedDataBlackBox
							.fetch(new AnalyzedData(tickerName, marketDate));
					if (analyzedDataList.isEmpty()) {
						return;
					}
					final AnalyzedData analyzedData = analyzedDataList.get(0);

					final List<DailyTicker> dailyTickerList = new ArrayList<>();
					// get the previous n days of daily ticker data
					for (int i = 1; i <= StockConstants.DAYS_ANALYZED_FOR_PREDICTION; i++) {
						final Optional<DailyTicker> dailyTickerData = getDailyTickerData(tickerName, marketDate, i);
						dailyTickerData.ifPresent(dailyTickerList::add);
					}
					// calculate metrics for the data
					final TickerMetrics tickerMetrics = new TickerMetrics(tickerName, dailyTickerList);
					if ((analyzedData.getPrevEndPrice() != null)
							&& (analyzedData.getPrevEndPrice() > StockConstants.ENDPRICE_THRESHOLD)
							&& (tickerMetrics.getAverageVolume() > 10000)) {
						final int rocFloor = (int) Math.floor(Math.abs(tickerMetrics.getRateOfChange()));
						final int rsiFloor = (int) Math.floor(tickerMetrics.getRelativeStrengthIndicator() / 10);
						final int bwFloor = (int) Math.floor(tickerMetrics.getBandWidth() / 10);
						final int lpFloor = (int) Math.floor(
								tickerMetrics.getLowPriceWeightedMomentum() * tickerMetrics.getLowPriceMomentum());
						final int hpFloor = (int) Math.floor(
								tickerMetrics.getHighPriceWeightedMomentum() * tickerMetrics.getHighPriceMomentum());
						final int epFloor = (int) Math.floor(
								tickerMetrics.getEndPriceWeightedMomentum() * tickerMetrics.getEndPriceMomentum());
						final int opFloor = (int) Math.floor(
								tickerMetrics.getOpenPriceWeightedMomentum() * tickerMetrics.getOpenPriceMomentum());
						final int volFloor = (int) (Math
								.floor(tickerMetrics.getVolumeWeightedMomentum() * tickerMetrics.getVolumeMomentum()));

						final double performance = (analyzedData.getOneDayEndPriceChange() == null ? 1.0
								: analyzedData.getOneDayEndPriceChange());
						// + (
						// analyzedData.getThreeDayFuturePriceChange() == null ? 1.0 :
						// analyzedData.getThreeDayFuturePriceChange()) + (
						// analyzedData.getFiveDayFuturePriceChange() == null ? 1.0 :
						// analyzedData.getFiveDayFuturePriceChange());

						addAndAverageLeft(bottCount, tickerMetrics.getNoOfBottoms(), performance);
						addAndAverageLeft(rocCount, rocFloor, performance);
						addAndAverageLeft(rsiCount, rsiFloor, performance);
						addAndAverageLeft(bwCount, bwFloor, performance);
						addAndAverageLeft(lpCount, lpFloor, performance);
						addAndAverageLeft(hpCount, hpFloor, performance);
						addAndAverageLeft(epCount, epFloor, performance);
						addAndAverageLeft(opCount, opFloor, performance);
						addAndAverageLeft(volCount, volFloor, performance);

						if (performance > PERFORMANCE) {
							positiveCount.incrementAndGet();
							// writeToFile("ZZZ:" + performance + ":" + tickerMetrics + "\n", true);
						}
						// writeToFile("" + tickerMetrics + "\n", true);

						if (isBetween(tickerMetrics.getEndPriceWeightedMomentum() * tickerMetrics.getEndPriceMomentum(),
								3.0, 5.0)) {
							totalPerformance.updateAndGet(v -> v + performance);
							if (performance > PERFORMANCE) {
								positiveTicker.add(analyzedData.getTicker());
								writeToFile("POS:" + performance + ":" + tickerMetrics + "\n", true);
							} else {
								negativeCount.getAndIncrement();
								// writeToFile("NEG:" + performance + ":" + tickerMetrics + "\n", true);
							}
						}

					}
				} catch (Exception | StockApplicationException e) {
					e.printStackTrace();
				}
				// allMetrics.values().stream().map(tickerMetrics ->
				// tickerMetrics.getSimpleMovingAverage())
			});

			rocCount.entrySet().stream().forEach(e -> addBothLeftAndRight(totalRoc, e));
			rsiCount.entrySet().stream().forEach(e -> addBothLeftAndRight(totalRsi, e));
			bwCount.entrySet().stream().forEach(e -> addBothLeftAndRight(totalBw, e));
			lpCount.entrySet().stream().forEach(e -> addBothLeftAndRight(totalLp, e));
			hpCount.entrySet().stream().forEach(e -> addBothLeftAndRight(totalHp, e));
			epCount.entrySet().stream().forEach(e -> addBothLeftAndRight(totalEp, e));
			opCount.entrySet().stream().forEach(e -> addBothLeftAndRight(totalOp, e));
			volCount.entrySet().stream().forEach(e -> addBothLeftAndRight(totalVol, e));

			writeToFile("Good Bottom:" + bottCount.entrySet() + "\n", true);
			final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedRoc = getSortedList(rocCount);
			writeToFile("ROC: " + sortedRoc.toString() + "\n", true);
			final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedRsi = getSortedList(rsiCount);
			writeToFile("RSI: " + sortedRsi.toString() + "\n", true);
			final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedBw = getSortedList(bwCount);
			writeToFile("BW: " + sortedBw.toString() + "\n", true);
			final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedLp = getSortedList(lpCount);
			writeToFile("LP: " + sortedLp.toString() + "\n", true);
			final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedHp = getSortedList(hpCount);
			writeToFile("HP: " + sortedHp.toString() + "\n", true);
			final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedEp = getSortedList(epCount);
			writeToFile("EP: " + sortedEp.toString() + "\n", true);
			final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedOp = getSortedList(opCount);
			writeToFile("OP: " + sortedOp.toString() + "\n", true);
			final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedVol = getSortedList(volCount);
			writeToFile("Vol: " + sortedVol.toString() + "\n", true);

			final int count = positiveTicker.size() + negativeCount.get();
			final double perfomance = count == 0 ? 0 : totalPerformance.get() / count;
			writeToFile(positiveTicker + " [" + positiveTicker.size() + "][" + positiveCount.get() + "]["
					+ negativeCount.get() + "][" + perfomance + "]\n", true);

		});

		final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedTotalRsi = getSortedList(totalRsi);
		writeToFile("\n\n Total RSI:" + sortedTotalRsi.toString() + "\n", true);
		final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedTotalBw = getSortedList(totalBw);
		writeToFile(" Total BW:" + sortedTotalBw.toString() + "\n", true);
		final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedTotalRoc = getSortedList(totalRoc);
		writeToFile("Total ROC:" + sortedTotalRoc.toString() + "\n", true);
		final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedTotalLp = getSortedList(totalLp);
		writeToFile(" Total LP:" + sortedTotalLp.toString() + "\n", true);
		final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedTotalHp = getSortedList(totalHp);
		writeToFile(" Total HP:" + sortedTotalHp.toString() + "\n", true);
		final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedTotalEp = getSortedList(totalEp);
		writeToFile(" Total EP:" + sortedTotalEp.toString() + "\n", true);
		final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedTotalOp = getSortedList(totalOp);
		writeToFile(" Total OP:" + sortedTotalOp.toString() + "\n", true);
		final List<Map.Entry<Integer, MutablePair<Double, Double>>> sortedTotalVol = getSortedList(totalVol);
		writeToFile(" Total Vol:" + sortedTotalVol.toString() + "\n", true);
	}

	private void writeToFile(final String line, final boolean append) {
		try (FileOutputStream fos = new FileOutputStream("./tickerdata.txt", append);
				BufferedOutputStream bos = new BufferedOutputStream(fos)) {
			// write byte array to file
			bos.write(line.getBytes());
		} catch (final IOException e) {
			e.printStackTrace();
		}
	}

	private void addAndAverageLeft(final Map<Integer, MutablePair<Double, Double>> pairMap, final int floor,
			final Double additive) {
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
				.sorted(Comparator.comparing(o -> o.getValue().getLeft())).collect(Collectors.toList());
	}

	private void addAndAverageRight(final Map<Integer, MutablePair<Double, Double>> pairMap, final int floor,
			final Double additive) {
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
