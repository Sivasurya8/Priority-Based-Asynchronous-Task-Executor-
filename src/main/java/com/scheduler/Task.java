package com.scheduler;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Represents a unit of work with an associated priority.
 * Implements Comparable to allow sorting in a PriorityBlockingQueue.
 */
public abstract class Task implements Runnable, Comparable<Task> {
    private static final AtomicLong sequenceGenerator = new AtomicLong(0);

    private final Priority priority;
    private final String name;
    private final long sequenceNumber; // To ensure FIFO for same-priority tasks

    public Task(String name, Priority priority) {
        this.name = name;
        this.priority = priority;
        this.sequenceNumber = sequenceGenerator.getAndIncrement();
    }

    public Priority getPriority() {
        return priority;
    }

    public String getName() {
        return name;
    }

    @Override
    public int compareTo(Task other) {
        // Lower ID value in Priority enum means higher importance (HIGH=1, LOW=3).
        int priorityDiff = Integer.compare(this.priority.getValue(), other.priority.getValue());

        if (priorityDiff != 0) {
            return priorityDiff;
        }

        // If priorities are equal, use sequence number to preserve insertion order
        // (FIFO)
        return Long.compare(this.sequenceNumber, other.sequenceNumber);
    }

    @Override
    public abstract void run(); // Subclasses must implement the actual work logic
}
