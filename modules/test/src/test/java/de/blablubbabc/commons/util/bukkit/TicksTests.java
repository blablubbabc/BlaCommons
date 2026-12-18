package de.blablubbabc.commons.util.bukkit;

import org.junit.Assert;
import org.junit.Test;

public class TicksTests {

	@Test
	public void testConversionsAreRounded() {
		Assert.assertEquals(0.15D, Ticks.toSeconds(3), 0.0D);
		Assert.assertEquals(0.3D, Ticks.toMinutes(360), 0.0D);
		Assert.assertEquals(0.021D, Ticks.toRatePerSecond(0.021D / Ticks.PER_SECOND), 0.0D);
	}
}
