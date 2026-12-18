package de.blablubbabc.commons.data.serialization.java;

import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.util.java.DoubleRange;

public class DoubleRangeSerializersTests {

	@Test
	public void testSerialize() {
		Assert.assertEquals(2.0D, DoubleRangeSerializers.DEFAULT.serialize(DoubleRange.of(2.0D)));
		Assert.assertEquals(
				List.of(1.0D, 2.0D),
				DoubleRangeSerializers.DEFAULT.serialize(new DoubleRange(1.0D, 2.0D))
		);
	}

	@Test
	public void testDeserialize() throws InvalidDataException {
		Assert.assertEquals(DoubleRange.of(2.0D), DoubleRangeSerializers.DEFAULT.deserialize(2));
		Assert.assertEquals(
				new DoubleRange(1.0D, 3.0D),
				DoubleRangeSerializers.DEFAULT.deserialize(List.of(3.0D, 1.0D))
		);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> DoubleRangeSerializers.DEFAULT.deserialize(List.of(1.0D))
		);
	}
}
