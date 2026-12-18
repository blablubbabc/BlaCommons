package de.blablubbabc.commons.paper;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import org.bukkit.Keyed;
import org.bukkit.Registry;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;

/**
 * Access to the {@link Registry registries} of Paper servers.
 * <p>
 * Paper deprecated the lookup of registries by their type in favor of {@link RegistryKey}s.
 */
public final class PaperRegistries {

	// The registry keys mapped by the types of their registry entries:
	private static final Map<Class<?>, RegistryKey<?>> CLASS_TO_REGISTRY_KEY = new HashMap<>();

	static {
		try {
			for (var field : RegistryKey.class.getFields()) {
				if (field.getType() != RegistryKey.class) {
					continue;
				}

				// The registry class is the type argument of the RegistryKey field:
				var fieldType = (ParameterizedType) field.getGenericType();
				Type typeArgument = fieldType.getActualTypeArguments()[0];
				Class<?> registryClass;
				if (typeArgument instanceof Class<?> typeArgumentClass) {
					registryClass = typeArgumentClass;
				} else if (typeArgument instanceof ParameterizedType parameterizedTypeArgument) {
					registryClass = (Class<?>) parameterizedTypeArgument.getRawType();
				} else {
					throw new IllegalStateException("Unexpected type argument of RegistryKey field "
							+ field.getName() + ": " + typeArgument);
				}

				RegistryKey<?> registryKey = Unsafe.castNonNull(field.get(null));
				CLASS_TO_REGISTRY_KEY.put(registryClass, registryKey);
			}
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Failed to determine the Paper registry keys!", e);
		}
	}

	/**
	 * Gets the {@link Registry} for the given type.
	 * 
	 * @param <T>
	 *            the registry type
	 * @param type
	 *            the type, not <code>null</code>
	 * @return the registry, not <code>null</code>
	 * @throws IllegalStateException
	 *             if there is no registry for the given type
	 */
	public static <T extends Keyed> Registry<@NonNull T> getRegistry(Class<T> type) {
		Validate.notNull(type, "type is null");
		@Nullable RegistryKey<?> registryKey = CLASS_TO_REGISTRY_KEY.get(type);
		if (registryKey == null) {
			throw new IllegalStateException("Unsupported registry type: " + type.getName());
		}

		RegistryKey<T> typedRegistryKey = Unsafe.cast(registryKey);
		return Unsafe.castNonNull(RegistryAccess.registryAccess().getRegistry(typedRegistryKey));
	}

	private PaperRegistries() {
	}
}
