package de.blablubbabc.commons.util.java;

import java.util.function.DoubleUnaryOperator;
import java.util.random.RandomGenerator;

/**
 * A range of numbers between a minimum and a maximum, both inclusive.
 * 
 * @param min
 *            the minimum, finite
 * @param max
 *            the maximum, finite, not less than the minimum
 */
public record DoubleRange(double min, double max) {

	/**
	 * The range that only contains {@code 0}.
	 */
	public static final DoubleRange ZERO = of(0.0D);
	/**
	 * The range that only contains {@code 1}.
	 */
	public static final DoubleRange ONE = of(1.0D);

	/**
	 * Creates a range that only contains the given value.
	 * 
	 * @param value
	 *            the value, finite
	 * @return the range
	 */
	public static DoubleRange of(double value) {
		return new DoubleRange(value, value);
	}

	public DoubleRange {
		Validate.isTrue(Double.isFinite(min), "min is not finite");
		Validate.isTrue(Double.isFinite(max), "max is not finite");
		Validate.isTrue(min <= max, "min is greater than max");
		// Normalizes -0.0 to 0.0, so that such ranges are equal to ranges with 0.0:
		min += 0.0D;
		max += 0.0D;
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
	public double sample(RandomGenerator random) {
		Validate.notNull(random, "random is null");
		if (this.isFixed()) {
			return min;
		}

		// The maximum is effectively exclusive here (except for rounding), but this is negligible
		// when sampling doubles.
		double t = random.nextDouble();
		// Not using 'max - min' here, because it can overflow:
		return min * (1.0D - t) + max * t;
	}

	/**
	 * Scales the minimum and maximum by the given factor.
	 * <p>
	 * A negative factor swaps the minimum and maximum.
	 * 
	 * @param factor
	 *            the factor, finite
	 * @return the new range
	 */
	public DoubleRange scale(double factor) {
		return this.map(value -> value * factor);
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
	public DoubleRange map(DoubleUnaryOperator function) {
		Validate.notNull(function, "function is null");
		double first = function.applyAsDouble(min);
		double second = function.applyAsDouble(max);
		return new DoubleRange(Math.min(first, second), Math.max(first, second));
	}
}
