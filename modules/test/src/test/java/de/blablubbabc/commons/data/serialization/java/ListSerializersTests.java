package de.blablubbabc.commons.data.serialization.java;

import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class ListSerializersTests {

	private static final DataSerializer<List<Integer>> SERIALIZER = ListSerializers.of(
			NumberSerializers.INTEGER
	);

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
}
