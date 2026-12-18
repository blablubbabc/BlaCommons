package de.blablubbabc.commons.util.java;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

public class IntRangeTests {

	@Test
	public void testValidation() {
		Assert.assertThrows(IllegalArgumentException.class, () -> new IntRange(2, 1));
	}

	@Test
	public void testSample() {
		Random random = new Random(1L);
		Assert.assertEquals(2, IntRange.of(2).sample(random));

		IntRange range = new IntRange(-1, 2);
		Set<Integer> values = new HashSet<>();
		for (int i = 0; i < 100; i++) {
			values.add(range.sample(random));
		}
		Assert.assertEquals(Set.of(-1, 0, 1, 2), values);
	}

	@Test
	public void testSampleMaxValue() {
		Random random = new Random(1L);
		IntRange range = new IntRange(Integer.MAX_VALUE - 1, Integer.MAX_VALUE);
		Set<Integer> values = new HashSet<>();
		for (int i = 0; i < 100; i++) {
			values.add(range.sample(random));
		}
		Assert.assertEquals(Set.of(Integer.MAX_VALUE - 1, Integer.MAX_VALUE), values);
	}

	@Test
	public void testMap() {
		IntRange range = new IntRange(1, 2);
		Assert.assertEquals(new IntRange(2, 3), range.map(value -> value + 1));
		Assert.assertEquals(new IntRange(-2, -1), range.map(value -> -value));
	}

	@Test
	public void testMapToDouble() {
		IntRange range = new IntRange(1, 2);
		Assert.assertEquals(new DoubleRange(0.5D, 1.0D), range.mapToDouble(value -> value / 2.0D));
		Assert.assertEquals(new DoubleRange(0.5D, 1.0D), range.mapToDouble(value -> 1.0D / value));
	}
}
