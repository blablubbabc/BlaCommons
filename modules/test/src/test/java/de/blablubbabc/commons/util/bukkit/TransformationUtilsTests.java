package de.blablubbabc.commons.util.bukkit;

import org.bukkit.util.Transformation;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.util.java.MathUtils;

public class TransformationUtilsTests {

	private static Transformation createTransformation() {
		return new Transformation(
				new Vector3f(0.5F, -1.0F, 2.0F),
				new Quaternionf().rotationXYZ(0.3F, -0.7F, 1.1F),
				new Vector3f(2.0F, 0.5F, 1.5F),
				new Quaternionf().rotationXYZ(-0.4F, 0.2F, 0.9F)
		);
	}

	private static void assertMatrixEquals(Matrix4f expected, Matrix4f actual) {
		Assert.assertTrue(
				"Expected:\n" + expected + "\nActual:\n" + actual,
				expected.equals(actual, MathUtils.FLOAT_EPSILON)
		);
	}

	@Test
	public void testTranslateAppliesTheTranslationFirst() {
		var transformation = createTransformation();
		var translation = new Vector3f(0.0F, -0.2F, 0.3F);

		var expected = TransformationUtils.toMatrix(transformation)
				.mul(new Matrix4f().translation(translation));
		TransformationUtils.translate(transformation, translation);
		assertMatrixEquals(expected, TransformationUtils.toMatrix(transformation));
	}

	@Test
	public void testScaleLocalAppliesTheScaleLast() {
		var transformation = createTransformation();

		var expected = new Matrix4f().scaling(1.5F)
				.mul(TransformationUtils.toMatrix(transformation));
		TransformationUtils.scaleLocal(transformation, 1.5F);
		assertMatrixEquals(expected, TransformationUtils.toMatrix(transformation));
	}

	@Test
	public void testRotateLocalAppliesTheRotationLast() {
		var transformation = createTransformation();
		var rotation = new Quaternionf().rotationYXZ(0.8F, -0.3F, 0.0F);

		var expected = new Matrix4f().rotation(rotation)
				.mul(TransformationUtils.toMatrix(transformation));
		TransformationUtils.rotateLocal(transformation, rotation);
		assertMatrixEquals(expected, TransformationUtils.toMatrix(transformation));
	}

	@Test
	public void testModifiesAndReturnsTheGivenTransformation() {
		var transformation = createTransformation();
		var original = createTransformation();

		Assert.assertSame(
				transformation,
				TransformationUtils.translate(transformation, new Vector3f(1.0F, 2.0F, 3.0F))
		);
		Assert.assertSame(transformation, TransformationUtils.scaleLocal(transformation, 2.0F));
		Assert.assertSame(
				transformation,
				TransformationUtils.rotateLocal(transformation, new Quaternionf().rotationY(1.0F))
		);
		Assert.assertNotEquals(original, transformation);
	}

	@Test
	public void testGetRotationAppliesTheRollAroundTheViewDirection() {
		var rotation = TransformationUtils.getRotation(30.0F, 20.0F, 90.0F);
		var noRoll = TransformationUtils.getRotation(30.0F, 20.0F);
		var direction = noRoll.transform(new Vector3f(0.0F, 0.0F, 1.0F));
		var rolledDirection = rotation.transform(new Vector3f(0.0F, 0.0F, 1.0F));
		Assert.assertTrue(rolledDirection.equals(direction, MathUtils.FLOAT_EPSILON));

		// Clockwise when looking in the view direction: Left (+X when facing +Z) turns into up.
		var up = noRoll.transform(new Vector3f(0.0F, 1.0F, 0.0F));
		var rolledLeft = rotation.transform(new Vector3f(1.0F, 0.0F, 0.0F));
		Assert.assertTrue(rolledLeft.equals(up, MathUtils.FLOAT_EPSILON));
	}

	@Test
	public void testCopyIsIndependent() {
		var transformation = createTransformation();
		var copy = TransformationUtils.copy(transformation);
		Assert.assertEquals(transformation, copy);

		TransformationUtils.scaleLocal(copy, 2.0F);
		TransformationUtils.rotateLocal(copy, new Quaternionf().rotationY(1.0F));
		Assert.assertEquals(createTransformation(), transformation);
	}
}
