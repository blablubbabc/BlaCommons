package de.blablubbabc.commons.util.java;

import java.math.BigInteger;

import org.junit.Assert;
import org.junit.Test;

public class ConversionUtilsTests {

	@Test
	public void testToIntegerExact() {
		Assert.assertEquals((Integer) 5, ConversionUtils.toIntegerExact(5L));
		Assert.assertEquals((Integer) 5, ConversionUtils.toIntegerExact(5.0D));
		Assert.assertEquals((Integer) 5, ConversionUtils.toIntegerExact("5"));
		Assert.assertNull(ConversionUtils.toIntegerExact(1.5D));
		Assert.assertNull(ConversionUtils.toIntegerExact(Integer.MAX_VALUE + 1L));
		Assert.assertNull(ConversionUtils.toIntegerExact(Double.NaN));
		Assert.assertNull(ConversionUtils.toIntegerExact(null));
	}

	@Test
	public void testToLongExact() {
		Assert.assertEquals((Long) 5L, ConversionUtils.toLongExact(5));
		Assert.assertEquals((Long) 5L, ConversionUtils.toLongExact(5.0D));
		Assert.assertEquals((Long) Long.MAX_VALUE, ConversionUtils.toLongExact(Long.MAX_VALUE));
		Assert.assertNull(ConversionUtils.toLongExact(1.5D));
		Assert.assertNull(
				ConversionUtils.toLongExact(BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE))
		);
		Assert.assertNull(ConversionUtils.toLongExact(Double.NaN));
		Assert.assertNull(ConversionUtils.toLongExact(null));
	}
}
