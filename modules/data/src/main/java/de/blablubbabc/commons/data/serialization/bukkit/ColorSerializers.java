package de.blablubbabc.commons.data.serialization.bukkit;

import java.util.HexFormat;

import org.bukkit.Color;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.serialization.DataSerializer;
import de.blablubbabc.commons.data.serialization.InvalidDataException;
import de.blablubbabc.commons.util.java.ConversionUtils;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Default {@link DataSerializer}s for {@link Color} values.
 */
public final class ColorSerializers {

	private static final long MAX_ARGB = 0xFFFFFFFFL;

	private static final HexFormat HEX_FORMAT = HexFormat.of().withUpperCase();

	/**
	 * A {@link DataSerializer} for {@link Color} values.
	 * <p>
	 * Colors are stored as upper case hex strings: {@code #RRGGBB} for opaque colors, and
	 * {@code #AARRGGBB} otherwise.
	 * <p>
	 * During {@link DataSerializer#deserialize(Object) deserialization}, the hex digits are case
	 * insensitive. Colors can also be specified as an ARGB number with the same layout as the
	 * {@code #AARRGGBB} format, e.g. {@code 0xFFFF8800}. Unlike the {@code #RRGGBB} format, numbers
	 * always include the alpha value: {@code 0xFF8800} is a fully transparent color, whereas its
	 * opaque variant is {@code 0xFFFF8800}.
	 * <p>
	 * Data that is already a {@link Color} is returned as is: For example, Bukkit configurations
	 * deserialize colors that were saved in Bukkit's own serialization format to {@link Color}
	 * instances.
	 */
	public static final DataSerializer<Color> DEFAULT = new DataSerializer<Color>() {
		@Override
		public @Nullable Object serialize(Color value) {
			Validate.notNull(value, "value is null");
			if (value.getAlpha() == 0xFF) {
				return "#" + HEX_FORMAT.toHexDigits(value.asRGB(), 6);
			} else {
				return "#" + HEX_FORMAT.toHexDigits(value.asARGB());
			}
		}

		@Override
		public Color deserialize(Object data) throws InvalidDataException {
			Validate.notNull(data, "data is null");
			// Color is ConfigurationSerializable: Depending on how it was serialized, it might
			// already have been deserialized.
			if (data instanceof Color color) {
				return color;
			}

			if (data instanceof String string) {
				return parseHexColor(string);
			}

			if (data instanceof Number) {
				@Nullable Long argb = ConversionUtils.toLongExact(data);
				if (argb == null || argb < 0L || argb > MAX_ARGB) {
					throw new InvalidDataException("Invalid ARGB color number: " + data);
				}

				return Color.fromARGB(argb.intValue());
			}

			throw invalidColorError(data);
		}
	};

	private static Color parseHexColor(String data) throws InvalidDataException {
		int length = data.length();
		if (!data.startsWith("#") || (length != 7 && length != 9)) {
			throw invalidColorError(data);
		}

		String hexDigits = data.substring(1);
		for (int i = 0; i < hexDigits.length(); i++) {
			if (!HexFormat.isHexDigit(hexDigits.charAt(i))) {
				throw invalidColorError(data);
			}
		}

		int value = HexFormat.fromHexDigits(hexDigits);
		if (hexDigits.length() == 6) {
			return Color.fromRGB(value);
		} else {
			return Color.fromARGB(value);
		}
	}

	private static InvalidDataException invalidColorError(Object data) {
		return new InvalidDataException(
				"Expecting a color '#RRGGBB', '#AARRGGBB' or an ARGB number, but got: " + data
		);
	}

	private ColorSerializers() {
	}
}
