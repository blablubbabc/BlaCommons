package de.blablubbabc.commons.data.serialization.bukkit;

import java.util.List;
import java.util.Map;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.util.bukkit.ImmutableTransformation;

public class TransformationSerializersTests {

	@Test
	public void testSerialize() {
		ImmutableTransformation transformation = ImmutableTransformation.of(
				new Vector3f(1.0F, 2.0F, 3.0F),
				new Quaternionf(0.0F, 1.0F, 0.0F, 0.0F),
				new Vector3f(2.0F, 2.0F, 2.0F),
				new Quaternionf()
		);
		// The identity right rotation is omitted:
		Assert.assertEquals(
				Map.<String, Object>of(
						"translation", List.of(1.0F, 2.0F, 3.0F),
						"left-rotation", List.of(0.0F, 1.0F, 0.0F, 0.0F),
						"scale", List.of(2.0F, 2.0F, 2.0F)
				),
				TransformationSerializers.DEFAULT.serialize(transformation)
		);
		Assert.assertEquals(
				Map.of(),
				TransformationSerializers.DEFAULT.serialize(ImmutableTransformation.IDENTITY)
		);
	}

	@Test
	public void testDeserialize() throws InvalidDataException {
		ImmutableTransformation transformation = ImmutableTransformation.of(
				new Vector3f(1.0F, 2.0F, 3.0F),
				new Quaternionf(0.0F, 1.0F, 0.0F, 0.0F),
				new Vector3f(2.0F, 2.0F, 2.0F),
				new Quaternionf()
		);
		Object data = TransformationSerializers.DEFAULT.serialize(transformation);
		Assert.assertNotNull(data);
		Assert.assertEquals(transformation, TransformationSerializers.DEFAULT.deserialize(data));
	}

	@Test
	public void testDeserializeDefaults() throws InvalidDataException {
		Assert.assertEquals(
				ImmutableTransformation.IDENTITY,
				TransformationSerializers.DEFAULT.deserialize(Map.of())
		);

		ImmutableTransformation expected = ImmutableTransformation.of(
				new Vector3f(),
				new Quaternionf(),
				new Vector3f(2.0F, 2.0F, 2.0F),
				new Quaternionf()
		);
		Assert.assertEquals(
				expected,
				TransformationSerializers.DEFAULT.deserialize(Map.of("scale", List.of(2, 2, 2)))
		);
	}

	@Test
	public void testDeserializeInvalid() {
		Object[] invalidData = {
				List.of(1, 2, 3),
				Map.of("translation", List.of(1, 2)),
				Map.of("right-rotation", List.of(0, 0, 0, 0))
		};
		for (Object data : invalidData) {
			Assert.assertThrows(
					String.valueOf(data),
					InvalidDataException.class,
					() -> TransformationSerializers.DEFAULT.deserialize(data)
			);
		}
	}
}
