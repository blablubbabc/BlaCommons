package de.blablubbabc.commons.data.serialization.bukkit;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.joml.Vector3dc;

import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.data.property.BasicProperty;
import de.blablubbabc.commons.data.property.Property;
import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.MissingDataException;
import de.blablubbabc.commons.util.bukkit.VectorRange;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link VectorRange} values.
 */
public final class VectorRangeSerializers {

	private static final Property<Vector3dc> MIN = new BasicProperty<Vector3dc>()
			.dataKeyAccessor("min", Vector3dSerializers.DEFAULT)
			.build();
	private static final Property<Vector3dc> MAX = new BasicProperty<Vector3dc>()
			.dataKeyAccessor("max", Vector3dSerializers.DEFAULT)
			.build();

	/**
	 * A {@link DataSerializer} for {@link VectorRange} values.
	 * <p>
	 * The range is either stored as a single {@link Vector3dSerializers#DEFAULT vector} if it is
	 * {@link VectorRange#isFixed() fixed}, or as a section with a {@code min} and {@code max}
	 * vector.
	 */
	public static final DataSerializer<VectorRange> DEFAULT = new DataSerializer<VectorRange>() {
		@Override
		public @Nullable Object serialize(VectorRange value) {
			Validate.notNull(value, "value is null");
			if (value.isFixed()) {
				return Vector3dSerializers.DEFAULT.serialize(value.min());
			}

			DataContainer rangeData = DataContainer.create();
			rangeData.set(MIN, value.min());
			rangeData.set(MAX, value.max());
			return rangeData.serialize();
		}

		@Override
		public VectorRange deserialize(Object data) throws InvalidDataException {
			Validate.notNull(data, "data is null");
			DataContainer rangeData = DataContainer.of(data);
			if (rangeData == null) {
				return VectorRange.of(Vector3dSerializers.DEFAULT.deserialize(data));
			}

			try {
				return new VectorRange(rangeData.get(MIN), rangeData.get(MAX));
			} catch (MissingDataException e) {
				throw new InvalidDataException(e.getMessage(), e);
			}
		}
	};

	private VectorRangeSerializers() {
	}
}
