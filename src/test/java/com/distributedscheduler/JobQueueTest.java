package com.distributedscheduler;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class JobQueueTest {

    private JobQueue queue;

    @Before
    public void setUp() {
        queue = new JobQueue();
    }

    @Test
    public void shouldBeInitiallyEmpty() {
        assertEquals(0, queue.size());
        assertNull(queue.poll());
        assertNull(queue.peek());
    }

    @Test
    public void shouldEnqueueAndPoll() {
        Job job = new Job("test", 1);
        queue.enqueue(job);

        assertEquals(1, queue.size());
        assertSame(job, queue.poll());
        assertEquals(0, queue.size());
    }

    @Test
    public void shouldPeekWithoutRemoving() {
        Job job = new Job("peek", 1);
        queue.enqueue(job);

        assertSame(job, queue.peek());
        assertEquals(1, queue.size());
        assertSame(job, queue.poll());
        assertEquals(0, queue.size());
    }

    @Test
    public void shouldReturnJobsByPriority() {
        Job low = new Job("low", 1);
        Job high = new Job("high", 10);
        Job medium = new Job("medium", 5);

        queue.enqueue(low);
        queue.enqueue(high);
        queue.enqueue(medium);

        assertSame(high, queue.poll());
        assertSame(medium, queue.poll());
        assertSame(low, queue.poll());
    }

    @Test
    public void shouldReturnFifoForSamePriority() throws InterruptedException {
        Job first = new Job("first", 5);
        Thread.sleep(1);
        Job second = new Job("second", 5);
        Thread.sleep(1);
        Job third = new Job("third", 5);

        queue.enqueue(first);
        queue.enqueue(second);
        queue.enqueue(third);

        assertSame(first, queue.poll());
        assertSame(second, queue.poll());
        assertSame(third, queue.poll());
    }

    @Test
    public void shouldHandleMixedPrioritiesAndOrder() throws InterruptedException {
        Job a = new Job("a", 3);
        Thread.sleep(1);
        Job b = new Job("b", 3);
        Job c = new Job("c", 1);
        Job d = new Job("d", 5);

        queue.enqueue(a);
        queue.enqueue(b);
        queue.enqueue(c);
        queue.enqueue(d);

        assertSame(d, queue.poll());
        assertSame(a, queue.poll());
        assertSame(b, queue.poll());
        assertSame(c, queue.poll());
    }

    @Test
    public void shouldTrackSizeCorrectly() {
        assertEquals(0, queue.size());

        queue.enqueue(new Job("a", 1));
        assertEquals(1, queue.size());

        queue.enqueue(new Job("b", 2));
        assertEquals(2, queue.size());

        queue.poll();
        assertEquals(1, queue.size());

        queue.poll();
        assertEquals(0, queue.size());
    }

    @Test
    public void shouldReturnNullFromEmptyQueue() {
        assertNull(queue.poll());
        assertNull(queue.peek());
    }

    @Test
    public void shouldHandleEnqueueAfterPoll() {
        Job job1 = new Job("first", 1);
        Job job2 = new Job("second", 2);

        queue.enqueue(job1);
        queue.enqueue(job2);

        assertSame(job2, queue.poll());
        assertSame(job1, queue.poll());
        assertNull(queue.poll());

        Job job3 = new Job("third", 3);
        queue.enqueue(job3);
        assertSame(job3, queue.poll());
    }
}
