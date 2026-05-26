# Distributed Job Scheduler (Simplified Java Reference)

This repository contains a simplified Java implementation of a distributed job scheduler, suitable for Low-Level Design (LLD) interview preparation.

## What this project models

It is a lightweight reference that demonstrates core distributed scheduler concepts:

- Job lifecycle management (`PENDING`, `RUNNING`, `COMPLETED`, `FAILED`)
- Priority-aware job queueing
- Worker node registration and job assignment
- Failure handling and retry logic
- Health checking and worker lifecycle management
- Basic scheduling and dispatching behavior

## Project structure

- `src/main/java/com/distributedscheduler`
  - `Job.java` — job metadata, priority, retry count, assignment state
  - `JobStatus.java` — job lifecycle states
  - `JobQueue.java` — priority queue for pending jobs
  - `WorkerNode.java` — worker node simulation with failure behavior
  - `JobScheduler.java` — scheduler core, worker registration, dispatch, failure recovery
  - `SchedulerApp.java` — sample driver to launch the scheduler and submit jobs
- `pom.xml` — Maven build descriptor
- `README.md` — this documentation

## Design overview

### Job

A `Job` encapsulates:

- unique ID
- description
- priority
- created timestamp
- status
- worker assignment
- retry count

Jobs are ordered first by priority, then by submission time.

### JobQueue

`JobQueue` uses a `PriorityBlockingQueue<Job>` to allow the scheduler to select the highest-priority waiting job.

### WorkerNode

`WorkerNode` simulates a worker instance with:

- an internal thread pool
- availability state
- optional failure probability
- asynchronous job execution

The worker either completes a job successfully or marks it failed, allowing the scheduler to decide retry behavior.

### JobScheduler

`JobScheduler` is the central coordinator. It:

- registers and unregisters workers
- accepts job submissions
- dispatches jobs to free workers
- performs periodic health checks
- retries failed jobs up to a configured maximum
- prints a summary of job state

## How to build and run

Make sure you have Java 8 or later. If Maven is not installed system-wide, use the bundled Maven distribution in `tools/apache-maven-3.9.16`.

### Install local Maven

If the `tools/apache-maven-3.9.16` directory is not present, install the local Maven binary with:

```bash
cd /Users/pritam/workspace/lld/distributed-job-scheduler
mkdir -p tools
curl -L https://archive.apache.org/dist/maven/maven-3/3.9.16/binaries/apache-maven-3.9.16-bin.tar.gz -o /tmp/apache-maven-3.9.16-bin.tar.gz
tar -xzf /tmp/apache-maven-3.9.16-bin.tar.gz -C tools
```

1. Build the project with system Maven:

```bash
cd /Users/pritam/workspace/lld/distributed-job-scheduler
mvn clean package
```

Or build with the local Maven binary:

```bash
cd /Users/pritam/workspace/lld/distributed-job-scheduler
tools/apache-maven-3.9.16/bin/mvn clean package
```

2. Run the scheduler with system Maven:

```bash
mvn exec:java -Dexec.mainClass=com.distributedscheduler.SchedulerApp
```

Or run with the local Maven binary:

```bash
tools/apache-maven-3.9.16/bin/mvn exec:java -Dexec.mainClass=com.distributedscheduler.SchedulerApp
```

## Example output

The app prints logs such as:

- worker registration
- job submission
- assignment events
- job success / failure
- retry decisions
- final summary

## Useful interview talking points

- Why use a priority queue for scheduling jobs?
- How does the scheduler handle retries and failed workers?
- How would you extend this design for real distributed deployment?
- What are the trade-offs between push-based vs pull-based worker assignment?
- How do components like scheduling, execution, and health checks separate concerns?

## Possible enhancements

This simplified project can be extended into a more complete distributed scheduler by adding:

- persistent job storage / recovery after restart
- worker heartbeats and lease-based job ownership
- a distributed consensus layer for leader election
- load-aware scheduling and node capacity tracking
- support for multi-tenancy, rate limits, and SLA enforcement
- REST API or messaging integration for job submission
- pluggable scheduling policies (FIFO, weighted priority, fairness)

## Notes for LLD interviews

Use this implementation to explain:

- component responsibilities
- how the scheduler avoids assigning jobs to busy workers
- how job state is preserved during retries
- why decoupled worker nodes improve scalability

This code is intended as a reference; in production systems you would add persistence, stronger fault tolerance, and better observability.
