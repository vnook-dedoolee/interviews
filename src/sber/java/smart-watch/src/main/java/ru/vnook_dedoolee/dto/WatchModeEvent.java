package ru.vnook_dedoolee.dto;

import ru.vnook_dedoolee.enums.WatchModeEnum;

public record WatchModeEvent(Long deviceId, WatchModeEnum mode) {
}
