package com.lostsaloon.stockone;

import java.io.IOException;
import java.util.logging.Logger;

import com.lostsaloon.stockone.daily.DailyDataFetcher;
import com.lostsaloon.stockone.db.DatabaseCleaner;
import com.lostsaloon.stockone.event.EventHandler;
import com.lostsaloon.stockone.event.Events;
import com.lostsaloon.stockone.list.StockListFetcher;
import com.lostsaloon.stockone.predicted.StockPredictionManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class StockApplication extends Application {
	private static final Logger log = Logger.getLogger(StockApplication.class.getName());

    private static EventHandler eventHandler;

	private StockListFetcher listFetcher;
	private DatabaseCleaner databaseCleaner;
	private DailyDataFetcher dataFetcher;
	private StockPredictionManager stockPredictionManager;

	public static void main(String[] args) {
		launch();
	}

    public static EventHandler getEventHandler() {
		return eventHandler;
	}

    @Override
    public void init() throws Exception {
		super.init();

		eventHandler = new EventHandler();
		StockApplicationEventManager eventManager = new StockApplicationEventManager();
		for (Events e : Events.values()) {
			eventHandler.registerListener(e, eventManager);
		}

		listFetcher = new StockListFetcher();
		databaseCleaner = new DatabaseCleaner();
		dataFetcher = new DailyDataFetcher();
		stockPredictionManager = new StockPredictionManager();

		log.info("Initialized the application");
	}

    @Override
    public void start(Stage stage) throws IOException {
		log.info("Starting the application");

		FXMLLoader fxmlLoader = new FXMLLoader(StockApplication.class.getResource("stock-mainview.fxml"));
		Scene scene = new Scene(fxmlLoader.load());
		scene.getStylesheets().add("stockone.css");
		stage.setTitle("Stock One!");
		stage.setScene(scene);

		stage.show();

		run();
	}

    private void run() {
		log.info("Running the stock one application");
		// Start the stock list fetcher
		listFetcher.start();
		// start the database cleaner
		databaseCleaner.start();
		// start the daily ticker data fetcher
		dataFetcher.start();
		stockPredictionManager.start();
	}

    @Override
    public void stop() throws Exception {
		super.stop();
		listFetcher.stop();
		databaseCleaner.stop();
		dataFetcher.stop();
		eventHandler.stop();
		stockPredictionManager.stop();
		log.info("Stopped the application");
	}

}
