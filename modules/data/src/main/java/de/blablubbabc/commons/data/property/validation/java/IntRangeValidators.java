package de.blablubbabc.commons.data.property.validation.java;

import de.blablubbabc.commons.data.property.validation.PropertyValidator;
import de.blablubbabc.commons.util.java.IntRange;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link PropertyValidator}s for {@link IntRange} values.
 */
public final class IntRangeValidators {

	/**
	 * A {@link PropertyValidator} that ensures that the validated range only contains positive
	 * values.
	 */
	public static final PropertyValidator<IntRange> POSITIVE = range -> {
		Validate.notNull(range, "range is null");
		// Checking the minimum is sufficient, because the maximum is not smaller:
		IntegerValidators.POSITIVE.validate(range.min());
	};

	/**
	 * A {@link PropertyValidator} that ensures that the validated range contains no negative
	 * values.
	 */
	public static final PropertyValidator<IntRange> NON_NEGATIVE = range -> {
		Validate.notNull(range, "range is null");
		// Checking the minimum is sufficient, because the maximum is not smaller:
		IntegerValidators.NON_NEGATIVE.validate(range.min());
	};

	/**
	 * Get a {@link PropertyValidator} that ensures that the validated range is within the specified
	 * bounds.
	 * 
	 * @param minValue
	 *            the minimum value, inclusive
	 * @param maxValue
	 *            the maximum value, inclusive
	 * @return the property validator
	 */
	public static PropertyValidator<IntRange> bounded(int minValue, int maxValue) {
		PropertyValidator<Integer> boundsValidator = IntegerValidators.bounded(minValue, maxValue);
		return range -> {
			Validate.notNull(range, "range is null");
			boundsValidator.validate(range.min());
			boundsValidator.validate(range.max());
		};
	}

	private IntRangeValidators() {
	}
}
