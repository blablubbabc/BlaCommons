package de.blablubbabc.commons.data.serialization.bukkit;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.data.serialization.java.StringSerializers;
import de.blablubbabc.commons.util.bukkit.RegistryUtils;
import de.blablubbabc.commons.util.inventory.UnmodifiableItemStack;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link ItemStack} values.
 */
public final class ItemStackSerializers {

	/**
	 * Default {@link DataSerializer}s for {@link UnmodifiableItemStack} values.
	 */
	public static final class Unmodifiable {

		/**
		 * A {@link DataSerializer} for {@link UnmodifiableItemStack} values that behaves like
		 * {@link ItemStackSerializers#COMMAND_FORMAT}.
		 */
		public static final DataSerializer<UnmodifiableItemStack> COMMAND_FORMAT = new DataSerializer<UnmodifiableItemStack>() {
			@Override
			public @Nullable Object serialize(UnmodifiableItemStack value) {
				Validate.notNull(value, "value is null");
				@Nullable ItemMeta itemMeta = value.hasItemMeta() ? value.getItemMeta() : null;
				return toCommandFormat(value.getType(), itemMeta);
			}

			@Override
			public UnmodifiableItemStack deserialize(Object data) throws InvalidDataException {
				ItemStack itemStack = ItemStackSerializers.COMMAND_FORMAT.deserialize(data);
				return UnmodifiableItemStack.ofNonNull(itemStack);
			}
		};

		private Unmodifiable() {
		}
	}

	/**
	 * A {@link DataSerializer} for {@link ItemStack} values.
	 * <p>
	 * The type and the components of the item stack are stored in Minecraft's command format (as
	 * used by {@code /give}), e.g. {@code minecraft:diamond_sword[minecraft:damage=5]}. Item stacks
	 * without item meta are stored as the key of their type, e.g. {@code minecraft:stone}.
	 * <p>
	 * The command format does not include the amount of the item stack: Deserialized item stacks
	 * always have an amount of {@code 1}.
	 * <p>
	 * The format of the components can change between Minecraft versions, and Minecraft does not
	 * migrate the stored text. This is therefore meant for configs, not for storing player items.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, the namespace of the item
	 * type can be omitted. Unlike {@link MinecraftEnumSerializers.Materials#LENIENT}, this does not
	 * normalize the data, because component values can be case-sensitive: Upper case material names
	 * are not accepted.
	 */
	public static final DataSerializer<ItemStack> COMMAND_FORMAT = new DataSerializer<ItemStack>() {
		@Override
		public @Nullable Object serialize(ItemStack value) {
			Validate.notNull(value, "value is null");
			@Nullable ItemMeta itemMeta = value.hasItemMeta() ? value.getItemMeta() : null;
			return toCommandFormat(value.getType(), itemMeta);
		}

		@Override
		public ItemStack deserialize(Object data) throws InvalidDataException {
			String itemString = StringSerializers.STRICT_NON_EMPTY.deserialize(data);
			try {
				return Bukkit.getItemFactory().createItemStack(itemString);
			} catch (IllegalArgumentException e) {
				throw new InvalidDataException("Invalid item: '" + itemString + "'", e);
			}
		}
	};

	private static String toCommandFormat(Material type, @Nullable ItemMeta itemMeta) {
		String typeKey = RegistryUtils.getKeyOrThrow(type).toString();
		if (itemMeta == null) {
			return typeKey;
		}

		// The component string includes the surrounding brackets:
		return typeKey + itemMeta.getAsComponentString();
	}

	private ItemStackSerializers() {
	}
}
