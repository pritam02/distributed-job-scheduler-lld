package com.distributedscheduler;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Job implements Comparable<Job> {
    private final String id;
    private final String description;
    private final int priority;
    private final Instant createdAt;
    private JobStatus status;
    private String assignedWorkerId;
    private int retryCount;
    private final int maxRetries;

    public Job(String description, int priority) {
        this(description, priority, 3);
    }

    public Job(String description, int priority, int maxRetries) {
        this.id = UUID.randomUUID().toString();
        this.description = Objects.requireNonNull(description, "description cannot be null");
        this.priority = priority;
        this.createdAt = Instant.now();
        this.status = JobStatus.PENDING;
        this.assignedWorkerId = null;
        this.retryCount = 0;
        this.maxRetries = maxRetries;
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public int getPriority() {
        return priority;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public synchronized JobStatus getStatus() {
        return status;
    }

    public synchronized void setStatus(JobStatus status) {
        this.status = status;
    }

    public synchronized String getAssignedWorkerId() {
        return assignedWorkerId;
    }

    public synchronized void setAssignedWorkerId(String assignedWorkerId) {
        this.assignedWorkerId = assignedWorkerId;
    }

    public synchronized int getRetryCount() {
        return retryCount;
    }

    public synchronized void incrementRetryCount() {
        this.retryCount++;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public synchronized boolean canRetry() {
        return retryCount < maxRetries;
    }

    @Override
    public int compareTo(Job other) {
        if (this.priority != other.priority) {
            return Integer.compare(other.priority, this.priority);
        }
        return this.createdAt.compareTo(other.createdAt);
    }

    @Override
    public String toString() {
        return "Job{" +
                "id='" + id + '\'' +
                ", description='" + description + '\'' +
                ", priority=" + priority +
                ", status=" + status +
                ", assignedWorkerId='" + assignedWorkerId + '\'' +
                ", retries=" + retryCount + '/' + maxRetries +
                '}';
    }
}
