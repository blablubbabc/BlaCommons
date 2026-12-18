package de.blablubbabc.commons.data.serialization.bukkit;

import java.util.List;
import java.util.Map;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.joml.Vector3d;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.MissingDataException;
import de.blablubbabc.commons.util.bukkit.VectorRange;

public class VectorRangeSerializersTests {

	@Test
	public void testFixedRange() throws InvalidDataException {
		VectorRange range = VectorRange.of(new Vector3d(1.0D, 2.0D, 3.0D));
		Object data = VectorRangeSerializers.DEFAULT.serialize(range);
		Assert.assertEquals(List.of(1.0D, 2.0D, 3.0D), data);
		Assert.assertEquals(range, VectorRangeSerializers.DEFAULT.deserialize(List.of(1, 2, 3)));
	}

	@Test
	public void testRange() throws InvalidDataException {
		VectorRange range = new VectorRange(new Vector3d(0.0D), new Vector3d(1.0D, 2.0D, 3.0D));
		Object data = VectorRangeSerializers.DEFAULT.serialize(range);
		Assert.assertEquals(
				Map.<String, Object>of(
						"min", List.of(0.0D, 0.0D, 0.0D),
						"max", List.of(1.0D, 2.0D, 3.0D)
				),
				data
		);
		Assert.assertEquals(
				range,
				VectorRangeSerializers.DEFAULT.deserialize(
						Map.<String, Object>of(
								"min", List.of(0, 0, 0),
								"max", List.of(1, 2, 3)
						)
				)
		);
	}

	@Test
	public void testIncompleteRange() {
		Map<String, Object> data = Map.of("min", List.of(0, 0, 0));
		@Nullable InvalidDataException e = Assert.assertThrows(
				InvalidDataException.class,
				() -> VectorRangeSerializers.DEFAULT.deserialize(data)
		);
		// Serializers are not expected to throw a MissingDataException:
		Assert.assertFalse(e instanceof MissingDataException);
	}
}
