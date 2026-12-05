package de.blablubbabc.commons.util.bukkit;

import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class VectorUtils {

	public static final Vector3fc ZERO = new Vector3f();
	/**
	 * The direction of yaw {@code 0} and pitch {@code 0} in Minecraft, i.e. south (positive z).
	 */
	public static final Vector3fc FORWARD = new Vector3f(0.0F, 0.0F, 1.0F);

	private VectorUtils() {
	}
}
