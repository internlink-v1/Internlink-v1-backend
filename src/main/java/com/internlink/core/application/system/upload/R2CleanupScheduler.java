package com.internlink.core.application.system.upload;

import com.internlink.core.infrastructure.persistence.jdbc.ClusterJobLock;
import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "internlink.storage.r2.cleanup-enabled", havingValue = "true")
public class R2CleanupScheduler {
    private final R2MaintenanceService service;
    private final ClusterJobLock lock;

    @Scheduled(fixedDelayString = "${internlink.storage.r2.cleanup-delay-ms:3600000}")
    public void run() {
        lock.runExclusively("r2-cleanup", service::cleanupExpired);
    }
}
