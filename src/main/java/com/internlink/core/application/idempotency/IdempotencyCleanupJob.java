package com.internlink.core.application.idempotency;

import com.internlink.core.shared.time.AppTime;
import com.internlink.core.infrastructure.persistence.jdbc.ClusterJobLock;
import com.internlink.core.infrastructure.persistence.jdbc.JdbcIdempotencyStore;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Dọn khóa idempotency đã hết hạn (mặc định mỗi giờ). */
@Slf4j
@Component
@RequiredArgsConstructor
public class IdempotencyCleanupJob {
    private final JdbcIdempotencyStore store;
    private final ClusterJobLock lock;

    @Scheduled(cron = "${internlink.idempotency.cleanup-cron:0 7 * * * *}", zone = AppTime.ZONE_ID)
    public void purgeExpired() {
        lock.runExclusively("idempotency-cleanup", () -> {
            int removed = store.deleteExpired();
            if (removed > 0) log.info("Đã dọn {} khóa idempotency hết hạn", removed);
        });
    }
}
