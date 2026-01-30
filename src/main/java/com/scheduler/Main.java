package com.scheduler;

import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        // Setup Executor: 2 Worker Threads, Limit 5 tasks/second
        System.out.println("Starting Priority Task Executor... (Limit: 5 tasks/sec, 2 Threads)");
        PriorityTaskExecutor executor = new PriorityTaskExecutor(2, 2, 5);

        // Define a simple task implementations
        class DemoTask extends Task {
            public DemoTask(String name, Priority priority) {
                super(name, priority);
            }

            @Override
            public void run() {
                try {
                    // Simulate work (e.g., Network call)
                    Thread.sleep(100);
                    System.out.println("Executed: [" + getPriority() + "] " + getName() + " on "
                            + Thread.currentThread().getName() + " at " + System.currentTimeMillis());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        // Submit Tasks mixed up
        // We expect HIGHs to finish first, then MEDIUMs, then LOWs.
        // Rate limit should space them out.

        System.out.println("Submitting Low Priority Tasks...");
        for (int i = 1; i <= 5; i++) {
            executor.submit(new DemoTask("LowTask-" + i, Priority.LOW));
        }

        System.out.println("Submitting High Priority Tasks...");
        for (int i = 1; i <= 5; i++) {
            executor.submit(new DemoTask("HighTask-" + i, Priority.HIGH));
        }

        System.out.println("Submitting Medium Priority Tasks...");
        for (int i = 1; i <= 5; i++) {
            executor.submit(new DemoTask("MediumTask-" + i, Priority.MEDIUM));
        }

        // Wait to see results
        System.out.println("All tasks submitted. Waiting for completion...");
        executor.shutdown();
        boolean terminated = executor.awaitTermination(10, TimeUnit.SECONDS);
        if (terminated) {
            System.out.println("All tasks finished.");
        } else {
            System.out.println("Timed out waiting for tasks.");
        }
    }
}
