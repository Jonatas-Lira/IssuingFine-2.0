package com.smt.alert.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smt.alert.model.Infraction;
import com.smt.alert.notifier.EmailNotifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class InfractionAlertConsumer {

    private final EmailNotifier emailNotifier;
    private final ObjectMapper objectMapper; 

    @KafkaListener(topics = "infractions", groupId = "alert-service-group")
    public void consumeInfraction(String infractionJson) { 
        log.info("Infração recebida do Kafka: {}", infractionJson);
        
        try {
            Infraction infraction = objectMapper.readValue(infractionJson, Infraction.class);
            emailNotifier.notifyAsync(infraction);
            
        } catch (Exception e) {
            log.error("Erro ao fazer parse da mensagem do Kafka: {}", e.getMessage());
        }
    }
}