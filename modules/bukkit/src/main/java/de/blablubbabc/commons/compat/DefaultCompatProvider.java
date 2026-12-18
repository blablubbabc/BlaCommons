package de.blablubbabc.commons.compat;

import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.memory.MemoryKey;
import org.bukkit.potion.PotionType;
import org.checkerframework.checker.nullness.qual.NonNull;

import de.blablubbabc.commons.paper.PaperRegistries;
import de.blablubbabc.commons.util.bukkit.ServerUtils;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

/**
 * A {@link CompatProvider} that supports both Spigot and Paper servers.
 * <p>
 * Host plugins can use this directly, or extend it to override certain aspects.
 */
public class DefaultCompatProvider implements CompatProvider {

	private final boolean paper = ServerUtils.isPaper();

	/**
	 * Creates a new {@link DefaultCompatProvider}.
	 */
	public DefaultCompatProvider() {
	}

	@Override
	public <T extends Keyed> Registry<@NonNull T> getRegistry(Class<T> type) {
		Validate.notNull(type, "type is null");
		if (paper) {
			// Paper deprecated the lookup of registries by their type:
			return PaperRegistries.getRegistry(type);
		}

		// Some API-only registries are not supported by Bukkit.getRegistry(Class):
		if (type == EntityType.class) {
			return Unsafe.castNonNull(Registry.ENTITY_TYPE);
		} else if (type == Particle.class) {
			return Unsafe.castNonNull(Registry.PARTICLE_TYPE);
		} else if (type == PotionType.class) {
			return Unsafe.castNonNull(Registry.POTION);
		} else if (type == MemoryKey.class) {
			return Unsafe.castNonNull(Registry.MEMORY_MODULE_TYPE);
		} else {
			return Validate.State.notNull(
					Bukkit.getRegistry(type),
					() -> "Unsupported registry type: " + type.getName()
			);
		}
	}
}
