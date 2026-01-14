# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Spring Boot 4.0.1 + JobRunR 8.4.0 proof of concept using Java 25. JobRunR provides distributed background job processing with database-backed persistence (PostgreSQL via Docker Compose).

## Build and Run Commands

```bash
# Build the project
mvn clean package

# Run the application (auto-starts PostgreSQL via Docker Compose)
mvn spring-boot:run

# Run specific test
mvn test -Dtest=ClassName#methodName
```

## Application Endpoints

- **Main Application**: http://localhost:8080
- **JobRunR Dashboard**: http://localhost:8000 (job monitoring UI)
- **PostgreSQL**: localhost:5432 (mydatabase/myuser/secret)

## Architecture

### JobRunR Integration Pattern

JobRunR uses **serialization-based job persistence**. When jobs are enqueued via `JobScheduler`:
1. Serialized (method reference + parameters) and stored in PostgreSQL with state ENQUEUED
2. Polled by background job server
3. State transitions: ENQUEUED → PROCESSING → SUCCEEDED/FAILED
4. Failed jobs automatically retry (configurable)

### Key Components

**JobRunrConfiguration** (`config/JobRunrConfiguration.java`)
- Registers recurring jobs on startup via `ApplicationRunner` bean
- Add new recurring jobs in `scheduleRecurringJobs()` method

**JobController** (`controller/JobController.java`)
- REST API at `/api/jobs/*` for triggering jobs
- Uses `JobScheduler` to enqueue/schedule jobs as lambda expressions

**SampleJobService** (`service/SampleJobService.java`)
- Contains job execution logic invoked by JobRunR's background server
- Job methods must be public; parameters must be serializable

### Adding New Jobs

1. Create public method in a `@Service` class
2. Enqueue using injected `JobScheduler`:
   ```java
   // Immediate
   jobScheduler.enqueue(() -> myService.myJobMethod(param));

   // Future
   jobScheduler.schedule(Instant.now().plusSeconds(60), () -> myService.myJobMethod(param));

   // Recurring (cron)
   jobScheduler.scheduleRecurrently("job-id", "0 * * * *", () -> myService.myJobMethod(param));
   ```

### Database

JobRunR auto-creates tables with prefix `jobrunr_`:
- `jobrunr_jobs`: Jobs with state, parameters, execution history
- `jobrunr_recurring_jobs`: Recurring job definitions
- `jobrunr_backgroundjobservers`: Active job servers

## Testing Jobs

```bash
# Enqueue simple job
curl -X POST "http://localhost:8080/api/jobs/enqueue/simple?jobName=Test"

# Schedule future job
curl -X POST "http://localhost:8080/api/jobs/schedule?delaySeconds=30"

# Test retry mechanism
curl -X POST "http://localhost:8080/api/jobs/enqueue/failing?shouldFail=true"
```

Monitor via JobRunR Dashboard at http://localhost:8000.
