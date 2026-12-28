package de.blablubbabc.commons.util.bukkit;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.util.Transformation;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import de.blablubbabc.commons.annotations.ReadOnly;
import de.blablubbabc.commons.annotations.ReadWrite;

public final class TransformationUtils {

	// Note:
	// JOML: Column-major matrix form.
	// Minecraft: Row-major matrix form.

	public static final Matrix4fc IDENTITY_MATRIX = new Matrix4f();

	/**
	 * Creates a copy of the given transformation.
	 * 
	 * @param transformation
	 *            the transformation
	 * @return the copy
	 */
	public static Transformation copy(@ReadOnly Transformation transformation) {
		return new Transformation(
				new Vector3f(transformation.getTranslation()),
				new Quaternionf(transformation.getLeftRotation()),
				new Vector3f(transformation.getScale()),
				new Quaternionf(transformation.getRightRotation())
		);
	}

	public static Matrix4f toMatrix(@ReadOnly Transformation transformation) {
		var matrix = new Matrix4f();
		matrix.translation(transformation.getTranslation());
		matrix.rotate(transformation.getLeftRotation());
		matrix.scale(transformation.getScale());
		matrix.rotate(transformation.getRightRotation());
		return matrix;
	}

	public static List<Float> toList(Vector3fc vector) {
		var list = new ArrayList<Float>(3);
		list.add(vector.x());
		list.add(vector.y());
		list.add(vector.z());
		return list;
	}

	public static Vector3f toVector3f(List<? extends Number> list) {
		return new Vector3f(
				list.get(0).floatValue(),
				list.get(1).floatValue(),
				list.get(2).floatValue()
		);
	}

	public static List<Float> toList(Quaternionfc quaternion) {
		var list = new ArrayList<Float>(4);
		list.add(quaternion.x());
		list.add(quaternion.y());
		list.add(quaternion.z());
		list.add(quaternion.w());
		return list;
	}

	public static Quaternionf toQuaternionf(List<? extends Number> list) {
		return new Quaternionf(
				list.get(0).floatValue(),
				list.get(1).floatValue(),
				list.get(2).floatValue(),
				list.get(3).floatValue()
		);
	}

	/**
	 * Gets the rotation quaternion of an entity with the given yaw and pitch.
	 * 
	 * @param yaw
	 *            the yaw, in degrees
	 * @param pitch
	 *            the pitch, in degrees
	 * @return the rotation quaternion
	 */
	public static Quaternionf getRotation(float yaw, float pitch) {
		return getRotation(yaw, pitch, 0.0F);
	}

	/**
	 * Gets the rotation quaternion for the given yaw, pitch and roll.
	 * <p>
	 * The roll is applied first, i.e. it rotates around the direction given by the yaw and pitch.
	 * A positive roll is clockwise when looking in that direction.
	 * 
	 * @param yaw
	 *            the yaw, in degrees
	 * @param pitch
	 *            the pitch, in degrees
	 * @param roll
	 *            the roll, in degrees
	 * @return the rotation quaternion
	 */
	public static Quaternionf getRotation(float yaw, float pitch, float roll) {
		var rotation = new Quaternionf();
		rotation.rotationYXZ(
				(float) Math.toRadians(-yaw),
				(float) Math.toRadians(pitch),
				(float) Math.toRadians(roll)
		);
		return rotation;
	}

	/**
	 * Rotates the given transformation, applying the rotation after the transformation
	 * ({@code rotation * transformation}), just like how a display entity's rotation is applied
	 * after its transformation.
	 * <p>
	 * Unlike combining their matrices and subsequently SV-decomposing the result, this preserves
	 * the transformation's scale and right rotation, so the interpolation of these components is
	 * guaranteed to not be affected by the rotation.
	 * <p>
	 * This modifies the given transformation!
	 * 
	 * @param transformation
	 *            the transformation to modify
	 * @param rotation
	 *            the rotation
	 * @return the given transformation
	 */
	public static Transformation rotateLocal(
			@ReadWrite Transformation transformation,
			Quaternionfc rotation
	) {
		rotation.transform(transformation.getTranslation());
		transformation.getLeftRotation().premul(rotation);
		return transformation;
	}

	/**
	 * Translates the given transformation, applying the translation before the transformation
	 * ({@code transformation * translation}).
	 * <p>
	 * The result is exact (no SV decomposition): Only the translation of the transformation
	 * changes.
	 * <p>
	 * This modifies the given transformation!
	 * 
	 * @param transformation
	 *            the transformation to modify
	 * @param translation
	 *            the translation that is applied before the transformation
	 * @return the given transformation
	 */
	public static Transformation translate(
			@ReadWrite Transformation transformation,
			Vector3fc translation
	) {
		// M * (p + T2) = T + L * S * R * (p + T2) = (T + L * S * R * T2) + L * S * R * p
		// I.e. only the translation changes:
		var offset = transformation.getRightRotation().transform(new Vector3f(translation));
		offset.mul(transformation.getScale());
		transformation.getLeftRotation().transform(offset);
		transformation.getTranslation().add(offset);
		return transformation;
	}

	/**
	 * Scales the given transformation uniformly, applying the scale after the transformation
	 * ({@code scale * transformation}).
	 * <p>
	 * The result is exact (no SV decomposition): A uniform scale commutes with the rotations of the
	 * transformation.
	 * <p>
	 * This modifies the given transformation!
	 * 
	 * @param transformation
	 *            the transformation to modify
	 * @param scale
	 *            the uniform scale that is applied after the transformation
	 * @return the given transformation
	 */
	public static Transformation scaleLocal(
			@ReadWrite Transformation transformation,
			float scale
	) {
		// s * M * p = s * (T + L * S * R * p) = s * T + L * (s * S) * R * p
		// I.e. only the translation and scale are multiplied by s:
		transformation.getTranslation().mul(scale);
		transformation.getScale().mul(scale);
		return transformation;
	}

	private TransformationUtils() {
	}
}
