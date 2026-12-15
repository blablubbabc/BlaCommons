package de.blablubbabc.commons.data.serialization.bukkit;

import org.bukkit.NamespacedKey;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class NamespacedKeySerializersTests {

	@Test
	public void testNamespaceRequired() throws InvalidDataException {
		Assert.assertEquals(
				new NamespacedKey("test", "key"),
				NamespacedKeySerializers.NAMESPACE_REQUIRED.deserialize("test:key")
		);
		Assert.assertThrows(
				InvalidDataException.class,
				() -> NamespacedKeySerializers.NAMESPACE_REQUIRED.deserialize("key")
		);
	}

	@Test
	public void testWithDefaultNamespace() throws InvalidDataException {
		DataSerializer<NamespacedKey> serializer = NamespacedKeySerializers.withDefaultNamespace(
				"test"
		);
		Assert.assertEquals(new NamespacedKey("test", "key"), serializer.deserialize("key"));
		Assert.assertEquals(new NamespacedKey("other", "key"), serializer.deserialize("other:key"));
		Assert.assertEquals("test:key", serializer.serialize(new NamespacedKey("test", "key")));
		Assert.assertThrows(
				InvalidDataException.class,
				() -> serializer.deserialize("Invalid Key")
		);
	}
}
