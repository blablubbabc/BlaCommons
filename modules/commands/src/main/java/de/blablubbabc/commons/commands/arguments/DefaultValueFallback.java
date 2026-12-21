package de.blablubbabc.commons.commands.arguments;

import de.blablubbabc.commons.commands.argument.CommandArgument;
import de.blablubbabc.commons.commands.argument.fallback.FallbackArgument;
import de.blablubbabc.commons.util.java.Validate;

/**
 * A {@link FallbackArgument} that returns a fixed value as fallback.
 * <p>
 * {@link #getMaxSuggestions()} and {@link #withMaxSuggestions(int)} get and set the limit of the
 * original argument.
 * 
 * @param <T>
 *            the type of the parsed argument
 * @see FixedValueArgument
 */
public class DefaultValueFallback<T> extends TypedFallbackArgument<T> {

	public DefaultValueFallback(CommandArgument<T> argument, T defaultValue) {
		super(
				Validate.notNull(argument, "argument is null"),
				new FixedValueArgument<>(argument.getName(), defaultValue)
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
