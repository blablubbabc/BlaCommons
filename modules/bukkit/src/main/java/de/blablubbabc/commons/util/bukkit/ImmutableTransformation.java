package de.blablubbabc.commons.util.bukkit;

import org.bukkit.util.Transformation;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import de.blablubbabc.commons.annotations.ReadOnly;
import de.blablubbabc.commons.util.java.Validate;

/**
 * An immutable {@link Transformation}.
 * <p>
 * Wraps a Bukkit {@link Transformation} that is never modified. The getters return read-only views
 * of its components without copying them. Instances can therefore be shared freely, e.g.
 * {@link #IDENTITY}.
 * <p>
 * To modify a transformation, get a modifiable copy via {@link #copy()}, modify it, and then
 * {@link #wrap(Transformation) wrap} the result again if needed.
 */
public final class ImmutableTransformation {

	/**
	 * The identity transformation.
	 */
	public static final ImmutableTransformation IDENTITY = wrap(new Transformation(
			new Vector3f(),
			new Quaternionf(),
			new Vector3f(1.0F, 1.0F, 1.0F),
			new Quaternionf()
	));

	/**
	 * Creates an {@link ImmutableTransformation} from a copy of the given transformation.
	 * 
	 * @param transformation
	 *            the transformation, not <code>null</code>
	 * @return the immutable transformation
	 */
	public static ImmutableTransformation copyOf(@ReadOnly Transformation transformation) {
		Validate.notNull(transformation, "transformation is null");
		return new ImmutableTransformation(TransformationUtils.copy(transformation));
	}

	/**
	 * Creates an {@link ImmutableTransformation} from copies of the given components.
	 * 
	 * @param translation
	 *            the translation, not <code>null</code>
	 * @param leftRotation
	 *            the left rotation, not <code>null</code>
	 * @param scale
	 *            the scale, not <code>null</code>
	 * @param rightRotation
	 *            the right rotation, not <code>null</code>
	 * @return the immutable transformation
	 */
	public static ImmutableTransformation of(
			Vector3fc translation,
			Quaternionfc leftRotation,
			Vector3fc scale,
			Quaternionfc rightRotation
	) {
		Validate.notNull(translation, "translation is null");
		Validate.notNull(leftRotation, "leftRotation is null");
		Validate.notNull(scale, "scale is null");
		Validate.notNull(rightRotation, "rightRotation is null");
		return new ImmutableTransformation(new Transformation(
				new Vector3f(translation),
				new Quaternionf(leftRotation),
				new Vector3f(scale),
				new Quaternionf(rightRotation)
		));
	}

	/**
	 * Wraps the given transformation without copying it first.
	 * <p>
	 * The given transformation and its components must not be modified afterwards! This is for
	 * example usually the case for transformations returned by the Bukkit API, which are copies of
	 * the internal Minecraft data.
	 * 
	 * @param transformation
	 *            the transformation, not <code>null</code>
	 * @return the immutable transformation
	 */
	public static ImmutableTransformation wrap(@ReadOnly Transformation transformation) {
		Validate.notNull(transformation, "transformation is null");
		return new ImmutableTransformation(transformation);
	}

	private final Transformation transformation;

	private ImmutableTransformation(Transformation transformation) {
		this.transformation = transformation;
	}

	/**
	 * Gets the translation.
	 * 
	 * @return a read-only view of the translation
	 */
	public Vector3fc getTranslation() {
		return transformation.getTranslation();
	}

	/**
	 * Gets the left rotation.
	 * 
	 * @return a read-only view of the left rotation
	 */
	public Quaternionfc getLeftRotation() {
		return transformation.getLeftRotation();
	}

	/**
	 * Gets the scale.
	 * 
	 * @return a read-only view of the scale
	 */
	public Vector3fc getScale() {
		return transformation.getScale();
	}

	/**
	 * Gets the right rotation.
	 * 
	 * @return a read-only view of the right rotation
	 */
	public Quaternionfc getRightRotation() {
		return transformation.getRightRotation();
	}

	/**
	 * Creates a modifiable copy of this transformation.
	 * 
	 * @return the new Bukkit transformation
	 */
	public Transformation copy() {
		return TransformationUtils.copy(transformation);
	}

	/**
	 * Gets the underlying Bukkit transformation without copying it.
	 * <p>
	 * The returned transformation and its components must not be modified! This is for example
	 * meant for passing the underlying Bukkit transformation directly to operations that neither
	 * modify nor hand it out to other code, such as Bukkit API methods that copy the transformation
	 * internally.
	 * 
	 * @return the underlying Bukkit transformation, not to be modified
	 * @deprecated Risky: This exposes the internal mutable Transformation that must not be
	 *             modified!
	 */
	@Deprecated
	public Transformation unwrap() {
		return transformation;
	}

	/**
	 * Gets the matrix of this transformation.
	 * 
	 * @return the new transformation matrix
	 * @see TransformationUtils#toMatrix(Transformation)
	 */
	public Matrix4f toMatrix() {
		return TransformationUtils.toMatrix(transformation);
	}

	@Override
	public int hashCode() {
		return transformation.hashCode();
	}

	@Override
	public boolean equals(@Nullable Object obj) {
		if (this == obj) return true;
		if (!(obj instanceof ImmutableTransformation other)) return false;
		return transformation.equals(other.transformation);
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append(this.getClass().getSimpleName());
		builder.append(" [translation=");
		builder.append(transformation.getTranslation());
		builder.append(", leftRotation=");
		builder.append(transformation.getLeftRotation());
		builder.append(", scale=");
		builder.append(transformation.getScale());
		builder.append(", rightRotation=");
		builder.append(transformation.getRightRotation());
		builder.append("]");
		return builder.toString();
	}
}
