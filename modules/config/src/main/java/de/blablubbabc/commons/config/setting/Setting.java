package de.blablubbabc.commons.config.setting;

import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.config.Config;
import de.blablubbabc.commons.config.value.ValueLoadException;
import de.blablubbabc.commons.config.value.ValueType;
import de.blablubbabc.commons.data.path.DataPath;
import de.blablubbabc.commons.util.java.Unsafe;

/**
 * Represents a config setting and its value in a particular config instance.
 *
 * @param <T>
 *            the value type
 */
public interface Setting<T> {

	/**
	 * Gets the {@link Config} this setting belongs to.
	 * 
	 * @return the config containing this setting
	 */
	public Config getConfig();

	/**
	 * Gets the config path of this setting, consisting of its config section path and its config
	 * key.
	 * 
	 * @return the config path, not <code>null</code> or empty
	 */
	public DataPath getPath();

	/**
	 * Gets the path of the config section that contains this setting, i.e. the parent path of its
	 * {@link #getPath() path}.
	 * 
	 * @return the config section path, not <code>null</code>, empty if the setting is not part of a
	 *         nested config section
	 */
	public default DataPath getSectionPath() {
		return Unsafe.assertNonNull(this.getPath().getParentPath());
	}

	/**
	 * Gets the config key of this setting inside its config section, i.e. the last segment of its
	 * {@link #getPath() path}.
	 * 
	 * @return the config key, not <code>null</code> or empty
	 */
	public default String getConfigKey() {
		return Unsafe.assertNonNull(this.getPath().getLastSegment());
	}

	/**
	 * Gets the {@link ValueType} of this setting.
	 * 
	 * @return the value type
	 */
	public ValueType<T> getValueType();

	/**
	 * Gets the current value of this setting.
	 * 
	 * @return the current value
	 */
	public @Nullable T getValue();

	/**
	 * Sets the value of this setting.
	 * 
	 * @param value
	 *            the new value
	 * @throws ValueLoadException
	 *             if the value could not be set
	 */
	public void setValue(@Nullable T value) throws ValueLoadException;
}
