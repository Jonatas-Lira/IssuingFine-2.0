package com.smt.reporting.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.net.URI;

@Configuration
public class S3Config {

    private static final Logger log = LoggerFactory.getLogger(S3Config.class);

    @Value("${aws.region:us-east-1}")
    private String awsRegion;

    @Value("${aws.s3.endpoint:#{null}}")
    private String s3Endpoint;

    @Value("${s3.bucket:smt-reports}")
    private String bucketName;

    @Bean
    public S3Client s3Client() {
        S3ClientBuilder builder = S3Client.builder()
                .region(Region.of(awsRegion))
                .credentialsProvider(DefaultCredentialsProvider.create());

        if (s3Endpoint != null && !s3Endpoint.isEmpty()) {
            builder.endpointOverride(URI.create(s3Endpoint))
                   .forcePathStyle(true); 
        }

        S3Client client = builder.build();

        try {
            client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
            log.info("Bucket S3 '{}' verificado e já existe.", bucketName);
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                log.info("Bucket S3 '{}' não encontrado. Criando automaticamente no MinIO...", bucketName);
                client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
                log.info("Bucket S3 '{}' criado com sucesso!", bucketName);
            } else {
                log.error("Erro inesperado ao verificar o bucket S3: {}", e.getMessage());
                throw e;
            }
        }

        return client;
    }
}