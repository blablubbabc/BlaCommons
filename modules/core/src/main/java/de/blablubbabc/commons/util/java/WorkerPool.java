package de.blablubbabc.commons.util.java;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A pool of helper workers that assist callers with processing lists of items in parallel.
 * <p>
 * The calling thread processes the items itself and is assisted by a limited number of helper
 * workers (see {@link #process(List, Processor)}). The helper workers are shared across concurrent
 * callers: They process the remaining items of all callers, oldest first, until no items remain.
 * <p>
 * Since each calling thread processes items as well, the number of threads that process items at
 * the same time can exceed the number of helper workers.
 */
public final class WorkerPool {

	/**
	 * Processes a single item.
	 * 
	 * @param <T>
	 *            the item type
	 * @param <R>
	 *            the result type
	 */
	@FunctionalInterface
	public interface Processor<T, R> {

		/**
		 * Processes the given item.
		 * 
		 * @param item
		 *            the item
		 * @return the result
		 * @throws Exception
		 *             if the processing fails
		 */
		public R process(T item) throws Exception;
	}

	// The items of a call:
	private static final class Batch<T, R> {

		private final List<? extends T> items;
		private final Processor<T, R> processor;
		private final List<CompletableFuture<R>> results;
		private final AtomicInteger nextIndex = new AtomicInteger();

		Batch(List<? extends T> items, Processor<T, R> processor) {
			this.items = items;
			this.processor = processor;
			this.results = new ArrayList<>(items.size());
			for (int i = 0; i < items.size(); i++) {
				results.add(new CompletableFuture<>());
			}
		}

		// Returns false if no items remain:
		boolean processNext() {
			var index = nextIndex.getAndIncrement();
			if (index >= items.size()) {
				return false;
			}

			var result = results.get(index);
			try {
				result.complete(processor.process(items.get(index)));
			} catch (Throwable e) {
				result.completeExceptionally(e);
			}

			return true;
		}
	}

	private final Executor helperExecutor;
	private final int maxHelpers;
	private final Semaphore helperPermits;
	// The batches that might have remaining items, oldest first:
	private final Queue<Batch<?, ?>> batches = new ConcurrentLinkedQueue<>();
	private final Runnable helper = this::runHelper;

	/**
	 * Creates a new {@link WorkerPool}.
	 * 
	 * @param helperExecutor
	 *            the executor that runs the helper workers: May throw a
	 *            {@link RejectedExecutionException} if it cannot run a helper worker
	 * @param maxHelpers
	 *            the maximum number of helper workers that run at the same time, or {@code 0} to
	 *            process all items on the calling threads
	 */
	public WorkerPool(Executor helperExecutor, int maxHelpers) {
		Validate.notNull(helperExecutor, "helperExecutor is null");
		Validate.isTrue(maxHelpers >= 0, "maxHelpers cannot be negative");
		this.helperExecutor = helperExecutor;
		this.maxHelpers = maxHelpers;
		this.helperPermits = new Semaphore(maxHelpers);
	}

	/**
	 * Gets the maximum number of helper workers that run at the same time.
	 * 
	 * @return the maximum number of helper workers
	 */
	public int getMaxHelpers() {
		return maxHelpers;
	}

	/**
	 * Processes the given items in parallel and returns once each item has either been processed or
	 * is being processed by a helper worker.
	 * 
	 * @param <T>
	 *            the item type
	 * @param <R>
	 *            the result type
	 * @param items
	 *            the items
	 * @param processor
	 *            the item processor, must be thread-safe
	 * @return the result futures, in the order of the items: Complete exceptionally if the
	 *         processing of their item fails
	 */
	public <T, R> List<CompletableFuture<R>> process(
			List<? extends T> items,
			Processor<T, R> processor
	) {
		Validate.notNull(items, "items is null");
		Validate.notNull(processor, "processor is null");

		var batch = new Batch<T, R>(items, processor);
		// The calling thread processes at least a single item itself:
		var helpersNeeded = Math.min(maxHelpers, items.size() - 1);
		if (helpersNeeded > 0) {
			batches.add(batch);
			this.startHelpers(helpersNeeded);
		}

		while (batch.processNext()) {
		}

		batches.remove(batch);
		return batch.results;
	}

	private void startHelpers(int count) {
		for (int i = 0; i < count; i++) {
			// The permits are shared across concurrent callers. The already running helper workers
			// pick up the items as well.
			if (!helperPermits.tryAcquire()) {
				return;
			}

			try {
				helperExecutor.execute(helper);
			} catch (RejectedExecutionException e) {
				// No further helper workers can be started: The calling threads have to process the
				// remaining items themselves.
				helperPermits.release();
				return;
			}
		}
	}

	private void runHelper() {
		do {
			try {
				Batch<?, ?> batch;
				while ((batch = batches.peek()) != null) {
					if (!batch.processNext()) {
						batches.remove(batch);
					}
				}
			} finally {
				helperPermits.release();
			}
			// Handle race condition: Check the queue again for new work, because a caller might
			// have added a batch after the queue was found empty, but found no free permit.
		} while (!batches.isEmpty() && helperPermits.tryAcquire());
	}
}
