package com.sentinel.controller;

import com.sentinel.dto.ExpirationScanResult;
import com.sentinel.scheduler.ExpirationCheckScheduler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/scheduler")
public class SchedulerController {

    private final ExpirationCheckScheduler scheduler;

    public SchedulerController(ExpirationCheckScheduler scheduler) {
        this.scheduler = scheduler;
    }

    @PostMapping("/run-check")
    public ResponseEntity<ExpirationScanResult> triggerManualCheck() {
        ExpirationScanResult result = scheduler.triggerManualCheck();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getSchedulerStatus() {
        return ResponseEntity.ok(Map.of(
                "cronExpression", scheduler.getCronExpression(),
                "timezone", scheduler.getConfiguredTimezone(),
                "lastRunTimestamp", scheduler.getLastRunTimestamp() != null ? scheduler.getLastRunTimestamp() : "Never (Pending next 9:00 AM trigger)",
                "lastScanResult", scheduler.getLastScanResult() != null ? scheduler.getLastScanResult() : "None"
        ));
    }
}

