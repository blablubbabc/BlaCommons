package de.blablubbabc.commons.util.bukkit;

import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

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

	private VectorUtils() {
	}
}
