package com.distributedscheduler;

import org.junit.Test;

import static org.junit.Assert.*;

public class JobTest {

    @Test
    public void shouldCreateJobWithTwoArgConstructor() {
        Job job = new Job("test job", 5);

        assertNotNull(job.getId());
        assertEquals("test job", job.getDescription());
        assertEquals(5, job.getPriority());
        assertNotNull(job.getCreatedAt());
        assertEquals(JobStatus.PENDING, job.getStatus());
        assertNull(job.getAssignedWorkerId());
        assertEquals(0, job.getRetryCount());
        assertEquals(3, job.getMaxRetries());
    }

    @Test
    public void shouldCreateJobWithThreeArgConstructor() {
        Job job = new Job("custom retry", 2, 5);

        assertEquals("custom retry", job.getDescription());
        assertEquals(2, job.getPriority());
        assertEquals(5, job.getMaxRetries());
        assertEquals(JobStatus.PENDING, job.getStatus());
    }

    @Test(expected = NullPointerException.class)
    public void shouldThrowWhenDescriptionIsNull() {
        new Job(null, 1);
    }

    @Test
    public void shouldGenerateUniqueIds() {
        Job job1 = new Job("a", 1);
        Job job2 = new Job("b", 1);
        assertNotEquals(job1.getId(), job2.getId());
    }

    @Test
    public void shouldTransitionStatus() {
        Job job = new Job("status test", 1);
        assertEquals(JobStatus.PENDING, job.getStatus());

        job.setStatus(JobStatus.RUNNING);
        assertEquals(JobStatus.RUNNING, job.getStatus());

        job.setStatus(JobStatus.COMPLETED);
        assertEquals(JobStatus.COMPLETED, job.getStatus());

        job.setStatus(JobStatus.FAILED);
        assertEquals(JobStatus.FAILED, job.getStatus());

        job.setStatus(JobStatus.CANCELLED);
        assertEquals(JobStatus.CANCELLED, job.getStatus());
    }

    @Test
    public void shouldManageAssignedWorkerId() {
        Job job = new Job("worker test", 1);
        assertNull(job.getAssignedWorkerId());

        job.setAssignedWorkerId("worker-1");
        assertEquals("worker-1", job.getAssignedWorkerId());

        job.setAssignedWorkerId(null);
        assertNull(job.getAssignedWorkerId());
    }

    @Test
    public void shouldManageRetryCount() {
        Job job = new Job("retry test", 1, 3);
        assertEquals(0, job.getRetryCount());

        job.incrementRetryCount();
        assertEquals(1, job.getRetryCount());

        job.incrementRetryCount();
        assertEquals(2, job.getRetryCount());
    }

    @Test
    public void shouldAllowRetryWhenUnderMax() {
        Job job = new Job("retry limit", 1, 3);
        assertTrue(job.canRetry());

        job.incrementRetryCount();
        assertTrue(job.canRetry());

        job.incrementRetryCount();
        assertTrue(job.canRetry());

        job.incrementRetryCount();
        assertFalse(job.canRetry());
    }

    @Test
    public void shouldNotAllowRetryWhenExhausted() {
        Job job = new Job("exhausted", 1, 0);
        assertFalse(job.canRetry());
    }

    @Test
    public void shouldCompareByHigherPriorityFirst() {
        Job high = new Job("high", 10);
        Job low = new Job("low", 1);

        assertTrue(high.compareTo(low) < 0);
        assertTrue(low.compareTo(high) > 0);
    }

    @Test
    public void shouldCompareSamePriorityByCreationOrder() throws InterruptedException {
        Job first = new Job("first", 5);
        Thread.sleep(1);
        Job second = new Job("second", 5);

        assertTrue(first.compareTo(second) < 0);
        assertTrue(second.compareTo(first) > 0);
    }

    @Test
    public void shouldBeEqualToItself() {
        Job job = new Job("self", 1);
        assertEquals(0, job.compareTo(job));
    }

    @Test
    public void shouldHaveConsistentToString() {
        Job job = new Job("my job", 7);
        String str = job.toString();

        assertTrue(str.contains("my job"));
        assertTrue(str.contains("priority=7"));
        assertTrue(str.contains("PENDING"));
        assertTrue(str.contains("retries=0/3"));
        assertTrue(str.contains(job.getId()));
    }
}
