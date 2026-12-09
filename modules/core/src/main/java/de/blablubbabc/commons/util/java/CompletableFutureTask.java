package de.blablubbabc.commons.util.java;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.FutureTask;

/**
 * A {@link FutureTask} that also provides its outcome as a {@link CompletableFuture}.
 * <p>
 * Once this task completes, fails or is cancelled, its {@link #getCompletableFuture() completable
 * future} is completed accordingly: With the result, exceptionally with the thrown exception, or
 * cancelled.
 * <p>
 * This allows the task to be submitted to any {@link Executor}, while dependent code uses the
 * completable future. Unlike for {@link CompletableFuture#supplyAsync} and
 * {@link CompletableFuture#runAsync}, cancelling the submitted task also cancels the completable
 * future.
 * <p>
 * Dependent stages that are not asynchronous are run by the thread that completes the task, i.e.
 * the thread that runs or cancels it.
 * <p>
 * Completing or cancelling the completable future does not affect the task.
 * 
 * @param <T>
 *            the result type
 */
public final class CompletableFutureTask<T> extends FutureTask<T> {

	private final CompletableFuture<T> completableFuture = new CompletableFuture<>();

	/**
	 * Creates a new {@link CompletableFutureTask} that runs the given callable.
	 * 
	 * @param callable
	 *            the callable, not <code>null</code>
	 */
	public CompletableFutureTask(Callable<T> callable) {
		super(callable);
	}

	/**
	 * Creates a new {@link CompletableFutureTask} that runs the given runnable and then completes
	 * with the given result.
	 * 
	 * @param runnable
	 *            the runnable, not <code>null</code>
	 * @param result
	 *            the result
	 */
	public CompletableFutureTask(Runnable runnable, T result) {
		super(runnable, result);
	}

	/**
	 * Gets the {@link CompletableFuture} that completes with the outcome of this task.
	 * 
	 * @return the completable future
	 */
	public CompletableFuture<T> getCompletableFuture() {
		return completableFuture;
	}

	@Override
	protected void done() {
		switch (this.state()) {
		case SUCCESS -> completableFuture.complete(this.resultNow());
		case FAILED -> completableFuture.completeExceptionally(this.exceptionNow());
		case CANCELLED -> completableFuture.cancel(false);
		// Not reachable: Only invoked once the task is done.
		case RUNNING -> throw new IllegalStateException("The task is not done!");
		}
	}
}
