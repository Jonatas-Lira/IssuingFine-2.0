package com.smt.alert.notifier;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OwnerLookupService {

    private final JdbcTemplate jdbcTemplate;

    public Optional<String> findOwnerEmail(String licensePlate) {
        log.info("Fingindo busca no banco para a placa: {}", licensePlate);

        return Optional.of("sandbox.smtp.mailtrap.io");
    }
}