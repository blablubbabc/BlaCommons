package de.blablubbabc.commons.util.bukkit;

import java.util.function.DoubleUnaryOperator;
import java.util.random.RandomGenerator;

import org.joml.Vector3d;
import org.joml.Vector3dc;

import de.blablubbabc.commons.util.java.Validate;

/**
 * An axis-aligned box of vectors between a minimum and a maximum vector, both inclusive.
 * <p>
 * The components of the given vectors are sorted, so each component of the minimum is not greater
 * than the corresponding component of the maximum. The given vectors are copied, so instances of
 * this class are immutable.
 * 
 * @param min
 *            the minimum, not <code>null</code>, finite
 * @param max
 *            the maximum, not <code>null</code>, finite
 */
public record VectorRange(Vector3dc min, Vector3dc max) {

	/**
	 * The range that only contains the zero vector.
	 */
	public static final VectorRange ZERO = of(VectorUtils.ZERO_D);

	/**
	 * Creates a range that only contains the given vector.
	 * 
	 * @param vector
	 *            the vector, not <code>null</code>, finite
	 * @return the range
	 */
	public static VectorRange of(Vector3dc vector) {
		return new VectorRange(vector, vector);
	}

	public VectorRange {
		Validate.notNull(min, "min is null");
		Validate.notNull(max, "max is null");
		Validate.isTrue(min.isFinite(), "min is not finite");
		Validate.isTrue(max.isFinite(), "max is not finite");
		// Adding 0.0 normalizes -0.0 to 0.0, so that such ranges are equal to ranges with 0.0:
		Vector3d sortedMin = min.min(max, new Vector3d()).add(0.0D, 0.0D, 0.0D);
		Vector3d sortedMax = min.max(max, new Vector3d()).add(0.0D, 0.0D, 0.0D);
		min = sortedMin;
		max = sortedMax;
	}

	/**
	 * Checks if the minimum and maximum are equal.
	 * 
	 * @return <code>true</code> if the minimum and maximum are equal
	 */
	public boolean isFixed() {
		return min.equals(max);
	}

	/**
	 * Picks a random vector of this range.
	 * 
	 * @param random
	 *            the random number generator, not <code>null</code>
	 * @param dest
	 *            the vector that receives the result, not <code>null</code>
	 * @return the given destination vector
	 */
	public Vector3d sample(RandomGenerator random, Vector3d dest) {
		Validate.notNull(random, "random is null");
		Validate.notNull(dest, "dest is null");
		if (this.isFixed()) {
			return dest.set(min);
		}

		return dest.set(
				sample(random, min.x(), max.x()),
				sample(random, min.y(), max.y()),
				sample(random, min.z(), max.z())
		);
	}

	private static double sample(RandomGenerator random, double min, double max) {
		if (min == max) {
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
	public VectorRange scale(double factor) {
		return this.map(value -> value * factor);
	}

	/**
	 * Applies the given function to each component of the minimum and maximum.
	 * <p>
	 * The results are sorted per component, so that the smaller result becomes the new minimum.
	 * 
	 * @param function
	 *            the function, not <code>null</code>, returns finite values
	 * @return the new range
	 */
	public VectorRange map(DoubleUnaryOperator function) {
		Validate.notNull(function, "function is null");
		return new VectorRange(map(min, function), map(max, function));
	}

	private static Vector3d map(Vector3dc vector, DoubleUnaryOperator function) {
		return new Vector3d(
				function.applyAsDouble(vector.x()),
				function.applyAsDouble(vector.y()),
				function.applyAsDouble(vector.z())
		);
	}
}
