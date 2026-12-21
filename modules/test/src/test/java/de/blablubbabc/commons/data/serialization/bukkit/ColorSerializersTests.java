package de.blablubbabc.commons.data.serialization.bukkit;

import org.bukkit.Color;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.util.java.Unsafe;

public class ColorSerializersTests {

	@Test
	public void testSerialize() {
		Assert.assertEquals("#FF8800", ColorSerializers.DEFAULT.serialize(Color.fromRGB(0xFF8800)));
		Assert.assertEquals("#0000FF", ColorSerializers.DEFAULT.serialize(Color.fromRGB(0x0000FF)));
		Assert.assertEquals(
				"#80FF8800",
				ColorSerializers.DEFAULT.serialize(Color.fromARGB(0x80FF8800))
		);
		Assert.assertEquals("#00000000", ColorSerializers.DEFAULT.serialize(Color.fromARGB(0)));
	}

	@Test
	public void testDeserializeHex() throws InvalidDataException {
		Assert.assertEquals(
				Color.fromRGB(0xFF8800),
				ColorSerializers.DEFAULT.deserialize("#ff8800")
		);
		Assert.assertEquals(
				Color.fromARGB(0x80FF8800),
				ColorSerializers.DEFAULT.deserialize("#80Ff8800")
		);
	}

	@Test
	public void testDeserializeNumber() throws InvalidDataException, InvalidConfigurationException {
		Color black = Color.fromARGB(0xFF000000);
		Assert.assertEquals(black, ColorSerializers.DEFAULT.deserialize(0xFF000000L));
		Assert.assertEquals(black, ColorSerializers.DEFAULT.deserialize(4278190080.0D));
		Assert.assertEquals(Color.fromARGB(0), ColorSerializers.DEFAULT.deserialize(0));
		Assert.assertEquals(
				Color.fromARGB(0xFFFFFFFF),
				ColorSerializers.DEFAULT.deserialize(0xFFFFFFFFL)
		);
		Assert.assertEquals(
				Color.fromARGB(0x00FF8800),
				ColorSerializers.DEFAULT.deserialize(0xFF8800)
		);

		// YAML reads hex numbers that exceed the int range as Long:
		YamlConfiguration config = new YamlConfiguration();
		config.loadFromString("color: 0xFF000000");
		Object data = Unsafe.assertNonNull(config.get("color"));
		Assert.assertEquals(4278190080L, data);
		Assert.assertEquals(black, ColorSerializers.DEFAULT.deserialize(data));
	}

	@Test
	public void testDeserializeColor() throws InvalidDataException, InvalidConfigurationException {
		Color color = Color.fromARGB(0x80FF8800);
		Assert.assertSame(color, ColorSerializers.DEFAULT.deserialize(color));

		// Bukkit's own serialization format:
		YamlConfiguration savedConfig = new YamlConfiguration();
		savedConfig.set("color", color);
		YamlConfiguration loadedConfig = new YamlConfiguration();
		loadedConfig.loadFromString(savedConfig.saveToString());
		Object data = loadedConfig.get("color");
		Assert.assertNotNull(data);
		Assert.assertEquals(color, ColorSerializers.DEFAULT.deserialize(data));
	}

	@Test
	public void testDeserializeInvalid() {
		@NonNull Object[] invalidData = {
				"FF8800",
				"#FF88",
				"#FF88000",
				"#+F8800",
				"#GG8800",
				"",
				1.5D,
				0x1FFFFFFFFL,
				-1,
				0xFF000000, // Java int literal: -16777216, unlike YAML, which reads it as a Long
				true
		};
		for (Object data : invalidData) {
			Assert.assertThrows(
					String.valueOf(data),
					InvalidDataException.class,
					() -> ColorSerializers.DEFAULT.deserialize(data)
			);
		}
	}
}
