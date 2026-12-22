package ru.vnook_dedoolee.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class TaskProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private static final String TOPIC = "tasks-topic";

    public void sendMessage(Object message) {
        try {
            String messageStr = objectMapper.writeValueAsString(message);
            kafkaTemplate.send(TOPIC, messageStr);
            log.info("Sent message to Kafka: {}", messageStr);
        } catch (JsonProcessingException e) {
            log.error("Error serializing message", e);
        }
    }
}
