package de.blablubbabc.commons.data.serialization.bukkit;

import java.util.Map;

import org.bukkit.entity.Display.Brightness;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class BrightnessSerializersTests {

	@Test
	public void testSerialize() {
		Assert.assertEquals(
				Map.of("block", 15, "sky", 3),
				BrightnessSerializers.DEFAULT.serialize(new Brightness(15, 3))
		);
		Assert.assertEquals(15, BrightnessSerializers.DEFAULT.serialize(new Brightness(15, 15)));
	}

	@Test
	public void testDeserialize() throws InvalidDataException {
		Assert.assertEquals(
				new Brightness(15, 0),
				BrightnessSerializers.DEFAULT.deserialize(Map.of("block", 15, "sky", 0))
		);
		Assert.assertEquals(new Brightness(15, 15), BrightnessSerializers.DEFAULT.deserialize(15));
	}

	@Test
	public void testDeserializeInvalid() {
		@NonNull Object[] invalidData = {
				Map.of("block", 15),
				Map.of("sky", 15),
				Map.of("block", 16, "sky", 0),
				Map.of("block", -1, "sky", 0),
				Map.of("block", 1.5D, "sky", 0),
				16,
				-1,
				1.5D,
				"bright"
		};
		for (Object data : invalidData) {
			Assert.assertThrows(
					String.valueOf(data),
					InvalidDataException.class,
					() -> BrightnessSerializers.DEFAULT.deserialize(data)
			);
		}
	}
}
