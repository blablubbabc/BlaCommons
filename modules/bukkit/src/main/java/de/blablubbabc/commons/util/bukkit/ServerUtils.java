package de.blablubbabc.commons.util.bukkit;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.regex.Pattern;

import org.bukkit.Bukkit;
import org.bukkit.UnsafeValues;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.logging.Log;
import de.blablubbabc.commons.paper.PaperServerUtils;
import de.blablubbabc.commons.util.java.Unsafe;

public final class ServerUtils {

	// Initialized on first access, usually after the library has been loaded and Log is available.
	// Failures to determine these versions only affect their getters.
	private static final class VersionHolder {

		// Has to be initialized before the mappings version, which uses it on Paper:
		private static final String MINECRAFT_VERSION = findMinecraftVersion();
		private static final String MAPPINGS_VERSION = findMappingsVersion();
	}

	// Both Spigot (e.g. "26.4-R0.1-SNAPSHOT") and Paper (e.g. "26.4.build.53-alpha", previously
	// "1.21.5-R0.1-SNAPSHOT") start their Bukkit version with the Minecraft version.
	private static final Pattern MINECRAFT_VERSION_PATTERN = Pattern.compile("^(\\d+(?:\\.\\d+)*)");

	private static final boolean IS_SPIGOT_AVAILABLE;
	private static final boolean IS_PAPER;

	static {
		boolean isSpigotAvailable;
		try {
			Class.forName("org.bukkit.Server$Spigot");
			isSpigotAvailable = true;
		} catch (ClassNotFoundException e) {
			isSpigotAvailable = false;
		}
		IS_SPIGOT_AVAILABLE = isSpigotAvailable;

		boolean isPaper;
		try {
			Class.forName("io.papermc.paper.registry.RegistryAccess");
			isPaper = true;
		} catch (ClassNotFoundException e) {
			isPaper = false;
		}
		IS_PAPER = isPaper;
	}

	private static String findMinecraftVersion() {
		if (isPaper()) {
			return PaperServerUtils.getMinecraftVersion();
		}

		var bukkitVersion = Bukkit.getBukkitVersion();
		var minecraftVersion = parseMinecraftVersion(bukkitVersion);
		// Falling back to the Bukkit version if we fail to parse the Minecraft version, which is
		// handled like any other "unknown" MC version where the version is checked:
		if (minecraftVersion == null) {
			Log.warning("Failed to parse Minecraft version! Bukkit version: " + bukkitVersion);
			return bukkitVersion;
		}

		return minecraftVersion;
	}

	/**
	 * Parses the Minecraft version from the given Bukkit version.
	 * 
	 * @param bukkitVersion
	 *            the Bukkit version, not <code>null</code>
	 * @return the Minecraft version, or <code>null</code> if the Bukkit version does not start with
	 *         a Minecraft version
	 */
	static @Nullable String parseMinecraftVersion(String bukkitVersion) {
		var mcVersionMatcher = MINECRAFT_VERSION_PATTERN.matcher(bukkitVersion);
		if (!mcVersionMatcher.find()) {
			return null;
		}

		return mcVersionMatcher.group();
	}

	private static String findMappingsVersion() {
		try {
			return findUnsafeMappingsVersion();
		} catch (Exception e) {
			// Since Paper 1.21.6, the server no longer supports the mappings version. We use the
			// Minecraft version instead.
			if (isPaper()) {
				return getMinecraftVersion();
			} else {
				throw e;
			}
		}
	}

	private static String findUnsafeMappingsVersion() {
		UnsafeValues unsafeValues = Bukkit.getUnsafe();
		Method getMappingsVersionMethod;
		try {
			getMappingsVersionMethod = unsafeValues.getClass().getDeclaredMethod("getMappingsVersion");
		} catch (NoSuchMethodException | SecurityException e) {
			throw new RuntimeException(
					"Could not find method 'getMappingsVersion' in the UnsafeValues implementation!",
					e
			);
		}
		try {
			return Unsafe.cast(getMappingsVersionMethod.invoke(unsafeValues));
		} catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
			throw new RuntimeException("Could not retrieve the server's mappings version!", e);
		}
	}

	/**
	 * Checks if the server provides the Spigot API.
	 * 
	 * @return <code>true</code> if the server provides the Spigot API
	 */
	public static boolean isSpigotAvailable() {
		return IS_SPIGOT_AVAILABLE;
	}

	/**
	 * Checks if the server has access to Paper-specific API.
	 * 
	 * @return <code>true</code> if the server provides the Paper API
	 */
	public static boolean isPaper() {
		return IS_PAPER;
	}

	/**
	 * Gets the server's Minecraft version, e.g. "26.4" or "1.21.5".
	 * <p>
	 * On Paper, this uses Paper's build info. Otherwise, this is derived from the
	 * {@link Bukkit#getBukkitVersion() Bukkit version}. If the Bukkit version does not start with a
	 * Minecraft version, this returns the Bukkit version instead.
	 * <p>
	 * Only call this after the library has been loaded.
	 * 
	 * @return the server's Minecraft version
	 */
	public static String getMinecraftVersion() {
		return VersionHolder.MINECRAFT_VERSION;
	}

	/**
	 * Gets the server's mappings version.
	 * <p>
	 * On Paper, since 1.21.6, the server no longer supports the mappings version, so this returns
	 * the Minecraft version instead.
	 * 
	 * @return the server's mappings version
	 */
	public static String getMappingsVersion() {
		return VersionHolder.MAPPINGS_VERSION;
	}

	public static String getCraftBukkitPackage() {
		Package pkg = Unsafe.assertNonNull(Bukkit.getServer().getClass().getPackage());
		return pkg.getName();
	}

	/**
	 * Gets the server's current data version.
	 * 
	 * @return the server's data version
	 */
	public static int getDataVersion() {
		return Bukkit.getUnsafe().getDataVersion();
	}

	private ServerUtils() {
	}
}
