package ru.vnook_dedoolee.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.vnook_dedoolee.entity.WatchModeEntity;

import java.util.Optional;

public interface WatchModeRepository extends JpaRepository<WatchModeEntity, Long> {

    @Query(value = """
            INSERT INTO watch_mode_entity (device_id, watch_mode_enum)
            VALUES (:deviceId, :mode)
            ON CONFLICT (device_id)
            DO UPDATE SET watch_mode_enum = EXCLUDED.watch_mode_enum
            """, nativeQuery = true)
    void saveWatchMode(Long deviceId, String mode);

    Optional<WatchModeEntity> findByDeviceId(Long deviceId);
}
