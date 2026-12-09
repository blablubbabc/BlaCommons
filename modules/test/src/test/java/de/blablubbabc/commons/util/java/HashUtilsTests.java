package de.blablubbabc.commons.util.java;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class HashUtilsTests {

	// SHA-1 of "abc":
	private static final String ABC_SHA1 = "a9993e364706816aba3e25717850c26c9cd0d89d";

	@Rule
	public final TemporaryFolder temporaryFolder = new TemporaryFolder();

	@Test
	public void testGetSha1HashHex() throws IOException {
		var file = temporaryFolder.newFile("file.txt").toPath();
		Files.writeString(file, "abc", StandardCharsets.UTF_8);
		Assert.assertEquals(ABC_SHA1, HashUtils.getSha1HashHex(file));
		Assert.assertEquals(ABC_SHA1, HashUtils.tryGetSha1HashHex(file));
		Assert.assertTrue(HashUtils.isSha1HashHex(ABC_SHA1));
	}

	@Test
	public void testMissingFile() throws IOException {
		var file = temporaryFolder.getRoot().toPath().resolve("missing.txt");
		Assert.assertNull(HashUtils.tryGetSha1HashHex(file));
		Assert.assertThrows(IOException.class, () -> HashUtils.getSha1HashHex(file));
	}
}
