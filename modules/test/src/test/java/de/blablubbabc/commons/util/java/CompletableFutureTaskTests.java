package de.blablubbabc.commons.util.java;

import java.util.concurrent.CompletionException;

import org.junit.Assert;
import org.junit.Test;

public class CompletableFutureTaskTests {

	@Test
	public void testCompletesWithTheResult() {
		var task = new CompletableFutureTask<>(() -> "result");
		Assert.assertFalse(task.getCompletableFuture().isDone());

		task.run();
		Assert.assertEquals("result", task.getCompletableFuture().join());
	}

	@Test
	public void testCompletesWithTheGivenResultOfTheRunnable() {
		var ran = new boolean[1];
		var task = new CompletableFutureTask<>(() -> ran[0] = true, "result");
		task.run();
		Assert.assertTrue(ran[0]);
		Assert.assertEquals("result", task.getCompletableFuture().join());
	}

	@Test
	public void testCompletesExceptionallyIfTheTaskFails() {
		var exception = new IllegalStateException("failed");
		var task = new CompletableFutureTask<String>(() -> {
			throw exception;
		});
		task.run();

		var completableFuture = task.getCompletableFuture();
		Assert.assertTrue(completableFuture.isCompletedExceptionally());
		Assert.assertFalse(completableFuture.isCancelled());
		try {
			completableFuture.join();
			Assert.fail("Expected a CompletionException");
		} catch (CompletionException e) {
			Assert.assertSame(exception, e.getCause());
		}
	}

	@Test
	public void testCancellationCancelsTheCompletableFuture() {
		var ran = new boolean[1];
		var task = new CompletableFutureTask<>(() -> ran[0] = true, "result");
		task.cancel(false);
		Assert.assertTrue(task.getCompletableFuture().isCancelled());

		// A cancelled task is not run:
		task.run();
		Assert.assertFalse(ran[0]);
	}
}
