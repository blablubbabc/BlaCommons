package de.blablubbabc.commons.data.serialization.bukkit;

import java.util.List;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.java.ListSerializers;
import de.blablubbabc.commons.data.serialization.java.NumberSerializers;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link Vector3fc} values.
 */
public final class Vector3fSerializers {

	private static final DataSerializer<List<Float>> COMPONENTS = ListSerializers.of(
			NumberSerializers.FINITE_FLOAT
	);

	/**
	 * A {@link DataSerializer} for finite {@link Vector3fc} values that are stored as a list of
	 * three numbers {@code [x, y, z]}.
	 */
	public static final DataSerializer<Vector3fc> DEFAULT = new DataSerializer<Vector3fc>() {
		@Override
		public @Nullable Object serialize(Vector3fc value) {
			Validate.notNull(value, "value is null");
			return List.of(value.x(), value.y(), value.z());
		}

		@Override
		public Vector3fc deserialize(Object data) throws InvalidDataException {
			List<Float> components = COMPONENTS.deserialize(data);
			if (components.size() != 3) {
				throw new InvalidDataException("Expecting a vector '[x, y, z]', but got: " + data);
			}

			return new Vector3f(components.get(0), components.get(1), components.get(2));
		}
	};

	private Vector3fSerializers() {
	}
}
