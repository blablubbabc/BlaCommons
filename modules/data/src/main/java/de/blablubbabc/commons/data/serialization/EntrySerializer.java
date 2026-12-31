package de.blablubbabc.commons.data.serialization;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.container.DataContainer;

/**
 * Converts a certain type of non-<code>null</code> value to and from an entry of a
 * {@link DataContainer}, i.e. a key and the serializable representation stored under it.
 * <p>
 * Unlike {@link DataSerializer}, this allows the key to be part of the value, e.g. as its name.
 * Otherwise, the same rules as for {@link DataSerializer} apply.
 * 
 * @param <T>
 *            the type of values that are being serialized
 */
public interface EntrySerializer<@NonNull T> {

	/**
	 * Gets the key under which the given value is stored.
	 * 
	 * @param value
	 *            the value, not <code>null</code>
	 * @return the key, not <code>null</code> or empty
	 */
	public String getKey(T value);

	/**
	 * Converts the given value to a representation that can be serialized as described by
	 * {@link DataContainer}, and that is stored under the {@link #getKey(Object) key} of the value.
	 * 
	 * @param value
	 *            the value, not <code>null</code>
	 * @return the serialized representation, can be <code>null</code> in some cases
	 * @see DataSerializer#serialize(Object)
	 */
	public @Nullable Object serialize(T value);

	/**
	 * Reconstructs the value from the given key and the serialized representation stored under it.
	 * <p>
	 * This is expected to not throw any {@link MissingDataException}.
	 * 
	 * @param key
	 *            the key, not <code>null</code>
	 * @param data
	 *            the serialized representation, not <code>null</code>
	 * @return the reconstructed value, not <code>null</code>
	 * @throws InvalidDataException
	 *             if the value can not be reconstructed
	 * @see DataSerializer#deserialize(Object)
	 */
	public @NonNull T deserialize(String key, Object data) throws InvalidDataException;
}
