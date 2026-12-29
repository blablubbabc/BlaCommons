package de.blablubbabc.commons.data.container;

import java.util.Map;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.container.value.DataValue;
import de.blablubbabc.commons.data.path.DataPath;
import de.blablubbabc.commons.util.java.Unsafe;

public class DataContainerTests {

	@Test
	public void testPathAccess() {
		DataContainer dataContainer = DataContainer.ofNonNull(Map.of("a", Map.of("b", "x")));
		Assert.assertEquals("x", dataContainer.get(DataPath.of("a", "b")));
		Assert.assertNull(dataContainer.get(DataPath.of("a", "missing")));
		Assert.assertTrue(dataContainer.contains(DataPath.of("a", "b")));
		Assert.assertFalse(dataContainer.contains(DataPath.of("a", "missing")));

		DataContainer section = dataContainer.getContainer(DataPath.of("a"));
		Assert.assertNotNull(section);
		Assert.assertEquals("x", section.get("b"));
		Assert.assertNull(dataContainer.getContainer(DataPath.of("a", "b")));
		Assert.assertSame(dataContainer, dataContainer.getContainer(DataPath.EMPTY));
	}

	private static void assertCreateContainer(DataContainer dataContainer) {
		dataContainer.createContainer("a").set("b", "x");
		// The retrieved container wraps the stored serialized form of the created container: This
		// also tests that modifications of the serialized data write through.
		DataContainer section = dataContainer.getContainer("a");
		Assert.assertNotNull(section);
		section.set("c", "y");
		Assert.assertEquals("x", dataContainer.get(DataPath.of("a", "b")));
		Assert.assertEquals("y", dataContainer.get(DataPath.of("a", "c")));
	}

	@Test
	public void testCreateContainer() {
		assertCreateContainer(DataContainer.create());

		YamlConfiguration yaml = new YamlConfiguration();
		assertCreateContainer(DataContainer.ofNonNull(yaml));
		// Creates a config section that is also accessible via the Bukkit config API:
		Assert.assertEquals("x", yaml.get("a.b"));
	}

	@Test
	public void testDataValueCreateContainer() {
		DataContainer dataContainer = DataContainer.create();
		DataValue dataValue = dataContainer.getDataValue("a");
		dataValue.createContainer().set("b", "x");
		DataContainer section = dataValue.getContainer();
		Assert.assertNotNull(section);
		section.set("c", "y");
		Assert.assertEquals("x", dataContainer.get(DataPath.of("a", "b")));
		Assert.assertEquals("y", dataContainer.get(DataPath.of("a", "c")));
	}

	@Test
	public void testUnmodifiableViewRemove() {
		DataContainer dataContainer = DataContainer.create();
		dataContainer.set("a", "x");
		DataContainer view = dataContainer.asView();
		Assert.assertThrows(UnsupportedOperationException.class, () -> view.remove("a"));
		Assert.assertEquals("x", dataContainer.get("a"));
	}

	@Test
	public void testUnmodifiableViewSerialize() {
		DataContainer dataContainer = DataContainer.create();
		Object serialized = Unsafe.assertNonNull(dataContainer.asView().serialize());
		DataContainer serializedView = DataContainer.ofNonNull(serialized);
		Assert.assertThrows(
				UnsupportedOperationException.class,
				() -> serializedView.set("a", "x")
		);
		Assert.assertFalse(dataContainer.contains("a"));
	}
}
