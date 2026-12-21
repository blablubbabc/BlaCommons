package de.blablubbabc.commons.data.serialization.java;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.util.java.ConversionUtils;
import de.blablubbabc.commons.util.java.EnumUtils;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link Enum} values.
 */
public final class EnumSerializers {

	public static abstract class EnumSerializer<E extends Enum<E>>
			implements DataSerializer<@NonNull E> {

		protected final Class<@NonNull E> enumType;

		/**
		 * Creates a new {@link EnumSerializer}.
		 * 
		 * @param enumType
		 *            the enum class, not <code>null</code>
		 */
		public EnumSerializer(Class<@NonNull E> enumType) {
			Validate.notNull(enumType, "enumType is null");
			this.enumType = enumType;
		}

		protected final String deserializeEnumValueName(Object data) throws InvalidDataException {
			return StringSerializers.STRICT_NON_EMPTY.deserialize(data);
		}

		protected InvalidDataException unknownEnumValueError(String valueName) {
			assert valueName != null;
			return new InvalidDataException("Unknown " + enumType.getSimpleName() + ": "
					+ valueName);
		}

		@Override
		public @Nullable Object serialize(E value) {
			Validate.notNull(value, "value is null");
			return value.name();
		}
	}

	/**
	 * Gets a {@link DataSerializer} that behaves like the given enum {@link DataSerializer}, but
	 * serializes enum values as the lower case variant of their serialized names.
	 * <p>
	 * The given data serializer has to be able to deserialize the lower case names, e.g. a
	 * {@link #lenient(Class) lenient} data serializer.
	 * 
	 * @param <E>
	 *            the enum type
	 * @param serializer
	 *            the enum data serializer, not <code>null</code>
	 * @return the data serializer, not <code>null</code>
	 */
	public static <E extends Enum<E>> DataSerializer<@NonNull E> lowerCase(
			DataSerializer<@NonNull E> serializer
	) {
		Validate.notNull(serializer, "serializer is null");
		return new DataSerializer<@NonNull E>() {
			@Override
			public @Nullable Object serialize(E value) {
				@Nullable Object data = serializer.serialize(value);
				if (data instanceof String valueName) {
					return valueName.toLowerCase(Locale.ROOT);
				} else {
					return data;
				}
			}

			@Override
			public @NonNull E deserialize(Object data) throws InvalidDataException {
				return serializer.deserialize(data);
			}
		};
	}

	/**
	 * Gets a {@link DataSerializer} for values of the specified enum.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, this
	 * {@link DataSerializer} uses {@link Enum#valueOf(Class, String)} to find an exact match for a
	 * given serialized enum value name.
	 * 
	 * @param <E>
	 *            the enum type
	 * @param enumType
	 *            the enum class, not <code>null</code>
	 * @return the data serializer, not <code>null</code>
	 */
	public static <E extends Enum<E>> DataSerializer<@NonNull E> strict(
			Class<@NonNull E> enumType
	) {
		return new EnumSerializer<@NonNull E>(enumType) {
			@Override
			public @NonNull E deserialize(Object data) throws InvalidDataException {
				String valueName = this.deserializeEnumValueName(data);
				@Nullable E value = EnumUtils.valueOf(enumType, valueName);
				if (value == null) {
					throw this.unknownEnumValueError(valueName);
				} else {
					return value;
				}
			}
		};
	}

	/**
	 * Gets a {@link DataSerializer} for values of the specified enum.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, this
	 * {@link DataSerializer} first tries to find an enum value whose name perfectly matches the
	 * given serialized enum value name, and otherwise tries to find a matching enum value by
	 * {@link EnumUtils#normalizeEnumName(String) formatting} the given serialized enum value name
	 * so that it matches the usual enum formatting.
	 * 
	 * @param <E>
	 *            the enum type
	 * @param enumType
	 *            the enum class, not <code>null</code>
	 * @return the data serializer, not <code>null</code>
	 */
	public static <E extends Enum<E>> DataSerializer<@NonNull E> lenient(
			Class<@NonNull E> enumType
	) {
		return new EnumSerializer<@NonNull E>(enumType) {
			@Override
			public @NonNull E deserialize(Object data) throws InvalidDataException {
				String valueName = this.deserializeEnumValueName(data);
				@Nullable E value = ConversionUtils.parseEnum(enumType, valueName);
				if (value == null) {
					throw this.unknownEnumValueError(valueName);
				} else {
					return value;
				}
			}
		};
	}

	/**
	 * Gets a {@link DataSerializer} for values of the specified enum that serializes enum values as
	 * the lower case variant of their names.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, this
	 * {@link DataSerializer} only accepts the exact lower case names.
	 * 
	 * @param <E>
	 *            the enum type
	 * @param enumType
	 *            the enum class, not <code>null</code>
	 * @return the data serializer, not <code>null</code>
	 */
	public static <E extends Enum<E>> DataSerializer<@NonNull E> strictLowerCase(
			Class<@NonNull E> enumType
	) {
		Validate.notNull(enumType, "enumType is null");
		Map<String, @NonNull E> valuesByLowerCaseName = new HashMap<>();
		for (E value : Unsafe.assertNonNull(enumType.getEnumConstants())) {
			valuesByLowerCaseName.putIfAbsent(value.name().toLowerCase(Locale.ROOT), value);
		}

		return new EnumSerializer<@NonNull E>(enumType) {
			@Override
			public @Nullable Object serialize(E value) {
				Validate.notNull(value, "value is null");
				return value.name().toLowerCase(Locale.ROOT);
			}

			@Override
			public @NonNull E deserialize(Object data) throws InvalidDataException {
				String valueName = this.deserializeEnumValueName(data);
				@Nullable E value = valuesByLowerCaseName.get(valueName);
				if (value == null) {
					throw this.unknownEnumValueError(valueName);
				} else {
					return value;
				}
			}
		};
	}

	/**
	 * Gets a {@link DataSerializer} for values of the specified enum that serializes enum values as
	 * the lower case variant of their names.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, this
	 * {@link DataSerializer} behaves like the {@link #lenient(Class) lenient} data serializer.
	 * 
	 * @param <E>
	 *            the enum type
	 * @param enumType
	 *            the enum class, not <code>null</code>
	 * @return the data serializer, not <code>null</code>
	 */
	public static <E extends Enum<E>> DataSerializer<@NonNull E> lenientLowerCase(
			Class<@NonNull E> enumType
	) {
		return lowerCase(lenient(enumType));
	}

	private EnumSerializers() {
	}
}
