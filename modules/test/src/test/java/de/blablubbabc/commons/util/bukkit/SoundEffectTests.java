package de.blablubbabc.commons.util.bukkit;

import org.bukkit.SoundCategory;
import org.junit.Assert;
import org.junit.Test;

public class SoundEffectTests {

	private static SoundEffect createSoundEffect() {
		return new SoundEffect("custom.sound")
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
		Assert.assertNotEquals(soundEffect, new SoundEffect("other.sound"));
	}
}
