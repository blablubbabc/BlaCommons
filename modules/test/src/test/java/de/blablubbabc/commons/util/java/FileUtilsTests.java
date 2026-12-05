package de.blablubbabc.commons.util.java;

import java.nio.file.Path;

import org.junit.Assert;
import org.junit.Test;

public class FileUtilsTests {

	private static final Path DIRECTORY = Path.of("base");

	@Test
	public void testGetRelativePath() {
		Assert.assertEquals(
				"file.txt",
				FileUtils.getRelativePath(DIRECTORY, DIRECTORY.resolve("file.txt"))
		);
		Assert.assertEquals(
				"a/b/file.txt",
				FileUtils.getRelativePath(DIRECTORY, DIRECTORY.resolve("a/b/file.txt"))
		);
		Assert.assertEquals("", FileUtils.getRelativePath(DIRECTORY, DIRECTORY));
	}

	@Test
	public void testGetRelativeDirectoryPath() {
		Assert.assertEquals(
				"",
				FileUtils.getRelativeDirectoryPath(DIRECTORY, DIRECTORY.resolve("file.txt"))
		);
		Assert.assertEquals(
				"a/",
				FileUtils.getRelativeDirectoryPath(DIRECTORY, DIRECTORY.resolve("a/file.txt"))
		);
		Assert.assertEquals(
				"a/b/",
				FileUtils.getRelativeDirectoryPath(DIRECTORY, DIRECTORY.resolve("a/b/file.txt"))
		);
	}

	@Test
	public void testGetRelativeDirectoryPathWithoutParent() {
		Assert.assertEquals(
				"",
				FileUtils.getRelativeDirectoryPath(Path.of(""), Path.of("file.txt"))
		);
	}
}
