package ru.vnook_dedoolee.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import ru.vnook_dedoolee.model.Task;

@Service
@Slf4j
@RequiredArgsConstructor
public class TaskConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "tasks-topic", groupId = "interviews-group")
    public void listenAutoAck(@Payload String message) {
        if (message == null || message.isBlank()) {
            log.warn("[auto-ack] Received empty/null message, skipping");
            return;
        }
        log.info("[auto-ack] Received: {}", message);
        processTask(message);
    }

    @KafkaListener(topics = "tasks-topic-manual", groupId = "interviews-group-manual", autoStartup = "false")
    public void listenManualAck(ConsumerRecord<String, String> record, Acknowledgment ack) {
        log.info("[manual-ack] Received key={}, partition={}, offset={}",
                record.key(), record.partition(), record.offset());
        try {
            processTask(record.value());
            ack.acknowledge();
            log.info("[manual-ack] Offset committed for key={}", record.key());
        } catch (Exception e) {
            log.error("[manual-ack] Processing failed for key={}, message NOT acked", record.key(), e);
        }
    }

    private void processTask(String message) {
        try {
            Task task = objectMapper.readValue(message, Task.class);
            log.info("Task processed — id={}, title={}, status={}", task.getId(), task.getTitle(), task.getStatus());
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize Task from message", e);
        }
    }
}
