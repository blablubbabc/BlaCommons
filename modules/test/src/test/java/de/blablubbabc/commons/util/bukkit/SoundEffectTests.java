package de.blablubbabc.commons.util.bukkit;

import org.bukkit.NamespacedKey;
import org.bukkit.SoundCategory;
import org.junit.Assert;
import org.junit.Test;

public class SoundEffectTests {

	private static SoundEffect createSoundEffect() {
		return new SoundEffect(new NamespacedKey("custom", "sound"))
				.withCategory(SoundCategory.AMBIENT)
				.withPitch(1.5F)
				.withVolume(0.5F);
	}

	@Test
	public void testEquality() {
		var first = createSoundEffect();
		var second = createSoundEffect();
		Assert.assertEquals(first, second);
		Assert.assertEquals(first.hashCode(), second.hashCode());
	}

	@Test
	public void testInequality() {
		var soundEffect = createSoundEffect();
		Assert.assertNotEquals(soundEffect, soundEffect.withPitch(2.0F));
		Assert.assertNotEquals(soundEffect, new SoundEffect(new NamespacedKey("custom", "other")));
	}

	@Test
	public void testDisabled() {
		Assert.assertTrue(SoundEffect.EMPTY.isDisabled());
		Assert.assertTrue(createSoundEffect().withVolume(0.0F).isDisabled());
		Assert.assertFalse(createSoundEffect().isDisabled());
	}
}
