package de.blablubbabc.commons.data.property.validation.java;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.property.validation.PropertyValidator;

public class DoubleValidatorsTests {

	@Test
	public void testPositive() {
		DoubleValidators.POSITIVE.validate(0.5F);
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> DoubleValidators.POSITIVE.validate(0.0D)
		);
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> DoubleValidators.POSITIVE.validate(Double.NaN)
		);
	}

	@Test
	public void testNonNegative() {
		DoubleValidators.NON_NEGATIVE.validate(0.0D);
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> DoubleValidators.NON_NEGATIVE.validate(-0.5D)
		);
	}

	@Test
	public void testBounded() {
		PropertyValidator<Number> validator = DoubleValidators.bounded(1.0D, 2.0D);
		validator.validate(1.0D);
		validator.validate(2.0F);
		Assert.assertThrows(IllegalArgumentException.class, () -> validator.validate(2.5D));
		Assert.assertThrows(IllegalArgumentException.class, () -> validator.validate(Double.NaN));
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> DoubleValidators.bounded(2.0D, 1.0D)
		);
	}
}
