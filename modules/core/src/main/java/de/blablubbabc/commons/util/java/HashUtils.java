package de.blablubbabc.commons.util.java;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.regex.Pattern;

import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.logging.Log;

/**
 * Hashing utilities.
 */
public final class HashUtils {

	// 20 bytes SHA-1 hash -> Always 40 hex digits:
	private static final Pattern SHA1_HASH_HEX = Pattern.compile("[0-9a-fA-F]{40}");

	/**
	 * Gets the SHA-1 hash of the specified file as a hexadecimal formatted string.
	 * <p>
	 * Logs a warning if the file exists but the hash cannot be determined.
	 * 
	 * @param file
	 *            the file to hash
	 * @return the SHA-1 hash of the file content, or <code>null</code> if the hash cannot be
	 *         determined, e.g. if the file does not exist or cannot be read
	 */
	public static @Nullable String getSha1HashHex(Path file) {
		try {
			if (!Files.isRegularFile(file)) {
				return null; // No warning logged
			}

			var digest = MessageDigest.getInstance("SHA-1");
			// Streamed to avoid loading large files into memory:
			try (var input = new DigestInputStream(Files.newInputStream(file), digest)) {
				input.transferTo(OutputStream.nullOutputStream());
			}

			return HexFormat.of().formatHex(digest.digest());
		} catch (IOException | NoSuchAlgorithmException e) {
			Log.warning("Failed to hash file: " + file, e);
			return null;
		}
	}

	/**
	 * Checks if the given text is a SHA-1 hash in hexadecimal notation, e.g. as returned by
	 * {@link #getSha1HashHex(Path)}, accepting both lower and upper case hexadecimal digits.
	 * 
	 * @param text
	 *            the text, not <code>null</code>
	 * @return <code>true</code> if the text is a SHA-1 hash
	 */
	public static boolean isSha1HashHex(String text) {
		Validate.notNull(text, "text is null");
		return SHA1_HASH_HEX.matcher(text).matches();
	}

	private HashUtils() {
	}
}
