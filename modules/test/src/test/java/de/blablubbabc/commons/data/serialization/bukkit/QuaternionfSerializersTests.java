package de.blablubbabc.commons.data.serialization.bukkit;

import java.util.List;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.joml.Quaternionf;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class QuaternionfSerializersTests {

	@Test
	public void testRoundTrip() throws InvalidDataException {
		Quaternionf quaternion = new Quaternionf(0.0F, 1.0F, 0.0F, 0.0F);
		Object data = QuaternionfSerializers.NORMALIZED.serialize(quaternion);
		Assert.assertNotNull(data);
		Assert.assertEquals(List.of(0.0F, 1.0F, 0.0F, 0.0F), data);
		Assert.assertEquals(quaternion, QuaternionfSerializers.NORMALIZED.deserialize(data));
	}

	@Test
	public void testNormalization() throws InvalidDataException {
		Assert.assertEquals(
				new Quaternionf(0.0F, 1.0F, 0.0F, 0.0F),
				QuaternionfSerializers.NORMALIZED.deserialize(List.of(0, 2, 0, 0))
		);
	}

	@Test
	public void testInvalidData() {
		@NonNull Object[] invalidData = {
				List.of(0, 0, 1),
				List.of(0, 0, 0, 0),
				List.of(0, 0, 0, Double.NaN)
		};
		for (Object data : invalidData) {
			Assert.assertThrows(
					String.valueOf(data),
					InvalidDataException.class,
					() -> QuaternionfSerializers.NORMALIZED.deserialize(data)
			);
		}
	}
}
