package ru.vnook_dedoolee.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.vnook_dedoolee.enums.WatchModeEnum;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class WatchModeEntity {

    @Id
    private Long deviceId;

    @Enumerated(EnumType.STRING)
    private WatchModeEnum watchModeEnum;
}
