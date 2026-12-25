package ru.vnook_dedoolee.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import ru.vnook_dedoolee.service.KafkaService;

@RestController
@RequestMapping("/api/kafka-demo")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class KafkaController {

    private final KafkaService demoService;
    private final ObjectMapper objectMapper;

    @PostMapping("/send/async")
    public ResponseEntity<Map<String, String>> sendAsync(@RequestBody Map<String, String> body) {
        String key = body.getOrDefault("key", "auto");
        String value = body.get("value");
        demoService.sendAsync(key, value);
        return ResponseEntity.accepted().body(Map.of("message", "Async send triggered"));
    }

    @PostMapping("/send/sync")
    public ResponseEntity<Map<String, String>> sendSync(@RequestBody Map<String, String> body) {
        String key = body.getOrDefault("key", "auto");
        String value = body.get("value");
        demoService.sendSync(key, value);
        return ResponseEntity.ok(Map.of("message", "Sync send completed"));
    }

    @PostMapping("/send/batch")
    public ResponseEntity<Map<String, String>> sendBatch(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        java.util.List<String> values = (java.util.List<String>) body.get("values");
        demoService.sendBatch(values.toArray(new String[0]));
        return ResponseEntity.ok(Map.of("message", "Batch send completed, count=" + values.size()));
    }

    @PostMapping("/send/object")
    public ResponseEntity<Map<String, String>> sendObject(@RequestBody Map<String, Object> body) {
        String key = (String) body.get("key");
        try {
            String json = objectMapper.writeValueAsString(body.get("payload"));
            demoService.sendObject(key, json);
            return ResponseEntity.ok(Map.of("message", "Object sent as JSON"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/send/partition")
    public ResponseEntity<Map<String, String>> sendToPartition(@RequestBody Map<String, Object> body) {
        int partition = (int) body.get("partition");
        String key = (String) body.get("key");
        String value = (String) body.get("value");
        demoService.sendToPartition(partition, key, value);
        return ResponseEntity.ok(Map.of("message", "Sent to partition " + partition));
    }

    @PostMapping("/send/retry")
    public ResponseEntity<Map<String, String>> sendWithRetry(@RequestBody Map<String, String> body) {
        String key = body.getOrDefault("key", "auto");
        String value = body.get("value");
        int retries = Integer.parseInt(body.getOrDefault("retries", "3"));
        demoService.sendWithRetry(key, value, retries);
        return ResponseEntity.accepted().body(Map.of("message", "Retry send started"));
    }
}
