package de.blablubbabc.commons.data.serialization.java;

import java.util.ArrayList;
import java.util.List;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.EntrySerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link List} values.
 */
public final class ListSerializers {

	private static final class ListSerializer<E> implements DataSerializer<List<@NonNull E>> {

		private final DataSerializer<@NonNull E> elementSerializer;

		ListSerializer(DataSerializer<@NonNull E> elementSerializer) {
			Validate.notNull(elementSerializer, "elementSerializer is null");
			this.elementSerializer = elementSerializer;
		}

		@Override
		public @Nullable Object serialize(List<@NonNull E> value) {
			Validate.notNull(value, "value is null");
			List<@Nullable Object> data = new ArrayList<>(value.size());
			value.forEach(element -> data.add(elementSerializer.serialize(element)));
			return data;
		}

		@Override
		public List<@NonNull E> deserialize(Object data) throws InvalidDataException {
			Validate.notNull(data, "data is null");
			if (!(data instanceof List<?> dataList)) {
				throw new InvalidDataException("Data is not of type List, but "
						+ data.getClass().getName() + "!");
			}

			List<@NonNull E> elements = new ArrayList<>(dataList.size());
			int index = 0;
			for (@Nullable Object elementData : dataList) {
				if (elementData == null) {
					throw new InvalidDataException("Missing list element #" + index + "!");
				}

				try {
					elements.add(elementSerializer.deserialize(elementData));
				} catch (InvalidDataException e) {
					throw new InvalidDataException("List element #" + index + ": "
							+ e.getMessage(), e);
				}

				index++;
			}

			return elements;
		}
	}

	private static final class EntryListSerializer<E>
			implements DataSerializer<List<@NonNull E>> {

		private final EntrySerializer<@NonNull E> entrySerializer;

		EntryListSerializer(EntrySerializer<@NonNull E> entrySerializer) {
			Validate.notNull(entrySerializer, "entrySerializer is null");
			this.entrySerializer = entrySerializer;
		}

		@Override
		public @Nullable Object serialize(List<@NonNull E> value) {
			Validate.notNull(value, "value is null");
			DataContainer data = DataContainer.create();
			for (E element : value) {
				String key = entrySerializer.getKey(element);
				Validate.notEmpty(key, "key is null or empty");
				if (data.contains(key)) {
					throw new IllegalArgumentException("Duplicate entry '" + key + "'!");
				}

				// Null values are silently ignored:
				data.set(key, entrySerializer.serialize(element));
			}

			return data.serialize();
		}

		@Override
		public List<@NonNull E> deserialize(Object data) throws InvalidDataException {
			Validate.notNull(data, "data is null");
			DataContainer dataContainer = DataContainer.of(data);
			if (dataContainer == null) {
				throw new InvalidDataException("Data is not a DataContainer, but of type "
						+ data.getClass().getName() + "!");
			}

			List<@NonNull E> elements = new ArrayList<>(dataContainer.size());
			for (var entry : dataContainer.getValues().entrySet()) {
				String key = entry.getKey();
				if (key.isEmpty()) {
					throw new InvalidDataException("Empty entry key!");
				}

				@Nullable Object value = entry.getValue();
				if (value == null) {
					throw new InvalidDataException("Missing entry '" + key + "'!");
				}

				try {
					elements.add(entrySerializer.deserialize(key, value));
				} catch (InvalidDataException e) {
					throw new InvalidDataException("Entry '" + key + "': " + e.getMessage(), e);
				}
			}

			return elements;
		}
	}

	/**
	 * Gets a {@link DataSerializer} for {@link List} values that serializes the list elements with
	 * the given {@link DataSerializer}.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, this
	 * {@link DataSerializer} considers any data that is not of type {@link List}, as well as lists
	 * with <code>null</code> elements, to be invalid.
	 * 
	 * @param <E>
	 *            the element type
	 * @param elementSerializer
	 *            the serializer for the list elements, not <code>null</code>
	 * @return the data serializer
	 */
	public static <E> DataSerializer<List<@NonNull E>> of(
			DataSerializer<@NonNull E> elementSerializer
	) {
		return new ListSerializer<>(elementSerializer);
	}

	/**
	 * Gets a {@link DataSerializer} for {@link List} values that serializes the list elements as
	 * the entries of a {@link DataContainer} with the given {@link EntrySerializer}.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, this
	 * {@link DataSerializer} considers any data that is not a {@link DataContainer}, as well as
	 * entries with an empty key or a <code>null</code> value, to be invalid. The elements are in
	 * the order of the entries.
	 * <p>
	 * During serialization, this {@link DataSerializer} throws an {@link IllegalArgumentException}
	 * if a list element has an empty key, or the same key as another list element.
	 * 
	 * @param <E>
	 *            the element type
	 * @param entrySerializer
	 *            the serializer for the list elements, not <code>null</code>
	 * @return the data serializer
	 */
	public static <E> DataSerializer<List<@NonNull E>> fromEntries(
			EntrySerializer<@NonNull E> entrySerializer
	) {
		return new EntryListSerializer<>(entrySerializer);
	}

	private ListSerializers() {
	}
}
