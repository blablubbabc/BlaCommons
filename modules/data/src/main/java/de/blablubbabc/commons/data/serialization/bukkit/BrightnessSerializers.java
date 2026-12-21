package de.blablubbabc.commons.data.serialization.bukkit;

import org.bukkit.entity.Display.Brightness;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.data.property.BasicProperty;
import de.blablubbabc.commons.data.property.Property;
import de.blablubbabc.commons.data.property.validation.PropertyValidator;
import de.blablubbabc.commons.data.property.validation.java.IntegerValidators;
import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.MissingDataException;
import de.blablubbabc.commons.data.serialization.java.DataContainerSerializers;
import de.blablubbabc.commons.data.serialization.java.NumberSerializers;
import de.blablubbabc.commons.util.java.ConversionUtils;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link Brightness} values.
 */
public final class BrightnessSerializers {

	private static final PropertyValidator<Integer> LIGHT_LEVEL = IntegerValidators.bounded(0, 15);

	private static final Property<Integer> BLOCK = new BasicProperty<Integer>()
			.dataKeyAccessor("block", NumberSerializers.INTEGER)
			.validator(LIGHT_LEVEL)
			.build();
	private static final Property<Integer> SKY = new BasicProperty<Integer>()
			.dataKeyAccessor("sky", NumberSerializers.INTEGER)
			.validator(LIGHT_LEVEL)
			.build();

	/**
	 * A {@link DataSerializer} for {@link Brightness} values.
	 * <p>
	 * The brightness is stored as a data container with the entries {@code block} and {@code sky},
	 * which are both required and have to be whole numbers from {@code 0} to {@code 15}. If both
	 * light levels are equal, the brightness is stored as a single number instead, e.g. {@code 15}
	 * for {@code {block: 15, sky: 15}}.
	 */
	public static final DataSerializer<Brightness> DEFAULT = new DataSerializer<Brightness>() {
		@Override
		public @Nullable Object serialize(Brightness value) {
			Validate.notNull(value, "value is null");
			// Use a compact representation if both light levels are equal:
			if (value.getBlockLight() == value.getSkyLight()) {
				return value.getBlockLight();
			}

			DataContainer brightnessData = DataContainer.create();
			brightnessData.set(BLOCK, value.getBlockLight());
			brightnessData.set(SKY, value.getSkyLight());
			return brightnessData.serialize();
		}

		@Override
		public Brightness deserialize(Object data) throws InvalidDataException {
			Validate.notNull(data, "data is null");
			if (!DataContainer.isDataContainer(data)) {
				// Compact representation:
				@Nullable Integer lightLevel = ConversionUtils.toIntegerExact(data);
				if (lightLevel == null) {
					throw new InvalidDataException(
							"Expecting a light level or a brightness section, but got: " + data
					);
				}

				try {
					LIGHT_LEVEL.validate(lightLevel);
				} catch (IllegalArgumentException e) {
					throw new InvalidDataException("Invalid light level: " + e.getMessage(), e);
				}

				return new Brightness(lightLevel, lightLevel);
			}

			DataContainer brightnessData = DataContainerSerializers.DEFAULT.deserialize(data);
			try {
				return new Brightness(brightnessData.get(BLOCK), brightnessData.get(SKY));
			} catch (MissingDataException e) {
				throw new InvalidDataException(e.getMessage(), e);
			}
		}
	};

	private BrightnessSerializers() {
	}
}
