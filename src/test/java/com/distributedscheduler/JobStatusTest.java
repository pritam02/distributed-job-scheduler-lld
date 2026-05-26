package com.distributedscheduler;

import org.junit.Test;

import static org.junit.Assert.*;

public class JobStatusTest {

    @Test
    public void shouldHaveFiveEnumValues() {
        JobStatus[] values = JobStatus.values();
        assertEquals(5, values.length);
    }

    @Test
    public void shouldHaveExpectedOrder() {
        assertSame(JobStatus.PENDING, JobStatus.valueOf("PENDING"));
        assertSame(JobStatus.RUNNING, JobStatus.valueOf("RUNNING"));
        assertSame(JobStatus.COMPLETED, JobStatus.valueOf("COMPLETED"));
        assertSame(JobStatus.FAILED, JobStatus.valueOf("FAILED"));
        assertSame(JobStatus.CANCELLED, JobStatus.valueOf("CANCELLED"));
    }

    @Test
    public void shouldHaveCorrectOrdinals() {
        assertEquals(0, JobStatus.PENDING.ordinal());
        assertEquals(1, JobStatus.RUNNING.ordinal());
        assertEquals(2, JobStatus.COMPLETED.ordinal());
        assertEquals(3, JobStatus.FAILED.ordinal());
        assertEquals(4, JobStatus.CANCELLED.ordinal());
    }
}
