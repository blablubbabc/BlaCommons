package de.blablubbabc.commons.util.bukkit;

/**
 * Utilities related to Minecraft text rendering.
 * <p>
 * Text displays render a font pixel as {@link #TEXT_DISPLAY_PIXEL} blocks, multiplied with the
 * scale of their transformation. Signs render their text at a fixed size.
 */
public final class TextRendering {

	/**
	 * The size of a font pixel of a text display with a scale of {@code 1}, in blocks.
	 */
	public static final float TEXT_DISPLAY_PIXEL = 1.0F / 40.0F;
	/**
	 * The distance between the lines of a text display, in font pixels.
	 * <p>
	 * The line height of the font ({@code 9}) plus {@code 1}.
	 */
	public static final int TEXT_DISPLAY_LINE_HEIGHT = 10;
	/**
	 * The distance between the lines of the chat with the default chat line spacing, in font
	 * pixels.
	 * <p>
	 * The line height of the font ({@code 9}), multiplied with the client-controlled chat line
	 * spacing setting plus {@code 1}.
	 */
	public static final int CHAT_LINE_HEIGHT = 9;
	/**
	 * The size of a font pixel of a sign, in blocks.
	 * <p>
	 * The text scale of signs ({@code 2/3}) divided by {@code 64}.
	 */
	public static final float SIGN_PIXEL = 1.0F / 96.0F;
	/**
	 * The distance between the lines of a sign, in font pixels.
	 */
	public static final int SIGN_LINE_HEIGHT = 10;
	/**
	 * The size of a font pixel of a hanging sign, in blocks.
	 * <p>
	 * The text scale of hanging signs ({@code 0.9}) divided by {@code 64}.
	 */
	public static final float HANGING_SIGN_PIXEL = 0.9F / 64.0F;
	/**
	 * The distance between the lines of a hanging sign, in font pixels.
	 */
	public static final int HANGING_SIGN_LINE_HEIGHT = 9;

	/**
	 * Converts the given font pixels of a text display into blocks.
	 * 
	 * @param fontPixels
	 *            the font pixels
	 * @param scale
	 *            the scale of the text display
	 * @return the blocks
	 */
	public static float textDisplayToBlocks(float fontPixels, float scale) {
		return fontPixels * TEXT_DISPLAY_PIXEL * scale;
	}

	/**
	 * Converts the given blocks into font pixels of a text display.
	 * 
	 * @param blocks
	 *            the blocks
	 * @param scale
	 *            the scale of the text display, not {@code 0}
	 * @return the font pixels
	 */
	public static float blocksToTextDisplay(float blocks, float scale) {
		return blocks / (TEXT_DISPLAY_PIXEL * scale);
	}

	/**
	 * Converts the given font pixels of a sign into blocks.
	 * 
	 * @param fontPixels
	 *            the font pixels
	 * @return the blocks
	 */
	public static float signToBlocks(float fontPixels) {
		return fontPixels * SIGN_PIXEL;
	}

	/**
	 * Converts the given blocks into font pixels of a sign.
	 * 
	 * @param blocks
	 *            the blocks
	 * @return the font pixels
	 */
	public static float blocksToSign(float blocks) {
		return blocks / SIGN_PIXEL;
	}

	/**
	 * Converts the given font pixels of a hanging sign into blocks.
	 * 
	 * @param fontPixels
	 *            the font pixels
	 * @return the blocks
	 */
	public static float hangingSignToBlocks(float fontPixels) {
		return fontPixels * HANGING_SIGN_PIXEL;
	}

	/**
	 * Converts the given blocks into font pixels of a hanging sign.
	 * 
	 * @param blocks
	 *            the blocks
	 * @return the font pixels
	 */
	public static float blocksToHangingSign(float blocks) {
		return blocks / HANGING_SIGN_PIXEL;
	}

	private TextRendering() {
	}
}
