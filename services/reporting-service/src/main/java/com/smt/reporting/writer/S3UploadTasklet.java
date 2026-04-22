package com.smt.reporting.writer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class S3UploadTasklet implements Tasklet {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket:smt-reports}")
    private String bucket;

    @Override
    public RepeatStatus execute(@NonNull StepContribution contribution, ChunkContext chunkContext) throws Exception {
        String reportDate = LocalDate.now().minusDays(1).toString();
        String s3Key = "reports/" + reportDate + "/traffic-report.csv";

        Path localFile = Paths.get(CsvReportWriter.OUTPUT_PATH);

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(s3Key)
                .contentType("text/csv")
                .build();

        s3Client.putObject(request, RequestBody.fromFile(localFile));

        log.info("Report uploaded to s3://{}/{}", bucket, s3Key);

        localFile.toFile().delete();

        return RepeatStatus.FINISHED;
    }
}