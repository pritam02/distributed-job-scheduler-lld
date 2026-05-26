package com.distributedscheduler;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class JobScheduler {
    private final Map<String, WorkerNode> workers = new ConcurrentHashMap<>();
    private final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private final JobQueue jobQueue = new JobQueue();
    private final ScheduledExecutorService healthChecker = Executors.newSingleThreadScheduledExecutor();
    private final Object dispatchLock = new Object();
    private volatile boolean running = false;

    public void start() {
        if (running) {
            return;
        }
        running = true;
        healthChecker.scheduleAtFixedRate(this::healthCheck, 1, 3, TimeUnit.SECONDS);
        System.out.println("[Scheduler] Started.");
    }

    public void stop() {
        running = false;
        healthChecker.shutdownNow();
        workers.values().forEach(WorkerNode::shutdown);
        System.out.println("[Scheduler] Stopped.");
    }

    public void registerWorker(WorkerNode worker) {
        workers.put(worker.getId(), worker);
        System.out.printf("[Scheduler] Registered worker %s.%n", worker.getId());
        dispatchJobs();
    }

    public void unregisterWorker(String workerId) {
        WorkerNode worker = workers.remove(workerId);
        if (worker != null) {
            worker.shutdown();
            System.out.printf("[Scheduler] Unregistered worker %s.%n", workerId);
        }
    }

    public void submitJob(Job job) {
        jobs.put(job.getId(), job);
        jobQueue.enqueue(job);
        System.out.printf("[Scheduler] Submitted job %s with priority %d.%n", job.getId(), job.getPriority());
        dispatchJobs();
    }

    private void dispatchJobs() {
        if (!running) {
            return;
        }

        synchronized (dispatchLock) {
            while (true) {
                Job candidate = jobQueue.peek();
                if (candidate == null) {
                    return;
                }
                WorkerNode worker = selectAvailableWorker();
                if (worker == null) {
                    return;
                }
                Job job = jobQueue.poll();
                if (job == null) {
                    return;
                }
                assignJobToWorker(job, worker);
            }
        }
    }

    private WorkerNode selectAvailableWorker() {
        return workers.values().stream()
                .filter(WorkerNode::isAvailable)
                .findFirst()
                .orElse(null);
    }

    private void assignJobToWorker(Job job, WorkerNode worker) {
        job.setStatus(JobStatus.RUNNING);
        job.setAssignedWorkerId(worker.getId());
        System.out.printf("[Scheduler] Assigning job %s to worker %s.%n", job.getId(), worker.getId());

        boolean accepted = worker.assign(job, completedJob -> {
            if (completedJob.getStatus() == JobStatus.COMPLETED) {
                System.out.printf("[Scheduler] Job %s completed by worker %s.%n", completedJob.getId(), worker.getId());
            } else {
                System.out.printf("[Scheduler] Job %s failed on worker %s.%n", completedJob.getId(), worker.getId());
                handleFailedJob(completedJob);
            }
            dispatchJobs();
        });

        if (!accepted) {
            job.setStatus(JobStatus.PENDING);
            job.setAssignedWorkerId(null);
            jobQueue.enqueue(job);
        }
    }

    private void handleFailedJob(Job job) {
        if (job.canRetry()) {
            job.incrementRetryCount();
            job.setStatus(JobStatus.PENDING);
            job.setAssignedWorkerId(null);
            jobQueue.enqueue(job);
            System.out.printf("[Scheduler] Requeued job %s for retry %d/%d.%n", job.getId(), job.getRetryCount(), job.getMaxRetries());
        } else {
            job.setStatus(JobStatus.FAILED);
            System.out.printf("[Scheduler] Job %s exhausted retries and is now FAILED.%n", job.getId());
        }
    }

    private void healthCheck() {
        Collection<WorkerNode> snapshot = workers.values();
        System.out.println("[Scheduler] Performing health check on registered workers.");
        snapshot.forEach(worker -> {
            if (!worker.isActive()) {
                System.out.printf("[Scheduler] Worker %s is inactive and will be removed.%n", worker.getId());
                unregisterWorker(worker.getId());
            }
        });
        dispatchJobs();
    }

    public void printJobSummary() {
        long pending = jobs.values().stream().filter(job -> job.getStatus() == JobStatus.PENDING).count();
        long running = jobs.values().stream().filter(job -> job.getStatus() == JobStatus.RUNNING).count();
        long completed = jobs.values().stream().filter(job -> job.getStatus() == JobStatus.COMPLETED).count();
        long failed = jobs.values().stream().filter(job -> job.getStatus() == JobStatus.FAILED).count();

        System.out.println("\n=== Scheduler Summary ===");
        System.out.printf("Total jobs: %d%n", jobs.size());
        System.out.printf("Completed: %d%n", completed);
        System.out.printf("Failed: %d%n", failed);
        System.out.printf("Running: %d%n", running);
        System.out.printf("Pending: %d%n", pending);
        System.out.println("Registered workers: " + workers.keySet());
        System.out.println("========================\n");
    }
}
