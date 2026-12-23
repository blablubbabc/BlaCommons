package de.blablubbabc.commons.config;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.config.annotation.ConfigSection;
import de.blablubbabc.commons.config.annotation.WithDefaultValueType;
import de.blablubbabc.commons.config.annotation.WithValueType;
import de.blablubbabc.commons.config.annotation.WithValueTypeProvider;
import de.blablubbabc.commons.config.setting.FieldSetting;
import de.blablubbabc.commons.config.setting.Setting;
import de.blablubbabc.commons.config.value.DefaultValueTypes;
import de.blablubbabc.commons.config.value.ValueLoadException;
import de.blablubbabc.commons.config.value.ValueType;
import de.blablubbabc.commons.config.value.ValueTypeProvider;
import de.blablubbabc.commons.config.value.ValueTypeRegistry;
import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.data.path.DataPath;
import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.util.java.ClassUtils;
import de.blablubbabc.commons.util.java.CollectionUtils;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

public abstract class Config {

	/**
	 * A config section whose settings are included in the config.
	 * 
	 * @param path
	 *            the path of the config section, relative to the parent settings, not
	 *            <code>null</code>, can be empty
	 * @param type
	 *            the type whose settings are included, not <code>null</code>
	 * @param instance
	 *            the object whose settings are included, or <code>null</code> to only include the
	 *            static settings of the type
	 */
	protected record Section(DataPath path, Class<?> type, @Nullable Object instance) {
	}

	// Custom default value types specified via annotations on the config or config section classes:
	// Keyed by the config or config section class.
	// Lazily setup if required during settings setup.
	private @Nullable Map<Class<?>, ValueTypeRegistry> sectionDefaultValueTypes = null;

	// Lazily setup cache of all settings:
	private @Nullable Map<DataPath, FieldSetting<?>> settings = null;
	private @Nullable Collection<? extends FieldSetting<?>> settingsView = null;

	protected Config() {
	}

	/**
	 * A short prefix for log messages related to this config.
	 * 
	 * @return the log prefix, not <code>null</code>, can be empty
	 */
	public String getLogPrefix() {
		return "Config: ";
	}

	// SETTINGS SETUP

	private void setupSettings() {
		Map<DataPath, FieldSetting<?>> settings = this.settings;
		if (settings != null) {
			return; // Already setup
		}
		assert settingsView == null;

		settings = new LinkedHashMap<>();
		this.settings = settings;
		this.settingsView = Collections.unmodifiableCollection(settings.values());
		this.setupSettings(
				settings,
				this.getClass(),
				this,
				DataPath.EMPTY,
				new HashSet<>()
		);

		// The custom default value types are only required during the setup:
		sectionDefaultValueTypes = null;
	}

	private void setupSettings(
			Map<DataPath, FieldSetting<?>> settings,
			Class<?> sectionType,
			@Nullable Object instance,
			DataPath sectionPath,
			Set<Class<?>> parentSectionTypes
	) {
		if (!parentSectionTypes.add(sectionType)) {
			throw new IllegalStateException("Cyclic config section: " + sectionType.getName());
		}

		// The config class may override its config sections, but nested config sections are
		// determined by the default rules:
		var sections = instance == this
				? this.getConfigSections()
				: this.getConfigSections(sectionType, instance);
		// The sections that are not yet included:
		List<Section> remainingSections = new ArrayList<>(sections);

		// Includes the setting fields of parent classes (allows for composition of config and
		// config section classes):
		for (Class<?> settingsClass : walkSettingsClasses(sectionType)) {
			for (var field : settingsClass.getDeclaredFields()) {
				if (field.isSynthetic()) {
					continue;
				}

				// Config section fields include their settings at the position of the field:
				if (isConfigSection(field)) {
					Section section = removeFieldSection(remainingSections, field, instance);
					if (section != null) {
						this.setupSectionSettings(
								settings,
								section,
								sectionPath,
								parentSectionTypes
						);
					}

					continue;
				}

				// Filter fields:
				if (Modifier.isFinal(field.getModifiers()) || !this.isSetting(field)) {
					continue;
				}

				this.setupSetting(settings, sectionType, instance, sectionPath, field);
			}
		}

		// Sections without a corresponding field are included after all other settings:
		for (Section section : remainingSections) {
			this.setupSectionSettings(settings, section, sectionPath, parentSectionTypes);
		}

		parentSectionTypes.remove(sectionType);
	}

	// Removes and returns the first of the given sections whose instance is the value of the given
	// config section field, or returns null if there is no such section, i.e. if the config
	// overrides its sections and excludes the field's section.
	private static @Nullable Section removeFieldSection(
			List<Section> sections,
			Field field,
			@Nullable Object instance
	) {
		Object sectionInstance = getConfigSectionFieldValue(field, instance);
		var iterator = sections.iterator();
		while (iterator.hasNext()) {
			Section section = iterator.next();
			if (section.instance() == sectionInstance) {
				iterator.remove();
				return section;
			}
		}
		return null;
	}

	private void setupSectionSettings(
			Map<DataPath, FieldSetting<?>> settings,
			Section section,
			DataPath parentPath,
			Set<Class<?>> parentSectionTypes
	) {
		this.setupSettings(
				settings,
				section.type(),
				section.instance(),
				parentPath.append(section.path()),
				parentSectionTypes
		);
	}

	private void setupSetting(
			Map<DataPath, FieldSetting<?>> settings,
			Class<?> sectionType,
			@Nullable Object instance,
			DataPath sectionPath,
			Field field
	) {
		boolean isStatic = Modifier.isStatic(field.getModifiers());
		if (instance == null && !isStatic) {
			throw new IllegalStateException("Setting of a static config section is not static: "
					+ ClassUtils.getQualifiedFieldName(field));
		}

		DataPath path = sectionPath.append(this.getConfigKey(field));
		ValueType<?> valueType = this.setupValueType(field, sectionType);
		assert valueType != null;
		// Static fields are accessed without instance:
		@Nullable Object fieldInstance = isStatic ? null : instance;
		FieldSetting<?> setting = new FieldSetting<>(this, field, fieldInstance, path, valueType);

		// The same field of the same object can only be bound to one setting:
		for (FieldSetting<?> otherSetting : settings.values()) {
			if (otherSetting.getField().equals(field)
					&& otherSetting.getInstance() == setting.getInstance()) {
				throw new IllegalStateException("Setting "
						+ ClassUtils.getQualifiedFieldName(field) + " is included multiple times: '"
						+ otherSetting.getPath().toDisplayString() + "' and '"
						+ path.toDisplayString() + "'");
			}
		}

		FieldSetting<?> otherSetting = settings.putIfAbsent(path, setting);
		if (otherSetting != null) {
			throw new IllegalStateException("Duplicate setting '"
					+ setting.getPath().toDisplayString() + "': "
					+ ClassUtils.getQualifiedFieldName(otherSetting.getField()) + " and "
					+ ClassUtils.getQualifiedFieldName(field));
		}
	}

	// Walks the given class and its super classes, up until either Config or Object is reached,
	// i.e. the classes that are considered to declare config or config section settings.
	private static Iterable<Class<?>> walkSettingsClasses(Class<?> sectionType) {
		return () -> CollectionUtils.stream(ClassUtils.walkClassHierarchy(sectionType))
				.takeWhile(type -> type != Config.class && type != Object.class)
				.iterator();
	}

	private static boolean isConfigSection(Field field) {
		return field.getAnnotationsByType(ConfigSection.class).length > 0;
	}

	/**
	 * This can be used to exclude fields from the settings.
	 * <p>
	 * By default, all public fields are included. Fields can also be declared in parent config
	 * classes.
	 * <p>
	 * Synthetic and final fields, and fields annotated with {@link ConfigSection}, are always
	 * excluded.
	 * 
	 * @param field
	 *            the field
	 * @return <code>true</code> if the field is a setting, <code>false</code> otherwise
	 */
	protected boolean isSetting(Field field) {
		if (!Modifier.isPublic(field.getModifiers())) {
			return false;
		}
		return true;
	}

	// TODO Support for sections, e.g. by inner classes?
	// TODO Support @Key annotation.
	protected String getConfigKey(Field field) {
		return ConfigHelper.toConfigKey(field.getName());
	}

	// CONFIG SECTIONS

	/**
	 * Gets the {@link Section}s whose settings are included in this config.
	 * <p>
	 * By default, this returns the config sections specified via {@link ConfigSection} annotations
	 * on this config class, its parent classes, and their fields.
	 * <p>
	 * Config sections nested in the returned sections are always determined by the default rules.
	 * <p>
	 * Sections whose instance is the value of a config section field are included at the position
	 * of that field. All other sections are included after the other settings of the config, in the
	 * returned order.
	 * 
	 * @return the config sections, not <code>null</code>
	 */
	protected List<? extends Section> getConfigSections() {
		return this.getConfigSections(this.getClass(), this);
	}

	private List<? extends Section> getConfigSections(
			Class<?> sectionType,
			@Nullable Object instance
	) {
		List<Section> sections = new ArrayList<>();
		for (Class<?> settingsClass : walkSettingsClasses(sectionType)) {
			var typeAnnotations = settingsClass.getDeclaredAnnotationsByType(ConfigSection.class);
			for (ConfigSection annotation : typeAnnotations) {
				Class<?> nestedSectionType = annotation.type();
				if (nestedSectionType == Void.class) {
					throw new IllegalStateException("ConfigSection annotation of class "
							+ settingsClass.getName() + " does not specify a type!");
				}

				DataPath path = getSectionPath(annotation.path(), DataPath.EMPTY);
				sections.add(new Section(path, nestedSectionType, null));
			}

			for (Field field : settingsClass.getDeclaredFields()) {
				ConfigSection[] fieldAnnotations = field.getAnnotationsByType(ConfigSection.class);
				if (fieldAnnotations.length == 0) {
					continue;
				}

				if (fieldAnnotations.length > 1) {
					throw new IllegalStateException("Field "
							+ ClassUtils.getQualifiedFieldName(field)
							+ " has multiple ConfigSection annotations!");
				}

				ConfigSection annotation = fieldAnnotations[0];
				if (annotation.type() != Void.class) {
					throw new IllegalStateException("ConfigSection annotation of field "
							+ ClassUtils.getQualifiedFieldName(field)
							+ " must not specify a type!");
				}

				Object sectionInstance = getConfigSectionFieldValue(field, instance);
				DataPath defaultPath = DataPath.of(this.getConfigKey(field));
				DataPath path = getSectionPath(annotation.path(), defaultPath);
				sections.add(new Section(path, sectionInstance.getClass(), sectionInstance));
			}
		}
		return sections;
	}

	private static Object getConfigSectionFieldValue(Field field, @Nullable Object instance) {
		if (instance == null && !Modifier.isStatic(field.getModifiers())) {
			throw new IllegalStateException("Config section field of a static config section is "
					+ "not static: " + ClassUtils.getQualifiedFieldName(field));
		}

		Object value;
		try {
			field.setAccessible(true);
			// Note: The instance is ignored if the field is static.
			value = field.get(instance);
		} catch (Exception e) {
			throw new IllegalStateException("Could not get the value of config section field "
					+ ClassUtils.getQualifiedFieldName(field), e);
		}

		if (value == null) {
			throw new IllegalStateException("Config section field is null: "
					+ ClassUtils.getQualifiedFieldName(field));
		}

		return value;
	}

	private static DataPath getSectionPath(String[] segments, DataPath defaultPath) {
		if (segments.length == 0) {
			return defaultPath;
		}

		if (segments.length == 1 && segments[0].isEmpty()) {
			return DataPath.EMPTY;
		}

		// Annotation values do not contain null elements:
		@NonNull String[] nonNullSegments = Unsafe.castNonNull(segments);
		return DataPath.of(nonNullSegments);
	}

	private static DataContainer getOrCreateSectionData(
			DataContainer dataContainer,
			DataPath sectionPath
	) {
		DataPath parentPath = sectionPath.getParentPath();
		if (parentPath == null) {
			return dataContainer;
		}

		DataContainer parentData = getOrCreateSectionData(dataContainer, parentPath);
		String sectionKey = Unsafe.assertNonNull(sectionPath.getLastSegment());
		DataContainer sectionData = parentData.getContainer(sectionKey);
		if (sectionData == null) {
			sectionData = parentData.createContainer(sectionKey);
		}
		return sectionData;
	}

	// VALUE TYPES

	// Assert: Does not return null.
	// The section type is the config or config section class that includes the setting.
	protected <T> ValueType<T> setupValueType(Field field, Class<?> sectionType) {
		ValueType<T> valueType = this.getValueTypeByAnnotation(field);
		if (valueType != null) return valueType;

		valueType = this.getValueTypeByCustomDefaults(field, sectionType);
		if (valueType != null) return valueType;

		Type fieldType = field.getGenericType();
		valueType = DefaultValueTypes.get(fieldType);
		if (valueType != null) return valueType;

		// ValueType could not be determined:
		String configKey = this.getConfigKey(field);
		throw new IllegalStateException("Setting '" + configKey + "' is of unsupported type: "
				+ fieldType.getTypeName());
	}

	@SuppressWarnings("unchecked")
	protected final <T> @Nullable ValueType<T> getValueTypeByAnnotation(Field field) {
		WithValueType valueTypeAnnotation = field.getAnnotation(WithValueType.class);
		if (valueTypeAnnotation != null) {
			Class<? extends ValueType<?>> valueTypeClass = valueTypeAnnotation.value();
			assert valueTypeClass != null;
			return (ValueType<T>) instantiateValueType(valueTypeClass);
		}
		return null;
	}

	private static ValueType<?> instantiateValueType(
			Class<? extends ValueType<?>> valueTypeClass
	) {
		assert valueTypeClass != null;
		try {
			return valueTypeClass.getDeclaredConstructor().newInstance();
		} catch (Exception e) {
			throw new IllegalArgumentException("Could not instantiate ValueType: "
					+ valueTypeClass.getName(), e);
		}
	}

	protected final <T> @Nullable ValueType<T> getValueTypeByCustomDefaults(
			Field field,
			Class<?> sectionType
	) {
		Type fieldType = field.getGenericType();

		// The default value types defined by the config section take precedence:
		if (sectionType != this.getClass()) {
			var sectionCustomDefaultValueTypes = this.getCustomDefaultValueTypes(sectionType);
			ValueType<T> valueType = sectionCustomDefaultValueTypes.getValueType(fieldType);
			if (valueType != null) {
				return valueType;
			}
		}

		return this.getCustomDefaultValueTypes(this.getClass()).getValueType(fieldType);
	}

	private ValueTypeRegistry getCustomDefaultValueTypes(Class<?> sectionType) {
		Map<Class<?>, ValueTypeRegistry> sectionDefaultValueTypes = this.sectionDefaultValueTypes;
		if (sectionDefaultValueTypes == null) {
			sectionDefaultValueTypes = new HashMap<>();
			this.sectionDefaultValueTypes = sectionDefaultValueTypes;
		}

		return sectionDefaultValueTypes.computeIfAbsent(sectionType, type -> {
			ValueTypeRegistry customDefaultValueTypes = new ValueTypeRegistry();
			// Also take into account custom default value types specified in parent classes:
			for (Class<?> settingsClass : walkSettingsClasses(type)) {
				setupCustomDefaultValueTypes(customDefaultValueTypes, settingsClass);
			}
			return customDefaultValueTypes;
		});
	}

	private static void setupCustomDefaultValueTypes(
			ValueTypeRegistry customDefaultValueTypes,
			Class<?> settingsClass
	) {
		// WithDefaultValueType annotations:
		WithDefaultValueType[] defaultValueTypeAnnotations = settingsClass.getAnnotationsByType(WithDefaultValueType.class);
		assert defaultValueTypeAnnotations != null;
		for (WithDefaultValueType defaultValueTypeAnnotation : defaultValueTypeAnnotations) {
			Class<?> fieldType = defaultValueTypeAnnotation.fieldType();
			if (customDefaultValueTypes.hasCachedValueType(fieldType)) {
				// Only the first encountered default value type specification is used:
				continue;
			}

			Class<? extends ValueType<?>> valueTypeClass = defaultValueTypeAnnotation.valueType();
			assert valueTypeClass != null;
			ValueType<?> valueType = instantiateValueType(valueTypeClass);
			assert valueType != null; // Else: Exception is thrown.
			customDefaultValueTypes.register(fieldType, valueType);
		}

		// WithValueTypeProvider annotations:
		WithValueTypeProvider[] valueTypeProviderAnnotations = settingsClass.getAnnotationsByType(WithValueTypeProvider.class);
		assert valueTypeProviderAnnotations != null;
		for (WithValueTypeProvider valueTypeProviderAnnotation : valueTypeProviderAnnotations) {
			Class<? extends ValueTypeProvider> valueTypeProviderClass = valueTypeProviderAnnotation.value();
			assert valueTypeProviderClass != null;
			ValueTypeProvider valueTypeProvider = instantiateValueTypeProvider(valueTypeProviderClass);
			assert valueTypeProvider != null; // Else: Exception is thrown.
			customDefaultValueTypes.register(valueTypeProvider);
		}
	}

	private static ValueTypeProvider instantiateValueTypeProvider(
			Class<? extends ValueTypeProvider> valueTypeProviderClass
	) {
		assert valueTypeProviderClass != null;
		try {
			return valueTypeProviderClass.getDeclaredConstructor().newInstance();
		} catch (Exception e) {
			throw new IllegalArgumentException("Could not instantiate ValueTypeProvider: "
					+ valueTypeProviderClass.getName(), e);
		}
	}

	// SETTINGS

	/**
	 * Gets the settings.
	 * 
	 * @return an unmodifiable view on the settings
	 */
	public final Collection<? extends Setting<?>> getSettings() {
		this.setupSettings();
		return Unsafe.assertNonNull(settingsView);
	}

	// Returns null if there is no top-level setting for this config key:
	protected final @Nullable Setting<?> getSetting(String configKey) {
		return this.getSetting(DataPath.of(configKey));
	}

	// Returns null if there is no setting for this config path:
	protected final @Nullable Setting<?> getSetting(DataPath path) {
		this.setupSettings();
		return Unsafe.assertNonNull(settings).get(path);
	}

	// SAVING

	public void save(DataContainer dataContainer) {
		Validate.notNull(dataContainer, "dataContainer is null");
		for (Setting<?> setting : this.getSettings()) {
			this.saveSetting(dataContainer, setting);
		}
	}

	protected <T> void saveSetting(DataContainer dataContainer, Setting<T> setting) {
		assert setting.getConfig() == this;
		String configKey = setting.getConfigKey();
		ValueType<T> valueType = setting.getValueType();
		@Nullable T value = setting.getValue();
		DataContainer sectionData = getOrCreateSectionData(dataContainer, setting.getSectionPath());
		valueType.save(sectionData, configKey, value);
	}

	// LOADING

	public void load(ConfigData configData) throws ConfigLoadException {
		Validate.notNull(configData, "configData is null");
		for (Setting<?> setting : this.getSettings()) {
			this.loadSetting(configData, setting);
		}
		this.validateSettings();
	}

	protected <T> void loadSetting(
			ConfigData configData,
			Setting<T> setting
	) throws ConfigLoadException {
		assert setting.getConfig() == this;
		String configKey = setting.getConfigKey();
		ValueType<T> valueType = setting.getValueType();
		try {
			@Nullable T value;

			// Handle missing value:
			DataContainer sectionData = configData.getContainer(setting.getSectionPath());
			if (sectionData == null || !sectionData.contains(configKey)) {
				// We use the default value, if there is one:
				value = this.getDefaultValue(configData, setting); // Can be null
				this.onValueMissing(configData, setting, value);
			} else {
				// Load value:
				value = valueType.load(sectionData, configKey);
				assert value != null; // We expect an exception if the value cannot be loaded
			}

			// Apply value:
			if (value != null) {
				setting.setValue(value);
			} // Else: Retain previous value.
		} catch (ValueLoadException e) {
			this.onValueLoadException(configData, setting, e);
		}
	}

	protected <T> void onValueMissing(
			ConfigData configData,
			Setting<T> setting,
			@Nullable T defaultValue
	) throws ConfigLoadException {
		String configPath = setting.getPath().toDisplayString();
		if (defaultValue == null) {
			Log.warning(this.msgMissingValue(configPath));
		} else {
			Log.warning(this.msgUsingDefaultForMissingValue(configPath, defaultValue));
		}
	}

	protected String msgMissingValue(String configPath) {
		return this.getLogPrefix() + "Missing config entry: " + configPath;
	}

	protected String msgUsingDefaultForMissingValue(String configPath, Object defaultValue) {
		return this.getLogPrefix() + "Using default value for missing config entry: " + configPath;
	}

	protected <T> void onValueLoadException(
			ConfigData configData,
			Setting<T> setting,
			ValueLoadException e
	) throws ConfigLoadException {
		String configPath = setting.getPath().toDisplayString();
		Log.warning(this.msgValueLoadException(configPath, e));
		for (String extraMessage : e.getExtraMessages()) {
			Log.warning(this.getLogPrefix() + extraMessage);
		}
		// Note: Since the debug flag is itself loaded from the config, this might only have an
		// effect here during subsequent config reloads.
		Log.debug(this.getLogPrefix() + "Error details: ", e);
	}

	protected String msgValueLoadException(String configPath, ValueLoadException e) {
		return this.getLogPrefix() + "Could not load setting '" + configPath + "': "
				+ e.getMessage();
	}

	/**
	 * Validates the values of settings once all settings have been loaded.
	 */
	protected void validateSettings() {
	}

	// DEFAULT VALUES

	// Checks whether there are default values available.
	// This has to be consistent with #getDefaultValue.
	protected boolean hasDefaultValues(ConfigData configData) {
		return (configData.getDefaults() != null);
	}

	// Returns null if there is no default value.
	@SuppressWarnings("unchecked")
	protected <T> @Nullable T getDefaultValue(ConfigData configData, Setting<T> setting) {
		assert setting.getConfig() == this;

		DataContainer defaults = configData.getDefaults();
		if (defaults == null) {
			// No default config values available.
			return null;
		}

		DataContainer sectionDefaults = defaults.getContainer(setting.getSectionPath());
		if (sectionDefaults == null) {
			// No default values available for the config section of this setting.
			return null;
		}

		String configKey = setting.getConfigKey();
		ValueType<?> valueType = setting.getValueType();

		// Load default value:
		try {
			// Note: This can return null if the config data does not provide a default value for
			// this setting.
			return (T) valueType.load(sectionDefaults, configKey);
		} catch (ValueLoadException e) {
			var configPath = setting.getPath().toDisplayString();
			Log.warning(this.msgDefaultValueLoadException(configPath, e));
			Log.debug(this.getLogPrefix() + "Error details: ", e);
			return null;
		}
	}

	protected String msgDefaultValueLoadException(String configPath, ValueLoadException e) {
		return this.getLogPrefix() + "Could not load default value for setting '" + configPath
				+ "': " + e.getMessage();
	}

	/**
	 * Inserts the default values for missing settings into the given {@link ConfigData}.
	 * 
	 * @param configData
	 *            the config data, not <code>null</code>
	 * @return <code>true</code> if any default values have been inserted
	 */
	protected boolean insertMissingDefaultValues(ConfigData configData) {
		Validate.notNull(configData, "configData is null");
		if (!this.hasDefaultValues(configData)) {
			// No default config values available.
			return false;
		}

		// Initialize missing settings with their default value:
		boolean configChanged = false;
		for (Setting<?> setting : this.getSettings()) {
			if (this.insertMissingDefaultValue(configData, setting)) {
				configChanged = true;
			}
		}
		return configChanged;
	}

	// Returns true if the default value got inserted.
	protected <T> boolean insertMissingDefaultValue(ConfigData configData, Setting<T> setting) {
		assert setting.getConfig() == this;
		assert this.hasDefaultValues(configData);

		String configKey = setting.getConfigKey();
		DataContainer sectionData = configData.getContainer(setting.getSectionPath());
		if (sectionData != null && sectionData.contains(configKey)) {
			return false; // Not missing.
		}

		String configPath = setting.getPath().toDisplayString();
		Log.warning(this.msgInsertingDefault(configPath));

		// Get default value:
		@Nullable T defaultValue = this.getDefaultValue(configData, setting);
		if (defaultValue == null) {
			Log.warning(this.msgMissingDefault(configPath));
			return false;
		}

		// Save default value to config:
		ValueType<T> valueType = setting.getValueType();
		sectionData = getOrCreateSectionData(configData, setting.getSectionPath());
		valueType.save(sectionData, configKey, defaultValue);
		return true;
	}

	protected String msgInsertingDefault(String configPath) {
		return this.getLogPrefix() + "Inserting default value for missing config entry: "
				+ configPath;
	}

	protected String msgMissingDefault(String configPath) {
		return this.getLogPrefix() + "Missing default value for setting: " + configPath;
	}
}
