package de.blablubbabc.commons.config;

import java.util.List;
import java.util.logging.Logger;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import de.blablubbabc.commons.config.annotation.ConfigSection;
import de.blablubbabc.commons.config.annotation.WithDefaultValueType;
import de.blablubbabc.commons.config.bukkit.values.ColoredStringValue;
import de.blablubbabc.commons.config.setting.Setting;
import de.blablubbabc.commons.config.value.types.StringValue;
import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.data.path.DataPath;
import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.util.java.MapUtils;

@SuppressWarnings("unused")
public class ConfigSectionTests {

	public static class StaticSettings {
		public static String staticValue = "default";
		public static int staticNumber = 1;
	}

	@ConfigSection(type = StaticSettings.class)
	private static class ClassAnnotatedConfig extends Config {
		public String ownValue = "own";
	}

	private static class DerivedClassAnnotatedConfig extends ClassAnnotatedConfig {
	}

	public static class InstanceSettings {
		public String value = "default";
	}

	@ConfigSection(type = StaticSettings.class)
	private static class OrderedConfig extends Config {
		public String before = "a";
		@ConfigSection
		public final InstanceSettings section = new InstanceSettings();
		public String after = "b";
	}

	public static class EmbeddedSettings {
		public String embeddedValue = "default";
	}

	private static class FieldAnnotatedConfig extends Config {
		@ConfigSection
		public final InstanceSettings first = new InstanceSettings();
		@ConfigSection(path = "")
		public final EmbeddedSettings embedded = new EmbeddedSettings();
		@ConfigSection(path = { "a", "b" })
		public final InstanceSettings nested = new InstanceSettings();
	}

	public static class DuplicateSettings {
		public static String ownValue = "duplicate";
	}

	@ConfigSection(type = DuplicateSettings.class)
	private static class DuplicateConfig extends Config {
		public String ownValue = "own";
	}

	@ConfigSection(type = InstanceSettings.class)
	private static class MissingInstanceConfig extends Config {
	}

	@ConfigSection(type = StaticSettings.class, path = "a")
	@ConfigSection(type = StaticSettings.class, path = "b")
	private static class RepeatedStaticSectionConfig extends Config {
	}

	private static class RepeatedFieldAnnotationConfig extends Config {
		@ConfigSection(path = "a")
		@ConfigSection(path = "b")
		public final InstanceSettings settings = new InstanceSettings();
	}

	@ConfigSection(type = CyclicSettings.class)
	public static class CyclicSettings {
	}

	@ConfigSection(type = CyclicSettings.class)
	private static class CyclicConfig extends Config {
	}

	@WithDefaultValueType(fieldType = String.class, valueType = ColoredStringValue.class)
	public static class BaseConfig extends Config {
		public String baseValue = "default";
	}

	@WithDefaultValueType(fieldType = String.class, valueType = StringValue.class)
	private static class DerivedConfigWithBaseSection extends BaseConfig {
		@ConfigSection
		public final BaseConfig base = new BaseConfig();
	}

	@BeforeClass
	public static void setup() {
		Log.setLogger(Logger.getLogger(ConfigSectionTests.class.getName()));
	}

	@Test
	public void testClassAnnotation() throws ConfigLoadException {
		ClassAnnotatedConfig config = new ClassAnnotatedConfig();
		config.load(ConfigData.of(MapUtils.createMap(
				"own-value", "a",
				"static-value", "b",
				"static-number", 5
		)));
		Assert.assertEquals("a", config.ownValue);
		Assert.assertEquals("b", StaticSettings.staticValue);
		Assert.assertEquals(5, StaticSettings.staticNumber);
	}

	@Test
	public void testDerivedConfigIncludesParentSections() throws ConfigLoadException {
		DerivedClassAnnotatedConfig config = new DerivedClassAnnotatedConfig();
		Assert.assertNotNull(config.getSetting("static-value"));
		config.load(ConfigData.of(MapUtils.createMap(
				"own-value", "a",
				"static-value", "c",
				"static-number", 7
		)));
		Assert.assertEquals("c", StaticSettings.staticValue);
		Assert.assertEquals(7, StaticSettings.staticNumber);
	}

	@Test
	public void testFieldAnnotations() throws ConfigLoadException {
		FieldAnnotatedConfig config = new FieldAnnotatedConfig();
		Assert.assertNotNull(config.getSetting(DataPath.of("first", "value")));
		Assert.assertNotNull(config.getSetting("embedded-value"));
		Assert.assertNotNull(config.getSetting(DataPath.of("a", "b", "value")));
		Assert.assertNull("Config section field is a setting", config.getSetting("first"));

		config.load(ConfigData.of(MapUtils.createMap(
				"first", MapUtils.createMap("value", "x"),
				"embedded-value", "y",
				"a", MapUtils.createMap("b", MapUtils.createMap("value", "z"))
		)));
		Assert.assertEquals("x", config.first.value);
		Assert.assertEquals("y", config.embedded.embeddedValue);
		Assert.assertEquals("z", config.nested.value);

		DataContainer saved = DataContainer.create();
		config.save(saved);
		Assert.assertEquals("x", saved.get(DataPath.of("first", "value")));
		Assert.assertEquals("y", saved.get("embedded-value"));
		Assert.assertEquals("z", saved.get(DataPath.of("a", "b", "value")));
	}

	@Test
	public void testInsertMissingDefaultValuesIntoBukkitConfig() throws ConfigLoadException {
		YamlConfiguration defaults = new YamlConfiguration();
		defaults.set("first.value", "x");
		defaults.set("embedded-value", "y");
		defaults.set("a.b.value", "z");
		YamlConfiguration yaml = new YamlConfiguration();
		yaml.setDefaults(defaults);

		FieldAnnotatedConfig config = new FieldAnnotatedConfig();
		ConfigData configData = ConfigData.of(DataContainer.ofNonNull(yaml));
		Assert.assertTrue(config.insertMissingDefaultValues(configData));
		Assert.assertEquals("x", configData.get(DataPath.of("first", "value")));
		Assert.assertEquals("y", configData.get("embedded-value"));
		Assert.assertEquals("z", configData.get(DataPath.of("a", "b", "value")));

		config.load(configData);
		Assert.assertEquals("x", config.first.value);
		Assert.assertEquals("y", config.embedded.embeddedValue);
		Assert.assertEquals("z", config.nested.value);
	}

	@Test
	public void testSettingsOrder() {
		OrderedConfig config = new OrderedConfig();
		List<String> paths = config.getSettings().stream()
				.map(setting -> setting.getPath().toDisplayString())
				.toList();
		Assert.assertEquals(
				List.of("before", "section.value", "after", "static-value", "static-number"),
				paths
		);
	}

	@Test
	public void testMissingSectionUsesDefaults() throws ConfigLoadException {
		ConfigData configData = ConfigData.of(MapUtils.createMap());
		configData.setDefaults(DataContainer.ofNonNull(MapUtils.createMap(
				"first", MapUtils.createMap("value", "x")
		)));

		FieldAnnotatedConfig config = new FieldAnnotatedConfig();
		config.load(configData);
		Assert.assertEquals("x", config.first.value);
	}

	@Test(expected = IllegalStateException.class)
	public void testDuplicateKeys() {
		new DuplicateConfig().getSettings();
	}

	@Test(expected = IllegalStateException.class)
	public void testClassAnnotationWithInstanceSettings() {
		new MissingInstanceConfig().getSettings();
	}

	@Test(expected = IllegalStateException.class)
	public void testRepeatedFieldAnnotation() {
		new RepeatedFieldAnnotationConfig().getSettings();
	}

	@Test(expected = IllegalStateException.class)
	public void testRepeatedStaticSection() {
		new RepeatedStaticSectionConfig().getSettings();
	}

	@Test
	public void testSectionDefaultValueTypesTakePrecedence() {
		// The config and the section shared the same base class:
		DerivedConfigWithBaseSection config = new DerivedConfigWithBaseSection();
		Setting<?> ownSetting = config.getSetting("base-value");
		Setting<?> sectionSetting = config.getSetting(DataPath.of("base", "base-value"));
		Assert.assertNotNull(ownSetting);
		Assert.assertNotNull(sectionSetting);
		// The config's default value types take precedence for its inherited settings:
		Assert.assertEquals(StringValue.class, ownSetting.getValueType().getClass());
		// The section type's default value types take precedence for the section's settings:
		Assert.assertEquals(ColoredStringValue.class, sectionSetting.getValueType().getClass());
	}

	@Test(expected = IllegalStateException.class)
	public void testCyclicSections() {
		new CyclicConfig().getSettings();
	}
}
