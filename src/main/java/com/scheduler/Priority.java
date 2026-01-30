package com.scheduler;

/**
 * Defines priority levels for tasks.
 * Lower ordinal value typically means higher priority, but we will explicitly
 * define a value for comparison if needed, or rely on logic in Task.compareTo.
 */
public enum Priority {
    HIGH(1),
    MEDIUM(2),
    LOW(3);

    private final int value;

    Priority(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
