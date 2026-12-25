package ru.vnook_dedoolee.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.vnook_dedoolee.dto.WatchModeEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class WatchModeKafkaProducer {

    private final KafkaTemplate<String, WatchModeEvent> kafkaTemplate;

    @Value("${kafka.topic:watch-mode}")
    private String topic;

    public void send(WatchModeEvent event) {
        log.info("Sending watch mode event: deviceId={}, mode={}", event.deviceId(), event.mode());
        kafkaTemplate.send(topic, event.deviceId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send event: {}", ex.getMessage());
                    } else {
                        log.info("Sent event to partition {} offset {}",
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
