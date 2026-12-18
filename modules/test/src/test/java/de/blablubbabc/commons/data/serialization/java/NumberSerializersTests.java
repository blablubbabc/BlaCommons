package de.blablubbabc.commons.data.serialization.java;

import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class NumberSerializersTests {

	@Test
	public void testInteger() throws InvalidDataException {
		Assert.assertEquals(5, (int) NumberSerializers.INTEGER.deserialize(5));
		Assert.assertEquals(5, (int) NumberSerializers.INTEGER.deserialize(5L));
		Assert.assertEquals(5, (int) NumberSerializers.INTEGER.deserialize(5.0D));
		Assert.assertEquals(5, (int) NumberSerializers.INTEGER.deserialize("5"));
		for (Object invalid : List.<Object>of(1.5D, 3_000_000_000L, 1.0E10D, Double.NaN, "1.5")) {
			Assert.assertThrows(
					InvalidDataException.class,
					() -> NumberSerializers.INTEGER.deserialize(invalid)
			);
		}
	}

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
