package de.blablubbabc.commons.data.serialization.java;

import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.util.java.IntRange;

public class IntRangeSerializersTests {

	@Test
	public void testSerialize() {
		Assert.assertEquals(2, IntRangeSerializers.DEFAULT.serialize(IntRange.of(2)));
		Assert.assertEquals(
				List.of(1, 2),
				IntRangeSerializers.DEFAULT.serialize(new IntRange(1, 2))
		);
	}

	@Test
	public void testDeserialize() throws InvalidDataException {
		Assert.assertEquals(IntRange.of(2), IntRangeSerializers.DEFAULT.deserialize(2));
		Assert.assertEquals(
				new IntRange(1, 3),
				IntRangeSerializers.DEFAULT.deserialize(List.of(3, 1))
		);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> IntRangeSerializers.DEFAULT.deserialize(List.of(1))
		);
	}
}
