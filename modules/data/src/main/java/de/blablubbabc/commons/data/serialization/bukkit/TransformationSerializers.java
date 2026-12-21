package de.blablubbabc.commons.data.serialization.bukkit;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;

import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.data.property.BasicProperty;
import de.blablubbabc.commons.data.property.Property;
import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.java.DataContainerSerializers;
import de.blablubbabc.commons.util.bukkit.ImmutableTransformation;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link ImmutableTransformation} values.
 */
public final class TransformationSerializers {

	private static final Property<Vector3fc> TRANSLATION = new BasicProperty<Vector3fc>()
			.dataKeyAccessor("translation", Vector3fSerializers.DEFAULT)
			.defaultValue(ImmutableTransformation.IDENTITY.getTranslation())
			.omitIfDefault()
			.build();
	private static final Property<Quaternionfc> LEFT_ROTATION = new BasicProperty<Quaternionfc>()
			.dataKeyAccessor("left-rotation", QuaternionfSerializers.NORMALIZED)
			.defaultValue(ImmutableTransformation.IDENTITY.getLeftRotation())
			.omitIfDefault()
			.build();
	private static final Property<Vector3fc> SCALE = new BasicProperty<Vector3fc>()
			.dataKeyAccessor("scale", Vector3fSerializers.DEFAULT)
			.defaultValue(ImmutableTransformation.IDENTITY.getScale())
			.omitIfDefault()
			.build();
	private static final Property<Quaternionfc> RIGHT_ROTATION = new BasicProperty<Quaternionfc>()
			.dataKeyAccessor("right-rotation", QuaternionfSerializers.NORMALIZED)
			.defaultValue(ImmutableTransformation.IDENTITY.getRightRotation())
			.omitIfDefault()
			.build();

	/**
	 * A {@link DataSerializer} for {@link ImmutableTransformation} values.
	 * <p>
	 * The transformation is stored as a data container with the entries {@code translation}
	 * {@code [x, y, z]}, {@code left-rotation} {@code [x, y, z, w]}, {@code scale}
	 * {@code [x, y, z]}, and {@code right-rotation} {@code [x, y, z, w]}. Entries that match the
	 * components of the {@link ImmutableTransformation#IDENTITY identity transformation} are
	 * omitted, and missing entries default to them.
	 * <p>
	 * The rotations are normalized during deserialization. Rotations with a length of zero are
	 * considered invalid.
	 */
	public static final DataSerializer<ImmutableTransformation> DEFAULT = new DataSerializer<ImmutableTransformation>() {
		@Override
		public @Nullable Object serialize(ImmutableTransformation value) {
			Validate.notNull(value, "value is null");
			DataContainer transformationData = DataContainer.create();
			transformationData.set(TRANSLATION, value.getTranslation());
			transformationData.set(LEFT_ROTATION, value.getLeftRotation());
			transformationData.set(SCALE, value.getScale());
			transformationData.set(RIGHT_ROTATION, value.getRightRotation());
			return transformationData.serialize();
		}

		@Override
		public ImmutableTransformation deserialize(Object data) throws InvalidDataException {
			Validate.notNull(data, "data is null");
			DataContainer transformationData = DataContainerSerializers.DEFAULT.deserialize(data);
			return ImmutableTransformation.of(
					transformationData.get(TRANSLATION),
					transformationData.get(LEFT_ROTATION),
					transformationData.get(SCALE),
					transformationData.get(RIGHT_ROTATION)
			);
		}
	};

	private TransformationSerializers() {
	}
}
