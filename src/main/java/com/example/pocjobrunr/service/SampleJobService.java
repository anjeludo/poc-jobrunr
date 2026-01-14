package com.example.pocjobrunr.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;

@Service
public class SampleJobService {

    private static final Logger logger = LoggerFactory.getLogger(SampleJobService.class);

    /**
     * Simple background job that executes immediately
     */
    public void executeSimpleJob(String jobName) {
        logger.info("Executing simple background job: {} at {}", jobName, Instant.now());

        try {
            // Simulate some work
            Thread.sleep(2000);
            logger.info("Simple job {} completed successfully", jobName);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Job {} was interrupted", jobName, e);
            throw new RuntimeException("Job interrupted", e);
        }
    }

    /**
     * Long-running background job that takes significant time
     */
    public void executeLongRunningJob(String jobName, int durationSeconds) {
        logger.info("Starting long-running job: {} - will run for {} seconds", jobName, durationSeconds);

        try {
            for (int i = 1; i <= durationSeconds; i++) {
                Thread.sleep(1000);
                logger.info("Job {} - Progress: {}/{} seconds", jobName, i, durationSeconds);
            }
            logger.info("Long-running job {} completed successfully", jobName);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Long-running job {} was interrupted", jobName, e);
            throw new RuntimeException("Job interrupted", e);
        }
    }

    /**
     * Job that processes data with parameters
     */
    public void processDataJob(String dataId, String operation) {
        logger.info("Processing data job - ID: {}, Operation: {} at {}",
                    dataId, operation, LocalDateTime.now());

        try {
            Thread.sleep(1500);
            logger.info("Data processing completed - ID: {}, Operation: {}", dataId, operation);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Data processing job failed for ID: {}", dataId, e);
            throw new RuntimeException("Data processing failed", e);
        }
    }

    /**
     * Recurring job that runs periodically
     */
    public void executeRecurringTask() {
        logger.info("Executing recurring task at {}", Instant.now());
        logger.info("Performing scheduled maintenance operations...");

        try {
            Thread.sleep(1000);
            logger.info("Recurring task completed at {}", Instant.now());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Recurring task was interrupted", e);
        }
    }

    /**
     * Job that demonstrates failure and retry mechanism
     */
    public void executeFailingJob(String jobName, boolean shouldFail) {
        logger.info("Executing potentially failing job: {}", jobName);

        if (shouldFail) {
            logger.error("Job {} is configured to fail", jobName);
            throw new RuntimeException("Simulated job failure for: " + jobName);
        }

        logger.info("Job {} completed successfully", jobName);
    }

    /**
     * Scheduled job for future execution
     */
    public void executeScheduledJob(String jobName, String scheduledTime) {
        logger.info("Executing scheduled job: {} - Originally scheduled for: {}",
                    jobName, scheduledTime);

        try {
            Thread.sleep(1000);
            logger.info("Scheduled job {} completed at {}", jobName, Instant.now());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Scheduled job {} was interrupted", jobName, e);
        }
    }
}
