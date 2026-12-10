package de.blablubbabc.commons.commands;

import java.lang.reflect.Proxy;
import java.util.List;

import org.bukkit.command.CommandSender;
import org.eclipse.jdt.annotation.NonNull;
import org.junit.Assert;

import de.blablubbabc.commons.commands.argument.ArgumentParseException;
import de.blablubbabc.commons.commands.argument.ArgumentsReader;
import de.blablubbabc.commons.commands.argument.CommandArgument;
import de.blablubbabc.commons.commands.context.SimpleCommandContext;
import de.blablubbabc.commons.util.java.Unsafe;

/**
 * Helpers for testing commands and command arguments.
 */
public final class CommandTestUtils {

	/**
	 * Creates a {@link CommandSender} that has all permissions.
	 * <p>
	 * Any other methods return <code>null</code>.
	 * 
	 * @return the command sender, not <code>null</code>
	 */
	public static CommandSender createSender() {
		return Unsafe.castNonNull(Proxy.newProxyInstance(
				CommandSender.class.getClassLoader(),
				new Class<?>[] { CommandSender.class },
				(proxy, method, args) -> {
					return switch (method.getName()) {
					case "hasPermission" -> true;
					case "hashCode" -> System.identityHashCode(proxy);
					case "equals" -> (args != null && proxy == args[0]);
					case "toString" -> "sender";
					default -> null;
					};
				}
		));
	}

	/**
	 * Gets the tab completion suggestions of the given command for the last of the given
	 * arguments.
	 * 
	 * @param command
	 *            the command, not <code>null</code>
	 * @param arguments
	 *            the arguments, not <code>null</code>
	 * @return the suggestions, not <code>null</code>
	 */
	public static List<? extends String> complete(Command command, @NonNull String... arguments) {
		var input = new CommandInput(createSender(), command, command.getName(), arguments);
		return command.handleTabCompletion(input);
	}

	/**
	 * Parses the given argument input with the given command argument.
	 * 
	 * @param <T>
	 *            the type of the parsed value
	 * @param argument
	 *            the command argument, not <code>null</code>
	 * @param argumentInput
	 *            the argument input, not <code>null</code>
	 * @return the parsed value
	 * @throws ArgumentParseException
	 *             if the argument input cannot be parsed
	 */
	public static <T> T parse(CommandArgument<T> argument, String argumentInput)
			throws ArgumentParseException {
		var command = new Command("root") {
		};
		var input = new CommandInput(createSender(), command, "root", List.of(argumentInput));
		var argsReader = new ArgumentsReader(input);
		return argument.parseValue(input, new SimpleCommandContext().getView(), argsReader);
	}

	/**
	 * Asserts that the given command argument rejects the given argument input.
	 * 
	 * @param argument
	 *            the command argument, not <code>null</code>
	 * @param argumentInput
	 *            the argument input, not <code>null</code>
	 */
	public static void assertRejected(CommandArgument<?> argument, String argumentInput) {
		Assert.assertThrows(ArgumentParseException.class, () -> parse(argument, argumentInput));
	}

	private CommandTestUtils() {
	}
}
