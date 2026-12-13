package de.blablubbabc.commons.data.serialization.java;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class NumberSerializersTests {

	@Test
	public void testFiniteDouble() throws InvalidDataException {
		Assert.assertEquals(1.5D, NumberSerializers.FINITE_DOUBLE.deserialize("1.5"), 0.0D);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> NumberSerializers.FINITE_DOUBLE.deserialize(Double.NaN)
		);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> NumberSerializers.FINITE_DOUBLE.deserialize("Infinity")
		);
	}

	@Test
	public void testFiniteFloat() throws InvalidDataException {
		Assert.assertEquals(1.5F, NumberSerializers.FINITE_FLOAT.deserialize(1.5D), 0.0F);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> NumberSerializers.FINITE_FLOAT.deserialize("NaN")
		);
		// Out of the float range:
		Assert.assertThrows(
				InvalidDataException.class,
				() -> NumberSerializers.FINITE_FLOAT.deserialize(1.0E300D)
		);
	}
}
