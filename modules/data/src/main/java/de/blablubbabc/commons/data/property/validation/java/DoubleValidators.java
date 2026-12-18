package de.blablubbabc.commons.data.property.validation.java;

import de.blablubbabc.commons.data.property.validation.PropertyValidator;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link PropertyValidator}s for {@link Double} and {@link Float} values.
 * <p>
 * These validators consider NaN to be invalid.
 */
public final class DoubleValidators {

	/**
	 * A {@link PropertyValidator} that ensures that the validated number is within specific
	 * bounds.
	 */
	private static class BoundedDoubleValidator implements PropertyValidator<Number> {

		private final double minValue;
		private final double maxValue;

		/**
		 * Creates a new {@link BoundedDoubleValidator}.
		 * 
		 * @param minValue
		 *            the minimum value
		 * @param maxValue
		 *            the maximum value
		 */
		public BoundedDoubleValidator(double minValue, double maxValue) {
			Validate.isTrue(minValue <= maxValue, () -> "minValue (" + minValue
					+ ") is greater than maxValue (" + maxValue + ") or NaN");
			this.minValue = minValue;
			this.maxValue = maxValue;
		}

		@Override
		public void validate(Number value) {
			Validate.notNull(value, "value is null");
			double doubleValue = value.doubleValue();
			// Also rejects NaN:
			Validate.isTrue(
					doubleValue >= minValue && doubleValue <= maxValue,
					() -> "Value is out of bounds: min=" + minValue + ", max=" + maxValue
							+ ", value=" + value + "."
			);
		}
	}

	/**
	 * A {@link PropertyValidator} that ensures that the validated number is positive.
	 */
	public static final PropertyValidator<Number> POSITIVE = value -> {
		Validate.notNull(value, "value is null");
		// Also rejects NaN:
		Validate.isTrue(
				value.doubleValue() > 0.0D,
				() -> "Value has to be positive, but is " + value + "."
		);
	};

	/**
	 * A {@link PropertyValidator} that ensures that the validated number is not negative.
	 */
	public static final PropertyValidator<Number> NON_NEGATIVE = value -> {
		Validate.notNull(value, "value is null");
		// Also rejects NaN:
		Validate.isTrue(
				value.doubleValue() >= 0.0D,
				() -> "Value cannot be negative, but is " + value + "."
		);
	};

	/**
	 * Get a {@link PropertyValidator} that ensures that the validated number is within the
	 * specified bounds.
	 * 
	 * @param minValue
	 *            the minimum value, inclusive
	 * @param maxValue
	 *            the maximum value, inclusive
	 * @return the property validator
	 */
	public static PropertyValidator<Number> bounded(double minValue, double maxValue) {
		return new BoundedDoubleValidator(minValue, maxValue);
	}

	private DoubleValidators() {
	}
}
