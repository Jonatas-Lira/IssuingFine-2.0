package com.smt.processor;

import com.smt.common.events.InfractionEvent;
import com.smt.common.events.TrafficMetricEvent;
import com.smt.common.events.VehicleDetectionEvent;
import com.smt.processor.functions.InfractionDetector;
import com.smt.processor.functions.TrafficMetricAggregator;
import com.smt.processor.functions.UniqueVehicleCounter;
import com.smt.processor.sink.InfractionKafkaSink;
import com.smt.processor.sink.MetricTimescaleSink;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.restartstrategy.RestartStrategies;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
import org.apache.flink.formats.json.JsonDeserializationSchema;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.datastream.SingleOutputStreamOperator;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.streaming.api.windowing.assigners.TumblingEventTimeWindows;
import org.apache.flink.streaming.api.windowing.time.Time;

import java.time.Duration;

public class TrafficProcessorJob {

        public static void main(String[] args) throws Exception {

                final StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
                env.setRestartStrategy(RestartStrategies.fixedDelayRestart(
                                3,
                                org.apache.flink.api.common.time.Time.seconds(5)));

                String kafkaBootstrap = System.getenv().getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092");

                KafkaSource<VehicleDetectionEvent> kafkaSource = KafkaSource.<VehicleDetectionEvent>builder()
                                .setBootstrapServers(kafkaBootstrap)
                                .setTopics("vehicle-detections")
                                .setGroupId("stream-processor")
                                .setStartingOffsets(OffsetsInitializer.earliest())
                                .setValueOnlyDeserializer(new JsonDeserializationSchema<>(VehicleDetectionEvent.class))
                                .build();

                DataStream<VehicleDetectionEvent> detections = env.fromSource(
                                kafkaSource,
                                WatermarkStrategy
                                                .<VehicleDetectionEvent>forBoundedOutOfOrderness(Duration.ofSeconds(10))
                                                .withTimestampAssigner((e, ts) -> e.getDetectedAt().toEpochMilli()),
                                "vehicle-detections-source");

                SingleOutputStreamOperator<InfractionEvent> infractions = detections
                                .flatMap(new InfractionDetector())
                                .name("infraction-detector");

                infractions.sinkTo(new InfractionKafkaSink(kafkaBootstrap).get())
                                .name("infractions-kafka-sink");

                DataStream<TrafficMetricEvent> metrics = detections
                                .keyBy(VehicleDetectionEvent::getLocationId)
                                .window(TumblingEventTimeWindows.of(Time.minutes(1)))
                                .aggregate(new TrafficMetricAggregator(), new UniqueVehicleCounter())
                                .name("traffic-metric-aggregator");

                metrics.addSink(new MetricTimescaleSink())
                                .name("timescale-sink");

                env.execute("SMT Traffic Processor");
        }
}