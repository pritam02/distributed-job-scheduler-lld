package com.distributedscheduler;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class WorkerNode {
    private final String id;
    private final double failureProbability;
    private final ExecutorService executor;
    private final AtomicBoolean busy = new AtomicBoolean(false);
    private final AtomicBoolean active = new AtomicBoolean(true);
    private final Random random = new Random();

    public WorkerNode(String id, double failureProbability) {
        this.id = id;
        this.failureProbability = Math.max(0.0, Math.min(1.0, failureProbability));
        this.executor = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable);
            thread.setName("worker-" + id + "-thread");
            return thread;
        });
    }

    public String getId() {
        return id;
    }

    public boolean isAvailable() {
        return active.get() && !busy.get();
    }

    public boolean isActive() {
        return active.get();
    }

    public boolean assign(Job job, Consumer<Job> completionCallback) {
        if (!active.get() || !busy.compareAndSet(false, true)) {
            return false;
        }

        executor.submit(() -> {
            try {
                System.out.printf("[Worker %s] Starting job %s (%s)%n", id, job.getId(), job.getDescription());
                long workDuration = 1000 + random.nextInt(2000);
                TimeUnit.MILLISECONDS.sleep(workDuration);

                if (random.nextDouble() < failureProbability) {
                    System.out.printf("[Worker %s] Job %s failed during execution.%n", id, job.getId());
                    job.setStatus(JobStatus.FAILED);
                } else {
                    System.out.printf("[Worker %s] Job %s completed successfully.%n", id, job.getId());
                    job.setStatus(JobStatus.COMPLETED);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.printf("[Worker %s] Job %s was interrupted.%n", id, job.getId());
                job.setStatus(JobStatus.FAILED);
            } finally {
                busy.set(false);
                completionCallback.accept(job);
            }
        });

        return true;
    }

    public void shutdown() {
        active.set(false);
        executor.shutdownNow();
    }
}
