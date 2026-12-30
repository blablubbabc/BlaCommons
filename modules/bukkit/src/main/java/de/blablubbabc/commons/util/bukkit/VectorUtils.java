package de.blablubbabc.commons.util.bukkit;

import org.bukkit.Location;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import de.blablubbabc.commons.util.java.MathUtils;

public final class VectorUtils {

	/**
	 * The zero vector as {@link Vector3fc}.
	 */
	public static final Vector3fc ZERO_F = new Vector3f();
	/**
	 * The zero vector as {@link Vector3dc}.
	 */
	public static final Vector3dc ZERO_D = new Vector3d();

	/**
	 * The direction of yaw {@code 0} and pitch {@code 0} in Minecraft, i.e. south (positive z), as
	 * {@link Vector3fc}.
	 */
	public static final Vector3fc FORWARD_F = new Vector3f(0.0F, 0.0F, 1.0F);
	/**
	 * The direction of yaw {@code 0} and pitch {@code 0} in Minecraft, i.e. south (positive z), as
	 * {@link Vector3dc}.
	 */
	public static final Vector3dc FORWARD_D = new Vector3d(0.0D, 0.0D, 1.0D);

	/**
	 * Gets the yaw of the given direction, like the yaw of an entity that looks in this direction.
	 * <p>
	 * Yaw {@code 0} faces south (positive z). The yaw is not normalized: Both {@code -180} and
	 * {@code 180} are possible for north. Use {@link Location#normalizeYaw(float)} before comparing
	 * it with other angles.
	 * <p>
	 * A horizontal component shorter than {@link MathUtils#EPSILON} is treated as none.
	 * 
	 * @param direction
	 *            the direction, not necessarily normalized
	 * @param defaultYaw
	 *            the yaw to return if the direction has no horizontal component
	 * @return the yaw in degrees, from {@code -180} to {@code 180}, or the given default yaw
	 */
	public static float getYaw(Vector3dc direction, float defaultYaw) {
		double x = direction.x();
		double z = direction.z();
		if (x * x + z * z < MathUtils.EPSILON_SQUARED) {
			return defaultYaw;
		}

		return (float) Math.toDegrees(Math.atan2(-x, z));
	}

	/**
	 * Gets the pitch of the given direction, like the pitch of an entity that looks in this
	 * direction.
	 * <p>
	 * Positive values face down. A direction shorter than {@link MathUtils#EPSILON} is treated as
	 * having no length.
	 * 
	 * @param direction
	 *            the direction, not necessarily normalized
	 * @param defaultPitch
	 *            the pitch to return if the direction has no length
	 * @return the pitch in degrees, from {@code -90} to {@code 90}, or the given default pitch
	 */
	public static float getPitch(Vector3dc direction, float defaultPitch) {
		if (direction.lengthSquared() < MathUtils.EPSILON_SQUARED) {
			return defaultPitch;
		}

		double x = direction.x();
		double z = direction.z();
		double horizontalLength = Math.sqrt(x * x + z * z);
		// Straight up or down: Infinite ratio, i.e. -90 for positive y and 90 for negative y:
		return (float) Math.toDegrees(Math.atan(-direction.y() / horizontalLength));
	}

	private VectorUtils() {
	}
}
