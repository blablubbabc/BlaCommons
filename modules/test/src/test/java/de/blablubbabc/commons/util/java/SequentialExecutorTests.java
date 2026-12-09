package de.blablubbabc.commons.util.java;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executor;
import java.util.concurrent.FutureTask;
import java.util.concurrent.RejectedExecutionException;
import java.util.logging.Logger;

import org.junit.Assert;
import org.junit.Test;

import de.blablubbabc.commons.logging.Log;

public class SequentialExecutorTests {

	// Runs the submitted tasks only when requested, and rejects the submission with the given
	// number, starting at 1, or none if 0:
	private static final class ManualExecutor implements Executor {

		private final Queue<Runnable> tasks = new ArrayDeque<>();
		private final int rejectedSubmission;

		private int submissions = 0;

		ManualExecutor() {
			this(0);
		}

		ManualExecutor(int rejectedSubmission) {
			this.rejectedSubmission = rejectedSubmission;
		}

		@Override
		public void execute(Runnable task) {
			submissions++;
			if (submissions == rejectedSubmission) {
				throw new RejectedExecutionException("rejected");
			}

			tasks.add(task);
		}

		void runAll() {
			Runnable task;
			while ((task = tasks.poll()) != null) {
				task.run();
			}
		}
	}

	@Test
	public void testTasksRunInOrder() {
		var manualExecutor = new ManualExecutor();
		var executor = new SequentialExecutor(manualExecutor);
		var order = new ArrayList<Integer>();
		executor.execute(() -> order.add(1));
		executor.execute(() -> order.add(2));
		executor.execute(() -> order.add(3));

		manualExecutor.runAll();
		Assert.assertEquals(List.of(1, 2, 3), order);
	}

	@Test
	public void testTasksDoNotRunConcurrently() {
		var manualExecutor = new ManualExecutor();
		var executor = new SequentialExecutor(manualExecutor);
		executor.execute(() -> {
		});
		executor.execute(() -> {
		});

		// Nothing else is submitted to the executor while the submitted worker has not run yet:
		Assert.assertEquals(1, manualExecutor.tasks.size());
	}

	@Test
	public void testFailedTaskDoesNotStopLaterTasks() {
		var manualExecutor = new ManualExecutor();
		var executor = new SequentialExecutor(manualExecutor);
		var order = new ArrayList<Integer>();
		// The failure is logged:
		Log.setLogger(Logger.getLogger(SequentialExecutorTests.class.getName()));
		executor.execute(() -> {
			throw new IllegalStateException("failed");
		});
		executor.execute(() -> order.add(2));

		// The worker continues with the remaining tasks:
		Unsafe.assertNonNull(manualExecutor.tasks.poll()).run();
		Assert.assertEquals(List.of(2), order);
	}

	@Test
	public void testShutdownDropsPendingTasks() {
		var manualExecutor = new ManualExecutor();
		var executor = new SequentialExecutor(manualExecutor);
		var order = new ArrayList<Integer>();
		executor.execute(() -> order.add(1));
		executor.execute(() -> order.add(2));

		executor.shutdown();
		manualExecutor.runAll();
		Assert.assertEquals(List.of(), order);

		try {
			executor.execute(() -> order.add(3));
			Assert.fail("Expected a RejectedExecutionException");
		} catch (RejectedExecutionException e) {
			// Expected.
		}
	}

	@Test
	public void testShutdownStopsWorkerAfterCurrentTask() {
		var manualExecutor = new ManualExecutor();
		var executor = new SequentialExecutor(manualExecutor);
		var order = new ArrayList<Integer>();
		executor.execute(() -> {
			order.add(1);
			executor.shutdown();
		});
		executor.execute(() -> order.add(2));

		manualExecutor.runAll();
		Assert.assertEquals(List.of(1), order);
	}

	@Test
	public void testRejectedTaskIsReportedToTheCaller() {
		var manualExecutor = new ManualExecutor(1);
		var executor = new SequentialExecutor(manualExecutor);
		var order = new ArrayList<Integer>();
		try {
			executor.execute(() -> order.add(1));
			Assert.fail("Expected a RejectedExecutionException");
		} catch (RejectedExecutionException e) {
			// Expected.
		}

		// The executor is still usable:
		executor.execute(() -> order.add(2));
		manualExecutor.runAll();
		Assert.assertEquals(List.of(2), order);
	}

	@Test
	public void testShutdownCancelsDroppedFutureTasks() {
		var manualExecutor = new ManualExecutor();
		var executor = new SequentialExecutor(manualExecutor);
		var task = new CompletableFutureTask<>(() -> "result");
		executor.execute(task);

		executor.shutdown();
		Assert.assertTrue(task.getCompletableFuture().isCancelled());
	}

	@Test
	public void testRejectionCancelsDroppedFutureTasks() {
		var manualExecutor = new ManualExecutor(1);
		var executor = new SequentialExecutor(manualExecutor);
		var task = new CompletableFutureTask<>(() -> "result");
		Assert.assertThrows(RejectedExecutionException.class, () -> executor.execute(task));
		Assert.assertTrue(task.getCompletableFuture().isCancelled());
	}

	@Test
	public void testFailedCancellationDoesNotStopTheCancellationOfLaterTasks() {
		var manualExecutor = new ManualExecutor();
		var executor = new SequentialExecutor(manualExecutor);
		// The failure is logged:
		Log.setLogger(Logger.getLogger(SequentialExecutorTests.class.getName()));
		executor.execute(new FutureTask<>(() -> "result") {
			@Override
			public boolean cancel(boolean mayInterruptIfRunning) {
				throw new IllegalStateException("failed");
			}
		});
		var task = new CompletableFutureTask<>(() -> "result");
		executor.execute(task);

		executor.shutdown();
		Assert.assertTrue(task.getCompletableFuture().isCancelled());
	}
}
