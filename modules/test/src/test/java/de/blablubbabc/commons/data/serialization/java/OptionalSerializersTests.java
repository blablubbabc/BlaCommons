package de.blablubbabc.commons.data.serialization.java;

import java.util.Optional;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class OptionalSerializersTests {

	private static final DataSerializer<Optional<Integer>> SERIALIZER
			= OptionalSerializers.orEmptyString(NumberSerializers.INTEGER);

	@Test
	public void testEmptyString() throws InvalidDataException {
		Assert.assertEquals(Optional.empty(), SERIALIZER.deserialize(""));
		Assert.assertEquals("", SERIALIZER.serialize(Optional.empty()));
	}

	@Test
	public void testValue() throws InvalidDataException {
		Optional<Integer> value = Optional.of(5);
		Object data = SERIALIZER.serialize(value);
		Assert.assertNotNull(data);
		Assert.assertEquals(value, SERIALIZER.deserialize(data));
		Assert.assertEquals(value, SERIALIZER.deserialize("5"));
	}

	@Test
	public void testInvalidData() {
		Assert.assertThrows(InvalidDataException.class, () -> SERIALIZER.deserialize(" "));
		Assert.assertThrows(InvalidDataException.class, () -> SERIALIZER.deserialize("a"));
	}
}
