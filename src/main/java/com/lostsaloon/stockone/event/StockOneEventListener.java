package com.lostsaloon.stockone.event;

import java.util.EventListener;

public interface StockOneEventListener extends EventListener {

	void onEvent(Events event, String tickerName, Long marketDate);

	void stop();
}
