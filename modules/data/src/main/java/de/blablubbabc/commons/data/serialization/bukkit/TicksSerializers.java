package de.blablubbabc.commons.data.serialization.bukkit;

import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.java.NumberSerializers;
import de.blablubbabc.commons.util.bukkit.Ticks;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for durations in {@link Ticks}.
 */
public final class TicksSerializers {

	private static final double MAX_SECONDS = Ticks.toSeconds(Integer.MAX_VALUE);

	/**
	 * A {@link DataSerializer} for non-negative durations in ticks that are stored in seconds.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, the duration is rounded
	 * to the nearest tick.
	 */
	public static final DataSerializer<Integer> SECONDS = new DataSerializer<Integer>() {
		@Override
		public @Nullable Object serialize(Integer value) {
			Validate.notNull(value, "value is null");
			return Ticks.toSeconds(value);
		}

		@Override
		public Integer deserialize(Object data) throws InvalidDataException {
			double seconds = NumberSerializers.FINITE_DOUBLE.deserialize(data);
			if (seconds < 0.0D) {
				throw new InvalidDataException("Duration cannot be negative, but is " + data + "!");
			}

			if (seconds > MAX_SECONDS) {
				throw new InvalidDataException("Duration is too long: " + data + "!");
			}

			return (int) Ticks.fromSeconds(seconds);
		}
	};

	private TicksSerializers() {
	}
}
