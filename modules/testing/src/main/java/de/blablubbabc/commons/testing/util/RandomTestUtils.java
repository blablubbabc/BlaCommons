package de.blablubbabc.commons.testing.util;

import java.util.random.RandomGenerator;

/**
 * Helpers for testing code that uses random numbers.
 */
public final class RandomTestUtils {

	/**
	 * Creates a {@link RandomGenerator} whose {@link RandomGenerator#nextDouble()} always returns
	 * the given value.
	 * <p>
	 * Any other random methods throw an {@link UnsupportedOperationException}.
	 * 
	 * @param value
	 *            the value
	 * @return the random generator, not <code>null</code>
	 */
	public static RandomGenerator nextDoubleReturns(double value) {
		return new RandomGenerator() {
			@Override
			public long nextLong() {
				throw new UnsupportedOperationException();
			}

			@Override
			public double nextDouble() {
				return value;
			}
		};
	}

	private RandomTestUtils() {
	}
}
