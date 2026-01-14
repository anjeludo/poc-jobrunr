# POC JobRunR - Spring Boot Integration

This is a Proof of Concept (POC) demonstrating **JobRunR** integration with **Spring Boot 4.0.1** and **Java 25**.

## Features Demonstrated

- **Background Jobs**: Fire-and-forget jobs executed asynchronously
- **Scheduled Jobs**: Jobs scheduled to run at a specific time in the future
- **Recurring Jobs**: Jobs that run on a cron schedule
- **JobRunR Dashboard**: Web UI to monitor jobs and their execution
- **Job Retry Mechanism**: Automatic retry on job failures
- **PostgreSQL Database**: Persistent job storage via Docker Compose

## Technologies Used

- Spring Boot 4.0.1
- Java 25
- JobRunR 8.4.0
- PostgreSQL 17 (via Docker Compose)
- Maven

## Project Structure

```
poc-jobrunr/
├── src/
│   └── main/
│       ├── java/com/example/pocjobrunr/
│       │   ├── PocJobrunrApplication.java      # Main application
│       │   ├── config/
│       │   │   └── JobRunrConfiguration.java    # JobRunR config
│       │   ├── controller/
│       │   │   └── JobController.java           # REST endpoints
│       │   └── service/
│       │       └── SampleJobService.java        # Job implementations
│       └── resources/
│           └── application.properties           # Configuration
├── compose.yaml                                 # Docker Compose for PostgreSQL
└── pom.xml
```

## Getting Started

### Prerequisites

- Java 25 (or Java 21+)
- Maven 3.9+
- Docker (for PostgreSQL)

### Build and Run

1. **Build the project:**
   ```bash
   mvn clean package
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```
   > PostgreSQL starts automatically via Spring Boot Docker Compose integration.

3. **Access the JobRunR Dashboard:**
   - Open your browser and navigate to: http://localhost:8000
   - The dashboard shows all jobs, their status, and execution history

## API Endpoints

### Get Info
```bash
GET http://localhost:8080/api/jobs/info
```

### Background Jobs

**1. Enqueue Simple Job:**
```bash
POST http://localhost:8080/api/jobs/enqueue/simple?jobName=MySimpleJob
```

**2. Enqueue Long-Running Job:**
```bash
POST http://localhost:8080/api/jobs/enqueue/long-running?jobName=LongJob&durationSeconds=15
```

**3. Enqueue Data Processing Job:**
```bash
POST http://localhost:8080/api/jobs/enqueue/process-data?dataId=12345&operation=transform
```

### Scheduled Jobs

**4. Schedule Job (delay in seconds):**
```bash
POST http://localhost:8080/api/jobs/schedule?jobName=DelayedJob&delaySeconds=60
```

**5. Schedule Job (delay in minutes):**
```bash
POST http://localhost:8080/api/jobs/schedule/duration?jobName=DelayedJob&minutes=2
```

### Failing Jobs (Testing Retry Mechanism)

**6. Enqueue Failing Job:**
```bash
POST http://localhost:8080/api/jobs/enqueue/failing?jobName=FailTest&shouldFail=true
```

### Recurring Jobs

**7. Trigger Recurring Job Manually:**
```bash
POST http://localhost:8080/api/jobs/trigger/recurring
```

## Testing with curl

```bash
# Enqueue a simple job
curl -X POST "http://localhost:8080/api/jobs/enqueue/simple?jobName=TestJob"

# Schedule a job for 30 seconds from now
curl -X POST "http://localhost:8080/api/jobs/schedule?jobName=ScheduledTest&delaySeconds=30"

# Enqueue a long-running job
curl -X POST "http://localhost:8080/api/jobs/enqueue/long-running?jobName=LongTest&durationSeconds=10"

# Process some data
curl -X POST "http://localhost:8080/api/jobs/enqueue/process-data?dataId=ABC123&operation=validate"

# Test job failure and retry
curl -X POST "http://localhost:8080/api/jobs/enqueue/failing?jobName=FailTest&shouldFail=true"

# Get info
curl -X GET "http://localhost:8080/api/jobs/info"
```

## Recurring Jobs Configuration

The following recurring jobs are automatically registered on application startup:

- **Every Minute**: Runs at the start of every minute (cron: `0 * * * *`)
- **Every 5 Minutes**: Runs every 5 minutes (cron: `*/5 * * * *`)

You can view and manage these in the JobRunR Dashboard under "Recurring Jobs".

## JobRunR Dashboard

The dashboard provides:
- **Overview**: Summary of all jobs (scheduled, processing, succeeded, failed)
- **Jobs**: List of all jobs with filtering and search
- **Recurring Jobs**: Manage recurring job schedules
- **Servers**: View background job servers
- **Statistics**: Job execution statistics and charts

## Configuration

Key configuration properties in `application.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost/mydatabase
spring.datasource.username=myuser
spring.datasource.password=secret

# JobRunR
jobrunr.background-job-server.enabled=true
jobrunr.dashboard.enabled=true
```

## How JobRunR Works

1. **Job Enqueue**: When you enqueue a job, JobRunR serializes it and stores it in the database
2. **Job Processing**: The background job server polls the database and processes jobs
3. **Job States**: Jobs go through states: ENQUEUED → PROCESSING → SUCCEEDED/FAILED
4. **Retry Mechanism**: Failed jobs are automatically retried (default: 3 times)
5. **Scheduling**: Scheduled jobs remain in the database until their scheduled time

## Next Steps

To extend this POC:

1. **Add More Job Types**: Implement complex business logic
2. **Job Chaining**: Create jobs that trigger other jobs
3. **Custom Retry Logic**: Implement custom retry strategies
4. **Job Parameters**: Pass complex objects as job parameters
5. **Distributed Processing**: Run multiple instances for horizontal scaling

## Resources

- [JobRunR Documentation](https://www.jobrunr.io/)
- [JobRunR Spring Boot Integration](https://www.jobrunr.io/en/documentation/configuration/spring/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)

## License

This is a POC project for demonstration purposes.
