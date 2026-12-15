package de.blablubbabc.commons.data.serialization.java;

import java.util.ArrayList;
import java.util.List;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.serialization.DataSerializer;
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

	private ListSerializers() {
	}
}
