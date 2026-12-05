package com.internlink.core.infrastructure.realtime;

import com.internlink.core.application.system.NotificationService;
import com.internlink.core.application.system.notification.NotificationChanged;
import com.internlink.core.infrastructure.persistence.jpa.JpaUserRepository;

import jakarta.annotation.PreDestroy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;

/**
 * Đẩy tín hiệu "có thông báo mới" qua SSE. M10: mọi lần gửi chạy trên executor riêng (virtual thread)
 * nên client mạng chậm không giữ thread commit nghiệp vụ; heartbeat không chạm DB.
 */
@Component
@ConditionalOnProperty(
        name = "notifications.realtime-enabled",
        havingValue = "true",
        matchIfMissing = true)
public class NotificationStreamHub {
    private final NotificationService notifications;
    private final JpaUserRepository users;
    private final Executor sender;
    static final int MAX_CONNECTIONS_PER_USER = 5;

    // Theo thứ tự mở: phần tử đầu là kết nối cũ nhất.
    private final Map<UUID, Deque<SseEmitter>> connections = new ConcurrentHashMap<>();

    @Autowired
    public NotificationStreamHub(NotificationService notifications, JpaUserRepository users) {
        this(notifications, users, Executors.newThreadPerTaskExecutor(
                Thread.ofVirtual().name("sse-send-", 0).factory()));
    }

    NotificationStreamHub(NotificationService notifications, JpaUserRepository users, Executor sender) {
        this.notifications = notifications;
        this.users = users;
        this.sender = sender;
    }

    public synchronized SseEmitter open(UUID id) {
        var group = connections.computeIfAbsent(id, key -> new ConcurrentLinkedDeque<>());
        // Trình duyệt đóng EventSource khi chuyển trang/F5 nhưng server chỉ biết khi ghi heartbeat
        // hoặc hết hạn → kết nối "chết" dồn lại. Vượt hạn mức thì đóng kết nối cũ nhất thay vì
        // từ chối kết nối mới (từ chối khiến tab đang mở mất realtime và trả lỗi qua /error).
        while (group.size() >= MAX_CONNECTIONS_PER_USER) {
            var oldest = group.pollFirst();
            if (oldest == null) break;
            oldest.complete();
        }
        var emitter = new SseEmitter(120000L);
        group.add(emitter);
        Runnable remove =
                () -> {
                    group.remove(emitter);
                    connections.computeIfPresent(
                            id,
                            (key, current) ->
                                    current == group && current.isEmpty() ? null : current);
                };
        emitter.onCompletion(remove);
        emitter.onTimeout(remove);
        emitter.onError(error -> remove.run());
        sender.execute(() -> pushUnreadCount(id, List.of(emitter), "connected"));
        return emitter;
    }

    /** Chạy sau commit trên thread nghiệp vụ: chỉ xếp việc gửi vào executor rồi trả về ngay. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void changed(NotificationChanged event) {
        var group = connections.get(event.userId());
        if (group == null || group.isEmpty()) return;
        sender.execute(() -> pushUnreadCount(event.userId(), List.copyOf(group), "notifications"));
    }

    /**
     * Giữ kết nối sống và nhắc FE tải lại (bắt kịp thông báo tạo trên instance khác). Không truy vấn
     * DB: payload rỗng, FE tự gọi REST (đã kiểm tra quyền/tài khoản) để lấy dữ liệu.
     */
    @Scheduled(fixedDelay = 15000)
    public void heartbeat() {
        for (var group : connections.values())
            for (var emitter : group) sender.execute(() -> send(emitter, "refresh", Map.of()));
    }

    /** Một lần kiểm tra tài khoản + một lần đếm cho cả nhóm kết nối của người dùng. */
    private void pushUnreadCount(UUID id, List<SseEmitter> targets, String name) {
        try {
            boolean active = users.findById(id)
                    .map(user -> Boolean.TRUE.equals(user.getIsActive()))
                    .orElse(false);
            if (!active) {
                targets.forEach(SseEmitter::complete);
                return;
            }
            Map<String, Object> data = Map.of("unreadCount", notifications.countUnreadNotifications(id));
            for (var emitter : targets) send(emitter, name, data);
        } catch (RuntimeException ex) {
            targets.forEach(SseEmitter::complete);
        }
    }

    private static void send(SseEmitter emitter, String name, Map<String, ?> data) {
        try {
            emitter.send(SseEmitter.event().name(name).data(data));
        } catch (IOException | RuntimeException ex) {
            emitter.complete();
        }
    }

    @PreDestroy
    void shutdown() {
        if (sender instanceof ExecutorService service) service.shutdownNow();
    }
}
