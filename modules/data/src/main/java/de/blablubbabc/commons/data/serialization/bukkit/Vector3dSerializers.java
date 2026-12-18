package de.blablubbabc.commons.data.serialization.bukkit;

import java.util.List;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.java.ListSerializers;
import de.blablubbabc.commons.data.serialization.java.NumberSerializers;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link Vector3dc} values.
 */
public final class Vector3dSerializers {

	private static final DataSerializer<List<Double>> COMPONENTS = ListSerializers.of(
			NumberSerializers.FINITE_DOUBLE
	);

	/**
	 * A {@link DataSerializer} for finite {@link Vector3dc} values that are stored as a list of
	 * three numbers {@code [x, y, z]}.
	 */
	public static final DataSerializer<Vector3dc> DEFAULT = new DataSerializer<Vector3dc>() {
		@Override
		public @Nullable Object serialize(Vector3dc value) {
			Validate.notNull(value, "value is null");
			return List.of(value.x(), value.y(), value.z());
		}

		@Override
		public Vector3dc deserialize(Object data) throws InvalidDataException {
			List<Double> components = COMPONENTS.deserialize(data);
			if (components.size() != 3) {
				throw new InvalidDataException("Expecting a vector '[x, y, z]', but got: " + data);
			}

			return new Vector3d(components.get(0), components.get(1), components.get(2));
		}
	};

	private Vector3dSerializers() {
	}
}
