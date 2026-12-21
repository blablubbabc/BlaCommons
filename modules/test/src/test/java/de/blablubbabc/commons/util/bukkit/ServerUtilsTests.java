package de.blablubbabc.commons.util.bukkit;

import org.junit.Assert;
import org.junit.Test;

public class ServerUtilsTests {

	@Test
	public void testParseMinecraftVersion() {
		// Spigot:
		Assert.assertEquals("26.4", ServerUtils.parseMinecraftVersion("26.4-R0.1-SNAPSHOT"));
		Assert.assertEquals("26.1.2", ServerUtils.parseMinecraftVersion("26.1.2-R0.1-SNAPSHOT"));
		Assert.assertEquals("1.21.11", ServerUtils.parseMinecraftVersion("1.21.11-R0.2-SNAPSHOT"));
		// Paper:
		Assert.assertEquals("26.4", ServerUtils.parseMinecraftVersion("26.4.build.53-alpha"));
		Assert.assertEquals("26.4.1", ServerUtils.parseMinecraftVersion("26.4.1.build.81-alpha"));
		Assert.assertEquals("26.3", ServerUtils.parseMinecraftVersion("26.3.build.273-stable"));
		Assert.assertEquals("1.21.5", ServerUtils.parseMinecraftVersion("1.21.5-R0.1-SNAPSHOT"));
		// Release candidate:
		Assert.assertEquals("26.4", ServerUtils.parseMinecraftVersion("26.4-rc-1.build.2-alpha"));
		// Unknown format:
		Assert.assertNull(ServerUtils.parseMinecraftVersion("Unknown-Version"));
	}
}
