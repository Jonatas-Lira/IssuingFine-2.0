package com.smt.alert.notifier;

import com.smt.alert.model.Infraction;
import com.smt.alert.repository.InfractionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmailNotifier {

    private final JavaMailSender mailSender;
    private final InfractionRepository repository;
    private final OwnerLookupService ownerLookupService;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.of("America/Recife"));

    @Async
    public void notifyAsync(Infraction infraction) {
        try {
            sendWithRetry(infraction);
        } catch (Exception e) {
            log.error("All retries exhausted for infraction {}", infraction.getId());
        }
    }

    @Retryable(
            retryFor = Exception.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 30000)
    )
    public void sendWithRetry(Infraction infraction) {
        String ownerEmail = ownerLookupService.findOwnerEmail(infraction.getLicensePlate())
                .orElseThrow(() -> new RuntimeException(
                        "Owner not found for plate: " + infraction.getLicensePlate()));

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(ownerEmail);
        message.setSubject("Notificação de Infração de Trânsito - Placa " + infraction.getLicensePlate());
        message.setText(buildEmailBody(infraction, ownerEmail));

        mailSender.send(message);

        infraction.setOwnerEmail(ownerEmail);
        infraction.setStatus(Infraction.InfractionStatus.NOTIFIED);
        infraction.setNotifiedAt(Instant.now());
        repository.save(infraction);

        log.info("Infraction {} notified to {}", infraction.getId(), ownerEmail);
    }

    @Recover
    public void recover(Exception e, Infraction infraction) {
        log.error("Failed to notify infraction {} after all retries: {}", infraction.getId(), e.getMessage());
        infraction.setStatus(Infraction.InfractionStatus.FAILED);
        repository.save(infraction);
    }

    private String buildEmailBody(Infraction infraction, String ownerEmail) {
        return String.format(
                """
                Prezado(a) proprietário(a),
                
                Foi registrada uma infração de velocidade para o veículo de placa %s.
                
                Detalhes:
                - Local: %s
                - Data/Hora: %s
                - Velocidade registrada: %.0f km/h
                - Limite permitido: %.0f km/h
                - Foto: %s
                
                Em caso de dúvidas, entre em contato com a Central de Trânsito.
                
                Atenciosamente,
                Sistema de Monitoramento de Tráfego
                """,
                infraction.getLicensePlate(),
                infraction.getLocationId(),
                FORMATTER.format(infraction.getOccurredAt()),
                infraction.getDetectedSpeedKmh(),
                infraction.getSpeedLimitKmh(),
                infraction.getPhotoUrl() != null ? infraction.getPhotoUrl() : "Não disponível"
        );
    }
}