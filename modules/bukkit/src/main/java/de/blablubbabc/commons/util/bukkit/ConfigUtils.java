package de.blablubbabc.commons.util.bukkit;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Filter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.logging.LogDetectionHandler;
import de.blablubbabc.commons.util.java.StringUtils;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

public final class ConfigUtils {

	// Shared and reused YAML config:
	private static final ThreadLocal<YamlConfiguration> YAML_CONFIG = ThreadLocal.withInitial(
			ConfigUtils::newYamlConfig
	);

	// The logger that is used during the deserialization of ConfigurationSerializables:
	// The JDK only weakly references loggers. This strong reference prevents that the logger, and
	// thereby our filter, is garbage collected and replaced by a new logger instance.
	private static final Logger CONFIG_SERIALIZATION_LOGGER = Logger.getLogger(
			ConfigurationSerialization.class.getName()
	);
	// The error detection handler of the current thread while it executes loadConfigSafely:
	private static final ThreadLocal<@Nullable LogDetectionHandler> ERROR_DETECTION_HANDLER
			= new ThreadLocal<>();
	// Guarded by CONFIG_SERIALIZATION_LOGGER, which is also shared with other plugins that shade
	// this library:
	private static int activeSafeLoads = 0;

	/**
	 * Creates a new {@link YamlConfiguration} with some common default setup applied.
	 * 
	 * @return the new {@link YamlConfiguration}
	 */
	public static YamlConfiguration newYamlConfig() {
		YamlConfiguration config = new YamlConfiguration();
		// We (e.g. inside of language files), as well as the Bukkit server itself (e.g. for the
		// serialization of attributes inside ItemMeta), can use keys that may contain dots. In
		// order to prevent Bukkit from interpreting (and loading) these dots as configuration
		// sections, we replace Bukkit's default configuration section path separator from dot to
		// something else.
		disablePathSeparator(config);
		return config;
	}

	public static void disablePathSeparator(Configuration config) {
		// Set to some highly unusual value:
		config.options().pathSeparator('\0');
	}

	public static Map<String, Object> getValues(ConfigurationSection section) {
		return section.getValues(false);
	}

	// The given root config section itself is not converted.
	public static void convertSubSectionsToMaps(ConfigurationSection rootSection) {
		rootSection.getValues(false).forEach((key, value) -> {
			assert key != null;
			if (value instanceof ConfigurationSection) {
				ConfigurationSection section = (ConfigurationSection) value;
				// Recursively replace config sections with maps:
				Map<String, Object> innerSectionMap = getValues(section);
				convertSectionsToMaps(innerSectionMap);
				rootSection.set(key, innerSectionMap);
			}
		});
	}

	// Also converts the given root config section.
	public static Map<String, Object> convertSectionsToMaps(ConfigurationSection rootSection) {
		Map<String, Object> sectionMap = getValues(rootSection);
		convertSectionsToMaps(sectionMap);
		return sectionMap;
	}

	// This requires the given Map to be modifiable.
	public static void convertSectionsToMaps(Map<? extends String, Object> rootMap) {
		rootMap.entrySet().forEach(entry -> {
			Object value = entry.getValue();
			if (value instanceof ConfigurationSection) {
				ConfigurationSection section = (ConfigurationSection) value;
				// Recursively replace config sections with maps:
				Map<String, Object> innerSectionMap = getValues(section);
				convertSectionsToMaps(innerSectionMap);
				entry.setValue(innerSectionMap);
			}
		});
	}

	public static void clearConfigSection(ConfigurationSection configSection) {
		Validate.notNull(configSection, "configSection is null");
		configSection.getKeys(false).forEach(key -> {
			assert key != null;
			configSection.set(key, null);
		});
	}

	public static void setAll(ConfigurationSection configSection, Map<?, ?> map) {
		Validate.notNull(configSection, "configSection is null");
		Validate.notNull(map, "map is null");
		map.forEach((key, value) -> {
			String stringKey = StringUtils.toStringOrNull(key);
			if (stringKey != null) {
				configSection.set(stringKey, value);
			}
		});
	}

	// Mimics Bukkit's serialization. Includes the type key of the given ConfigurationSerializable.
	public static Map<String, Object> serialize(ConfigurationSerializable serializable) {
		Validate.notNull(serializable, "serializable is null");
		Map<String, Object> dataMap = new LinkedHashMap<>();
		dataMap.put(
				ConfigurationSerialization.SERIALIZED_TYPE_KEY,
				ConfigurationSerialization.getAlias(serializable.getClass())
		);
		dataMap.putAll(serializable.serialize());
		return dataMap;
	}

	// Expects the Map to contain a type key, and any inner serializable data to already be
	// deserialized.
	public static <T extends ConfigurationSerializable> @Nullable T deserialize(
			@Nullable Map<? extends @Nullable String, ?> dataMap
	) {
		if (dataMap == null) return null;
		try {
			return Unsafe.cast(ConfigurationSerialization.deserializeObject(
					Unsafe.castNonNull(dataMap)
			));
		} catch (IllegalArgumentException ex) {
			throw new IllegalArgumentException("Could not deserialize object", ex);
		}
	}

	public static Map<String, Object> serializeDeeply(
			ConfigurationSerializable serializable
	) {
		Validate.notNull(serializable, "serializable is null");
		Map<String, Object> dataMap = serialize(serializable);
		serializeDeeply(dataMap);
		return dataMap;
	}

	// This deeply and recursively replaces all serializable elements, as well as
	// ConfigurationSections, in the given Map with their respective serializations. The given Map
	// is expected to be modifiable. But since the inner Maps may be immutable, they may need to be
	// copied.
	public static void serializeDeeply(@Nullable Map<?, Object> dataMap) {
		if (dataMap == null) return;
		dataMap.entrySet().forEach(entry -> {
			Object value = entry.getValue();
			if (value instanceof Map) {
				// The Map may be unmodifiable. But since we may need to recursively replace its
				// entries, we need to copy it.
				Map<?, Object> innerMap = new LinkedHashMap<>((Map<?, @NonNull ?>) value);
				serializeDeeply(innerMap);
				entry.setValue(innerMap);
			} else if (value instanceof ConfigurationSection) {
				ConfigurationSection section = (ConfigurationSection) value;
				Map<String, Object> innerSectionMap = getValues(section);
				serializeDeeply(innerSectionMap);
				entry.setValue(innerSectionMap);
			} else if (value instanceof ConfigurationSerializable) {
				ConfigurationSerializable serializable = (ConfigurationSerializable) value;
				Map<String, Object> innerSerializableData = serializeDeeply(serializable);
				entry.setValue(innerSerializableData);
			}
		});
	}

	// This does not store the given data under any key, but inserts it into the top-level map of a
	// YamlConfiguration.
	// Does not return null, even if the given Map is null.
	// Note: If the given map is the data of a serialized ConfigurationSerializable, and it includes
	// its serialized type key, the produced Yaml output may not be loadable again as a
	// YamlConfiguration, because it will deserialize as a ConfigurationSerializable instead of a
	// Map.
	public static String toFlatConfigYaml(Map<?, ?> map) {
		YamlConfiguration yamlConfig = YAML_CONFIG.get();
		try {
			setAll(yamlConfig, map);
			return yamlConfig.saveToString();
		} finally {
			clearConfigSection(yamlConfig);
		}
	}

	// Does not return null. Returns an empty String if the object is null.
	public static String toConfigYaml(String key, @Nullable Object object) {
		if (object == null) return "";
		YamlConfiguration yamlConfig = YAML_CONFIG.get();
		try {
			yamlConfig.set(key, object);
			return yamlConfig.saveToString();
		} finally {
			yamlConfig.set(key, null);
		}
	}

	public static String toConfigYamlWithoutTrailingNewline(String key, Object object) {
		return StringUtils.stripTrailingNewlines(toConfigYaml(key, object));
	}

	// The input is expected to be a serialized config Map.
	@SuppressWarnings("unchecked")
	public static <T> @Nullable T fromConfigYaml(@Nullable String yamlConfigString, String key) {
		if (StringUtils.isEmpty(yamlConfigString)) return null;
		assert yamlConfigString != null;
		YamlConfiguration yamlConfig = YAML_CONFIG.get();
		try {
			yamlConfig.loadFromString(yamlConfigString);
			return (T) yamlConfig.get(key);
		} catch (InvalidConfigurationException e) {
			return null;
		} finally {
			clearConfigSection(yamlConfig);
		}
	}

	// TODO Hack to detect issues during the deserialization of ConfigurationSerializables. Bukkit
	// does not throw exceptions in those cases, but instead only logs an error and then
	// deserializes the value as null.
	// When an error is detected, we wrap it into an InvalidConfigurationException.
	// The log records of the calling thread are captured via a temporarily installed logger filter.
	// The log records of other threads are logged as usual.
	public static void loadConfigSafely(
			FileConfiguration config,
			String contents
	) throws InvalidConfigurationException {
		Validate.notNull(config, "config is null");
		LogDetectionHandler errorDetectionHandler = new LogDetectionHandler();
		errorDetectionHandler.setLevel(Level.SEVERE);
		// Restored afterwards, in case of nested calls:
		LogDetectionHandler previousErrorDetectionHandler = ERROR_DETECTION_HANDLER.get();
		ERROR_DETECTION_HANDLER.set(errorDetectionHandler);
		installErrorDetectionFilter();
		try {
			// Load the config:
			config.loadFromString(contents);

			// Check if we detected an error:
			LogRecord error = errorDetectionHandler.getLastLogRecord();
			if (error != null) {
				throw new InvalidConfigurationException(error.getMessage(), error.getThrown());
			}
		} finally {
			uninstallErrorDetectionFilter();
			if (previousErrorDetectionHandler != null) {
				ERROR_DETECTION_HANDLER.set(previousErrorDetectionHandler);
			} else {
				ERROR_DETECTION_HANDLER.remove();
			}
		}
	}

	private static void installErrorDetectionFilter() {
		synchronized (CONFIG_SERIALIZATION_LOGGER) {
			activeSafeLoads++;
			if (activeSafeLoads > 1) {
				// Already installed:
				return;
			}

			Filter previousFilter = unwrapOwnFilters(CONFIG_SERIALIZATION_LOGGER.getFilter());
			CONFIG_SERIALIZATION_LOGGER.setFilter(new ErrorDetectionFilter(previousFilter));
		}
	}

	private static void uninstallErrorDetectionFilter() {
		synchronized (CONFIG_SERIALIZATION_LOGGER) {
			activeSafeLoads--;
			removeIdleErrorDetectionFilters();
		}
	}

	/**
	 * Removes the logger filters that {@link #loadConfigSafely(FileConfiguration, String)}
	 * temporarily installs, if they are no longer in use.
	 * <p>
	 * This is supposed to be called when the plugin is disabled, so that these filters do not
	 * outlive the plugin.
	 */
	public static void removeIdleErrorDetectionFilters() {
		synchronized (CONFIG_SERIALIZATION_LOGGER) {
			if (activeSafeLoads > 0) {
				// Still in use:
				return;
			}

			// If another filter has been set in the meantime (e.g. by another plugin that shades
			// this library), we cannot remove our filter without also removing the other filter.
			// Our filter then remains in place, but only delegates to its previous filter. It is
			// removed once it becomes the logger's filter again during a later install or removal.
			Filter currentFilter = CONFIG_SERIALIZATION_LOGGER.getFilter();
			if (currentFilter instanceof ErrorDetectionFilter) {
				CONFIG_SERIALIZATION_LOGGER.setFilter(unwrapOwnFilters(currentFilter));
			}
		}
	}

	// Only called while any of our filters that are still installed are idle.
	private static @Nullable Filter unwrapOwnFilters(@Nullable Filter filter) {
		Filter current = filter;
		while (current instanceof ErrorDetectionFilter ownFilter) {
			current = ownFilter.previousFilter;
		}
		return current;
	}

	private static final class ErrorDetectionFilter implements Filter {

		private final @Nullable Filter previousFilter;

		ErrorDetectionFilter(@Nullable Filter previousFilter) {
			this.previousFilter = previousFilter;
		}

		@Override
		public boolean isLoggable(@Nullable LogRecord record) {
			assert record != null;
			LogDetectionHandler errorDetectionHandler = ERROR_DETECTION_HANDLER.get();
			if (errorDetectionHandler == null) {
				// Not loading a config on this thread:
				return (previousFilter == null) || previousFilter.isLoggable(record);
			}

			// Capture errors and suppress all log records of this thread:
			if (errorDetectionHandler.isLoggable(record)) {
				errorDetectionHandler.publish(record);
			}
			return false;
		}
	}

	private ConfigUtils() {
	}
}
