package com.smt.reporting.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReportScheduler {

    private final JobLauncher jobLauncher;
    private final Job dailyTrafficReport;

    @Scheduled(cron = "0 0 5 * * *", zone = "UTC")
    public void runDailyReport() {
        String yesterday = LocalDate.now().minusDays(1).toString();
        log.info("Launching daily traffic report for date: {}", yesterday);

        try {
            JobParameters params = new JobParametersBuilder()
                    .addString("reportDate", yesterday)
                    .addLong("runAt", System.currentTimeMillis())
                    .toJobParameters();

            jobLauncher.run(dailyTrafficReport, params);
        } catch (Exception e) {
            log.error("Failed to launch daily report job: {}", e.getMessage(), e);
        }
    }
}