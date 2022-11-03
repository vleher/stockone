package com.lostsaloon.stockone.utils;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.Reader;
import java.net.URL;

import com.google.gson.Gson;
import com.lostsaloon.stockone.daily.provider.yahoo.YahooChartMessage;
import org.junit.jupiter.api.Test;

public class YahooParserTest {

	@Test
	public void parseTest() throws FileNotFoundException {
		URL resource = YahooParserTest.class.getClassLoader().getResource("CZMWF.json");
		Reader reader = new FileReader(resource.getFile());
		YahooChartMessage chartMessage = new Gson().fromJson(reader, YahooChartMessage.class);

		assertNotNull(chartMessage.getChart());
	}
}
