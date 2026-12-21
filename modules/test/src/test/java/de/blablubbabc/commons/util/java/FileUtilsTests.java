package de.blablubbabc.commons.util.java;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class FileUtilsTests {

	private static final Path DIRECTORY = Path.of("base");

	@Rule
	public final TemporaryFolder temporaryFolder = new TemporaryFolder();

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

	@Test
	public void testTryDeleteIfExists() throws IOException {
		var file = temporaryFolder.newFile("file.txt").toPath();
		Assert.assertTrue(FileUtils.tryDeleteIfExists(file));
		Assert.assertFalse(Files.exists(file));
		Assert.assertFalse(FileUtils.tryDeleteIfExists(file));
	}

	@Test
	public void testTryDeleteEmptyDirectory() throws IOException {
		var directory = temporaryFolder.newFolder("directory").toPath();
		var file = Files.createFile(directory.resolve("file.txt"));

		// Not empty:
		Assert.assertFalse(FileUtils.tryDeleteEmptyDirectory(directory));
		Assert.assertTrue(Files.exists(file));

		// Not a directory:
		Assert.assertFalse(FileUtils.tryDeleteEmptyDirectory(file));
		Assert.assertTrue(Files.exists(file));

		Files.delete(file);
		Assert.assertTrue(FileUtils.tryDeleteEmptyDirectory(directory));
		Assert.assertFalse(Files.exists(directory));

		// Does not exist:
		Assert.assertFalse(FileUtils.tryDeleteEmptyDirectory(directory));
	}

	@Test
	public void testDateTimeFormatter() {
		var dateTime = LocalDateTime.of(2026, 12, 9, 13, 5, 7);
		Assert.assertEquals("2026-12-09_13-05-07", dateTime.format(FileUtils.DATE_TIME_FORMATTER));
	}

	@Test
	public void testGetRelativePathToWorkingDirectory() {
		Path workingDirectory = Path.of("").toAbsolutePath();
		Assert.assertEquals(
				"plugins/MyPlugin/config.yml",
				FileUtils.getRelativePath(Path.of("plugins", "MyPlugin", "config.yml"))
		);
		Assert.assertEquals(
				"plugins/config.yml",
				FileUtils.getRelativePath(workingDirectory.resolve("plugins/../plugins/config.yml"))
		);
		Assert.assertEquals("", FileUtils.getRelativePath(workingDirectory));

		Path parentDirectory = workingDirectory.getParent();
		Assert.assertNotNull(parentDirectory);
		Assert.assertEquals(
				parentDirectory.toString().replace(File.separatorChar, '/'),
				FileUtils.getRelativePath(parentDirectory)
		);
	}
}
