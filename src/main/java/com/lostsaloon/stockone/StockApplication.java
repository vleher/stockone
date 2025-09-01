package com.lostsaloon.stockone;

import java.io.IOException;
import com.lostsaloon.stockone.daily.DailyDataFetcher;
import com.lostsaloon.stockone.db.DatabaseCleaner;
import com.lostsaloon.stockone.event.EventHandler;
import com.lostsaloon.stockone.event.Events;
import com.lostsaloon.stockone.list.StockListFetcher;
import com.lostsaloon.stockone.predicted.StockPredictionManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class StockApplication extends Application {
	private static final Logger logger = LogManager.getLogger();

	private static EventHandler eventHandler;

	private StockListFetcher listFetcher;
	private DatabaseCleaner databaseCleaner;
	private DailyDataFetcher dataFetcher;
	private StockPredictionManager stockPredictionManager;

	public static void main(final String[] args) {
		StockApplication.eventHandler = new EventHandler();
		launch();
	}

	public static EventHandler getEventHandler() {
		return eventHandler;
	}

	@Override
	public void init() throws Exception {
		super.init();

		final StockApplicationEventManager eventManager = new StockApplicationEventManager();
		for (final Events e : Events.values()) {
			eventHandler.registerListener(e, eventManager);
		}

		listFetcher = new StockListFetcher();
		databaseCleaner = new DatabaseCleaner();
		dataFetcher = new DailyDataFetcher();
		stockPredictionManager = new StockPredictionManager();

		logger.info("Initialized the application");
	}

	@Override
	public void start(final Stage stage) throws IOException {
		logger.info("Starting the application");

		final FXMLLoader fxmlLoader = new FXMLLoader(StockApplication.class.getResource("stock-mainview.fxml"));
		final Scene scene = new Scene(fxmlLoader.load());
		scene.getStylesheets().add("stockone.css");
		stage.setTitle("Stock One!");
		stage.setScene(scene);

		stage.show();

		try {
			run();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void run() {
		logger.info("Running the stock one application");
		// Start the stock list fetcher
		listFetcher.start();
		// start the database cleaner
		databaseCleaner.start();
		// start the daily ticker data fetcher
		dataFetcher.start();
		logger.info("All Running ...");
	}

	@Override
	public void stop() throws Exception {
		super.stop();
		listFetcher.stop();
		databaseCleaner.stop();
		dataFetcher.stop();
		eventHandler.stop();
		stockPredictionManager.stop();
		logger.info("Stopped the application");
		System.exit(0);
	}

}
