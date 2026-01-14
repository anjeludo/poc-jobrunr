package com.example.pocjobrunr.config;

import com.example.pocjobrunr.service.SampleJobService;
import org.jobrunr.scheduling.JobScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JobRunrConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(JobRunrConfiguration.class);

    /**
     * Register recurring jobs on application startup
     */
    @Bean
    public ApplicationRunner scheduleRecurringJobs(JobScheduler jobScheduler, SampleJobService sampleJobService) {
        return args -> {
            logger.info("Registering recurring jobs...");

            // Schedule a job to run every minute
            jobScheduler.scheduleRecurrently(
                "recurring-job-every-minute",
                "0 * * * *", // Cron expression: every minute
                () -> sampleJobService.executeRecurringTask()
            );

            // Schedule a job to run every 5 minutes
            jobScheduler.scheduleRecurrently(
                "recurring-job-every-5-minutes",
                "*/5 * * * *", // Cron expression: every 5 minutes
                () -> sampleJobService.executeRecurringTask()
            );

            logger.info("Recurring jobs registered successfully");
        };
    }
}
