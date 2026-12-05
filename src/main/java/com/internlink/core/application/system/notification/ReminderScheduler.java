package com.internlink.core.application.system.notification;

import com.internlink.core.shared.time.AppTime;
import com.internlink.core.infrastructure.persistence.jdbc.ClusterJobLock;
import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "notifications.reminders-enabled", havingValue = "true")
public class ReminderScheduler {
    private final NotificationReminderService service;
    private final ClusterJobLock lock;

    @Scheduled(cron = "${notifications.reminder-cron:0 */15 * * * *}", zone = AppTime.ZONE_ID)
    public void tick() {
        lock.runExclusively("reminders", () -> service.run(OffsetDateTime.now()));
    }
}
