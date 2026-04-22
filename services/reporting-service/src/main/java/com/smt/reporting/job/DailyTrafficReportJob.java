package com.smt.reporting.job;

import com.smt.reporting.client.AlertClient;
import com.smt.reporting.writer.CsvReportWriter;
import com.smt.reporting.writer.S3UploadTasklet;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.*;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.time.LocalDate;

@Configuration
@RequiredArgsConstructor
public class DailyTrafficReportJob {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final DataSource dataSource;
    private final CsvReportWriter csvReportWriter;
    private final S3UploadTasklet s3UploadTasklet;
    private final AlertClient alertClient; 

    @Bean
    public Job dailyTrafficReport() {
        return new JobBuilder("dailyTrafficReport", jobRepository)
                .start(extractStep())
                .next(uploadStep())
                .build();
    }

    @Bean
    public Step extractStep() {
        return new StepBuilder("extractStep", jobRepository)
                .<TrafficReportRow, TrafficReportRow>chunk(500, transactionManager)
                .reader(trafficReportReader(null))
                .processor(apiCompositionProcessor(null)) 
                .writer(csvReportWriter)
                .build();
    }

    @Bean
    public Step uploadStep() {
        return new StepBuilder("uploadStep", jobRepository)
                .tasklet(s3UploadTasklet, transactionManager)
                .build();
    }

    @Bean
    @StepScope
    public JdbcCursorItemReader<TrafficReportRow> trafficReportReader(
            @Value("#{jobParameters['reportDate']}") String reportDate) {

        String date = reportDate != null ? reportDate : LocalDate.now().minusDays(1).toString();

        return new JdbcCursorItemReaderBuilder<TrafficReportRow>()
                .name("trafficReportReader")
                .dataSource(dataSource)
                .sql("""
                    SELECT
                        location_id,
                        SUM(vehicle_count)         AS total_vehicles,
                        SUM(unique_vehicle_count)  AS unique_vehicles,
                        AVG(avg_speed_kmh)         AS avg_speed,
                        MAX(max_speed_kmh)         AS max_speed,
                        0                          AS infractions
                    FROM traffic_metrics
                    WHERE DATE(window_start) = ?::date
                    GROUP BY location_id
                    ORDER BY location_id
                    """)
                .preparedStatementSetter(ps -> ps.setString(1, date))
                .rowMapper(new DataClassRowMapper<>(TrafficReportRow.class))
                .build();
    }

    @Bean
    @StepScope
    public ItemProcessor<TrafficReportRow, TrafficReportRow> apiCompositionProcessor(
            @Value("#{jobParameters['reportDate']}") String reportDate) {
        
        String date = reportDate != null ? reportDate : LocalDate.now().minusDays(1).toString();

        return item -> {
            Long infractionsCount = alertClient.getInfractionsCountByLocation(item.locationId(), date);
            
            return new TrafficReportRow(
                    item.locationId(),
                    item.totalVehicles(),
                    item.uniqueVehicles(),
                    item.avgSpeed(),
                    item.maxSpeed(),
                    infractionsCount != null ? infractionsCount : 0L
            );
        };
    }

    public record TrafficReportRow(
            String locationId,
            long totalVehicles,
            long uniqueVehicles,
            double avgSpeed,
            double maxSpeed,
            long infractions
    ) {}
}