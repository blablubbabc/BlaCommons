package de.blablubbabc.commons.data.serialization.bukkit;

import java.util.Map;

import org.bukkit.NamespacedKey;
import org.bukkit.SoundCategory;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.MissingDataException;
import de.blablubbabc.commons.util.bukkit.SoundEffect;

public class SoundEffectSerializersTests {

	private static final SoundEffect SOUND_EFFECT = new SoundEffect(
			NamespacedKey.minecraft("ui.button.click")
	);

	@Test
	public void testCompactRepresentation() throws InvalidDataException {
		Assert.assertEquals(
				"minecraft:ui.button.click",
				SoundEffectSerializers.DEFAULT.serialize(SOUND_EFFECT)
		);
		Assert.assertEquals(
				SOUND_EFFECT,
				SoundEffectSerializers.DEFAULT.deserialize("ui.button.click")
		);
	}

	@Test
	public void testEmpty() throws InvalidDataException {
		Assert.assertEquals("", SoundEffectSerializers.DEFAULT.serialize(SoundEffect.EMPTY));
		Assert.assertEquals(SoundEffect.EMPTY, SoundEffectSerializers.DEFAULT.deserialize(""));
	}

	@Test
	public void testRoundTrip() throws InvalidDataException {
		SoundEffect soundEffect = SOUND_EFFECT
				.withCategory(SoundCategory.AMBIENT)
				.withPitch(2.0F)
				.withVolume(0.5F);
		Object data = SoundEffectSerializers.DEFAULT.serialize(soundEffect);
		Assert.assertNotNull(data);
		Assert.assertEquals(soundEffect, SoundEffectSerializers.DEFAULT.deserialize(data));
	}

	@Test
	public void testCustomSound() throws InvalidDataException {
		Assert.assertEquals(
				new SoundEffect(new NamespacedKey("custom", "my.sound")).withVolume(0.5F),
				SoundEffectSerializers.DEFAULT.deserialize(
						Map.<String, Object>of(
								"sound", "custom:my.sound",
								"volume", 0.5D
						)
				)
		);
	}

	@Test
	public void testInvalidSoundKey() {
		Assert.assertThrows(
				InvalidDataException.class,
				() -> SoundEffectSerializers.DEFAULT.deserialize("a:b:c")
		);
		// Sound keys are not normalized:
		Assert.assertThrows(
				InvalidDataException.class,
				() -> SoundEffectSerializers.DEFAULT.deserialize("UI_BUTTON_CLICK")
		);
	}

	@Test
	public void testSoundKeyIsNotNormalized() throws InvalidDataException {
		Assert.assertEquals(
				new SoundEffect(NamespacedKey.minecraft("my-sound")),
				SoundEffectSerializers.DEFAULT.deserialize("my-sound")
		);
	}

	@Test
	public void testMissingSound() {
		Map<String, Object> data = Map.of("volume", 0.5D);
		@Nullable InvalidDataException e = Assert.assertThrows(
				InvalidDataException.class,
				() -> SoundEffectSerializers.DEFAULT.deserialize(data)
		);
		// Serializers are not expected to throw a MissingDataException:
		Assert.assertFalse(e instanceof MissingDataException);
	}
}
