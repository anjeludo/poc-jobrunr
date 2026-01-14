package com.example.pocjobrunr.controller;

import com.example.pocjobrunr.service.SampleJobService;
import org.jobrunr.jobs.JobId;
import org.jobrunr.scheduling.JobScheduler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobScheduler jobScheduler;
    private final SampleJobService sampleJobService;

    public JobController(JobScheduler jobScheduler, SampleJobService sampleJobService) {
        this.jobScheduler = jobScheduler;
        this.sampleJobService = sampleJobService;
    }

    /**
     * Enqueue a simple background job
     */
    @PostMapping("/enqueue/simple")
    public ResponseEntity<Map<String, Object>> enqueueSimpleJob(@RequestParam(defaultValue = "SimpleJob") String jobName) {
        JobId jobId = jobScheduler.enqueue(() -> sampleJobService.executeSimpleJob(jobName));

        return ResponseEntity.ok(createResponse(jobId, "Simple background job enqueued", jobName));
    }

    /**
     * Enqueue a long-running background job
     */
    @PostMapping("/enqueue/long-running")
    public ResponseEntity<Map<String, Object>> enqueueLongRunningJob(
            @RequestParam(defaultValue = "LongRunningJob") String jobName,
            @RequestParam(defaultValue = "10") int durationSeconds) {

        JobId jobId = jobScheduler.enqueue(() -> sampleJobService.executeLongRunningJob(jobName, durationSeconds));

        return ResponseEntity.ok(createResponse(jobId, "Long-running job enqueued", jobName));
    }

    /**
     * Enqueue a data processing job
     */
    @PostMapping("/enqueue/process-data")
    public ResponseEntity<Map<String, Object>> enqueueDataProcessingJob(
            @RequestParam String dataId,
            @RequestParam String operation) {

        JobId jobId = jobScheduler.enqueue(() -> sampleJobService.processDataJob(dataId, operation));

        return ResponseEntity.ok(createResponse(jobId, "Data processing job enqueued", dataId));
    }

    /**
     * Schedule a job to run in the future
     */
    @PostMapping("/schedule")
    public ResponseEntity<Map<String, Object>> scheduleJob(
            @RequestParam(defaultValue = "ScheduledJob") String jobName,
            @RequestParam(defaultValue = "30") int delaySeconds) {

        Instant scheduledTime = Instant.now().plusSeconds(delaySeconds);

        JobId jobId = jobScheduler.schedule(
            scheduledTime,
            () -> sampleJobService.executeScheduledJob(jobName, scheduledTime.toString())
        );

        Map<String, Object> response = createResponse(jobId, "Job scheduled", jobName);
        response.put("scheduledFor", scheduledTime.toString());
        response.put("delaySeconds", delaySeconds);

        return ResponseEntity.ok(response);
    }

    /**
     * Schedule a job using Duration
     */
    @PostMapping("/schedule/duration")
    public ResponseEntity<Map<String, Object>> scheduleJobWithDuration(
            @RequestParam(defaultValue = "ScheduledJob") String jobName,
            @RequestParam(defaultValue = "1") int minutes) {

        Instant scheduledTime = Instant.now().plusSeconds(minutes * 60L);

        JobId jobId = jobScheduler.schedule(
            scheduledTime,
            () -> sampleJobService.executeScheduledJob(jobName, LocalDateTime.now().plusMinutes(minutes).toString())
        );

        Map<String, Object> response = createResponse(jobId, "Job scheduled with duration", jobName);
        response.put("scheduledFor", scheduledTime.toString());
        response.put("delayMinutes", minutes);

        return ResponseEntity.ok(response);
    }

    /**
     * Enqueue a job that will fail (for testing retry mechanism)
     */
    @PostMapping("/enqueue/failing")
    public ResponseEntity<Map<String, Object>> enqueueFailingJob(
            @RequestParam(defaultValue = "FailingJob") String jobName,
            @RequestParam(defaultValue = "true") boolean shouldFail) {

        JobId jobId = jobScheduler.enqueue(() -> sampleJobService.executeFailingJob(jobName, shouldFail));

        return ResponseEntity.ok(createResponse(jobId, "Failing job enqueued", jobName));
    }

    /**
     * Trigger a recurring job manually (in addition to its schedule)
     */
    @PostMapping("/trigger/recurring")
    public ResponseEntity<Map<String, Object>> triggerRecurringJob() {
        JobId jobId = jobScheduler.enqueue(() -> sampleJobService.executeRecurringTask());

        return ResponseEntity.ok(createResponse(jobId, "Recurring task triggered manually", "RecurringTask"));
    }

    /**
     * Get job scheduler info
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, String>> getInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("dashboardUrl", "http://localhost:8000");
        info.put("message", "JobRunR Dashboard is available at the dashboardUrl");
        info.put("h2Console", "http://localhost:8080/h2-console");
        info.put("h2ConsoleJdbcUrl", "jdbc:h2:mem:jobrunr");

        return ResponseEntity.ok(info);
    }

    private Map<String, Object> createResponse(JobId jobId, String message, String jobName) {
        Map<String, Object> response = new HashMap<>();
        response.put("jobId", jobId.toString());
        response.put("message", message);
        response.put("jobName", jobName);
        response.put("enqueuedAt", Instant.now().toString());
        response.put("dashboardUrl", "http://localhost:8000/dashboard/jobs/" + jobId);

        return response;
    }
}
