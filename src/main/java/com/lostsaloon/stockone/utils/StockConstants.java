package com.lostsaloon.stockone.utils;

public class StockConstants {

	private StockConstants() {}

	public static final String COMMON_STOCK = "Common Stock";

	// Fetch Constants
	public static final int STOCK_SCHEDULE_INTERVAL = 10; // Schedule a fetch every 10 seconds
	public static final int STOCK_MIN_FETCH_INTERVAL = 60 * 6; // Fetch a stock every 6 hours
	public static final int STOCK_FETCH_BATCH_SIZE = 1; // Fetch a max of x stocks every 10 minutes

	// Dashboard constants
	public static final double ENDPRICE_THRESHOLD = 1.000;
	public static final int NUMBER_OF_ROWS = 5;
	public static final int NO_OF_DAYS_DASH = 21;
	public static final int DAYS_TO_ADD_DASH = 2;
	public static final int NO_OF_ROWS_TO_AVG = 5;
	public static final int DASH_UPDATE_MIN = 10;

	// Database Cleaner
	public static final int MAX_DAYS_TO_CLEANUP = 240;

	public static final long VOLUME_THRESHOLD = 1000000;
}
