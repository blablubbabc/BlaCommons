package de.blablubbabc.commons.util.bukkit;

import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.util.java.Validate;

/**
 * The data that makes up a particular sound effect.
 * <p>
 * Instances of this class are immutable.
 * <p>
 * Only the {@link #getSoundKey() sound key} is required to be specified. The sound key may also
 * refer to a sound that is not known to the server and only exists on (certain) clients, e.g. via a
 * resource pack. Any other data, such as the {@link #getCategory() sound category},
 * {@link #getPitch() pitch}, or {@link #getVolume() volume}, is optional: If these are not
 * specified, the sound effect will use their respective defaults when played.
 * <p>
 * The {@link #EMPTY} sound effect has no sound key and indicates that the sound effect shall not be
 * played. This allows plugin users to disable certain sound effects inside the config, and allows
 * the plugin to differentiate between disabled sound effects and missing / unspecified sound
 * effects. Another option to disable a sound effect is to set its volume to zero (or a value close
 * to zero).
 */
public final class SoundEffect {

	/**
	 * A {@link SoundEffect} that does not play any sound.
	 */
	public static final SoundEffect EMPTY = new SoundEffect(null, null, null, null);

	/**
	 * The default {@link SoundCategory} that is used if no category is specified.
	 */
	public static final SoundCategory DEFAULT_CATEGORY = SoundCategory.MASTER;
	/**
	 * The default pitch that is used if no pitch is specified.
	 */
	public static final float DEFAULT_PITCH = 1.0f;
	/**
	 * The default volume that is used if no volume is specified.
	 */
	public static final float DEFAULT_VOLUME = 1.0f;

	// Sound effects with a volume below this value are not played.
	private static final float MIN_VOLUME = 0.001f;

	private final @Nullable NamespacedKey soundKey; // Null to not play any sound
	private final @Nullable SoundCategory category; // Null if not specified
	private final @Nullable Float pitch; // Null if not specified
	private final @Nullable Float volume; // Null if not specified

	/**
	 * Creates a new {@link SoundEffect}.
	 * 
	 * @param sound
	 *            the sound, not <code>null</code>
	 */
	public SoundEffect(Sound sound) {
		this(RegistryUtils.getKeyOrThrow(Validate.notNull(sound, "sound is null")));
	}

	/**
	 * Creates a new {@link SoundEffect}.
	 * 
	 * @param soundKey
	 *            the sound key, not <code>null</code>
	 */
	public SoundEffect(NamespacedKey soundKey) {
		this(Validate.notNull(soundKey, "soundKey is null"), null, null, null);
	}

	/**
	 * Creates a new {@link SoundEffect}.
	 * 
	 * @param soundKey
	 *            the sound key, or <code>null</code> to not play any sound
	 * @param category
	 *            the sound category, or <code>null</code> if not specified
	 * @param pitch
	 *            the pitch, or <code>null</code> if not specified
	 * @param volume
	 *            the volume, or <code>null</code> if not specified
	 */
	private SoundEffect(
			@Nullable NamespacedKey soundKey,
			@Nullable SoundCategory category,
			@Nullable Float pitch,
			@Nullable Float volume
	) {
		this.soundKey = soundKey;
		this.category = category;
		this.pitch = pitch;
		this.volume = volume;
	}

	/**
	 * Creates a new {@link SoundEffect} that copies the data of this {@link SoundEffect} but uses
	 * the specified {@link SoundCategory}.
	 * 
	 * @param category
	 *            the sound category, or <code>null</code> to indicate 'unspecified'
	 * @return the new sound effect
	 */
	public SoundEffect withCategory(@Nullable SoundCategory category) {
		return new SoundEffect(soundKey, category, pitch, volume);
	}

	/**
	 * Creates a new {@link SoundEffect} that copies the data of this {@link SoundEffect} but uses
	 * the specified pitch.
	 * 
	 * @param pitch
	 *            the pitch, or <code>null</code> to indicate 'unspecified'
	 * @return the new sound effect
	 */
	public SoundEffect withPitch(@Nullable Float pitch) {
		return new SoundEffect(soundKey, category, pitch, volume);
	}

	/**
	 * Creates a new {@link SoundEffect} that copies the data of this {@link SoundEffect} but uses
	 * the specified volume.
	 * 
	 * @param volume
	 *            the volume, or <code>null</code> to indicate 'unspecified'
	 * @return the new sound effect
	 */
	public SoundEffect withVolume(@Nullable Float volume) {
		return new SoundEffect(soundKey, category, pitch, volume);
	}

	/**
	 * Gets the sound key.
	 * <p>
	 * This sound key may refer to a sound that only exists on (certain) clients. It might not
	 * correspond to a known {@link Sound}.
	 * 
	 * @return the sound key, or <code>null</code> to not play any sound
	 */
	public @Nullable NamespacedKey getSoundKey() {
		return soundKey;
	}

	/**
	 * Gets the {@link SoundCategory} stored by this {@link SoundEffect}.
	 * 
	 * @return the sound category, or <code>null</code> if not specified
	 */
	public @Nullable SoundCategory getCategory() {
		return category;
	}

	/**
	 * Gets the effective {@link SoundCategory}.
	 * <p>
	 * If this {@link SoundEffect} specifies no category, this returns the default category
	 * {@link SoundCategory#MASTER}.
	 * 
	 * @return the sound category, not <code>null</code>
	 */
	public SoundCategory getEffectiveCategory() {
		return (category != null) ? category : DEFAULT_CATEGORY;
	}

	/**
	 * Gets the pitch stored by this {@link SoundEffect}.
	 * 
	 * @return the pitch, or <code>null</code> if not specified
	 */
	public @Nullable Float getPitch() {
		return pitch;
	}

	/**
	 * Gets the effective pitch.
	 * <p>
	 * If this {@link SoundEffect} specifies no pitch, this returns the default pitch {@code 1.0f}.
	 * 
	 * @return the pitch
	 */
	public float getEffectivePitch() {
		return (pitch != null) ? pitch : DEFAULT_PITCH;
	}

	/**
	 * Gets the volume stored by this {@link SoundEffect}.
	 * 
	 * @return the volume, or <code>null</code> if not specified
	 */
	public @Nullable Float getVolume() {
		return volume;
	}

	/**
	 * Gets the effective volume.
	 * <p>
	 * If this {@link SoundEffect} specifies no volume, this returns the default volume
	 * {@code 1.0f}.
	 * 
	 * @return the volume
	 */
	public float getEffectiveVolume() {
		return (volume != null) ? volume : DEFAULT_VOLUME;
	}

	/**
	 * Checks whether this {@link SoundEffect} is disabled.
	 * <p>
	 * The sound effect is disabled if either it has no {@link #getSoundKey() sound key}, or its
	 * {@link #getVolume() volume} is close to zero. A disabled sound effect is not played by any of
	 * the play methods.
	 * 
	 * @return <code>true</code> if this sound effect is disabled
	 */
	public boolean isDisabled() {
		return soundKey == null || (volume != null && volume <= MIN_VOLUME);
	}

	/**
	 * Plays this {@link SoundEffect} at the specified {@link Location}.
	 * 
	 * @param location
	 *            the location, not <code>null</code>
	 * @see World#playSound(Location, String, SoundCategory, float, float)
	 */
	public void play(Location location) {
		World world = LocationUtils.getWorld(location);
		if (this.isDisabled()) return;

		NamespacedKey soundKey = this.soundKey;
		assert soundKey != null;
		world.playSound(
				location,
				soundKey.toString(),
				this.getEffectiveCategory(),
				this.getEffectiveVolume(),
				this.getEffectivePitch()
		);
	}

	/**
	 * Plays this {@link SoundEffect} for the specified player at their
	 * {@link Player#getLocation()}.
	 * 
	 * @param player
	 *            the player, not <code>null</code>
	 * @see #play(Player, Location)
	 */
	public void play(Player player) {
		Validate.notNull(player, "player is null");
		// Note: We intentionally play the sound at the feet location, not the head/eye location.
		// Playing the sound at the eye location can result in the sound being played/heard slightly
		// to the left or the right, depending on the player's location.
		this.play(player, player.getLocation());
	}

	/**
	 * Plays this {@link SoundEffect} for the specified player at the specified {@link Location}.
	 * 
	 * @param player
	 *            the player, not <code>null</code>
	 * @param location
	 *            the location, not <code>null</code>
	 * @see Player#playSound(Location, String, SoundCategory, float, float)
	 */
	public void play(Player player, Location location) {
		Validate.notNull(player, "player is null");
		Validate.notNull(location, "location is null");
		if (this.isDisabled()) return;

		NamespacedKey soundKey = this.soundKey;
		assert soundKey != null;
		player.playSound(
				location,
				soundKey.toString(),
				this.getEffectiveCategory(),
				this.getEffectiveVolume(),
				this.getEffectivePitch()
		);
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("SoundEffect [soundKey=");
		builder.append(soundKey);
		builder.append(", category=");
		builder.append(category);
		builder.append(", pitch=");
		builder.append(pitch);
		builder.append(", volume=");
		builder.append(volume);
		builder.append("]");
		return builder.toString();
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + Objects.hashCode(soundKey);
		result = prime * result + Objects.hashCode(category);
		result = prime * result + Objects.hashCode(pitch);
		result = prime * result + Objects.hashCode(volume);
		return result;
	}

	@Override
	public boolean equals(@Nullable Object obj) {
		if (this == obj) return true;
		if (!(obj instanceof SoundEffect)) return false;
		SoundEffect other = (SoundEffect) obj;
		if (!Objects.equals(soundKey, other.soundKey)) return false;
		if (!Objects.equals(category, other.category)) return false;
		if (!Objects.equals(pitch, other.pitch)) return false;
		if (!Objects.equals(volume, other.volume)) return false;
		return true;
	}
}
