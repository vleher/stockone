package com.lostsaloon.stockone.event;

public interface EventListener extends java.util.EventListener {

	void onEvent(Events event, String tickerName, Long marketDate);

	void stop();
}
