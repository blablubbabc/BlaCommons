package de.blablubbabc.commons.util.bukkit;

import java.util.Objects;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Combination of a world name with precise coordinates, yaw and pitch.
 * <p>
 * Unlike {@link Location}, this only references the world by its name. The world does not need to
 * be loaded.
 * <p>
 * The world name can also be {@link #hasWorldName() unset}.
 * <p>
 * This type is immutable, but has mutable subclasses such as {@link MutableSoftLocation}. Use
 * {@link #immutable()} to get a location that is guaranteed to be immutable.
 */
public class SoftLocation {

	private static final Vector VECTOR_ZERO = new Vector();

	/**
	 * An immutable location with unset world name and all coordinates, yaw and pitch being zero.
	 */
	public static final SoftLocation EMPTY = new SoftLocation();

	/**
	 * Creates a new {@link SoftLocation} for the given {@link Block}.
	 * <p>
	 * The coordinates are the block's coordinates. Yaw and pitch are zero.
	 * 
	 * @param block
	 *            the block, not <code>null</code>
	 * @return the location, not <code>null</code>
	 */
	public static SoftLocation of(Block block) {
		Validate.notNull(block, "block is null");
		return new SoftLocation(
				block.getWorld().getName(),
				block.getX(),
				block.getY(),
				block.getZ()
		);
	}

	/**
	 * Creates a new {@link SoftLocation} for the given {@link Location}.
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
	public static SoftLocation of(Location location) {
		Validate.notNull(location, "location is null");
		// Note: We do not check Location#isWorldLoaded here, because if the location references a
		// world that has been unloaded by now, this is likely an error that we want to inform about
		// via an exception.
		// This throws an exception if the world has been unloaded:
		World world = location.getWorld();
		String worldName = (world != null) ? world.getName() : null;
		return new SoftLocation(
				worldName,
				location.getX(),
				location.getY(),
				location.getZ(),
				location.getYaw(),
				location.getPitch()
		);
	}

	/////

	private @Nullable String worldName; // Not empty, but can be null
	private double x;
	private double y;
	private double z;
	private float yaw;
	private float pitch;

	/**
	 * Creates a new {@link SoftLocation} with unset world name and all coordinates, yaw and pitch
	 * being zero.
	 */
	public SoftLocation() {
		this(null, 0.0D, 0.0D, 0.0D);
	}

	/**
	 * Creates a new {@link SoftLocation} with unset world name and zero yaw and pitch.
	 * 
	 * @param x
	 *            the x coordinate
	 * @param y
	 *            the y coordinate
	 * @param z
	 *            the z coordinate
	 */
	public SoftLocation(double x, double y, double z) {
		this(null, x, y, z);
	}

	/**
	 * Creates a new {@link SoftLocation} with zero yaw and pitch.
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
	public SoftLocation(@Nullable String worldName, double x, double y, double z) {
		this(worldName, x, y, z, 0.0F, 0.0F);
	}

	/**
	 * Creates a new {@link SoftLocation}.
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
	public SoftLocation(
			@Nullable String worldName,
			double x,
			double y,
			double z,
			float yaw,
			float pitch
	) {
		validateWorldName(worldName);
		this.worldName = worldName;
		this.x = x;
		this.y = y;
		this.z = z;
		this.yaw = yaw;
		this.pitch = pitch;
	}

	private static void validateWorldName(@Nullable String worldName) {
		Validate.isTrue(worldName == null || !worldName.isEmpty(), "worldName is empty");
	}

	/**
	 * Gets the world name.
	 * 
	 * @return the non-empty world name, or <code>null</code> if the world name is not set
	 */
	public final @Nullable String getWorldName() {
		return worldName;
	}

	/**
	 * Checks if the world name is set (i.e. is not <code>null</code>).
	 * 
	 * @return <code>true</code> if the world name is set
	 */
	public final boolean hasWorldName() {
		return (worldName != null);
	}

	/**
	 * Sets the world name.
	 * 
	 * @param worldName
	 *            the non-empty world name, or <code>null</code>
	 */
	protected void setWorldName(@Nullable String worldName) {
		validateWorldName(worldName);
		this.worldName = worldName;
	}

	/**
	 * Gets the x coordinate.
	 * 
	 * @return the x coordinate
	 */
	public final double getX() {
		return x;
	}

	/**
	 * Sets the x coordinate.
	 * 
	 * @param x
	 *            the x coordinate
	 */
	protected void setX(double x) {
		this.x = x;
	}

	/**
	 * Gets the y coordinate.
	 * 
	 * @return the y coordinate
	 */
	public final double getY() {
		return y;
	}

	/**
	 * Sets the y coordinate.
	 * 
	 * @param y
	 *            the y coordinate
	 */
	protected void setY(double y) {
		this.y = y;
	}

	/**
	 * Gets the z coordinate.
	 * 
	 * @return the z coordinate
	 */
	public final double getZ() {
		return z;
	}

	/**
	 * Sets the z coordinate.
	 * 
	 * @param z
	 *            the z coordinate
	 */
	protected void setZ(double z) {
		this.z = z;
	}

	/**
	 * Gets the yaw.
	 * 
	 * @return the yaw
	 */
	public final float getYaw() {
		return yaw;
	}

	/**
	 * Sets the yaw.
	 * 
	 * @param yaw
	 *            the yaw
	 */
	protected void setYaw(float yaw) {
		this.yaw = yaw;
	}

	/**
	 * Gets the pitch.
	 * 
	 * @return the pitch
	 */
	public final float getPitch() {
		return pitch;
	}

	/**
	 * Sets the pitch.
	 * 
	 * @param pitch
	 *            the pitch
	 */
	protected void setPitch(float pitch) {
		this.pitch = pitch;
	}

	/**
	 * Gets the block x coordinate.
	 * 
	 * @return the block x coordinate
	 * @see BlockLocation#toBlock(double)
	 */
	public final int getBlockX() {
		return BlockLocation.toBlock(x);
	}

	/**
	 * Gets the block y coordinate.
	 * 
	 * @return the block y coordinate
	 * @see BlockLocation#toBlock(double)
	 */
	public final int getBlockY() {
		return BlockLocation.toBlock(y);
	}

	/**
	 * Gets the block z coordinate.
	 * 
	 * @return the block z coordinate
	 * @see BlockLocation#toBlock(double)
	 */
	public final int getBlockZ() {
		return BlockLocation.toBlock(z);
	}

	/**
	 * Checks if this location is empty, i.e. if it has no world name and all its coordinates, yaw
	 * and pitch are zero.
	 * 
	 * @return <code>true</code> if this location is empty
	 */
	public final boolean isEmpty() {
		return this.matches(null, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F);
	}

	/**
	 * Gets the {@link World} this location is located in.
	 * 
	 * @return the world, or <code>null</code> if the world name of this location is unset or if the
	 *         world is not loaded currently
	 */
	public final @Nullable World getWorld() {
		if (!this.hasWorldName()) {
			return null;
		}

		return Bukkit.getWorld(Unsafe.assertNonNull(worldName));
	}

	/**
	 * Creates a {@link Location} that corresponds to this location.
	 * 
	 * @return the location, or <code>null</code> if the world name of this location is unset or if
	 *         the world is not loaded currently
	 */
	public final @Nullable Location toLocation() {
		World world = this.getWorld();
		if (world == null) {
			return null;
		}

		return this.toLocation(world);
	}

	/**
	 * Creates a {@link Location} in the given {@link World} that corresponds to this location.
	 * 
	 * @param world
	 *            the world, not <code>null</code>
	 * @return the location, not <code>null</code>
	 */
	public final Location toLocation(World world) {
		Validate.notNull(world, "world is null");
		return new Location(world, x, y, z, yaw, pitch);
	}

	/**
	 * Creates a {@link BlockLocation} for the block that contains this location.
	 * 
	 * @return the block location, not <code>null</code>
	 */
	public final BlockLocation toBlockLocation() {
		return new BlockLocation(worldName, this.getBlockX(), this.getBlockY(), this.getBlockZ());
	}

	/**
	 * Gets the {@link Block} that contains this location.
	 * 
	 * @return the block, or <code>null</code> if the world name of this location is unset or if the
	 *         world is not loaded currently
	 */
	public final @Nullable Block getBlock() {
		World world = this.getWorld();
		if (world == null) {
			return null;
		}

		return this.getBlock(world);
	}

	/**
	 * Gets the {@link Block} in the given {@link World} that contains this location.
	 * 
	 * @param world
	 *            the world, not <code>null</code>
	 * @return the block, not <code>null</code>
	 */
	public final Block getBlock(World world) {
		return this.getBlockAtOffset(world, 0, 0, 0);
	}

	/**
	 * Gets the {@link Block} in the given {@link World} that contains this location, with the given
	 * offset applied to it.
	 * 
	 * @param world
	 *            the world, not <code>null</code>
	 * @param offsetX
	 *            the x offset
	 * @param offsetY
	 *            the y offset
	 * @param offsetZ
	 *            the z offset
	 * @return the block, not <code>null</code>
	 */
	public final Block getBlockAtOffset(World world, int offsetX, int offsetY, int offsetZ) {
		Validate.notNull(world, "world is null");
		// Not null (even for coordinates outside the world's bounds):
		return world.getBlockAt(
				this.getBlockX() + offsetX,
				this.getBlockY() + offsetY,
				this.getBlockZ() + offsetZ
		);
	}

	/**
	 * Gets the {@link ChunkCoords} of this location.
	 * 
	 * @return the {@link ChunkCoords}, or <code>null</code> if this location has no
	 *         {@link #hasWorldName() world name}
	 */
	public final @Nullable ChunkCoords getChunkCoords() {
		if (!this.hasWorldName()) {
			return null;
		}

		return ChunkCoords.fromBlock(
				Unsafe.assertNonNull(worldName),
				this.getBlockX(),
				this.getBlockZ()
		);
	}

	/**
	 * Checks if this {@link SoftLocation} matches the specified world name, coordinates, yaw and
	 * pitch.
	 * 
	 * @param worldName
	 *            the world name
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
	 * @return <code>true</code> if the world name, coordinates, yaw and pitch match
	 */
	public final boolean matches(
			@Nullable String worldName,
			double x,
			double y,
			double z,
			float yaw,
			float pitch
	) {
		return Double.compare(this.x, x) == 0
				&& Double.compare(this.y, y) == 0
				&& Double.compare(this.z, z) == 0
				&& Float.compare(this.yaw, yaw) == 0
				&& Float.compare(this.pitch, pitch) == 0
				// Checked last for performance reasons:
				&& Objects.equals(this.worldName, worldName);
	}

	/**
	 * Checks if the {@link #getWorldName() world name} of this {@link SoftLocation} matches the
	 * world name of the given other {@link SoftLocation}.
	 * <p>
	 * If both locations specify no world, this returns <code>true</code>. If one of the locations
	 * specifies no world but the other does, this returns <code>false</code>.
	 * 
	 * @param other
	 *            the other {@link SoftLocation} to compare with, not <code>null</code>
	 * @return <code>true</code> if the world names match
	 */
	public final boolean isSameWorld(SoftLocation other) {
		Validate.notNull(other, "other is null");
		return Objects.equals(this.worldName, other.worldName);
	}

	/**
	 * Checks if the {@link #getWorldName() world name} of this {@link SoftLocation} matches the
	 * world name of the given {@link Location}.
	 * <p>
	 * If both locations specify no world, this returns <code>true</code>. If one of the locations
	 * specifies no world but the other does, this returns <code>false</code>.
	 * 
	 * @param location
	 *            the location to compare with, not <code>null</code>
	 * @return <code>true</code> if the world names match
	 * @throws IllegalArgumentException
	 *             if the given location contains a world but it is no longer loaded
	 */
	public final boolean isSameWorld(Location location) {
		Validate.notNull(location, "location is null");
		World world = location.getWorld(); // Throws an exception if the world is no longer loaded
		String otherWorldName = world != null ? world.getName() : null;
		return Objects.equals(this.worldName, otherWorldName);
	}

	/**
	 * Gets the squared distance between this and the given location.
	 * <p>
	 * If the locations are located in different worlds, this returns {@link Double#MAX_VALUE}.
	 * 
	 * @param location
	 *            the other location, not <code>null</code>
	 * @return the squared distance
	 */
	public final double getDistanceSquared(SoftLocation location) {
		return this.getDistanceSquared(VECTOR_ZERO, location);
	}

	/**
	 * Gets the squared distance between this and the given location.
	 * <p>
	 * If the locations are located in different worlds, this returns {@link Double#MAX_VALUE}.
	 * 
	 * @param location
	 *            the other location, not <code>null</code>
	 * @return the squared distance
	 */
	public final double getDistanceSquared(Location location) {
		return this.getDistanceSquared(VECTOR_ZERO, location);
	}

	/**
	 * Gets the squared distance between this and the given location, with an offset added to the
	 * coordinates of this location.
	 * <p>
	 * If the locations are located in different worlds, this returns {@link Double#MAX_VALUE}.
	 * 
	 * @param offset
	 *            the offset to add to the coordinates of this location when calculating the
	 *            distance, not <code>null</code>
	 * @param location
	 *            the other location, not <code>null</code>
	 * @return the squared distance
	 */
	public final double getDistanceSquared(Vector offset, SoftLocation location) {
		Validate.notNull(offset, "offset is null");
		if (!this.isSameWorld(location)) {
			return Double.MAX_VALUE;
		}

		double dx = x + offset.getX() - location.getX();
		double dy = y + offset.getY() - location.getY();
		double dz = z + offset.getZ() - location.getZ();
		return dx * dx + dy * dy + dz * dz;
	}

	/**
	 * Gets the squared distance between this and the given location, with an offset added to the
	 * coordinates of this location.
	 * <p>
	 * If the locations are located in different worlds, this returns {@link Double#MAX_VALUE}.
	 * 
	 * @param offset
	 *            the offset to add to the coordinates of this location when calculating the
	 *            distance, not <code>null</code>
	 * @param location
	 *            the other location, not <code>null</code>
	 * @return the squared distance
	 */
	public final double getDistanceSquared(Vector offset, Location location) {
		Validate.notNull(offset, "offset is null");
		if (!this.isSameWorld(location)) {
			return Double.MAX_VALUE;
		}

		double dx = x + offset.getX() - location.getX();
		double dy = y + offset.getY() - location.getY();
		double dz = z + offset.getZ() - location.getZ();
		return dx * dx + dy * dy + dz * dz;
	}

	/**
	 * Gets the squared distance between the center of the block that contains this location and the
	 * given location.
	 * <p>
	 * If the locations are located in different worlds, this returns {@link Double#MAX_VALUE}.
	 * 
	 * @param location
	 *            the other location, not <code>null</code>
	 * @return the squared distance
	 */
	public final double getBlockCenterDistanceSquared(Location location) {
		if (!this.isSameWorld(location)) {
			return Double.MAX_VALUE;
		}

		double dx = this.getBlockX() + 0.5D - location.getX();
		double dy = this.getBlockY() + 0.5D - location.getY();
		double dz = this.getBlockZ() + 0.5D - location.getZ();
		return dx * dx + dy * dy + dz * dz;
	}

	/**
	 * Creates a mutable copy of this location.
	 * 
	 * @return the mutable copy, not <code>null</code>
	 */
	public final MutableSoftLocation mutableCopy() {
		return new MutableSoftLocation(worldName, x, y, z, yaw, pitch);
	}

	/**
	 * Gets an immutable instance of this location.
	 * <p>
	 * If this location is already immutable, this returns the location itself. Otherwise, an
	 * immutable copy is returned.
	 * 
	 * @return the immutable location, not <code>null</code>
	 */
	public SoftLocation immutable() {
		// This type is assumed to be immutable. Mutable subclasses need to override this method.
		return this;
	}

	@Override
	public final String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append(this.getClass().getSimpleName());
		builder.append(" [worldName=");
		builder.append(worldName);
		builder.append(", x=");
		builder.append(x);
		builder.append(", y=");
		builder.append(y);
		builder.append(", z=");
		builder.append(z);
		builder.append(", yaw=");
		builder.append(yaw);
		builder.append(", pitch=");
		builder.append(pitch);
		builder.append("]");
		return builder.toString();
	}

	@Override
	public final int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (worldName != null ? worldName.hashCode() : 0);
		result = prime * result + Double.hashCode(x);
		result = prime * result + Double.hashCode(y);
		result = prime * result + Double.hashCode(z);
		result = prime * result + Float.hashCode(yaw);
		result = prime * result + Float.hashCode(pitch);
		return result;
	}

	@Override
	public final boolean equals(@Nullable Object obj) {
		if (this == obj) {
			return true;
		}

		if (!(obj instanceof SoftLocation other)) {
			return false;
		}

		return this.matches(other.worldName, other.x, other.y, other.z, other.yaw, other.pitch);
	}
}
