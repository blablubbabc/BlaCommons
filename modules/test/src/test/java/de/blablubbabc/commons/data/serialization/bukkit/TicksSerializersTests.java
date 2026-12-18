package de.blablubbabc.commons.data.serialization.bukkit;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class TicksSerializersTests {

	@Test
	public void testSeconds() throws InvalidDataException {
		Assert.assertEquals(1.5D, TicksSerializers.SECONDS.serialize(30));
		Assert.assertEquals(0.15D, TicksSerializers.SECONDS.serialize(3));
		// The longest duration can be loaded again:
		Object maxData = TicksSerializers.SECONDS.serialize(Integer.MAX_VALUE);
		Assert.assertNotNull(maxData);
		Assert.assertEquals(Integer.MAX_VALUE, (int) TicksSerializers.SECONDS.deserialize(maxData));
		Assert.assertEquals(30, (int) TicksSerializers.SECONDS.deserialize(1.5D));
		Assert.assertEquals(1, (int) TicksSerializers.SECONDS.deserialize("0.05"));
		Assert.assertThrows(
				InvalidDataException.class,
				() -> TicksSerializers.SECONDS.deserialize(-1)
		);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> TicksSerializers.SECONDS.deserialize(1.0E12D)
		);
	}
}
