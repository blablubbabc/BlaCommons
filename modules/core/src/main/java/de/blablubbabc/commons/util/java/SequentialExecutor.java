package de.blablubbabc.commons.util.java;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

import de.blablubbabc.commons.logging.Log;

/**
 * Executes tasks one after another, in the order in which they were submitted, inside the given
 * executor.
 * <p>
 * Tasks can be submitted from any thread.
 * <p>
 * The tasks are run by a worker loop that is submitted to the given executor: It runs the queued
 * tasks one after another and logs any exceptions thrown by them. If the given executor rejects the
 * worker task, the queued tasks are dropped and the rejection is forwarded.
 * <p>
 * Once {@link #shutdown() shut down}, new tasks are rejected, and the tasks that have not yet been
 * started are dropped.
 */
public final class SequentialExecutor implements Executor {

	private final Queue<Runnable> queue = new ArrayDeque<>();
	private final Object lock = new Object();

	private final Executor executor;

	// Whether a worker has been submitted to the executor and has not completed yet:
	private boolean running = false;
	private boolean shutdown = false;

	/**
	 * Creates a new {@link SequentialExecutor}.
	 * 
	 * @param executor
	 *            the executor that runs the worker, not <code>null</code>
	 */
	public SequentialExecutor(Executor executor) {
		Validate.notNull(executor, "executor is null");
		this.executor = executor;
	}

	/**
	 * Submits the given task.
	 * 
	 * @param task
	 *            the task, not <code>null</code>
	 * @throws RejectedExecutionException
	 *             if this executor has been shut down, or if the underlying executor rejects the
	 *             worker task
	 */
	@Override
	public void execute(Runnable task) {
		Validate.notNull(task, "task is null");
		synchronized (lock) {
			if (shutdown) {
				throw new RejectedExecutionException("The executor has been shut down!");
			}

			queue.add(task);
			if (running) {
				return;
			}

			running = true;
		}

		this.startWorker();
	}

	private void startWorker() {
		try {
			executor.execute(this::work);
		} catch (RejectedExecutionException e) {
			// The queued tasks cannot be run:
			synchronized (lock) {
				queue.clear();
				running = false;
			}

			throw e;
		}
	}

	// Runs the queued tasks one after another:
	private void work() {
		while (true) {
			Runnable task;
			synchronized (lock) {
				// Also empty once this executor has been shut down (no need to check for a shutdown
				// flag here):
				task = queue.poll();
				if (task == null) {
					running = false;
					return;
				}
			}

			try {
				task.run();
			} catch (Throwable e) {
				// Log but continue with the remaining tasks:
				Log.severe("A task failed!", e);
			}
		}
	}

	/**
	 * Shuts down this executor: New tasks are rejected, and the tasks that have not yet been
	 * started are dropped without being run.
	 * <p>
	 * The task that is currently running is not affected.
	 */
	public void shutdown() {
		synchronized (lock) {
			shutdown = true;
			queue.clear();
		}
	}
}
