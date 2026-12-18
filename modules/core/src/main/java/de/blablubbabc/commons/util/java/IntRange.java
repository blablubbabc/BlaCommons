package de.blablubbabc.commons.util.java;

import java.util.function.IntToDoubleFunction;
import java.util.function.IntUnaryOperator;
import java.util.random.RandomGenerator;

/**
 * A range of integers between a minimum and a maximum, both inclusive.
 * 
 * @param min
 *            the minimum
 * @param max
 *            the maximum, not less than the minimum
 */
public record IntRange(int min, int max) {

	/**
	 * The range that only contains {@code 0}.
	 */
	public static final IntRange ZERO = of(0);
	/**
	 * The range that only contains {@code 1}.
	 */
	public static final IntRange ONE = of(1);

	/**
	 * Creates a range that only contains the given value.
	 * 
	 * @param value
	 *            the value
	 * @return the range
	 */
	public static IntRange of(int value) {
		return new IntRange(value, value);
	}

	public IntRange {
		Validate.isTrue(min <= max, "min is greater than max");
	}

	/**
	 * Checks if the minimum and maximum are equal.
	 * 
	 * @return <code>true</code> if the minimum and maximum are equal
	 */
	public boolean isFixed() {
		return min == max;
	}

	/**
	 * Picks a random value of this range.
	 * 
	 * @param random
	 *            the random number generator, not <code>null</code>
	 * @return the value
	 */
	public int sample(RandomGenerator random) {
		Validate.notNull(random, "random is null");
		if (this.isFixed()) {
			return min;
		}

		if (max < Integer.MAX_VALUE) {
			// Faster than nextLong for some random generators, such as java.util.Random:
			return random.nextInt(min, max + 1);
		}

		// Using long here, because 'max + 1' would overflow:
		return (int) random.nextLong(min, max + 1L);
	}

	/**
	 * Applies the given function to the minimum and maximum.
	 * <p>
	 * The results are sorted, so that the smaller result becomes the new minimum.
	 * 
	 * @param function
	 *            the function, not <code>null</code>
	 * @return the new range
	 */
	public IntRange map(IntUnaryOperator function) {
		Validate.notNull(function, "function is null");
		int first = function.applyAsInt(min);
		int second = function.applyAsInt(max);
		return new IntRange(Math.min(first, second), Math.max(first, second));
	}

	/**
	 * Applies the given function to the minimum and maximum.
	 * <p>
	 * The results are sorted, so that the smaller result becomes the new minimum.
	 * 
	 * @param function
	 *            the function, not <code>null</code>, returns finite values
	 * @return the new range
	 */
	public DoubleRange mapToDouble(IntToDoubleFunction function) {
		Validate.notNull(function, "function is null");
		double first = function.applyAsDouble(min);
		double second = function.applyAsDouble(max);
		return new DoubleRange(Math.min(first, second), Math.max(first, second));
	}
}
