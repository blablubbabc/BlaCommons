package de.blablubbabc.commons.commands;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.commands.argument.ArgumentParseException;
import de.blablubbabc.commons.commands.arguments.BoundedDoubleArgument;

public class CommandTests {

	@Test
	public void testBoundedDoubleArgument() throws ArgumentParseException {
		var argument = new BoundedDoubleArgument("value", 0.0D, 1.0D);
		Assert.assertEquals(0.5D, CommandTestUtils.parse(argument, "0.5"), 0.0D);
		CommandTestUtils.assertRejected(argument, "2");
		CommandTestUtils.assertRejected(argument, "NaN");
	}
}
