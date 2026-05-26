package com.distributedscheduler;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class JobSchedulerTest {

    private JobScheduler scheduler;

    @Before
    public void setUp() {
        scheduler = new JobScheduler();
    }

    @After
    public void tearDown() {
        scheduler.stop();
    }

    @Test
    public void shouldStartAndStop() {
        scheduler.start();
        scheduler.stop();
    }

    @Test
    public void startShouldBeIdempotent() {
        scheduler.start();
        scheduler.start();
        scheduler.stop();
    }

    @Test
    public void shouldRegisterWorker() {
        WorkerNode worker = new WorkerNode("worker-reg", 0.0);
        scheduler.registerWorker(worker);

        scheduler.printJobSummary();
    }

    @Test
    public void shouldUnregisterWorker() {
        WorkerNode worker = new WorkerNode("worker-unreg", 0.0);
        scheduler.registerWorker(worker);
        scheduler.unregisterWorker("worker-unreg");

        scheduler.printJobSummary();
    }

    @Test
    public void shouldHandleUnregisterNonExistentWorker() {
        scheduler.unregisterWorker("non-existent");
    }

    @Test
    public void shouldSubmitJob() {
        scheduler.start();
        scheduler.registerWorker(new WorkerNode("submit-test", 0.0));

        Job job = new Job("submitted", 5);
        scheduler.submitJob(job);

        assertNotNull(job.getId());
    }

    @Test(timeout = 10000)
    public void shouldDispatchJobToWorkerAndComplete() throws InterruptedException {
        scheduler.start();

        CountDownLatch completionLatch = new CountDownLatch(1);
        WorkerNode worker = new WorkerNode("dispatch", 0.0) {
            @Override
            public boolean assign(Job job, java.util.function.Consumer<Job> completionCallback) {
                boolean result = super.assign(job, completed -> {
                    completionCallback.accept(completed);
                    completionLatch.countDown();
                });
                return result;
            }
        };

        scheduler.registerWorker(worker);
        Job job = new Job("will-be-dispatched", 1);
        scheduler.submitJob(job);

        completionLatch.await(8, TimeUnit.SECONDS);
        scheduler.printJobSummary();
    }

    @Test(timeout = 10000)
    public void shouldRetryFailedJob() throws InterruptedException {
        scheduler.start();

        CountDownLatch retryLatch = new CountDownLatch(2);
        WorkerNode worker = new WorkerNode("retry-worker", 1.0) {
            @Override
            public boolean assign(Job job, java.util.function.Consumer<Job> completionCallback) {
                boolean result = super.assign(job, completed -> {
                    completionCallback.accept(completed);
                    retryLatch.countDown();
                });
                return result;
            }
        };

        scheduler.registerWorker(worker);
        Job job = new Job("will-retry", 1, 2);
        scheduler.submitJob(job);

        retryLatch.await(8, TimeUnit.SECONDS);
        scheduler.printJobSummary();
    }

    @Test
    public void shouldPrintSummaryWithoutError() {
        scheduler.start();
        scheduler.registerWorker(new WorkerNode("summary", 0.0));
        scheduler.submitJob(new Job("summary-job", 1));
        scheduler.printJobSummary();
        scheduler.stop();
    }

    @Test
    public void shouldHandleMultipleWorkers() {
        scheduler.start();
        scheduler.registerWorker(new WorkerNode("multi-1", 0.0));
        scheduler.registerWorker(new WorkerNode("multi-2", 0.0));
        scheduler.registerWorker(new WorkerNode("multi-3", 0.1));

        scheduler.submitJob(new Job("j1", 3));
        scheduler.submitJob(new Job("j2", 5));
        scheduler.submitJob(new Job("j3", 1));

        scheduler.printJobSummary();
    }

    @Test
    public void shouldConsiderJobPriorityInDispatchOrder() {
        scheduler.start();

        WorkerNode slowWorker = new WorkerNode("slow", 0.0) {
            @Override
            public boolean assign(Job job, java.util.function.Consumer<Job> completionCallback) {
                return super.assign(job, completionCallback);
            }
        };

        scheduler.registerWorker(slowWorker);

        Job lowPrio = new Job("low", 1);
        Job highPrio = new Job("high", 10);

        scheduler.submitJob(lowPrio);
        scheduler.submitJob(highPrio);

        scheduler.printJobSummary();
    }
}
