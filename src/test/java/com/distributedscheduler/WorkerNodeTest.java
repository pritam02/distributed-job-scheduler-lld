package com.distributedscheduler;

import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class WorkerNodeTest {

    @Test
    public void shouldCreateWorkerWithId() {
        WorkerNode worker = new WorkerNode("test-worker", 0.0);
        assertEquals("test-worker", worker.getId());
    }

    @Test
    public void shouldClampFailureProbabilityToZero() {
        WorkerNode worker = new WorkerNode("clamp-low", -0.5);
        assertTrue(worker.isAvailable());
    }

    @Test
    public void shouldClampFailureProbabilityToOne() {
        WorkerNode worker = new WorkerNode("clamp-high", 2.0);
        assertTrue(worker.isAvailable());
    }

    @Test
    public void shouldBeAvailableInitially() {
        WorkerNode worker = new WorkerNode("available", 0.0);
        assertTrue(worker.isAvailable());
        assertTrue(worker.isActive());
    }

    @Test
    public void shouldNotBeAvailableWhenAssigned() {
        WorkerNode worker = new WorkerNode("busy", 0.0);
        Job job = new Job("test", 1);

        boolean accepted = worker.assign(job, completedJob -> {});
        assertTrue(accepted);
        assertFalse(worker.isAvailable());
    }

    @Test
    public void shouldNotAcceptAssignmentWhenBusy() {
        WorkerNode worker = new WorkerNode("double", 0.0);
        Job job1 = new Job("first", 1);
        Job job2 = new Job("second", 1);

        worker.assign(job1, completedJob -> {});
        boolean secondAccepted = worker.assign(job2, completedJob -> {});
        assertFalse(secondAccepted);
    }

    @Test
    public void shouldNotAcceptAssignmentAfterShutdown() {
        WorkerNode worker = new WorkerNode("shutdown", 0.0);
        worker.shutdown();

        assertFalse(worker.isActive());
        assertFalse(worker.isAvailable());

        Job job = new Job("after-shutdown", 1);
        boolean accepted = worker.assign(job, completedJob -> {});
        assertFalse(accepted);
    }

    @Test(timeout = 5000)
    public void shouldInvokeCompletionCallbackOnSuccess() throws InterruptedException {
        WorkerNode worker = new WorkerNode("success", 0.0);
        Job job = new Job("will-succeed", 1);

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Job> callbackRef = new AtomicReference<>();

        boolean accepted = worker.assign(job, completedJob -> {
            callbackRef.set(completedJob);
            latch.countDown();
        });
        assertTrue(accepted);

        latch.await(4, TimeUnit.SECONDS);
        assertSame(job, callbackRef.get());
        assertEquals(JobStatus.COMPLETED, job.getStatus());
    }

    @Test(timeout = 5000)
    public void shouldInvokeCompletionCallbackOnFailure() throws InterruptedException {
        WorkerNode worker = new WorkerNode("failer", 1.0);
        Job job = new Job("will-fail", 1);

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Job> callbackRef = new AtomicReference<>();

        boolean accepted = worker.assign(job, completedJob -> {
            callbackRef.set(completedJob);
            latch.countDown();
        });
        assertTrue(accepted);

        latch.await(4, TimeUnit.SECONDS);
        assertSame(job, callbackRef.get());
        assertEquals(JobStatus.FAILED, job.getStatus());
    }

    @Test(timeout = 5000)
    public void shouldBecomeAvailableAgainAfterCompletion() throws InterruptedException {
        WorkerNode worker = new WorkerNode("recover", 0.0);
        Job job = new Job("recovery", 1);

        CountDownLatch latch = new CountDownLatch(1);
        worker.assign(job, completedJob -> latch.countDown());
        assertFalse(worker.isAvailable());

        latch.await(4, TimeUnit.SECONDS);
        assertTrue(worker.isAvailable());
    }

    @Test
    public void shouldShutdownGracefully() {
        WorkerNode worker = new WorkerNode("graceful", 0.0);
        worker.shutdown();

        assertFalse(worker.isActive());
        assertFalse(worker.isAvailable());
    }
}
