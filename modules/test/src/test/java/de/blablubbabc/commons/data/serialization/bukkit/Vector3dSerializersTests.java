package de.blablubbabc.commons.data.serialization.bukkit;

import java.util.List;

import org.joml.Vector3d;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class Vector3dSerializersTests {

	@Test
	public void testRoundTrip() throws InvalidDataException {
		Vector3d vector = new Vector3d(1.0D, 2.0D, 3.0D);
		Object data = Vector3dSerializers.DEFAULT.serialize(vector);
		Assert.assertNotNull(data);
		Assert.assertEquals(vector, Vector3dSerializers.DEFAULT.deserialize(data));
		Assert.assertEquals(vector, Vector3dSerializers.DEFAULT.deserialize(List.of(1, 2, 3)));
	}

	@Test
	public void testInvalidData() {
		Assert.assertThrows(
				InvalidDataException.class,
				() -> Vector3dSerializers.DEFAULT.deserialize(List.of(1, 2))
		);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> Vector3dSerializers.DEFAULT.deserialize(List.of(1, 2, Double.NaN))
		);
	}
}
