package de.blablubbabc.commons.data.container;

import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.path.DataPath;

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

	@Test
	public void testUnmodifiableViewRemove() {
		DataContainer dataContainer = DataContainer.create();
		dataContainer.set("a", "x");
		DataContainer view = dataContainer.asView();
		Assert.assertThrows(UnsupportedOperationException.class, () -> view.remove("a"));
		Assert.assertEquals("x", dataContainer.get("a"));
	}
}
