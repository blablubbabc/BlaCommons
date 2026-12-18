package de.blablubbabc.commons.data.serialization.java;

import java.util.List;

import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.util.java.IntRange;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link IntRange} values.
 */
public final class IntRangeSerializers {

	private static final DataSerializer<List<Integer>> VALUES = ListSerializers.of(
			NumberSerializers.INTEGER
	);

	/**
	 * A {@link DataSerializer} for {@link IntRange} values.
	 * <p>
	 * The range is either stored as a single number if it is {@link IntRange#isFixed() fixed}, or
	 * as a list of two numbers {@code [min, max]}. During {@link DataSerializer#deserialize(Object)
	 * deserialization}, the two numbers can be specified in any order.
	 */
	public static final DataSerializer<IntRange> DEFAULT = new DataSerializer<IntRange>() {
		@Override
		public @Nullable Object serialize(IntRange value) {
			Validate.notNull(value, "value is null");
			if (value.isFixed()) {
				return value.min();
			}

			return List.of(value.min(), value.max());
		}

		@Override
		public IntRange deserialize(Object data) throws InvalidDataException {
			Validate.notNull(data, "data is null");
			if (!(data instanceof List)) {
				return IntRange.of(NumberSerializers.INTEGER.deserialize(data));
			}

			List<Integer> values = VALUES.deserialize(data);
			if (values.size() != 2) {
				throw new InvalidDataException(
						"Expecting a number or a range '[min, max]', but got: " + data
				);
			}

			int first = values.get(0);
			int second = values.get(1);
			return new IntRange(Math.min(first, second), Math.max(first, second));
		}
	};

	private IntRangeSerializers() {
	}
}
