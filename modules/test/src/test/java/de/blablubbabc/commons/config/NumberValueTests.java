package de.blablubbabc.commons.config;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.config.value.ValueLoadException;
import de.blablubbabc.commons.config.value.types.IntegerValue;
import de.blablubbabc.commons.config.value.types.LongValue;

public class NumberValueTests {

	@Test
	public void testFractionsAreInvalid() throws ValueLoadException {
		Assert.assertEquals((Integer) 5, IntegerValue.INSTANCE.load(5.0D));
		Assert.assertEquals((Long) 5L, LongValue.INSTANCE.load(5.0D));
		Assert.assertThrows(ValueLoadException.class, () -> IntegerValue.INSTANCE.load(1.5D));
		Assert.assertThrows(ValueLoadException.class, () -> LongValue.INSTANCE.load(1.5D));
	}
}
