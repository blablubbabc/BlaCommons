package de.blablubbabc.commons.config.setting;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.config.Config;
import de.blablubbabc.commons.config.value.ValueLoadException;
import de.blablubbabc.commons.config.value.ValueType;
import de.blablubbabc.commons.data.path.DataPath;
import de.blablubbabc.commons.util.java.ClassUtils;
import de.blablubbabc.commons.util.java.Validate;

/**
 * A {@link Setting} that wraps a {@link Field} of a config class.
 * <p>
 * Getting and setting the value of this Setting accesses the value of the wrapped field.
 *
 * @param <T>
 *            the value type
 */
public class FieldSetting<T> implements Setting<T> {

	private final Config config;
	private final Field field;
	private final @Nullable Object instance;
	private final DataPath path;
	private final ValueType<T> valueType;

	/**
	 * Creates a new {@link FieldSetting}.
	 * 
	 * @param config
	 *            the config, not <code>null</code>
	 * @param field
	 *            the field, not <code>null</code>
	 * @param instance
	 *            the object instance whose field is accessed, either the {@code config} itself, a
	 *            nested config section object, or <code>null</code> if the field is static
	 * @param path
	 *            the config path, consisting of the config section path and the config key, not
	 *            <code>null</code> or empty
	 * @param valueType
	 *            the value type, not <code>null</code>
	 */
	public FieldSetting(
			Config config,
			Field field,
			@Nullable Object instance,
			DataPath path,
			ValueType<T> valueType
	) {
		Validate.notNull(config, "config is null");
		Validate.notNull(field, "field is null");
		boolean isStatic = Modifier.isStatic(field.getModifiers());
		Validate.isTrue(instance != null || isStatic, "instance is null, but field is not static");
		Validate.isTrue(instance == null || !isStatic, "instance is not null, but field is static");
		Validate.notNull(path, "path is null");
		Validate.isTrue(!path.isEmpty(), "path is empty");
		Validate.notNull(valueType, "valueType is null");
		this.config = config;
		this.field = field;
		this.instance = instance;
		this.path = path;
		this.valueType = valueType;

		// Make the field accessible (it is inaccessible by default):
		// This is for example required to access private fields.
		field.setAccessible(true);
	}

	@Override
	public Config getConfig() {
		return config;
	}

	/**
	 * Gets the wrapped {@link Field}
	 * 
	 * @return the field
	 */
	public Field getField() {
		return field;
	}

	/**
	 * Gets the object whose field is accessed.
	 * 
	 * @return the object, or <code>null</code> if the field is static
	 */
	public @Nullable Object getInstance() {
		return instance;
	}

	@Override
	public DataPath getPath() {
		return path;
	}

	@Override
	public ValueType<T> getValueType() {
		return valueType;
	}

	@SuppressWarnings("unchecked")
	@Override
	public @Nullable T getValue() {
		try {
			// Note: The instance is ignored if the field is static.
			return (@Nullable T) field.get(instance);
		} catch (IllegalArgumentException | IllegalAccessException e) {
			throw new RuntimeException("Could not get the value from the setting's field!", e);
		}
	}

	@Override
	public void setValue(@Nullable T value) throws ValueLoadException {
		Class<?> fieldType = field.getType();
		if (!ClassUtils.isAssignableFrom(fieldType, value)) {
			throw new ValueLoadException("Value is of wrong type: Got "
					+ (value != null ? value.getClass().getName() : "null") + ", expected "
					+ fieldType.getName());
		}

		try {
			// Note: The instance is ignored if the field is static.
			field.set(instance, value);
		} catch (Exception e) {
			throw new ValueLoadException("Could not set the value of the setting's field!", e);
		}
	}
}
