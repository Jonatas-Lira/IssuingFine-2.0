package com.smt.trajectory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class TrajectoryApplication {
    public static void main(String[] args) {
        SpringApplication.run(TrajectoryApplication.class, args);
    }
}