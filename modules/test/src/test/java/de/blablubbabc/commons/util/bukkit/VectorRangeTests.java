package de.blablubbabc.commons.util.bukkit;

import java.util.Random;
import java.util.random.RandomGenerator;

import org.joml.Vector3d;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.testing.util.RandomTestUtils;

public class VectorRangeTests {

	@Test
	public void testSortsComponents() {
		VectorRange range = new VectorRange(
				new Vector3d(1.0D, 0.0D, 5.0D),
				new Vector3d(0.0D, 2.0D, 3.0D)
		);
		Assert.assertEquals(new Vector3d(0.0D, 0.0D, 3.0D), range.min());
		Assert.assertEquals(new Vector3d(1.0D, 2.0D, 5.0D), range.max());
		Assert.assertFalse(range.isFixed());
		Assert.assertTrue(VectorRange.ZERO.isFixed());
	}

	@Test
	public void testRejectsNonFiniteVectors() {
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> VectorRange.of(new Vector3d(Double.NaN, 0.0D, 0.0D))
		);
	}

	@Test
	public void testIsImmutable() {
		Vector3d vector = new Vector3d(1.0D, 2.0D, 3.0D);
		VectorRange range = VectorRange.of(vector);
		vector.set(0.0D);
		Assert.assertEquals(new Vector3d(1.0D, 2.0D, 3.0D), range.min());
	}

	@Test
	public void testSample() {
		Random random = new Random(1L);
		VectorRange range = new VectorRange(new Vector3d(0.0D), new Vector3d(1.0D, 2.0D, 3.0D));
		Vector3d dest = new Vector3d();
		for (int i = 0; i < 100; i++) {
			range.sample(random, dest);
			Assert.assertTrue(dest.x >= 0.0D && dest.x <= 1.0D);
			Assert.assertTrue(dest.y >= 0.0D && dest.y <= 2.0D);
			Assert.assertTrue(dest.z >= 0.0D && dest.z <= 3.0D);
		}
	}

	@Test
	public void testSampleEdgeCases() {
		double max = Double.MAX_VALUE;
		// Full range, and a fixed y axis:
		VectorRange range = new VectorRange(
				new Vector3d(-max, 0.1D, 0.0D),
				new Vector3d(max, 0.1D, max)
		);
		// Test the lowest and highest possible random values:
		RandomGenerator lowest = RandomTestUtils.nextDoubleReturns(0.0D);
		RandomGenerator highest = RandomTestUtils.nextDoubleReturns(Math.nextDown(1.0D));
		Vector3d dest = new Vector3d();

		Assert.assertEquals(range.min(), range.sample(lowest, dest));
		range.sample(highest, dest);
		Assert.assertTrue(dest.isFinite());
		Assert.assertEquals(0.1D, dest.y, 0.0D);
	}

	@Test
	public void testNegativeZeroIsNormalized() {
		Assert.assertEquals(VectorRange.ZERO, VectorRange.of(new Vector3d(-0.0D)));
	}

	@Test
	public void testScale() {
		VectorRange range = new VectorRange(new Vector3d(1.0D), new Vector3d(2.0D));
		Assert.assertEquals(
				new VectorRange(new Vector3d(2.0D), new Vector3d(4.0D)),
				range.scale(2.0D)
		);
		Assert.assertEquals(
				new VectorRange(new Vector3d(-4.0D), new Vector3d(-2.0D)),
				range.scale(-2.0D)
		);
	}

	@Test
	public void testMap() {
		VectorRange range = new VectorRange(
				new Vector3d(1.0D, 2.0D, 4.0D),
				new Vector3d(2.0D, 4.0D, 8.0D)
		);
		Assert.assertEquals(
				new VectorRange(
						new Vector3d(0.5D, 0.25D, 0.125D),
						new Vector3d(1.0D, 0.5D, 0.25D)
				),
				range.map(value -> 1.0D / value)
		);
	}
}
