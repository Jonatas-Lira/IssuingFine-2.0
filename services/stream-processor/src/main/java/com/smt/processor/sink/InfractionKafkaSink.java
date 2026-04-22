package com.smt.processor.sink;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.smt.common.events.InfractionEvent;
import org.apache.flink.api.common.serialization.SerializationSchema;
import org.apache.flink.connector.kafka.sink.KafkaRecordSerializationSchema;
import org.apache.flink.connector.kafka.sink.KafkaSink;

public class InfractionKafkaSink {

    private final KafkaSink<InfractionEvent> sink;

    public InfractionKafkaSink(String bootstrapServers) {
        
        SerializationSchema<InfractionEvent> customJsonSerializer = new SerializationSchema<InfractionEvent>() {
            private transient ObjectMapper mapper;

            @Override
            public byte[] serialize(InfractionEvent event) {
                if (mapper == null) {
                    mapper = new ObjectMapper();
                    mapper.registerModule(new JavaTimeModule());
                    mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
                }
                
                try {
                    return mapper.writeValueAsBytes(event);
                } catch (Exception e) {
                    throw new RuntimeException("Erro fatal ao serializar a infração para JSON", e);
                }
            }
        };

        this.sink = KafkaSink.<InfractionEvent>builder()
                .setBootstrapServers(bootstrapServers)
                .setRecordSerializer(
                        KafkaRecordSerializationSchema.<InfractionEvent>builder()
                                .setTopic("infractions")
                                .setValueSerializationSchema(customJsonSerializer) 
                                .build())
                .build();
    }

    public KafkaSink<InfractionEvent> get() {
        return sink;
    }
}