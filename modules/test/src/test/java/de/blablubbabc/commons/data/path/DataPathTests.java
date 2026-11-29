package de.blablubbabc.commons.data.path;

import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

public class DataPathTests {

	@Test
	public void testOf() {
		Assert.assertSame(DataPath.EMPTY, DataPath.of());
		Assert.assertSame(DataPath.EMPTY, DataPath.of(List.of()));
		DataPath path = DataPath.of("a", "b", "c");
		Assert.assertEquals(3, path.getLength());
		Assert.assertEquals(List.of("a", "b", "c"), path.getSegments());
		Assert.assertEquals(path, DataPath.of(List.of("a", "b", "c")));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testEmptySegment() {
		DataPath.of("a", "");
	}

	@Test
	public void testSegments() {
		DataPath path = DataPath.of("a", "b", "c");
		Assert.assertEquals("a", path.getFirstSegment());
		Assert.assertEquals("c", path.getLastSegment());
		Assert.assertNull(DataPath.EMPTY.getFirstSegment());
		Assert.assertNull(DataPath.EMPTY.getLastSegment());
		Assert.assertEquals(List.of(), DataPath.EMPTY.getSegments());
	}

	@Test
	public void testParentAndChildPath() {
		DataPath parent = DataPath.of("a", "b");
		DataPath path = parent.append("c");
		Assert.assertSame(parent, path.getParentPath());
		Assert.assertEquals(DataPath.of("b", "c"), path.getChildPath());
		Assert.assertSame(DataPath.EMPTY, DataPath.of("a").getParentPath());
		Assert.assertSame(DataPath.EMPTY, DataPath.of("a").getChildPath());
		Assert.assertNull(DataPath.EMPTY.getParentPath());
		Assert.assertNull(DataPath.EMPTY.getChildPath());
	}

	@Test
	public void testSubPath() {
		DataPath path = DataPath.of("a", "b", "c", "d");
		Assert.assertSame(path, path.getSubPath(0, 4));
		Assert.assertSame(path.getParentPath(), path.getSubPath(0, 3));
		Assert.assertEquals(DataPath.of("b", "c"), path.getSubPath(1, 3));
		Assert.assertEquals(DataPath.of("d"), path.getSubPath(3, 4));
		Assert.assertSame(DataPath.EMPTY, path.getSubPath(2, 2));
	}

	@Test(expected = IndexOutOfBoundsException.class)
	public void testSubPathOutOfBounds() {
		DataPath.of("a", "b").getSubPath(1, 3);
	}

	@Test
	public void testAppendPath() {
		DataPath path = DataPath.of("a", "b");
		Assert.assertSame(path, path.append(DataPath.EMPTY));
		Assert.assertSame(path, DataPath.EMPTY.append(path));
		Assert.assertEquals(DataPath.of("a", "b", "c", "d"), path.append(DataPath.of("c", "d")));
	}

	@Test
	public void testEquals() {
		DataPath path = DataPath.of("a", "b");
		Assert.assertEquals(path, DataPath.of("a").append("b"));
		Assert.assertNotEquals(path, DataPath.of("a", "c"));
		Assert.assertNotEquals(path, DataPath.of("a"));
		Assert.assertNotEquals(DataPath.of("a.b"), path);
	}

	@Test
	public void testHashCode() {
		DataPath path1 = DataPath.of("a", "b");
		DataPath path2 = DataPath.of("a", "b");
		Assert.assertEquals(path1, path2);
		Assert.assertEquals(path1.hashCode(), path2.hashCode());
	}

	@Test
	public void testResolve() {
		Object list = List.of("x", Map.of("c", "y"));
		Map<String, Object> data = Map.of("a", Map.of("b", list));
		Assert.assertSame(data, DataPath.EMPTY.resolve(data));
		Assert.assertEquals("x", DataPath.of("a", "b", "0").resolve(data));
		Assert.assertEquals("y", DataPath.of("a", "b", "1", "c").resolve(data));
		Assert.assertNull(DataPath.of("a", "missing", "c").resolve(data));
		Assert.assertNull(DataPath.of("a", "b", "notAnIndex").resolve(data));
		Assert.assertNull(DataPath.of("a").resolve(null));
	}

	@Test
	public void testStrings() {
		DataPath path = DataPath.of("a", "b.c");
		Assert.assertEquals("a.b.c", path.toDisplayString());
		Assert.assertEquals("", DataPath.EMPTY.toDisplayString());
		Assert.assertEquals("[a, b.c]", path.toString());
	}
}
