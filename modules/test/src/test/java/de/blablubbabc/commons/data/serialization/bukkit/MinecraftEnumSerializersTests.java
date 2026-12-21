package de.blablubbabc.commons.data.serialization.bukkit;

import org.bukkit.Material;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class MinecraftEnumSerializersTests {

	@Test
	public void testStrictLowerCase() throws InvalidDataException {
		DataSerializer<EquipmentSlot> serializer = MinecraftEnumSerializers.strictLowerCase(
				EquipmentSlot.class
		);
		Assert.assertEquals("off_hand", serializer.serialize(EquipmentSlot.OFF_HAND));
		Assert.assertEquals(EquipmentSlot.OFF_HAND, serializer.deserialize("off_hand"));
		Assert.assertThrows(InvalidDataException.class, () -> serializer.deserialize("OFF_HAND"));
	}

	@Test
	public void testLenientLowerCase() throws InvalidDataException {
		DataSerializer<EquipmentSlot> serializer = MinecraftEnumSerializers.lenientLowerCase(
				EquipmentSlot.class
		);
		Assert.assertEquals("off_hand", serializer.serialize(EquipmentSlot.OFF_HAND));
		Assert.assertEquals(EquipmentSlot.OFF_HAND, serializer.deserialize("off_hand"));
		Assert.assertEquals(EquipmentSlot.OFF_HAND, serializer.deserialize("OFF_HAND"));
	}

	@Test
	public void testMaterialsLenientLowerCase() throws InvalidDataException {
		DataSerializer<Material> serializer = MinecraftEnumSerializers.Materials.LENIENT_LOWER_CASE;
		Assert.assertEquals("stone", serializer.serialize(Material.STONE));
		Assert.assertEquals(Material.STONE, serializer.deserialize("stone"));
		Assert.assertEquals(Material.STONE, serializer.deserialize("STONE"));
		Assert.assertThrows(
				UnknownMaterialException.class,
				() -> serializer.deserialize("unknown")
		);
	}
}
