package de.blablubbabc.commons.data.serialization.java;

import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.data.property.DataKeyAccessor;
import de.blablubbabc.commons.data.property.Property;
import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link DataContainer} values.
 */
public final class DataContainerSerializers {

	private static abstract class DataContainerSerializer implements DataSerializer<DataContainer> {
		@Override
		public @Nullable Object serialize(DataContainer value) {
			Validate.notNull(value, "value is null");
			return value.serialize();
		}
	}

	/**
	 * A {@link DataSerializer} for {@link DataContainer} values.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, this
	 * {@link DataSerializer} uses {@link DataContainer#of(Object)} to reconstruct the data
	 * container.
	 */
	public static final DataSerializer<DataContainer> DEFAULT = new DataContainerSerializer() {
		@Override
		public DataContainer deserialize(Object data) throws InvalidDataException {
			Validate.notNull(data, "data is null");
			DataContainer value = DataContainer.of(data);
			if (value == null) {
				throw new InvalidDataException("Data is not a DataContainer, but of type "
						+ data.getClass().getName() + "!");
			} else {
				return value;
			}
		}
	};

	/**
	 * A {@link DataSerializer} for {@link DataContainer} values.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, this
	 * {@link DataSerializer} behaves like {@link #DEFAULT}, but {@link DataContainer#isEmpty()
	 * empty} data containers are considered invalid.
	 */
	public static final DataSerializer<DataContainer> DEFAULT_NON_EMPTY = new DataContainerSerializer() {
		@Override
		public DataContainer deserialize(Object data) throws InvalidDataException {
			DataContainer value = DEFAULT.deserialize(data);
			if (value.isEmpty()) {
				throw new InvalidDataException("Data is empty!");
			} else {
				return value;
			}
		}
	};

	/**
	 * Gets a {@link DataSerializer} for {@link DataContainer} values that supports a short form:
	 * Instead of a data container, the data can also be a single value that stands for a data
	 * container that only contains this value under the specified data key.
	 * <p>
	 * For example, with the data key {@code sound}, the data
	 * {@code "minecraft:block.note_block.pling"} is short for a data container
	 * {@code {sound: "minecraft:block.note_block.pling"}}, which could otherwise also specify
	 * further settings, such as {@code volume} and {@code pitch}.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, data that is a data
	 * container is reconstructed like {@link #DEFAULT}. Any other data is put into a new data
	 * container under the specified data key. During serialization, a data container that only
	 * contains a value for the specified data key is serialized as this value, unless the value is
	 * itself a data container. Values that are data containers can therefore not be represented in
	 * the short form.
	 * 
	 * @param dataKey
	 *            the data key of the value that the short form represents, not <code>null</code> or
	 *            empty
	 * @return the data serializer, not <code>null</code>
	 */
	public static DataSerializer<DataContainer> shortForm(String dataKey) {
		Validate.notEmpty(dataKey, "dataKey is null or empty");
		return new DataSerializer<DataContainer>() {
			@Override
			public @Nullable Object serialize(DataContainer value) {
				Validate.notNull(value, "value is null");
				if (value.size() == 1) {
					@Nullable Object shortFormValue = value.get(dataKey);
					if (shortFormValue != null && !DataContainer.isDataContainer(shortFormValue)) {
						return shortFormValue;
					}
				}

				return value.serialize();
			}

			@Override
			public DataContainer deserialize(Object data) throws InvalidDataException {
				Validate.notNull(data, "data is null");
				@Nullable DataContainer value = DataContainer.of(data);
				if (value != null) {
					return value;
				}

				DataContainer shortFormValue = DataContainer.create();
				shortFormValue.set(dataKey, data);
				return shortFormValue;
			}
		};
	}

	/**
	 * Gets a {@link DataSerializer} like {@link #shortForm(String)} for the data key of the given
	 * property.
	 * <p>
	 * Unlike passing the {@link Property#getName() name} of the property, this also works for
	 * properties whose name differs from their data key.
	 * 
	 * @param property
	 *            the property, not <code>null</code>, stored under a single data key via a
	 *            {@link DataKeyAccessor}
	 * @return the data serializer, not <code>null</code>
	 * @throws IllegalArgumentException
	 *             if the given property is not stored under a single data key
	 */
	public static DataSerializer<DataContainer> shortForm(Property<?> property) {
		Validate.notNull(property, "property is null");
		if (!(property.getLoader() instanceof DataKeyAccessor<?> dataKeyAccessor)
				|| property.getSaver() != dataKeyAccessor) {
			throw new IllegalArgumentException("Property '" + property.getName()
					+ "' is not stored under a single data key!");
		}

		return shortForm(dataKeyAccessor.getDataKey());
	}

	private DataContainerSerializers() {
	}
}
