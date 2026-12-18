package de.blablubbabc.commons.data.serialization.bukkit;

import org.bukkit.NamespacedKey;
import org.bukkit.SoundCategory;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.data.property.BasicProperty;
import de.blablubbabc.commons.data.property.Property;
import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.MissingDataException;
import de.blablubbabc.commons.data.serialization.java.DataContainerSerializers;
import de.blablubbabc.commons.data.serialization.java.EnumSerializers;
import de.blablubbabc.commons.data.serialization.java.NumberSerializers;
import de.blablubbabc.commons.data.serialization.java.StringSerializers;
import de.blablubbabc.commons.util.bukkit.NamespacedKeyUtils;
import de.blablubbabc.commons.util.bukkit.SoundEffect;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link SoundEffect} values.
 */
public final class SoundEffectSerializers {

	private static final Property<String> SOUND = new BasicProperty<String>()
			.dataKeyAccessor("sound", StringSerializers.SCALAR)
			.build();
	private static final Property<@Nullable SoundCategory> CATEGORY = new BasicProperty<@Nullable SoundCategory>()
			.dataKeyAccessor("category", EnumSerializers.lenient(SoundCategory.class))
			.nullable() // Optional
			.defaultValue(SoundEffect.DEFAULT_CATEGORY)
			.build();
	private static final Property<@Nullable Float> PITCH = new BasicProperty<@Nullable Float>()
			.dataKeyAccessor("pitch", NumberSerializers.FLOAT)
			.nullable() // Optional
			.defaultValue(SoundEffect.DEFAULT_PITCH)
			.build();
	private static final Property<@Nullable Float> VOLUME = new BasicProperty<@Nullable Float>()
			.dataKeyAccessor("volume", NumberSerializers.FLOAT)
			.nullable() // Optional
			.defaultValue(SoundEffect.DEFAULT_VOLUME)
			.build();

	/**
	 * A {@link DataSerializer} for {@link SoundEffect} values.
	 * <p>
	 * The sound is stored as its {@link SoundEffect#getSoundKey() sound key}, or as an empty String
	 * for the {@link SoundEffect#EMPTY empty} sound effect. If only the sound is specified, the
	 * sound effect is stored in a compact representation that only consists of the sound key.
	 * <p>
	 * The sound key is loaded as is, without any normalization. If it does not specify a namespace,
	 * the Minecraft namespace is used.
	 */
	public static final DataSerializer<SoundEffect> DEFAULT = new DataSerializer<SoundEffect>() {
		@Override
		public @Nullable Object serialize(SoundEffect value) {
			Validate.notNull(value, "value is null");
			NamespacedKey soundKey = value.getSoundKey();
			SoundCategory category = value.getCategory();
			Float pitch = value.getPitch();
			Float volume = value.getVolume();

			String serializedSound = (soundKey != null) ? soundKey.toString() : "";

			// Use a compact representation if only the sound is specified:
			if (category == null && pitch == null && volume == null) {
				return serializedSound;
			}

			DataContainer soundEffectData = DataContainer.create();
			soundEffectData.set(SOUND, serializedSound);
			soundEffectData.set(CATEGORY, category);
			soundEffectData.set(PITCH, pitch);
			soundEffectData.set(VOLUME, volume);
			return soundEffectData.serialize();
		}

		@Override
		public SoundEffect deserialize(Object data) throws InvalidDataException {
			Validate.notNull(data, "data is null");
			String sound = null;
			SoundCategory category = null;
			Float pitch = null;
			Float volume = null;

			if (data instanceof String) {
				// Compact representation:
				sound = (String) data; // Can be empty
			} else {
				DataContainer soundEffectData = DataContainerSerializers.DEFAULT.deserialize(data);
				try {
					sound = soundEffectData.get(SOUND); // Can be empty
				} catch (MissingDataException e) {
					throw new InvalidDataException(e.getMessage(), e);
				}

				category = soundEffectData.get(CATEGORY);
				pitch = soundEffectData.get(PITCH);
				volume = soundEffectData.get(VOLUME);
			}

			SoundEffect soundEffect;
			if (sound.isEmpty()) {
				soundEffect = SoundEffect.EMPTY;
			} else {
				NamespacedKey soundKey = NamespacedKeyUtils.fromString(
						sound,
						NamespacedKey.MINECRAFT
				);
				if (soundKey == null) {
					throw new InvalidDataException("Invalid sound key: '" + sound + "'");
				}

				soundEffect = new SoundEffect(soundKey);
			}

			return soundEffect.withCategory(category).withPitch(pitch).withVolume(volume);
		}
	};

	private SoundEffectSerializers() {
	}
}
