package com.lostsaloon.stockone.event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventHandler {

	private final Map<Events, List<StockOneEventListener>> listeners = new HashMap<>();

	public void registerListener(Events event, StockOneEventListener listener) {
		listeners.computeIfAbsent(event, e -> new ArrayList<>()).add(listener);
	}

	public void fireEvent(Events event, String tickerName, Long marketDate) {
		listeners.get(event).forEach(listener -> listener.onEvent(event, tickerName, marketDate));
	}

	public void stop() {
		listeners.values()
				.forEach(eventListeners -> eventListeners.forEach(StockOneEventListener::stop));
	}
}
