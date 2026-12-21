package de.blablubbabc.commons.commands.arguments;

import java.util.Collections;
import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import de.blablubbabc.commons.commands.CommandInput;
import de.blablubbabc.commons.commands.argument.ArgumentParseException;
import de.blablubbabc.commons.commands.argument.ArgumentsReader;
import de.blablubbabc.commons.commands.argument.CommandArgument;
import de.blablubbabc.commons.commands.argument.RequiresPlayerArgumentException;
import de.blablubbabc.commons.commands.argument.fallback.FallbackArgument;
import de.blablubbabc.commons.commands.context.CommandContextView;
import de.blablubbabc.commons.util.java.Validate;

/**
 * A {@link FallbackArgument} that returns the sender's name if it is a player, without consuming
 * any arguments.
 * <p>
 * If the sender is not a player, a {@link RequiresPlayerArgumentException} is thrown.
 * <p>
 * {@link #getMaxSuggestions()} and {@link #withMaxSuggestions(int)} get and set the limit of the
 * original argument.
 */
public class SenderPlayerNameFallback extends TypedFallbackArgument<String> {

	public static class SenderPlayerNameArgument extends CommandArgument<String> {

		public SenderPlayerNameArgument(String name) {
			super(name);
		}

		@Override
		public boolean isOptional() {
			return true; // Does not require user input
		}

		@Override
		public String parseValue(
				CommandInput input,
				CommandContextView context,
				ArgumentsReader argsReader
		) throws ArgumentParseException {
			CommandSender sender = input.getSender();
			if (!(sender instanceof Player)) {
				throw this.requiresPlayerError();
			} else {
				return sender.getName();
			}
		}

		@Override
		public List<? extends String> complete(
				CommandInput input,
				CommandContextView context,
				ArgumentsReader argsReader
		) {
			return Collections.emptyList();
		}
	}

	public SenderPlayerNameFallback(CommandArgument<String> argument) {
		super(
				Validate.notNull(argument, "argument is null"),
				new SenderPlayerNameArgument(argument.getName())
		);
	}

	@Override
	public int getMaxSuggestions() {
		return this.getOriginalArgument().getMaxSuggestions();
	}

	@Override
	protected void setMaxSuggestions(int maxSuggestions) {
		this.getOriginalArgument().withMaxSuggestions(maxSuggestions);
	}
}
