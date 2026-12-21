package de.blablubbabc.commons.logging;

import java.util.function.Supplier;

import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.util.java.Validate;

/**
 * Logs messages via {@link Log}, prefixed with {@code [name] }.
 * <p>
 * This can for example be used to differentiate the log output of different sub-components of a
 * plugin.
 */
public class PrefixedLog {

	private final String name;
	private final String prefix;

	/**
	 * Creates a new {@link PrefixedLog}.
	 * 
	 * @param name
	 *            the name that is used in the prefix, not <code>null</code> or empty
	 */
	public PrefixedLog(String name) {
		Validate.notEmpty(name, "name is null or empty");
		this.name = name;
		this.prefix = "[" + name + "] ";
	}

	/**
	 * Gets the name that is used in the prefix.
	 * 
	 * @return the name
	 */
	public final String getName() {
		return name;
	}

	/**
	 * Gets the prefix that is prepended to all messages.
	 * 
	 * @return the prefix
	 */
	public final String getPrefix() {
		return prefix;
	}

	private String prefixed(String message) {
		return prefix + message;
	}

	private Supplier<@Nullable String> prefixed(Supplier<@Nullable String> msgSupplier) {
		Validate.notNull(msgSupplier, "msgSupplier is null");
		return () -> {
			@Nullable String message = msgSupplier.get();
			return message == null ? null : this.prefixed(message);
		};
	}

	public void info(String message) {
		Log.info(this.prefixed(message));
	}

	public void info(Supplier<@Nullable String> msgSupplier) {
		Log.info(this.prefixed(msgSupplier));
	}

	public void info(String message, @Nullable Throwable throwable) {
		Log.info(this.prefixed(message), throwable);
	}

	public void info(@Nullable Throwable throwable, Supplier<@Nullable String> msgSupplier) {
		Log.info(throwable, this.prefixed(msgSupplier));
	}

	public void debug(String message) {
		this.debug(null, message);
	}

	public void debug(Supplier<@Nullable String> msgSupplier) {
		this.debug((String) null, msgSupplier);
	}

	public void debug(String message, @Nullable Throwable throwable) {
		this.debug(null, message, throwable);
	}

	public void debug(@Nullable Throwable throwable, Supplier<@Nullable String> msgSupplier) {
		this.debug(null, throwable, msgSupplier);
	}

	public void debug(@Nullable String debugOption, String message) {
		Log.debug(debugOption, () -> this.prefixed(message));
	}

	public void debug(@Nullable String debugOption, Supplier<@Nullable String> msgSupplier) {
		Log.debug(debugOption, this.prefixed(msgSupplier));
	}

	public void debug(
			@Nullable String debugOption,
			String message,
			@Nullable Throwable throwable
	) {
		Log.debug(debugOption, throwable, () -> this.prefixed(message));
	}

	public void debug(
			@Nullable String debugOption,
			@Nullable Throwable throwable,
			Supplier<@Nullable String> msgSupplier
	) {
		Log.debug(debugOption, throwable, this.prefixed(msgSupplier));
	}

	public void warning(String message) {
		Log.warning(this.prefixed(message));
	}

	public void warning(Supplier<@Nullable String> msgSupplier) {
		Log.warning(this.prefixed(msgSupplier));
	}

	public void warning(String message, @Nullable Throwable throwable) {
		Log.warning(this.prefixed(message), throwable);
	}

	public void warning(@Nullable Throwable throwable, Supplier<@Nullable String> msgSupplier) {
		Log.warning(throwable, this.prefixed(msgSupplier));
	}

	public void severe(String message) {
		Log.severe(this.prefixed(message));
	}

	public void severe(Supplier<@Nullable String> msgSupplier) {
		Log.severe(this.prefixed(msgSupplier));
	}

	public void severe(String message, @Nullable Throwable throwable) {
		Log.severe(this.prefixed(message), throwable);
	}

	public void severe(@Nullable Throwable throwable, Supplier<@Nullable String> msgSupplier) {
		Log.severe(throwable, this.prefixed(msgSupplier));
	}
}
