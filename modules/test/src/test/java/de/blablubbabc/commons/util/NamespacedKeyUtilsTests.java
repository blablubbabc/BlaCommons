package de.blablubbabc.commons.util;

import org.bukkit.NamespacedKey;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.util.bukkit.NamespacedKeyUtils;
import de.blablubbabc.commons.util.java.Unsafe;

public class NamespacedKeyUtilsTests {

	@Test
	public void testParsing() {
		// No namespace specified (implicitly uses the Minecraft namespace):
		testParsing("", null); // Empty
		testParsing("bla", NamespacedKey.minecraft("bla"));
		// Different word separators:
		testParsing("bla_blubb", NamespacedKey.minecraft("bla_blubb"));
		testParsing("bla-blubb", NamespacedKey.minecraft("bla_blubb"));
		testParsing("bla blubb", NamespacedKey.minecraft("bla_blubb"));
		testParsing("bla.blubb", NamespacedKey.minecraft("bla.blubb"));
		testParsing("bla/blubb", NamespacedKey.minecraft("bla/blubb"));
		// Leading and trailing spaces:
		testParsing(" bla_blubb  ", NamespacedKey.minecraft("bla_blubb"));
		// Upper case characters:
		testParsing("bla_BluBB", NamespacedKey.minecraft("bla_blubb"));

		testParsing(":", null);
		testParsing(":bla", NamespacedKey.minecraft("bla"));
		testParsing(":bla_blubb", NamespacedKey.minecraft("bla_blubb"));
		testParsing(":bla-blubb", NamespacedKey.minecraft("bla_blubb"));
		testParsing(":bla blubb", NamespacedKey.minecraft("bla_blubb"));
		testParsing(":bla.blubb", NamespacedKey.minecraft("bla.blubb"));
		testParsing(":bla/blubb", NamespacedKey.minecraft("bla/blubb"));
		testParsing(" :bla_blubb  ", NamespacedKey.minecraft("bla_blubb"));
		testParsing(":bla_BluBB", NamespacedKey.minecraft("bla_blubb"));

		// Explicit Minecraft namespace:
		testParsing("minecraft:", null);
		testParsing("minecraft:bla", NamespacedKey.minecraft("bla"));
		testParsing("minecraft:bla_blubb", NamespacedKey.minecraft("bla_blubb"));
		testParsing("minecraft:bla-blubb", NamespacedKey.minecraft("bla_blubb"));
		testParsing("minecraft:bla blubb", NamespacedKey.minecraft("bla_blubb"));
		testParsing("minecraft:bla.blubb", NamespacedKey.minecraft("bla.blubb"));
		testParsing("minecraft:bla/blubb", NamespacedKey.minecraft("bla/blubb"));
		testParsing(" minecraft:bla_blubb  ", NamespacedKey.minecraft("bla_blubb"));
		testParsing("minecraft:bla_BluBB", NamespacedKey.minecraft("bla_blubb"));

		// Custom namespace:
		testParsing("custom:", null);
		testParsing("custom:bla", NamespacedKeyUtils.create("custom", "bla"));
		testParsing("custom:bla_blubb", NamespacedKeyUtils.create("custom", "bla_blubb"));
		// Dash might be valid:
		testParsing("custom:bla-blubb", NamespacedKeyUtils.create("custom", "bla-blubb"));
		testParsing("custom:bla blubb", NamespacedKeyUtils.create("custom", "bla_blubb"));
		testParsing("custom:bla.blubb", NamespacedKeyUtils.create("custom", "bla.blubb"));
		testParsing("custom:bla/blubb", NamespacedKeyUtils.create("custom", "bla/blubb"));
		testParsing(" custom:bla_blubb  ", NamespacedKeyUtils.create("custom", "bla_blubb"));
		testParsing("custom:bla_BluBB", NamespacedKeyUtils.create("custom", "bla_blubb"));
	}

	private void testParsing(String input, @Nullable NamespacedKey expected) {
		NamespacedKey parsed = NamespacedKeyUtils.parse(input);
		Assert.assertEquals(
				Unsafe.nullableAsNonNull(expected),
				Unsafe.nullableAsNonNull(parsed)
		);
	}

	@Test
	public void testOf() {
		Assert.assertEquals(NamespacedKeyUtils.create("custom", "bla_blubb"),
				NamespacedKeyUtils.of("custom", "bla_blubb"));
		Assert.assertNull(NamespacedKeyUtils.of("", "bla"));
		Assert.assertNull(NamespacedKeyUtils.of("custom", ""));
		Assert.assertNull(NamespacedKeyUtils.of("custom", "Bla"));
		Assert.assertNull(NamespacedKeyUtils.of("cus tom", "bla"));
	}

	@Test
	public void testFromString() {
		var expected = NamespacedKeyUtils.create("custom", "bla");
		Assert.assertEquals(expected, NamespacedKeyUtils.fromString("custom:bla", null));
		Assert.assertEquals(expected, NamespacedKeyUtils.fromString("custom:bla", "other"));
		Assert.assertEquals(expected, NamespacedKeyUtils.fromString("bla", "custom"));
		Assert.assertEquals(expected, NamespacedKeyUtils.fromString(":bla", "custom"));
		Assert.assertNull(NamespacedKeyUtils.fromString("bla", null));
		Assert.assertNull(NamespacedKeyUtils.fromString("custom:", null));
		Assert.assertNull(NamespacedKeyUtils.fromString("custom:bla:blubb", null));
		// Not normalized:
		Assert.assertNull(NamespacedKeyUtils.fromString("custom:Bla", null));
		Assert.assertNull(NamespacedKeyUtils.fromString(" custom:bla", null));
	}

	private static void assertValidKey(String expected, String string) {
		var key = NamespacedKeyUtils.toValidKey(string);
		Assert.assertEquals("Unexpected key for '" + string + "'!", expected, key);
		Assert.assertNotNull("Invalid key for '" + string + "'!",
				NamespacedKey.fromString(NamespacedKeyUtils.format("test", key))
		);
	}

	@Test
	public void testToValidKeyValidKeysUnchanged() {
		assertValidKey("already_ok-1.2/x", "already_ok-1.2/x");
		assertValidKey("foo_", "foo_");
		assertValidKey("_foo", "_foo");
		assertValidKey("a__b", "a__b");
	}

	@Test
	public void testToValidKeyLowerCase() {
		assertValidKey("my_item_v2", "My_Item_V2");
	}

	@Test
	public void testToValidKeyInvalidCharactersReplaced() {
		assertValidKey("a_b", "a+b");
		assertValidKey("x_y", "x y");
		assertValidKey("a_-b", "a+-b");
		assertValidKey("a_.b", "a+.b");
	}

	@Test
	public void testToValidKeyNonAsciiCharacters() {
		assertValidKey("pfel", "Äpfel");
		assertValidKey("gr_e", "Grüße");
	}

	@Test
	public void testToValidKeyInvalidCharacterRunsMerged() {
		assertValidKey("x_y", "x  y");
		assertValidKey("a_b", "a+(~b");
		assertValidKey("a_b", "a_+_b");
		assertValidKey("a_b", "a__+__b");
	}

	@Test
	public void testToValidKeyInvalidCharactersAtBoundariesRemoved() {
		assertValidKey("item_v2", "item+(v2)");
		assertValidKey("v2_item", "(v2)item");
		assertValidKey("foo", "foo_+");
		assertValidKey("foo", "+_foo");
		assertValidKey("foo", " foo ");
	}

	@Test
	public void testToValidKeyNoValidCharacters() {
		assertValidKey("_", "");
		assertValidKey("_", "+++");
		assertValidKey("_", "_+_");
	}
}
