package de.blablubbabc.commons.data.serialization.bukkit;

import java.util.List;

import org.joml.Vector3f;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class Vector3fSerializersTests {

	@Test
	public void testRoundTrip() throws InvalidDataException {
		Vector3f vector = new Vector3f(1.0F, 2.0F, 3.0F);
		Object data = Vector3fSerializers.DEFAULT.serialize(vector);
		Assert.assertNotNull(data);
		Assert.assertEquals(vector, Vector3fSerializers.DEFAULT.deserialize(data));
		Assert.assertEquals(vector, Vector3fSerializers.DEFAULT.deserialize(List.of(1, 2, 3)));
	}

	@Test
	public void testInvalidData() {
		Assert.assertThrows(
				InvalidDataException.class,
				() -> Vector3fSerializers.DEFAULT.deserialize(List.of(1, 2))
		);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> Vector3fSerializers.DEFAULT.deserialize(List.of(1, 2, Double.NaN))
		);
	}
}
