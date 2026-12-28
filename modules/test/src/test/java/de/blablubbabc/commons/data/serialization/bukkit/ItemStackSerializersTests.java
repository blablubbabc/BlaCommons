package de.blablubbabc.commons.data.serialization.bukkit;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class ItemStackSerializersTests {

	@Test
	public void testRejectsInvalidDataType() {
		Assert.assertThrows(
				InvalidDataException.class,
				() -> ItemStackSerializers.COMMAND_FORMAT.deserialize(5)
		);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> ItemStackSerializers.COMMAND_FORMAT.deserialize("")
		);
	}
}
