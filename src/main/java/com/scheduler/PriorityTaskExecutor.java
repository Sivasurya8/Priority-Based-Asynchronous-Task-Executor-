package com.scheduler;

import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * A custom task executor that uses a PriorityBlockingQueue to process
 * high-priority tasks first,
 * and a RateLimiter to prevent system overload.
 */
public class PriorityTaskExecutor {
    private final ThreadPoolExecutor executor;
    private final RateLimiter rateLimiter;
    private final PriorityBlockingQueue<Runnable> queue;

    public PriorityTaskExecutor(int corePoolSize, int maxPoolSize, long tasksPerSecond) {
        this.queue = new PriorityBlockingQueue<>();
        // Note: ThreadPoolExecutor typically draws from the queue as fast as possible.
        // To enforce rate limiting, we need to intercept task execution.
        // We override the beforeExecute method of ThreadPoolExecutor (requires
        // subclassing/anonymous class)
        // OR we can wrap the runnable.
        // Subclassing ThreadPoolExecutor allows us to use beforeExecute cleanly.

        this.rateLimiter = new RateLimiter(tasksPerSecond);

        this.executor = new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                60L, TimeUnit.SECONDS,
                queue) {
            @Override
            protected void beforeExecute(Thread t, Runnable r) {
                // Rate Limiting Logic: Block until token is available
                try {
                    rateLimiter.acquire();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                super.beforeExecute(t, r);
            }
        };
    }

    public void submit(Task task) {
        executor.execute(task);
    }

    public void shutdown() {
        executor.shutdown();
    }

    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        return executor.awaitTermination(timeout, unit);
    }
}
