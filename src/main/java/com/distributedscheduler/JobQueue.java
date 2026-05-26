package com.distributedscheduler;

import java.util.concurrent.PriorityBlockingQueue;

public class JobQueue {
    private final PriorityBlockingQueue<Job> queue = new PriorityBlockingQueue<>();

    public void enqueue(Job job) {
        queue.put(job);
    }

    public Job poll() {
        return queue.poll();
    }

    public Job peek() {
        return queue.peek();
    }

    public int size() {
        return queue.size();
    }
}
