package de.blablubbabc.commons.util.java;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Assert;
import org.junit.Test;

public class WorkerPoolTests {

	private static <R> List<R> join(List<CompletableFuture<R>> results) {
		var values = new ArrayList<R>();
		results.forEach(result -> values.add(result.join()));
		return values;
	}

	@Test
	public void testResultsInItemOrder() {
		var pool = new WorkerPool(Runnable::run, 0);
		var results = pool.process(List.of(1, 2, 3), item -> item * 10);
		Assert.assertEquals(List.of(10, 20, 30), join(results));
	}

	@Test
	public void testFailedItem() {
		var pool = new WorkerPool(Runnable::run, 0);
		var results = pool.process(List.of(1, 2), item -> {
			if (item == 1) {
				throw new IllegalStateException("failed");
			}
			return item;
		});

		try {
			results.get(0).join();
			Assert.fail("Expected an exception");
		} catch (CompletionException e) {
			Assert.assertTrue(e.getCause() instanceof IllegalStateException);
		}

		Assert.assertEquals(Integer.valueOf(2), results.get(1).join());
	}

	@Test
	public void testRejectedHelpers() {
		var attempts = new AtomicInteger();
		var pool = new WorkerPool(task -> {
			attempts.incrementAndGet();
			throw new RejectedExecutionException();
		}, 1);

		// The permit of the rejected helper worker is released again:
		Assert.assertEquals(List.of(1, 2), join(pool.process(List.of(1, 2), item -> item)));
		Assert.assertEquals(List.of(3, 4), join(pool.process(List.of(3, 4), item -> item)));
		Assert.assertEquals(2, attempts.get());
	}
}
