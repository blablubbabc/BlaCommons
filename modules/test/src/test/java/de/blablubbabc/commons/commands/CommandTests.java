package de.blablubbabc.commons.commands;

import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.commands.argument.ArgumentParseException;
import de.blablubbabc.commons.commands.arguments.BoundedDoubleArgument;

public class CommandTests {

	@Test
	public void testChildCommandSuggestionsUseTheOriginalSpelling() {
		var command = new Command("root") {
		};
		command.getChildCommands().register(new Command("giveSpawnerItem", List.of("spawnerItem")) {
		});

		Assert.assertEquals(List.of("giveSpawnerItem"), CommandTestUtils.complete(command, "give"));
		Assert.assertEquals(
				List.of("giveSpawnerItem"),
				CommandTestUtils.complete(command, "GIVESP")
		);
		Assert.assertEquals(List.of("spawnerItem"), CommandTestUtils.complete(command, "spawner"));
	}

	@Test
	public void testBoundedDoubleArgument() throws ArgumentParseException {
		var argument = new BoundedDoubleArgument("value", 0.0D, 1.0D);
		Assert.assertEquals(0.5D, CommandTestUtils.parse(argument, "0.5"), 0.0D);
		CommandTestUtils.assertRejected(argument, "2");
		CommandTestUtils.assertRejected(argument, "NaN");
	}
}
