package de.blablubbabc.commons.util.bukkit;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.jar.JarFile;
import java.util.logging.Level;

import org.bukkit.plugin.Plugin;

import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Utilities related to the plugin jar file.
 */
public final class PluginJarUtils {

	/**
	 * Saves the resources inside the specified directory of the plugin's jar file (including
	 * resources in nested directories) to the plugin's data folder at the same relative directory
	 * path, if they do not exist yet.
	 * <p>
	 * Each resource is checked individually: Resources that are added by a plugin update are also
	 * saved to existing installations. Existing files are not replaced, so that the changes and
	 * additions of the user are kept. Resources that the user removed are saved again.
	 * <p>
	 * The directory is created inside the data folder even if the jar file contains no resources
	 * inside this directory.
	 * <p>
	 * Failures are logged to the plugin's logger.
	 * 
	 * @param plugin
	 *            the plugin
	 * @param directory
	 *            the directory path inside the jar file and data folder
	 * @return the number of saved resources, or {@code 0} if unknown, e.g. if the saving was
	 *         aborted due to some error
	 * @throws IllegalArgumentException
	 *             if the directory is not located inside the plugin's data folder, or if it is the
	 *             data folder itself
	 */
	public static int saveMissingResources(Plugin plugin, String directory) {
		Validate.notNull(plugin, "plugin is null");
		Validate.notEmpty(directory, "directory is null or empty");

		var dataDirectory = resolveDataDirectory(plugin, directory);

		try {
			// Create the directory even if no resources are subsequently saved:
			Files.createDirectories(dataDirectory);

			var saved = saveResources(plugin, directory, false);
			if (saved > 0) {
				plugin.getLogger().info("Saved " + saved + " missing default resources: " + directory);
			}
			return saved;
		} catch (Exception e) {
			plugin.getLogger().log(
					Level.SEVERE,
					"Failed to save default resources: " + directory,
					e
			);
			return 0; // Unknown: Some resources might have been saved successfully.
		}
	}

	/**
	 * Replaces the specified directory inside the plugin's data folder with the resources inside
	 * the same directory of the plugin's jar file (including resources in nested directories).
	 * <p>
	 * All existing files inside the directory are deleted, including files that are not contained
	 * in the jar file. The directory is not created if the jar file contains no resources inside
	 * this directory.
	 * <p>
	 * Failures are logged to the plugin's logger.
	 * 
	 * @param plugin
	 *            the plugin
	 * @param directory
	 *            the directory path inside the jar file and data folder
	 * @return the number of saved resources, or {@code 0} if unknown, e.g. if the replacement was
	 *         aborted due to some error
	 * @throws IllegalArgumentException
	 *             if the directory is not located inside the plugin's data folder, or if it is the
	 *             data folder itself
	 */
	public static int replaceResources(Plugin plugin, String directory) {
		Validate.notNull(plugin, "plugin is null");
		Validate.notEmpty(directory, "directory is null or empty");

		var dataDirectory = resolveDataDirectory(plugin, directory);

		try {
			if (Files.isDirectory(dataDirectory)) {
				List<Path> files;
				try (var walk = Files.walk(dataDirectory)) {
					// Delete nested files before their parent directories:
					files = walk.sorted(Comparator.reverseOrder()).toList();
				}

				for (var file : files) {
					Files.delete(file);
				}
			}

			return saveResources(plugin, directory, true);
		} catch (Exception e) {
			plugin.getLogger().log(
					Level.SEVERE,
					"Failed to replace default resources: " + directory,
					e
			);
			return 0; // Unknown: Some resources might have been saved successfully.
		}
	}

	/**
	 * Saves all resources inside the specified directory of the plugin's jar file (including
	 * resources in nested directories) to the plugin's data folder at the same relative directory
	 * path.
	 * 
	 * @param plugin
	 *            the plugin
	 * @param directory
	 *            the directory path inside the jar file and data folder
	 * @param replace
	 *            <code>true</code> to replace existing files
	 * @return the number of saved resources
	 * @throws IOException
	 *             if the jar file cannot be read
	 * @throws IllegalArgumentException
	 *             if the directory is not located inside the plugin's data folder, or if it is the
	 *             data folder itself
	 */
	public static int saveResources(Plugin plugin, String directory, boolean replace)
			throws IOException {
		Validate.notNull(plugin, "plugin is null");
		Validate.notEmpty(directory, "directory is null or empty");
		resolveDataDirectory(plugin, directory); // Validates the directory

		var dataFolder = plugin.getDataFolder().toPath();
		var prefix = directory.endsWith("/") ? directory : directory + "/";
		var saved = 0;
		try (var jarFile = new JarFile(getJarFile(plugin).toFile())) {
			for (var entry : Collections.list(jarFile.entries())) {
				var name = entry.getName();
				if (entry.isDirectory() || !name.startsWith(prefix)) {
					continue;
				}

				// Bukkit warns about existing files, so we check for this ourselves:
				if (!replace && Files.exists(dataFolder.resolve(name))) {
					continue;
				}

				plugin.saveResource(name, replace);
				saved++;
			}
		}

		return saved;
	}

	// Directories outside or equal to the data folder itself are rejected: Such paths are
	// unexpected in the cases where this is used and could accidentally end up deleting the whole
	// data folder or files outside the data folder.
	private static Path resolveDataDirectory(Plugin plugin, String directory) {
		var dataFolder = plugin.getDataFolder().toPath().normalize();
		var dataDirectory = dataFolder.resolve(directory).normalize();
		Validate.isTrue(
				dataDirectory.startsWith(dataFolder) && !dataDirectory.equals(dataFolder),
				() -> "directory is not located inside the plugin's data folder: " + directory
		);
		return dataDirectory;
	}

	/**
	 * Gets the resource with the given path inside the plugin's jar file.
	 * 
	 * @param plugin
	 *            the plugin
	 * @param path
	 *            the path of the resource inside the jar file
	 * @return the stream, closed by the caller
	 * @throws IOException
	 *             if the resource does not exist
	 */
	public static InputStream getResource(Plugin plugin, String path) throws IOException {
		Validate.notNull(plugin, "plugin is null");
		Validate.notEmpty(path, "path is null or empty");
		var resource = plugin.getResource(path);
		if (resource == null) {
			throw new IOException("Missing plugin resource: " + path);
		}

		return resource;
	}

	/**
	 * Gets the jar file from which the given plugin's main class has been loaded.
	 * 
	 * @param plugin
	 *            the plugin
	 * @return the plugin's jar file
	 * @throws IOException
	 *             if the jar file cannot be determined
	 */
	public static Path getJarFile(Plugin plugin) throws IOException {
		Validate.notNull(plugin, "plugin is null");
		try {
			var codeSource = plugin.getClass().getProtectionDomain().getCodeSource();
			if (codeSource == null) {
				throw new IOException("Unknown code source!");
			}

			return Unsafe.assertNonNull(Path.of(codeSource.getLocation().toURI()));
		} catch (Exception e) {
			throw new IOException(
					"Could not determine the source location of plugin " + plugin.getName(),
					e
			);
		}
	}

	private PluginJarUtils() {
	}
}
