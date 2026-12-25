package ru.vnook_dedoolee.service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.vnook_dedoolee.dto.WatchModeEvent;
import ru.vnook_dedoolee.entity.WatchModeEntity;
import ru.vnook_dedoolee.enums.WatchModeEnum;
import ru.vnook_dedoolee.producer.WatchModeKafkaProducer;
import ru.vnook_dedoolee.repository.WatchModeRepository;

@Service
public class WatchService {

    private final WatchModeRepository watchModeRepository;
    private final WatchModeKafkaProducer kafkaProducer;

    public WatchService(WatchModeRepository watchModeRepository, WatchModeKafkaProducer kafkaProducer) {
        this.watchModeRepository = watchModeRepository;
        this.kafkaProducer = kafkaProducer;
    }

    @Transactional
    public WatchModeEnum saveMode(Long deviceId, WatchModeEnum mode) {
        watchModeRepository.saveWatchMode(deviceId, mode.name());
        kafkaProducer.send(new WatchModeEvent(deviceId, mode));
        return mode;
    }

    public String showResult(Long deviceId) {
        WatchModeEnum mode = watchModeRepository.findById(deviceId)
                .map(WatchModeEntity::getWatchModeEnum)
                .orElse(WatchModeEnum.TIME);

        return switch (mode) {
            case TIME -> "Время: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            case WEATHER -> "Погода: +20°C, облачно";
        };
    }
}
