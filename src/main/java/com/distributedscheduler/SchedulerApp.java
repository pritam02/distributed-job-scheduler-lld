package com.distributedscheduler;

public class SchedulerApp {
    public static void main(String[] args) throws InterruptedException {
        JobScheduler scheduler = new JobScheduler();
        scheduler.registerWorker(new WorkerNode("worker-1", 0.10));
        scheduler.registerWorker(new WorkerNode("worker-2", 0.05));
        scheduler.registerWorker(new WorkerNode("worker-3", 0.00));
    
        scheduler.start();

        scheduler.submitJob(new Job("Generate daily report", 5));
        scheduler.submitJob(new Job("Send email notifications", 3));
        scheduler.submitJob(new Job("Refresh search index", 4));
        scheduler.submitJob(new Job("Cleanup temporary files", 2));
        scheduler.submitJob(new Job("Run nightly analytics", 5));
        scheduler.submitJob(new Job("Process user uploads", 4));
        scheduler.submitJob(new Job("Sync configuration", 1));
        scheduler.submitJob(new Job("Archive old logs", 2));

        Thread.sleep(20000);

        scheduler.printJobSummary();
        scheduler.stop();
    }
}
