package com.scheduler;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A simple Rate Limiter implementation using the Token Bucket algorithm.
 * It strictly limits the number of actions (tokens) allowed per second.
 */
public class RateLimiter {
    private final long capacity;
    private final long refillRatePerSecond;
    private final AtomicLong tokens;
    private final Object lock = new Object();
    private long lastRefillTimestamp;

    public RateLimiter(long tasksPerSecond) {
        this.capacity = tasksPerSecond;
        this.refillRatePerSecond = tasksPerSecond;
        this.tokens = new AtomicLong(tasksPerSecond);
        this.lastRefillTimestamp = System.nanoTime();
    }

    /**
     * Tries to acquire a token. If none are available, it blocks until one becomes
     * available.
     */
    public void acquire() throws InterruptedException {
        synchronized (lock) {
            while (true) {
                refill();
                if (tokens.get() > 0) {
                    tokens.decrementAndGet();
                    return;
                } else {
                    // Calculate wait time until next token
                    // We need 1 token. We add tokens at rate 'refillRatePerSecond' tokens/sec.
                    // Time to wait = 1 / refillRatePerSecond (in seconds)
                    // Converted to nanos: 1_000_000_000 / refillRatePerSecond
                    long waitNanos = 1_000_000_000L / refillRatePerSecond;
                    // Wait slightly longer to be safe or just wait generic small amount
                    // Better approach: wait the calculated time.
                    long waitMillis = waitNanos / 1_000_000;
                    int waitNanosPart = (int) (waitNanos % 1_000_000);

                    if (waitMillis == 0 && waitNanosPart == 0)
                        waitMillis = 1; // Prevent strict 0 wait if rate is super high

                    lock.wait(waitMillis, waitNanosPart);
                }
            }
        }
    }

    private void refill() {
        long now = System.nanoTime();
        long duration = now - lastRefillTimestamp;
        long tokensToAdd = (duration * refillRatePerSecond) / 1_000_000_000L;

        if (tokensToAdd > 0) {
            long newTokens = Math.min(capacity, tokens.get() + tokensToAdd);
            tokens.set(newTokens);
            lastRefillTimestamp = now;
        }
    }
}
