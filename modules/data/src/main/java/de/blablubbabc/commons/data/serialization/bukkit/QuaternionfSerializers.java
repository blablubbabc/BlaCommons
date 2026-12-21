package de.blablubbabc.commons.data.serialization.bukkit;

import java.util.List;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.java.ListSerializers;
import de.blablubbabc.commons.data.serialization.java.NumberSerializers;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link Quaternionfc} values.
 */
public final class QuaternionfSerializers {

	private static final DataSerializer<List<Float>> COMPONENTS = ListSerializers.of(
			NumberSerializers.FINITE_FLOAT
	);

	/**
	 * A {@link DataSerializer} for finite {@link Quaternionfc} values, such as rotations, that are
	 * stored as a list of four numbers {@code [x, y, z, w]}.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, the quaternions are
	 * normalized. Quaternions with a length of zero are considered invalid.
	 */
	public static final DataSerializer<Quaternionfc> NORMALIZED = new DataSerializer<Quaternionfc>() {
		@Override
		public @Nullable Object serialize(Quaternionfc value) {
			Validate.notNull(value, "value is null");
			return List.of(value.x(), value.y(), value.z(), value.w());
		}

		@Override
		public Quaternionfc deserialize(Object data) throws InvalidDataException {
			List<Float> components = COMPONENTS.deserialize(data);
			if (components.size() != 4) {
				throw new InvalidDataException(
						"Expecting a quaternion '[x, y, z, w]', but got: " + data
				);
			}

			Quaternionf quaternion = new Quaternionf(
					components.get(0),
					components.get(1),
					components.get(2),
					components.get(3)
			);
			float lengthSquared = quaternion.lengthSquared();
			if (lengthSquared == 0.0F || !Float.isFinite(lengthSquared)) {
				throw new InvalidDataException(
						"Expecting a quaternion with a non-zero length, but got: " + data
				);
			}

			return quaternion.normalize();
		}
	};

	private QuaternionfSerializers() {
	}
}
