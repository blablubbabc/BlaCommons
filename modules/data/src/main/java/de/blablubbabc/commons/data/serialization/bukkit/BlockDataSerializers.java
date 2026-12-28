package de.blablubbabc.commons.data.serialization.bukkit;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.java.StringSerializers;
import de.blablubbabc.commons.util.bukkit.RegistryUtils;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link BlockData} values.
 */
public final class BlockDataSerializers {

	/**
	 * A {@link DataSerializer} for {@link BlockData} values.
	 * <p>
	 * Block data is stored in Minecraft's command format (as used by {@code /setblock}), e.g.
	 * {@code minecraft:redstone_lamp[lit=true]}. If the block data matches the default block data
	 * of its material, only the key of the material is stored, e.g. {@code minecraft:stone}. For
	 * block data that was parsed from text, e.g. during deserialization, only the states that were
	 * specified in that text are stored, so that saving the data again preserves its original form.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, the namespace and
	 * individual block states can be omitted, e.g. {@code redstone_lamp[lit=true]}. Unlike
	 * {@link MinecraftEnumSerializers.Materials#LENIENT}, this does not normalize the data: Upper
	 * case material names are not accepted.
	 */
	public static final DataSerializer<BlockData> DEFAULT = new DataSerializer<BlockData>() {
		@Override
		public @Nullable Object serialize(BlockData value) {
			Validate.notNull(value, "value is null");
			Material material = value.getMaterial();
			if (value.equals(material.createBlockData())) {
				return RegistryUtils.getKeyOrThrow(material).toString();
			}

			// Only includes the states that were specified when the block data was parsed, e.g.
			// during deserialization:
			String blockDataString = value.getAsString(true);
			String fullBlockDataString = value.getAsString();
			// Spigot does not reset the parsed states when the block data is rotated, mirrored, or
			// the target of copyTo. We therefore only use the parsed states if they still result in
			// the same block data. If both strings are equal, they already describe the current
			// states, so we can avoid parsing the block data:
			if (!blockDataString.equals(fullBlockDataString)
					&& !Bukkit.createBlockData(blockDataString).equals(value)) {
				return fullBlockDataString;
			}

			return blockDataString;
		}

		@Override
		public BlockData deserialize(Object data) throws InvalidDataException {
			String blockDataString = StringSerializers.STRICT_NON_EMPTY.deserialize(data);
			try {
				return Bukkit.createBlockData(blockDataString);
			} catch (IllegalArgumentException e) {
				throw new InvalidDataException("Invalid block data: '" + blockDataString + "'", e);
			}
		}
	};

	private BlockDataSerializers() {
	}
}
