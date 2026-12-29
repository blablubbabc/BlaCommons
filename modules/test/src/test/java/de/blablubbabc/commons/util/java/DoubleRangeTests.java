package de.blablubbabc.commons.util.java;

import java.util.Random;
import java.util.random.RandomGenerator;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.testing.util.RandomTestUtils;

public class DoubleRangeTests {

	@Test
	public void testValidation() {
		Assert.assertThrows(IllegalArgumentException.class, () -> new DoubleRange(2.0D, 1.0D));
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> new DoubleRange(Double.NaN, 1.0D)
		);
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> new DoubleRange(0.0D, Double.POSITIVE_INFINITY)
		);
	}

	@Test
	public void testNegativeZeroIsNormalized() {
		Assert.assertEquals(DoubleRange.ZERO, DoubleRange.of(-0.0D));
		Assert.assertEquals(
				Double.doubleToLongBits(0.0D),
				Double.doubleToLongBits(new DoubleRange(-0.0D, 1.0D).min())
		);
	}

	@Test
	public void testSample() {
		Random random = new Random(1L);
		Assert.assertEquals(2.0D, DoubleRange.of(2.0D).sample(random), 0.0D);
		DoubleRange range = new DoubleRange(1.0D, 2.0D);
		for (int i = 0; i < 100; i++) {
			assertInRange(range, range.sample(random));
		}
	}

	@Test
	public void testSampleEdgeCases() {
		// Full range:
		assertSamplesInRange(new DoubleRange(-Double.MAX_VALUE, Double.MAX_VALUE));
		assertSamplesInRange(new DoubleRange(0.0D, Double.MAX_VALUE));
		assertSamplesInRange(new DoubleRange(-Double.MAX_VALUE, 0.0D));
		// Adjacent values:
		assertSamplesInRange(new DoubleRange(0.1D, Math.nextUp(0.1D)));
		assertSamplesInRange(new DoubleRange(0.0D, Double.MIN_VALUE));
		assertSamplesInRange(new DoubleRange(Math.nextDown(Double.MAX_VALUE), Double.MAX_VALUE));
	}

	private static void assertSamplesInRange(DoubleRange range) {
		// Test the lowest and highest possible random values:
		RandomGenerator lowest = RandomTestUtils.nextDoubleReturns(0.0D);
		RandomGenerator highest = RandomTestUtils.nextDoubleReturns(Math.nextDown(1.0D));

		Assert.assertEquals(range.min(), range.sample(lowest), 0.0D);
		assertInRange(range, range.sample(highest));

		Random random = new Random(1L);
		for (int i = 0; i < 100; i++) {
			assertInRange(range, range.sample(random));
		}
	}

	private static void assertInRange(DoubleRange range, double value) {
		Assert.assertTrue(
				value + " is not in " + range,
				value >= range.min() && value <= range.max()
		);
	}

	@Test
	public void testScale() {
		DoubleRange range = new DoubleRange(1.0D, 2.0D);
		Assert.assertEquals(new DoubleRange(2.0D, 4.0D), range.scale(2.0D));
		Assert.assertEquals(new DoubleRange(-4.0D, -2.0D), range.scale(-2.0D));
		Assert.assertEquals(DoubleRange.ZERO, range.scale(0.0D));
		Assert.assertEquals(DoubleRange.ZERO, range.scale(-0.0D));
		Assert.assertThrows(IllegalArgumentException.class, () -> range.scale(Double.NaN));
	}

	@Test
	public void testMap() {
		DoubleRange range = new DoubleRange(1.0D, 2.0D);
		Assert.assertEquals(new DoubleRange(2.0D, 3.0D), range.map(value -> value + 1.0D));
		Assert.assertEquals(new DoubleRange(0.5D, 1.0D), range.map(value -> 1.0D / value));
	}
}
