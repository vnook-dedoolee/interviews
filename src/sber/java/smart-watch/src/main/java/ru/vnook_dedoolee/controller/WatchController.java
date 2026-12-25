package ru.vnook_dedoolee.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.vnook_dedoolee.enums.WatchModeEnum;
import ru.vnook_dedoolee.service.WatchService;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/watch")
public class WatchController {

    private final WatchService watchService;

    @PutMapping("/mode")
    public WatchModeEnum selectMode(@RequestParam Long deviceId, @RequestParam WatchModeEnum mode) {
        return watchService.saveMode(deviceId, mode);
    }

    @GetMapping("/show")
    public String show(@RequestParam(defaultValue = "1") Long deviceId) {
        return watchService.showResult(deviceId);
    }
}
