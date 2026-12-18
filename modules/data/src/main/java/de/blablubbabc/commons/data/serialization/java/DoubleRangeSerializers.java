package de.blablubbabc.commons.data.serialization.java;

import java.util.List;

import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.util.java.DoubleRange;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link DoubleRange} values.
 */
public final class DoubleRangeSerializers {

	private static final DataSerializer<List<Double>> VALUES = ListSerializers.of(
			NumberSerializers.FINITE_DOUBLE
	);

	/**
	 * A {@link DataSerializer} for {@link DoubleRange} values.
	 * <p>
	 * The range is either stored as a single number if it is {@link DoubleRange#isFixed() fixed},
	 * or as a list of two numbers {@code [min, max]}. During
	 * {@link DataSerializer#deserialize(Object) deserialization}, the two numbers can be specified
	 * in any order.
	 */
	public static final DataSerializer<DoubleRange> DEFAULT = new DataSerializer<DoubleRange>() {
		@Override
		public @Nullable Object serialize(DoubleRange value) {
			Validate.notNull(value, "value is null");
			if (value.isFixed()) {
				return value.min();
			}

			return List.of(value.min(), value.max());
		}

		@Override
		public DoubleRange deserialize(Object data) throws InvalidDataException {
			Validate.notNull(data, "data is null");
			if (!(data instanceof List)) {
				return DoubleRange.of(NumberSerializers.FINITE_DOUBLE.deserialize(data));
			}

			List<Double> values = VALUES.deserialize(data);
			if (values.size() != 2) {
				throw new InvalidDataException(
						"Expecting a number or a range '[min, max]', but got: " + data
				);
			}

			double first = values.get(0);
			double second = values.get(1);
			return new DoubleRange(Math.min(first, second), Math.max(first, second));
		}
	};

	private DoubleRangeSerializers() {
	}
}
