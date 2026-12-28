package de.blablubbabc.commons.data.property.validation.java;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.property.validation.PropertyValidator;
import de.blablubbabc.commons.util.java.IntRange;

public class IntRangeValidatorsTests {

	@Test
	public void testPositive() {
		IntRangeValidators.POSITIVE.validate(new IntRange(1, 2));
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> IntRangeValidators.POSITIVE.validate(new IntRange(0, 2))
		);
	}

	@Test
	public void testNonNegative() {
		IntRangeValidators.NON_NEGATIVE.validate(new IntRange(0, 2));
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> IntRangeValidators.NON_NEGATIVE.validate(new IntRange(-1, 2))
		);
	}

	@Test
	public void testBounded() {
		PropertyValidator<IntRange> validator = IntRangeValidators.bounded(0, 10);
		validator.validate(new IntRange(0, 10));
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> validator.validate(new IntRange(-1, 5))
		);
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> validator.validate(new IntRange(5, 11))
		);
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> IntRangeValidators.bounded(10, 0)
		);
	}
}
