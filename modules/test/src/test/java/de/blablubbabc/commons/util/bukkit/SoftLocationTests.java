package de.blablubbabc.commons.util.bukkit;

import org.bukkit.Location;
import org.junit.Assert;
import org.junit.Test;

public class SoftLocationTests {

	@Test
	public void testOfLocation() {
		Location location = new Location(null, 1.5D, 2.0D, -0.5D, 90.0F, 10.0F);
		SoftLocation softLocation = SoftLocation.of(location);
		Assert.assertEquals(new SoftLocation(null, 1.5D, 2.0D, -0.5D, 90.0F, 10.0F), softLocation);
		Assert.assertFalse(softLocation.hasWorldName());
		Assert.assertFalse(softLocation.isEmpty());
		Assert.assertTrue(SoftLocation.EMPTY.isEmpty());
	}

	@Test
	public void testBlockCoordinates() {
		SoftLocation location = new SoftLocation("world", 1.5D, 2.0D, -0.5D);
		Assert.assertEquals(new BlockLocation("world", 1, 2, -1), location.toBlockLocation());
		Assert.assertEquals(new ChunkCoords("world", 0, -1), location.getChunkCoords());
	}

	@Test
	public void testDistanceSquared() {
		SoftLocation location = new SoftLocation("world", 0.0D, 0.0D, 0.0D);
		Assert.assertEquals(
				9.0D,
				location.getDistanceSquared(new SoftLocation("world", 0.0D, 3.0D, 0.0D)),
				0.0D
		);
		Assert.assertEquals(
				Double.MAX_VALUE,
				location.getDistanceSquared(new SoftLocation("other", 0.0D, 3.0D, 0.0D)),
				0.0D
		);
	}

	@Test
	public void testMutableCopy() {
		SoftLocation location = new SoftLocation("world", 1.0D, 2.0D, 3.0D, 4.0F, 5.0F);
		MutableSoftLocation mutableCopy = location.mutableCopy();
		Assert.assertEquals(location, mutableCopy);
		Assert.assertEquals(location.hashCode(), mutableCopy.hashCode());

		mutableCopy.setYaw(6.0F);
		Assert.assertNotEquals(location, mutableCopy);
		SoftLocation immutable = mutableCopy.immutable();
		Assert.assertEquals(mutableCopy, immutable);
		mutableCopy.setYaw(7.0F);
		Assert.assertEquals(6.0F, immutable.getYaw(), 0.0F);
		Assert.assertSame(location, location.immutable());
	}
}
