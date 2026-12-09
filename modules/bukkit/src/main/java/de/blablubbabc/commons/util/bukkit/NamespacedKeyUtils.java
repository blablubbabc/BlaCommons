package de.blablubbabc.commons.util.bukkit;

import java.util.Locale;
import java.util.regex.Pattern;

import org.bukkit.NamespacedKey;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.util.java.StringUtils;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Utilities related to {@link NamespacedKey}s.
 */
public final class NamespacedKeyUtils {

	public static final char SEPARATOR_CHAR = ':';
	public static final String SEPARATOR = String.valueOf(SEPARATOR_CHAR);

	public static final String MINECRAFT_NAMESPACE_PREFIX = NamespacedKey.MINECRAFT + SEPARATOR;

	// Runs of invalid characters, including adjacent underscores:
	private static final Pattern INVALID_KEY_PATTERN = Pattern.compile("_*[^a-z0-9/._-]+_*");

	/**
	 * Creates a new {@link NamespacedKey}.
	 * 
	 * @param namespace
	 *            the namespace
	 * @param key
	 *            the key
	 * @return the namespaced key
	 * @throws IllegalArgumentException
	 *             if the namespace or key are invalid
	 */
	public static NamespacedKey create(String namespace, String key) {
		return new NamespacedKey(namespace, key);
	}

	/**
	 * Creates a {@link NamespacedKey}, or returns <code>null</code> if the namespace or key is
	 * invalid.
	 * <p>
	 * Unlike {@link #create(String, String)}, this does not throw an exception for an invalid
	 * namespace or key.
	 * 
	 * @param namespace
	 *            the namespace, not <code>null</code>
	 * @param key
	 *            the key, not <code>null</code>
	 * @return the namespaced key, or <code>null</code> if the namespace or key is invalid
	 */
	public static @Nullable NamespacedKey of(String namespace, String key) {
		Validate.notNull(namespace, "namespace is null");
		Validate.notNull(key, "key is null");
		if (namespace.isEmpty() || key.isEmpty()) {
			return null;
		}

		return NamespacedKey.fromString(namespace + SEPARATOR_CHAR + key);
	}

	/**
	 * Gets the {@link NamespacedKey} for the given string in the format
	 * {@code [<namespace>:]<key>}.
	 * <p>
	 * Unlike {@link #parse(String)}, which is meant for user input, this does not normalize the
	 * given string, e.g. it is not trimmed or converted to lower case, and the default namespace is
	 * specified by the caller.
	 * 
	 * @param string
	 *            the string, not <code>null</code>
	 * @param defaultNamespace
	 *            the namespace to use if the string does not specify a namespace, or
	 *            <code>null</code> to require the string to specify the namespace
	 * @return the namespaced key, or <code>null</code> if the string is not a valid namespaced key
	 */
	public static @Nullable NamespacedKey fromString(
			String string,
			@Nullable String defaultNamespace
	) {
		Validate.notNull(string, "string is null");
		var separatorIndex = string.indexOf(SEPARATOR_CHAR);
		if (separatorIndex <= 0) {
			if (defaultNamespace == null) {
				return null;
			}

			return of(defaultNamespace, string.substring(separatorIndex + 1));
		}

		return NamespacedKey.fromString(string);
	}

	/**
	 * Parses a {@link NamespacedKey} from the given input String.
	 * <p>
	 * The given input String is formatted in a way that matches valid {@link NamespacedKey
	 * NamespacedKeys} (see {@link #normalizeNamespacedKey(String)}).
	 * <p>
	 * If no namespace is specified, this uses {@link NamespacedKey#MINECRAFT} as namespace.
	 * <p>
	 * If the namespace is {@link NamespacedKey#MINECRAFT} (either specified or due to default),
	 * dashes in the key are converted to underscores, because this is what Minecraft uses for its
	 * keys (see {@link #normalizeMinecraftNamespacedKey(String)}). For any other namespace, they
	 * are kept as is, because they might be valid keys.
	 * 
	 * @param input
	 *            the input String
	 * @return the parsed {@link NamespacedKey}, or <code>null</code> if the input is invalid
	 */
	public static @Nullable NamespacedKey parse(String input) {
		Validate.notNull(input, "input is null");
		if (input.isEmpty()) return null;

		// General formatting:
		String normalizedInput = normalizeNamespacedKey(input);

		// Split at separator:
		String[] components = normalizedInput.split(SEPARATOR, 3);
		// We expect at most two components (namespace and key):
		if (components.length > 2) {
			return null;
		}

		// Retrieve the (optional) namespace and the key:
		String namespace;
		String key;
		if (components.length == 2) {
			namespace = components[0];
			key = components[1];
		} else {
			assert components.length == 1;
			namespace = ""; // No namespace specified
			key = components[0];
		}
		assert namespace != null && key != null;
		// However, both the namespace and the key may still be empty.

		// If no namespace is specified, fallback to Minecraft's namespace:
		if (namespace.isEmpty()) {
			namespace = NamespacedKey.MINECRAFT;
		}

		// Basic key validation:
		if (key.isEmpty()) {
			return null;
		}
		assert !namespace.isEmpty() && !key.isEmpty();

		// We know that Minecraft's namespaced keys use underscores, so we can convert dashes to
		// underscores (allows for more lenient parsing):
		if (namespace.equals(NamespacedKey.MINECRAFT)) {
			key = key.replace('-', '_');
		}

		// Create the NamespacedKey:
		// This performs additional validation internally and throws an IllegalArgumentException if
		// the namespaced key is invalid.
		NamespacedKey namespacedKey;
		try {
			namespacedKey = NamespacedKeyUtils.create(namespace, key);
		} catch (IllegalArgumentException e) {
			return null;
		}
		return namespacedKey;
	}

	/**
	 * Formats the given input String in a way that matches valid {@link NamespacedKey
	 * NamespacedKeys}.
	 * <p>
	 * Leading and trailing whitespace is removed. All remaining whitespace is converted to
	 * underscores, since this is what Minecraft's namespaced keys use. All characters are converted
	 * to lower case.
	 * 
	 * @param namespacedKey
	 *            the input String, not <code>null</code>
	 * @return the formatted String, not <code>null</code>
	 */
	public static String normalizeNamespacedKey(String namespacedKey) {
		Validate.notNull(namespacedKey, "namespacedKey is null");
		String normalized = namespacedKey.trim();
		// Without further contextual knowledge, we don't know what kind of separator the namespaced
		// key is supposed to use. We normalize whitespace to underscores because this is what
		// Minecraft uses for its own keys:
		normalized = StringUtils.replaceWhitespace(normalized, "_");
		normalized = normalized.toLowerCase(Locale.ROOT);
		return normalized;
	}

	/**
	 * Formats the given input String in a way that matches valid {@link NamespacedKey
	 * NamespacedKeys} as they are used by Minecraft.
	 * <p>
	 * This formats the given String in the same way as {@link #normalizeNamespacedKey(String)}, but
	 * additionally replaces all dashes ('{@code -}') with underscores ('{@code _}').
	 * 
	 * @param namespacedKey
	 *            the input String, not <code>null</code>
	 * @return the formatted String, not <code>null</code>
	 */
	public static String normalizeMinecraftNamespacedKey(String namespacedKey) {
		Validate.notNull(namespacedKey, "namespacedKey is null");
		String normalized = normalizeNamespacedKey(namespacedKey);
		// Minecraft's namespaced keys use underscores:
		normalized = normalized.replace('-', '_');
		return normalized;
	}

	/**
	 * Converts the given string into a valid key (without namespace).
	 * <p>
	 * Converts the given string to lower case and replaces each run of invalid key characters,
	 * including adjacent underscores, with a single underscore. Such runs at the start or end of
	 * the string are removed instead. Other underscores are preserved, including at the start or
	 * end of the string. If no valid characters remain, the returned key is a single underscore.
	 * <p>
	 * Examples:
	 * <ul>
	 * <li>{@code My Key (v2)} becomes {@code my_key_v2}
	 * <li>{@code _foo} stays {@code _foo}
	 * <li>{@code foo_} stays {@code foo_}
	 * <li>{@code foo__bar} stays {@code foo__bar}
	 * </ul>
	 * 
	 * @param string
	 *            the string, not <code>null</code>
	 * @return the key, not empty
	 */
	public static String toValidKey(String string) {
		Validate.notNull(string, "string is null");
		var key = string.toLowerCase(Locale.ROOT);
		var validKey = INVALID_KEY_PATTERN.matcher(key).replaceAll(match -> {
			var atBoundary = match.start() == 0 || match.end() == key.length();
			return atBoundary ? "" : "_";
		});
		return validKey.isEmpty() ? "_" : validKey;
	}

	/**
	 * Formats the given namespace and key like a {@link NamespacedKey}, even if they are not valid,
	 * e.g. contain invalid characters.
	 * 
	 * @param namespace
	 *            the namespace, potentially not valid
	 * @param key
	 *            the key, potentially not valid
	 * @return the formatted namespaced key
	 */
	public static String format(String namespace, String key) {
		return namespace + SEPARATOR_CHAR + key;
	}

	private NamespacedKeyUtils() {
	}
}
