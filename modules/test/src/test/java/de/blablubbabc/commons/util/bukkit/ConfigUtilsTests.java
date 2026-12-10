package de.blablubbabc.commons.util.bukkit;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Filter;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.junit.After;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import de.blablubbabc.commons.logging.LogDetectionHandler;

public class ConfigUtilsTests {

	private static final Logger CONFIG_SERIALIZATION_LOGGER = Logger.getLogger(
			ConfigurationSerialization.class.getName()
	);

	// Fails to deserialize:
	public static class FailingSerializable implements ConfigurationSerializable {

		public static FailingSerializable deserialize(Map<String, Object> args) {
			throw new IllegalStateException("Deserialization failed");
		}

		@Override
		public Map<String, Object> serialize() {
			return Map.of();
		}
	}

	// Blocks during its deserialization until released:
	public static class BlockingSerializable implements ConfigurationSerializable {

		static CountDownLatch deserializing = new CountDownLatch(1);
		static CountDownLatch release = new CountDownLatch(1);

		public static BlockingSerializable deserialize(Map<String, Object> args) {
			deserializing.countDown();
			try {
				if (!release.await(10, TimeUnit.SECONDS)) {
					throw new IllegalStateException("Not released");
				}
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new IllegalStateException(e);
			}
			return new BlockingSerializable();
		}

		@Override
		public Map<String, Object> serialize() {
			return Map.of();
		}
	}

	@BeforeClass
	public static void setup() {
		ConfigurationSerialization.registerClass(FailingSerializable.class, "TestFailing");
		ConfigurationSerialization.registerClass(BlockingSerializable.class, "TestBlocking");
	}

	@After
	public void cleanup() {
		CONFIG_SERIALIZATION_LOGGER.setFilter(null);
	}

	private static void load(String contents) throws InvalidConfigurationException {
		ConfigUtils.loadConfigSafely(new YamlConfiguration(), contents);
	}

	// Loads a config with a BlockingSerializable on another thread, runs the given action while
	// the deserialization is blocked, and then asserts that the load completed successfully.
	private static void runDuringLoad(Runnable action) throws Exception {
		BlockingSerializable.deserializing = new CountDownLatch(1);
		BlockingSerializable.release = new CountDownLatch(1);
		AtomicReference<Throwable> loadError = new AtomicReference<>();
		Thread loader = new Thread(() -> {
			try {
				load("value:\n  ==: TestBlocking\n");
			} catch (Throwable e) {
				loadError.set(e);
			}
		});
		loader.start();
		try {
			Assert.assertTrue(BlockingSerializable.deserializing.await(10, TimeUnit.SECONDS));
			action.run();
		} finally {
			BlockingSerializable.release.countDown();
			loader.join(10000L);
		}

		Assert.assertFalse(loader.isAlive());
		Assert.assertNull(loadError.get());
	}

	@Test
	public void testDetectsDeserializationError() {
		Assert.assertThrows(
				InvalidConfigurationException.class,
				() -> load("value:\n  ==: TestFailing\n")
		);
		Assert.assertNull(CONFIG_SERIALIZATION_LOGGER.getFilter());
	}

	// The error of another thread during a concurrent load is neither captured as load error (the
	// load succeeds, see runDuringLoad), nor suppressed.
	@Test
	public void testDoesNotCaptureErrorsOfOtherThreads() throws Exception {
		// Represents the regular log handlers, e.g. the server console:
		LogDetectionHandler regularHandler = new LogDetectionHandler();
		CONFIG_SERIALIZATION_LOGGER.addHandler(regularHandler);
		try {
			runDuringLoad(() -> {
				CONFIG_SERIALIZATION_LOGGER.log(Level.SEVERE, "Error of another thread");
			});
		} finally {
			CONFIG_SERIALIZATION_LOGGER.removeHandler(regularHandler);
		}

		Assert.assertTrue(regularHandler.hasLogRecord());
		Assert.assertNull(CONFIG_SERIALIZATION_LOGGER.getFilter());
	}

	@Test
	public void testKeepsFilterOfOtherPlugin() throws Exception {
		AtomicReference<@Nullable Filter> ownFilter = new AtomicReference<>();
		Filter otherFilter = record -> true;
		runDuringLoad(() -> {
			ownFilter.set(CONFIG_SERIALIZATION_LOGGER.getFilter());
			CONFIG_SERIALIZATION_LOGGER.setFilter(otherFilter);
		});
		Assert.assertSame(otherFilter, CONFIG_SERIALIZATION_LOGGER.getFilter());

		// Once the other plugin restores its previous filter, our idle filter is unwrapped again
		// by the next load:
		Assert.assertNotNull(ownFilter.get());
		CONFIG_SERIALIZATION_LOGGER.setFilter(ownFilter.get());
		ConfigUtils.loadConfigSafely(new YamlConfiguration(), "value: 1\n");
		Assert.assertNull(CONFIG_SERIALIZATION_LOGGER.getFilter());
	}
}
