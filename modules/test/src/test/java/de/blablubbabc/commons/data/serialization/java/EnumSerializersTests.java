package de.blablubbabc.commons.data.serialization.java;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;

public class EnumSerializersTests {

	private enum TestEnum {
		FIRST_VALUE,
		SECOND_VALUE
	}

	@Test
	public void testStrictLowerCase() throws InvalidDataException {
		DataSerializer<TestEnum> serializer = EnumSerializers.strictLowerCase(TestEnum.class);
		Assert.assertEquals("first_value", serializer.serialize(TestEnum.FIRST_VALUE));
		Assert.assertEquals(TestEnum.SECOND_VALUE, serializer.deserialize("second_value"));

		@NonNull Object[] invalidData = {
				"SECOND_VALUE",
				"Second_Value",
				"second-value",
				"third",
				1
		};
		for (Object data : invalidData) {
			Assert.assertThrows(
					String.valueOf(data),
					InvalidDataException.class,
					() -> serializer.deserialize(data)
			);
		}
	}

	@Test
	public void testLenientLowerCase() throws InvalidDataException {
		DataSerializer<TestEnum> serializer = EnumSerializers.lenientLowerCase(TestEnum.class);
		Assert.assertEquals("first_value", serializer.serialize(TestEnum.FIRST_VALUE));
		Assert.assertEquals(TestEnum.SECOND_VALUE, serializer.deserialize("second_value"));
		Assert.assertEquals(TestEnum.SECOND_VALUE, serializer.deserialize("SECOND_VALUE"));
		Assert.assertEquals(TestEnum.SECOND_VALUE, serializer.deserialize("Second Value"));
		Assert.assertThrows(InvalidDataException.class, () -> serializer.deserialize("third"));
	}
}
