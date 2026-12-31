package de.blablubbabc.commons.data.serialization.java;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.EntrySerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.util.java.Unsafe;

public class ListSerializersTests {

	private static final DataSerializer<List<Integer>> SERIALIZER = ListSerializers.of(
			NumberSerializers.INTEGER
	);

	private record NamedValue(String name, int value) {
	}

	private static final DataSerializer<List<NamedValue>> ENTRIES_SERIALIZER = ListSerializers
			.fromEntries(new EntrySerializer<NamedValue>() {
				@Override
				public String getKey(NamedValue value) {
					return value.name();
				}

				@Override
				public @Nullable Object serialize(NamedValue value) {
					return value.value();
				}

				@Override
				public NamedValue deserialize(String key, Object data) throws InvalidDataException {
					return new NamedValue(key, NumberSerializers.INTEGER.deserialize(data));
				}
			});

	@Test
	public void testRoundTrip() throws InvalidDataException {
		List<Integer> value = List.of(1, 2, 3);
		Object data = SERIALIZER.serialize(value);
		Assert.assertTrue(data instanceof List);
		Assert.assertEquals(value, SERIALIZER.deserialize(data));
		Assert.assertEquals(value, SERIALIZER.deserialize(List.of(1, "2", 3)));
	}

	@Test
	public void testInvalidData() {
		Assert.assertThrows(InvalidDataException.class, () -> SERIALIZER.deserialize("1"));
		Assert.assertThrows(
				InvalidDataException.class,
				() -> SERIALIZER.deserialize(Arrays.asList(1, null))
		);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> SERIALIZER.deserialize(List.of(1, "a"))
		);
	}

	@Test
	public void testEntriesRoundTrip() throws InvalidDataException {
		List<NamedValue> value = List.of(new NamedValue("b", 1), new NamedValue("a", 2));
		Object data = Unsafe.assertNonNull(ENTRIES_SERIALIZER.serialize(value));
		Assert.assertEquals(Map.of("b", 1, "a", 2), data);
		Assert.assertEquals(value, ENTRIES_SERIALIZER.deserialize(data));
	}

	@Test
	public void testEntriesInvalidData() {
		Assert.assertThrows(InvalidDataException.class, () -> ENTRIES_SERIALIZER.deserialize("1"));
		Assert.assertThrows(
				InvalidDataException.class,
				() -> ENTRIES_SERIALIZER.deserialize(Map.of("a", "x"))
		);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> ENTRIES_SERIALIZER.deserialize(Map.of("", 1))
		);
		Map<String, @Nullable Object> nullEntry = new HashMap<>();
		nullEntry.put("a", null);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> ENTRIES_SERIALIZER.deserialize(nullEntry)
		);
	}

	@Test
	public void testEntriesDuplicateKeys() {
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> ENTRIES_SERIALIZER.serialize(
						List.of(new NamedValue("a", 1), new NamedValue("a", 2))
				)
		);
	}
}
