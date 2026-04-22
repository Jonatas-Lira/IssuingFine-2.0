package com.smt.reporting.writer;

import com.smt.reporting.job.DailyTrafficReportJob.TrafficReportRow;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@Component
public class CsvReportWriter implements ItemWriter<TrafficReportRow> {

    public static final String OUTPUT_PATH = "/tmp/smt-report.csv";

    @Override
    public void write(@NonNull Chunk<? extends TrafficReportRow> chunk) throws Exception {
        Path path = Paths.get(OUTPUT_PATH);
        boolean newFile = !Files.exists(path);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(OUTPUT_PATH, true))) {
            if (newFile) {
                writer.write("location_id,total_vehicles,unique_vehicles,avg_speed_kmh,max_speed_kmh,infractions");
                writer.newLine();
            }
            for (TrafficReportRow row : chunk.getItems()) {
                writer.write(String.format("%s,%d,%d,%.2f,%.2f,%d",
                        row.locationId(),
                        row.totalVehicles(),
                        row.uniqueVehicles(),
                        row.avgSpeed(),
                        row.maxSpeed(),
                        row.infractions()));
                writer.newLine();
            }
        } catch (IOException e) {
            log.error("Failed to write CSV report: {}", e.getMessage());
            throw e;
        }
    }
}