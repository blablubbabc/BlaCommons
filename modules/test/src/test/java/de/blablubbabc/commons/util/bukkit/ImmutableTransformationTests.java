package de.blablubbabc.commons.util.bukkit;

import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.Assert;
import org.junit.Test;

public class ImmutableTransformationTests {

	private static Transformation createTransformation() {
		return new Transformation(
				new Vector3f(0.5F, -1.0F, 2.0F),
				new Quaternionf().rotationXYZ(0.3F, -0.7F, 1.1F),
				new Vector3f(2.0F, 0.5F, 1.5F),
				new Quaternionf().rotationXYZ(-0.4F, 0.2F, 0.9F)
		);
	}

	@Test
	public void testCopyOfIsIndependentOfTheGivenTransformation() {
		var transformation = createTransformation();
		var immutable = ImmutableTransformation.copyOf(transformation);
		Assert.assertEquals(transformation, immutable.unwrap());

		transformation.getScale().mul(2.0F);
		Assert.assertEquals(createTransformation(), immutable.unwrap());
	}

	@Test
	public void testWrapDoesNotCopy() {
		var transformation = createTransformation();
		var immutable = ImmutableTransformation.wrap(transformation);
		Assert.assertSame(transformation, immutable.unwrap());
	}

	@Test
	public void testOfCopiesTheComponents() {
		var transformation = createTransformation();
		var immutable = ImmutableTransformation.of(
				transformation.getTranslation(),
				transformation.getLeftRotation(),
				transformation.getScale(),
				transformation.getRightRotation()
		);
		Assert.assertEquals(transformation, immutable.unwrap());

		transformation.getTranslation().add(1.0F, 1.0F, 1.0F);
		Assert.assertEquals(createTransformation(), immutable.unwrap());
	}

	@Test
	public void testCopyIsIndependent() {
		var immutable = ImmutableTransformation.copyOf(createTransformation());
		var copy = immutable.copy();
		Assert.assertEquals(createTransformation(), copy);

		TransformationUtils.scaleLocal(copy, 2.0F);
		TransformationUtils.rotateLocal(copy, new Quaternionf().rotationY(1.0F));
		Assert.assertEquals(createTransformation(), immutable.unwrap());
	}

	@Test
	public void testEquality() {
		var first = ImmutableTransformation.copyOf(createTransformation());
		var second = ImmutableTransformation.copyOf(createTransformation());
		Assert.assertEquals(first, second);
		Assert.assertEquals(first.hashCode(), second.hashCode());
		Assert.assertNotEquals(first, ImmutableTransformation.IDENTITY);
	}
}
