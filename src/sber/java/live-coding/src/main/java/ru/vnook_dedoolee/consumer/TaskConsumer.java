package ru.vnook_dedoolee.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class TaskConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "tasks-topic", groupId = "interviews-group")
    public void listen(String message) {
        log.info("Received message from Kafka: {}", message);
        try {
            // Deserialize and process the message
            Object parsed = objectMapper.readValue(message, Object.class);
            log.info("Parsed message: {}", parsed);
        } catch (JsonProcessingException e) {
            log.error("Error deserializing message", e);
        }
    }
}
