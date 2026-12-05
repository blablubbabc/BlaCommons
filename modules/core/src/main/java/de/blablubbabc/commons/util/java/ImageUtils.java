package de.blablubbabc.commons.util.java;

import java.awt.image.BufferedImage;

public final class ImageUtils {

	/**
	 * Gets the given image as an image that can store arbitrary ARGB colors.
	 * <p>
	 * Returns the given image itself if is of type {@link BufferedImage#TYPE_INT_ARGB} or
	 * {@link BufferedImage#TYPE_4BYTE_ABGR}. Otherwise, e.g. for indexed images, returns a copy of
	 * type {@link BufferedImage#TYPE_INT_ARGB}.
	 * 
	 * @param image
	 *            the image, not <code>null</code>
	 * @return the given image, or an ARGB copy of it
	 */
	public static BufferedImage toArgbImage(BufferedImage image) {
		Validate.notNull(image, "image is null");
		var type = image.getType();
		if (type == BufferedImage.TYPE_INT_ARGB || type == BufferedImage.TYPE_4BYTE_ABGR) {
			return image;
		}

		var width = image.getWidth();
		var argbImage = new BufferedImage(width, image.getHeight(), BufferedImage.TYPE_INT_ARGB);
		var row = new int[width];
		for (int y = 0; y < image.getHeight(); y++) {
			image.getRGB(0, y, width, 1, row, 0, width);
			argbImage.setRGB(0, y, width, 1, row, 0, width);
		}

		return argbImage;
	}

	private ImageUtils() {
	}
}
