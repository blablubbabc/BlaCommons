package de.blablubbabc.commons.data.serialization.bukkit;

import org.bukkit.NamespacedKey;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.java.StringSerializers;
import de.blablubbabc.commons.util.bukkit.NamespacedKeyUtils;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link NamespacedKey} values.
 */
public final class NamespacedKeySerializers {

	private static abstract class NamespacedKeySerializer implements DataSerializer<NamespacedKey> {

		@Override
		public @Nullable Object serialize(NamespacedKey value) {
			Validate.notNull(value, "value is null");
			return value.toString();
		}
	}

	/**
	 * A {@link DataSerializer} for {@link NamespacedKey} values.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, this
	 * {@link DataSerializer} is quite lenient: It parses the key via
	 * {@link NamespacedKeyUtils#parse(String)}, which normalizes the input and uses the Minecraft
	 * namespace if no namespace is specified.
	 */
	public static final DataSerializer<NamespacedKey> DEFAULT = new NamespacedKeySerializer() {
		@Override
		public NamespacedKey deserialize(Object data) throws InvalidDataException {
			String keyString = StringSerializers.STRICT.deserialize(data);
			// NamespacedKeyUtils.parse instead of NamespacedKey.fromString to also accept old
			// uppercase enum names and interpret them as namespaced keys.
			@Nullable NamespacedKey key = NamespacedKeyUtils.parse(keyString);
			if (key == null) {
				throw new InvalidDataException("Invalid namespaced key: '" + keyString + "'");
			}
			return key;
		}
	};

	private static final class DefaultNamespaceSerializer extends NamespacedKeySerializer {

		private final @Nullable String defaultNamespace;

		DefaultNamespaceSerializer(@Nullable String defaultNamespace) {
			this.defaultNamespace = defaultNamespace;
		}

		@Override
		public NamespacedKey deserialize(Object data) throws InvalidDataException {
			String keyString = StringSerializers.STRICT.deserialize(data);
			@Nullable NamespacedKey key = NamespacedKeyUtils.fromString(
					keyString,
					defaultNamespace
			);
			if (key == null) {
				throw new InvalidDataException("Invalid namespaced key: '" + keyString + "'");
			}
			return key;
		}
	}

	/**
	 * A {@link DataSerializer} for {@link NamespacedKey} values that must specify their namespace.
	 */
	public static final DataSerializer<NamespacedKey> NAMESPACE_REQUIRED
			= new DefaultNamespaceSerializer(null);

	/**
	 * A {@link DataSerializer} for {@link NamespacedKey} values that uses the Minecraft namespace
	 * if the data does not specify a namespace.
	 * <p>
	 * Unlike {@link #DEFAULT}, this does not normalize the data, so only valid keys are accepted.
	 */
	public static final DataSerializer<NamespacedKey> STRICT
			= new DefaultNamespaceSerializer(NamespacedKey.MINECRAFT);

	/**
	 * Gets a {@link DataSerializer} for {@link NamespacedKey} values that uses the given namespace
	 * if the data does not specify a namespace.
	 * 
	 * @param defaultNamespace
	 *            the default namespace, not <code>null</code> or empty
	 * @return the data serializer
	 */
	public static DataSerializer<NamespacedKey> withDefaultNamespace(String defaultNamespace) {
		Validate.notEmpty(defaultNamespace, "defaultNamespace is null or empty");
		return new DefaultNamespaceSerializer(defaultNamespace);
	}

	private NamespacedKeySerializers() {
	}
}
