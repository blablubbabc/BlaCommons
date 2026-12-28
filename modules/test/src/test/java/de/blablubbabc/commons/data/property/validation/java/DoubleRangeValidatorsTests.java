package de.blablubbabc.commons.data.property.validation.java;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.property.validation.PropertyValidator;
import de.blablubbabc.commons.util.java.DoubleRange;

public class DoubleRangeValidatorsTests {

	@Test
	public void testPositive() {
		DoubleRangeValidators.POSITIVE.validate(new DoubleRange(0.5D, 1.0D));
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> DoubleRangeValidators.POSITIVE.validate(new DoubleRange(0.0D, 1.0D))
		);
	}

	@Test
	public void testNonNegative() {
		DoubleRangeValidators.NON_NEGATIVE.validate(new DoubleRange(0.0D, 1.0D));
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> DoubleRangeValidators.NON_NEGATIVE.validate(new DoubleRange(-0.5D, 1.0D))
		);
	}

	@Test
	public void testBounded() {
		PropertyValidator<DoubleRange> validator = DoubleRangeValidators.bounded(0.0D, 1.0D);
		validator.validate(new DoubleRange(0.0D, 1.0D));
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> validator.validate(new DoubleRange(-0.5D, 0.5D))
		);
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> validator.validate(new DoubleRange(0.5D, 1.5D))
		);
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> DoubleRangeValidators.bounded(1.0D, 0.0D)
		);
	}
}
