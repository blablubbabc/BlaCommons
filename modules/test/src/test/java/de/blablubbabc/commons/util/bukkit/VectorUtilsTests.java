package de.blablubbabc.commons.util.bukkit;

import org.joml.Vector3d;
import org.joml.Vector3f;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.util.java.MathUtils;

public class VectorUtilsTests {

	private static void assertRoundTrip(Vector3d direction) {
		float yaw = VectorUtils.getYaw(direction, 0.0F);
		float pitch = VectorUtils.getPitch(direction, 0.0F);
		var rotated = TransformationUtils.getRotation(yaw, pitch)
				.transform(new Vector3f(VectorUtils.FORWARD_F));
		var expected = new Vector3f(direction.normalize(new Vector3d()));
		Assert.assertTrue(
				"Direction " + direction + ": Expected " + expected + ", but got " + rotated,
				rotated.equals(expected, MathUtils.FLOAT_EPSILON)
		);
	}

	@Test
	public void testRoundTripWithGetRotation() {
		assertRoundTrip(new Vector3d(0.0D, 0.0D, 1.0D));
		assertRoundTrip(new Vector3d(0.0D, 0.0D, -1.0D));
		assertRoundTrip(new Vector3d(1.0D, 0.0D, 0.0D));
		assertRoundTrip(new Vector3d(-1.0D, 0.0D, 0.0D));
		assertRoundTrip(new Vector3d(0.0D, 1.0D, 0.0D));
		assertRoundTrip(new Vector3d(0.0D, -1.0D, 0.0D));
		assertRoundTrip(new Vector3d(1.0D, 2.0D, -3.0D));
		assertRoundTrip(new Vector3d(-2.0D, -1.0D, 0.5D));
	}

	@Test
	public void testDefaults() {
		Assert.assertEquals(45.0F, VectorUtils.getYaw(VectorUtils.ZERO_D, 45.0F), 0.0F);
		Assert.assertEquals(30.0F, VectorUtils.getPitch(VectorUtils.ZERO_D, 30.0F), 0.0F);
		// Vertical: No horizontal component, but a pitch.
		var up = new Vector3d(0.0D, 1.0D, 0.0D);
		Assert.assertEquals(45.0F, VectorUtils.getYaw(up, 45.0F), 0.0F);
		Assert.assertEquals(-90.0F, VectorUtils.getPitch(up, 30.0F), MathUtils.FLOAT_EPSILON);
	}
}
