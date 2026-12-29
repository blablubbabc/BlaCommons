package de.blablubbabc.commons.commands;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.commands.argument.ArgumentParseException;
import de.blablubbabc.commons.commands.argument.CommandArgument;
import de.blablubbabc.commons.commands.arguments.BoundedDoubleArgument;
import de.blablubbabc.commons.commands.arguments.DefaultValueFallback;
import de.blablubbabc.commons.commands.arguments.FirstOfArgument;
import de.blablubbabc.commons.commands.arguments.FixedValuesArgument;
import de.blablubbabc.commons.commands.arguments.OptionalArgument;
import de.blablubbabc.commons.testing.commands.CommandTestUtils;

public class CommandTests {

	private static FixedValuesArgument createFixedValuesArgument(String prefix, int count) {
		Map<String, Object> values = new LinkedHashMap<>();
		for (int i = 0; i < count; i++) {
			values.put(prefix + i, i);
		}
		return new FixedValuesArgument(prefix, values);
	}

	private static int countSuggestions(CommandArgument<?> argument) {
		var command = new Command("root") {
			{
				this.addArgument(argument);
			}
		};
		return CommandTestUtils.complete(command, "").size();
	}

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

	@Test
	public void testMaxSuggestions() {
		Assert.assertEquals(
				CommandArgument.DEFAULT_MAX_SUGGESTIONS,
				countSuggestions(createFixedValuesArgument("a", 30))
		);
		Assert.assertEquals(
				25,
				countSuggestions(createFixedValuesArgument("a", 30).withMaxSuggestions(25))
		);
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> createFixedValuesArgument("a", 30).withMaxSuggestions(
						CommandArgument.MAX_SUGGESTIONS_LIMIT + 1
				)
		);
	}

	@Test
	public void testMaxSuggestionsOfWrappers() {
		// Wrappers of a single argument use and set the limit of the wrapped argument:
		var optional = new OptionalArgument<>(createFixedValuesArgument("a", 30));
		Assert.assertEquals(CommandArgument.DEFAULT_MAX_SUGGESTIONS, optional.getMaxSuggestions());
		Assert.assertEquals(25, countSuggestions(optional.withMaxSuggestions(25)));
		Assert.assertEquals(25, optional.getMaxSuggestions());

		var defaultValueFallback = new DefaultValueFallback<>(
				createFixedValuesArgument("a", 30),
				0
		);
		Assert.assertEquals(25, countSuggestions(defaultValueFallback.withMaxSuggestions(25)));
		Assert.assertEquals(25, defaultValueFallback.getOriginalArgument().getMaxSuggestions());

		// By default, the wrapper does not cut the combined suggestions of its wrapped arguments:
		var firstOf = new FirstOfArgument("firstOf", List.of(
				createFixedValuesArgument("a", 30),
				createFixedValuesArgument("b", 30)
		));
		Assert.assertEquals(2 * CommandArgument.DEFAULT_MAX_SUGGESTIONS, countSuggestions(firstOf));
	}
}
