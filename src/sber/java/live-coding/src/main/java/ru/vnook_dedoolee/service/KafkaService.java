package ru.vnook_dedoolee.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaService {

    private static final String TOPIC = "tasks-topic";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void sendAsync(String key, String value) {
        CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(TOPIC, key, value);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Async sent OK — partition={}, offset={}, key={}",
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset(),
                        key);
            } else {
                log.error("Async send failed for key={}", key, ex);
            }
        });
    }

    public void sendSync(String key, String value) {
        try {
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(TOPIC, key, value);
            SendResult<String, String> result = future.get(5, TimeUnit.SECONDS);

            log.info("Sync sent OK — partition={}, offset={}",
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
        } catch (Exception e) {
            log.error("Sync send timed out or failed for key={}", key, e);
        }
    }

    public void sendBatch(String... values) {
        log.info("Batch sending {} messages", values.length);

        for (String value : values) {
            kafkaTemplate.send(TOPIC, value);
        }

        kafkaTemplate.flush();
        log.info("Batch flushed");
    }

    public void sendObject(String key, Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(TOPIC, key, json);
            log.info("Object sent as JSON, key={}", key);
        } catch (JsonProcessingException e) {
            log.error("Serialization failed for key={}", key, e);
        }
    }

    public void sendToPartition(int partition, String key, String value) {
        kafkaTemplate.send(TOPIC, partition, null, key, value);
        log.info("Sent to partition={}, key={}", partition, key);
    }

    public void sendWithRetry(String key, String value, int maxRetries) {
        int attempt = 0;
        long delay = 1000;

        while (attempt < maxRetries) {
            try {
                CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(TOPIC, key, value);
                future.get(5, TimeUnit.SECONDS);
                log.info("Retry succeeded on attempt={}, key={}", attempt + 1, key);
                return;
            } catch (Exception e) {
                attempt++;
                log.warn("Attempt {}/{} failed for key={}", attempt, maxRetries, key, e);
                if (attempt < maxRetries) {
                    try {
                        TimeUnit.MILLISECONDS.sleep(delay);
                        delay *= 2;
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        log.error("All {} retries exhausted for key={}", maxRetries, key);
    }
}
