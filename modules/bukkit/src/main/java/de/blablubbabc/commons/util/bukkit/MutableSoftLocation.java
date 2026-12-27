package de.blablubbabc.commons.util.bukkit;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.util.java.Validate;

/**
 * A mutable {@link SoftLocation}.
 */
public final class MutableSoftLocation extends SoftLocation {

	/**
	 * Creates a new {@link MutableSoftLocation} for the given {@link Block}.
	 * <p>
	 * The coordinates are the block's coordinates. Yaw and pitch are zero.
	 * 
	 * @param block
	 *            the block, not <code>null</code>
	 * @return the location, not <code>null</code>
	 */
	public static MutableSoftLocation of(Block block) {
		Validate.notNull(block, "block is null");
		return new MutableSoftLocation(
				block.getWorld().getName(),
				block.getX(),
				block.getY(),
				block.getZ()
		);
	}

	/**
	 * Creates a new {@link MutableSoftLocation} for the given {@link Location}.
	 * <p>
	 * If the given location stores no world, this returns a location with unset world name. If the
	 * given location stores a world, but the world has been unloaded by now, this throws an
	 * exception.
	 * 
	 * @param location
	 *            the location, not <code>null</code>
	 * @return the location, not <code>null</code>
	 * @throws IllegalArgumentException
	 *             if the location references a world that has been unloaded by now
	 */
	public static MutableSoftLocation of(Location location) {
		Validate.notNull(location, "location is null");
		// Note: We do not check Location#isWorldLoaded here, because if the location references a
		// world that has been unloaded by now, this is likely an error that we want to inform about
		// via an exception.
		// This throws an exception if the world has been unloaded:
		World world = location.getWorld();
		String worldName = (world != null) ? world.getName() : null;
		return new MutableSoftLocation(
				worldName,
				location.getX(),
				location.getY(),
				location.getZ(),
				location.getYaw(),
				location.getPitch()
		);
	}

	/////

	/**
	 * Creates a new {@link MutableSoftLocation} with unset world name and all coordinates, yaw and
	 * pitch being zero.
	 */
	public MutableSoftLocation() {
		super();
	}

	/**
	 * Creates a new {@link MutableSoftLocation} with unset world name and zero yaw and pitch.
	 * 
	 * @param x
	 *            the x coordinate
	 * @param y
	 *            the y coordinate
	 * @param z
	 *            the z coordinate
	 */
	public MutableSoftLocation(double x, double y, double z) {
		super(x, y, z);
	}

	/**
	 * Creates a new {@link MutableSoftLocation} with zero yaw and pitch.
	 * 
	 * @param worldName
	 *            the non-empty world name, or <code>null</code>
	 * @param x
	 *            the x coordinate
	 * @param y
	 *            the y coordinate
	 * @param z
	 *            the z coordinate
	 */
	public MutableSoftLocation(@Nullable String worldName, double x, double y, double z) {
		super(worldName, x, y, z);
	}

	/**
	 * Creates a new {@link MutableSoftLocation}.
	 * 
	 * @param worldName
	 *            the non-empty world name, or <code>null</code>
	 * @param x
	 *            the x coordinate
	 * @param y
	 *            the y coordinate
	 * @param z
	 *            the z coordinate
	 * @param yaw
	 *            the yaw
	 * @param pitch
	 *            the pitch
	 */
	public MutableSoftLocation(
			@Nullable String worldName,
			double x,
			double y,
			double z,
			float yaw,
			float pitch
	) {
		super(worldName, x, y, z, yaw, pitch);
	}

	/**
	 * Sets this location to the location of the given {@link Block}.
	 * <p>
	 * The coordinates are set to the block's coordinates. Yaw and pitch are set to zero.
	 * 
	 * @param block
	 *            the block, not <code>null</code>
	 */
	public void set(Block block) {
		Validate.notNull(block, "block is null");
		this.set(
				block.getWorld().getName(),
				block.getX(),
				block.getY(),
				block.getZ(),
				0.0F,
				0.0F
		);
	}

	/**
	 * Sets this location to the given {@link SoftLocation}.
	 * 
	 * @param location
	 *            the other location, not <code>null</code>
	 */
	public void set(SoftLocation location) {
		Validate.notNull(location, "location is null");
		this.set(
				location.getWorldName(),
				location.getX(),
				location.getY(),
				location.getZ(),
				location.getYaw(),
				location.getPitch()
		);
	}

	/**
	 * Sets this location to the given {@link Location}.
	 * <p>
	 * If the given location stores no world, this sets the world name to <code>null</code>. If the
	 * given location stores a world, but the world has been unloaded by now, this throws an
	 * exception.
	 * 
	 * @param location
	 *            the location, not <code>null</code>
	 * @throws IllegalArgumentException
	 *             if the location references a world that has been unloaded by now
	 */
	public void set(Location location) {
		Validate.notNull(location, "location is null");
		// Note: We do not check Location#isWorldLoaded here, because if the location references a
		// world that has been unloaded by now, this is likely an error that we want to inform about
		// via an exception.
		// This throws an exception if the world has been unloaded:
		World world = location.getWorld();
		String worldName = (world != null) ? world.getName() : null;
		this.set(
				worldName,
				location.getX(),
				location.getY(),
				location.getZ(),
				location.getYaw(),
				location.getPitch()
		);
	}

	/**
	 * Sets this location to the specified world name, coordinates, yaw and pitch.
	 * 
	 * @param worldName
	 *            the non-empty world name, or <code>null</code>
	 * @param x
	 *            the x coordinate
	 * @param y
	 *            the y coordinate
	 * @param z
	 *            the z coordinate
	 * @param yaw
	 *            the yaw
	 * @param pitch
	 *            the pitch
	 */
	public void set(
			@Nullable String worldName,
			double x,
			double y,
			double z,
			float yaw,
			float pitch
	) {
		this.setWorldName(worldName);
		this.setX(x);
		this.setY(y);
		this.setZ(z);
		this.setYaw(yaw);
		this.setPitch(pitch);
	}

	@Override
	public void setWorldName(@Nullable String worldName) {
		super.setWorldName(worldName);
	}

	@Override
	public void setX(double x) {
		super.setX(x);
	}

	@Override
	public void setY(double y) {
		super.setY(y);
	}

	@Override
	public void setZ(double z) {
		super.setZ(z);
	}

	@Override
	public void setYaw(float yaw) {
		super.setYaw(yaw);
	}

	@Override
	public void setPitch(float pitch) {
		super.setPitch(pitch);
	}

	@Override
	public SoftLocation immutable() {
		return new SoftLocation(
				this.getWorldName(),
				this.getX(),
				this.getY(),
				this.getZ(),
				this.getYaw(),
				this.getPitch()
		);
	}
}
