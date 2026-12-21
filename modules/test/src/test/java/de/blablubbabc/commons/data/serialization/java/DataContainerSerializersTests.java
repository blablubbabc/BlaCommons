package de.blablubbabc.commons.data.serialization.java;

import java.util.Map;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.data.property.BasicProperty;
import de.blablubbabc.commons.data.property.Property;
import de.blablubbabc.commons.data.serialization.DataAccessor;
import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class DataContainerSerializersTests {

	private static final String SOUND = "minecraft:block.note_block.pling";
	private static final DataSerializer<DataContainer> SHORT_FORM = DataContainerSerializers
			.shortForm("sound");

	@Test
	public void testShortFormDeserialize() throws InvalidDataException {
		DataContainer shortForm = SHORT_FORM.deserialize(SOUND);
		Assert.assertEquals(Map.of("sound", SOUND), shortForm.getValues());

		DataContainer longForm = SHORT_FORM.deserialize(Map.of("sound", SOUND, "volume", 2));
		Assert.assertEquals(Map.of("sound", SOUND, "volume", 2), longForm.getValues());
	}

	@Test
	public void testShortFormSerialize() {
		DataContainer data = DataContainer.create();
		data.set("sound", SOUND);
		Assert.assertEquals(SOUND, SHORT_FORM.serialize(data));

		data.set("volume", 2);
		Assert.assertEquals(Map.of("sound", SOUND, "volume", 2), SHORT_FORM.serialize(data));
	}

	@Test
	public void testShortFormSerializeContainerValue() {
		DataContainer data = DataContainer.create();
		data.createContainer("sound").set("key", "value");
		Assert.assertEquals(Map.of("sound", Map.of("key", "value")), SHORT_FORM.serialize(data));
	}

	@Test
	public void testShortFormSerializeOtherKey() {
		DataContainer data = DataContainer.create();
		data.set("volume", 2);
		Assert.assertEquals(Map.of("volume", 2), SHORT_FORM.serialize(data));
	}

	@Test
	public void testShortFormProperty() throws InvalidDataException {
		Property<String> property = new BasicProperty<String>()
				.name("sound-effect")
				.dataKeyAccessor("sound", StringSerializers.STRICT)
				.build();
		DataSerializer<DataContainer> shortForm = DataContainerSerializers.shortForm(property);
		Assert.assertEquals(Map.of("sound", SOUND), shortForm.deserialize(SOUND).getValues());
	}

	@Test
	public void testShortFormPropertyWithoutDataKey() {
		Property<String> property = new BasicProperty<String>()
				.name("sound")
				.dataAccessor(new DataAccessor<String>() {
					@Override
					public String load(DataContainer dataContainer) {
						return SOUND;
					}

					@Override
					public void save(DataContainer dataContainer, @Nullable String value) {
					}
				})
				.build();
		Assert.assertThrows(
				IllegalArgumentException.class,
				() -> DataContainerSerializers.shortForm(property)
		);
	}
}
