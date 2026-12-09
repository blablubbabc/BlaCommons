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
	 * 
	 * @param file
	 *            the file to hash, not <code>null</code>
	 * @return the SHA-1 hash of the file content
	 * @throws IOException
	 *             if the file cannot be read, e.g. because it does not exist
	 */
	public static String getSha1HashHex(Path file) throws IOException {
		Validate.notNull(file, "file is null");
		MessageDigest digest;
		try {
			digest = MessageDigest.getInstance("SHA-1");
		} catch (NoSuchAlgorithmException e) {
			// Every Java platform is expected to support SHA-1:
			throw new IllegalStateException("SHA-1 is not supported!", e);
		}

		// Streamed to avoid loading large files into memory:
		try (var input = new DigestInputStream(Files.newInputStream(file), digest)) {
			input.transferTo(OutputStream.nullOutputStream());
		}

		return HexFormat.of().formatHex(digest.digest());
	}

	/**
	 * Gets the SHA-1 hash of the specified file as a hexadecimal formatted string, and logs a
	 * warning via {@link Log} if the file exists but cannot be read.
	 * <p>
	 * Unlike {@link #getSha1HashHex(Path)}, this does not throw an exception if the hash cannot be
	 * determined.
	 * 
	 * @param file
	 *            the file to hash, not <code>null</code>
	 * @return the SHA-1 hash of the file content, or <code>null</code> if the hash cannot be
	 *         determined, e.g. if the file does not exist or cannot be read
	 */
	public static @Nullable String tryGetSha1HashHex(Path file) {
		Validate.notNull(file, "file is null");
		if (!Files.isRegularFile(file)) {
			return null; // No warning logged
		}

		try {
			return getSha1HashHex(file);
		} catch (IOException e) {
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
