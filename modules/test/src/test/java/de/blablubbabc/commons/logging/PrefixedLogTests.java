package de.blablubbabc.commons.logging;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import de.blablubbabc.commons.debug.Debug;

public class PrefixedLogTests {

	private static class RecordingHandler extends Handler {

		private final List<@Nullable String> messages = new ArrayList<>();

		@Override
		public void publish(@Nullable LogRecord record) {
			assert record != null;
			messages.add(record.getMessage());
		}

		@Override
		public void flush() {
		}

		@Override
		public void close() {
		}
	}

	private final RecordingHandler handler = new RecordingHandler();
	private final PrefixedLog log = new PrefixedLog("Test");
	private boolean previousDebugging;

	@Before
	public void setUp() {
		previousDebugging = Debug.isDebugging();
		Logger logger = Logger.getLogger(PrefixedLogTests.class.getName());
		logger.setUseParentHandlers(false);
		logger.addHandler(handler);
		Log.setLogger(logger);
	}

	@After
	public void tearDown() {
		Log.getLogger().removeHandler(handler);
		Debug.setDebugging(previousDebugging);
	}

	@Test
	public void testPrefix() {
		log.info("info");
		log.warning(() -> "warning");
		log.severe("severe", new Exception());
		Assert.assertEquals(
				List.of("[Test] info", "[Test] warning", "[Test] severe"),
				handler.messages
		);
	}

	@Test
	public void testDebug() {
		Debug.setDebugging(false);
		log.debug("hidden");
		log.debug(() -> "hidden");
		Assert.assertEquals(List.of(), handler.messages);

		Debug.setDebugging(true);
		log.debug("debug");
		log.debug(() -> "debug supplier");
		Assert.assertEquals(List.of("[Test] debug", "[Test] debug supplier"), handler.messages);
	}
}
