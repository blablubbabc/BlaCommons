package de.blablubbabc.commons.data.serialization.java;

import java.util.Optional;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.property.EmptyDataPredicates;
import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link Optional} values.
 */
public final class OptionalSerializers {

	private static final class OptionalOrEmptyStringSerializer<T>
			implements DataSerializer<Optional<@NonNull T>> {

		private final DataSerializer<@NonNull T> valueSerializer;

		OptionalOrEmptyStringSerializer(DataSerializer<@NonNull T> valueSerializer) {
			Validate.notNull(valueSerializer, "valueSerializer is null");
			this.valueSerializer = valueSerializer;
		}

		@Override
		public @Nullable Object serialize(Optional<@NonNull T> value) {
			Validate.notNull(value, "value is null");
			if (value.isEmpty()) {
				return "";
			}

			return valueSerializer.serialize(value.get());
		}

		@Override
		public Optional<@NonNull T> deserialize(Object data) throws InvalidDataException {
			Validate.notNull(data, "data is null");
			if (data instanceof String string && string.isEmpty()) {
				return Optional.empty();
			}

			return Optional.of(valueSerializer.deserialize(data));
		}
	}

	/**
	 * Gets a {@link DataSerializer} for {@link Optional} values that represents an empty
	 * {@link Optional} as an empty String, and serializes the values of non-empty {@link Optional}s
	 * with the given {@link DataSerializer}.
	 * <p>
	 * This can for example be used to differentiate between missing data and an explicitly empty
	 * value. This differentiation is lost if empty Strings are treated as missing data, e.g. via
	 * {@link EmptyDataPredicates#EMPTY_STRING}.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, this
	 * {@link DataSerializer} returns an empty {@link Optional} for an empty String, and otherwise
	 * delegates to the given {@link DataSerializer}. Consequently, values that the given
	 * {@link DataSerializer} represents as an empty String are always deserialized as an empty
	 * {@link Optional}.
	 * 
	 * @param <T>
	 *            the value type
	 * @param valueSerializer
	 *            the serializer for the values of non-empty {@link Optional}s, not
	 *            <code>null</code>
	 * @return the data serializer
	 */
	public static <T> DataSerializer<Optional<@NonNull T>> orEmptyString(
			DataSerializer<@NonNull T> valueSerializer
	) {
		return new OptionalOrEmptyStringSerializer<>(valueSerializer);
	}

	private OptionalSerializers() {
	}
}
