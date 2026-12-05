package com.internlink.core.infrastructure.realtime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.internlink.core.application.system.NotificationService;
import com.internlink.core.application.system.notification.NotificationChanged;
import com.internlink.core.domain.auth.User;
import com.internlink.core.infrastructure.persistence.jpa.JpaUserRepository;

import org.junit.jupiter.api.Test;

import java.util.*;

class NotificationStreamHubTest {
    private final JpaUserRepository users = mock(JpaUserRepository.class);
    private final NotificationService notifications = mock(NotificationService.class);
    private final List<Runnable> queued = new ArrayList<>();
    /** Executor giả: chỉ xếp hàng, test tự quyết định lúc nào "thread gửi" chạy. */
    private final NotificationStreamHub hub = new NotificationStreamHub(notifications, users, queued::add);
    private final User user = User.builder().isActive(true).build();

    private void drain() {
        while (!queued.isEmpty()) queued.removeFirst().run();
    }

    @Test
    void eventRefreshesOnlyItsRecipientAndNeverSendsPrivateBodies() {
        UUID first = UUID.randomUUID(), second = UUID.randomUUID();
        when(users.findById(any())).thenReturn(Optional.of(user));
        hub.open(first);
        hub.open(second);
        drain();
        clearInvocations(notifications);
        hub.changed(new NotificationChanged(first));
        drain();
        verify(notifications).countUnreadNotifications(first);
        verifyNoMoreInteractions(notifications);
    }

    @Test
    void commitThreadOnlyQueuesWorkAndNeverTouchesDatabase() {
        UUID id = UUID.randomUUID();
        when(users.findById(id)).thenReturn(Optional.of(user));
        hub.open(id);
        drain();
        clearInvocations(users, notifications);

        hub.changed(new NotificationChanged(id));

        // Thread nghiệp vụ trả về ngay: DB và mạng chỉ được chạm khi thread gửi chạy.
        assertThat(queued).hasSize(1);
        verifyNoInteractions(users, notifications);
        drain();
        verify(notifications).countUnreadNotifications(id);
    }

    @Test
    void oneLookupAndCountPerUserNotPerConnection() {
        UUID id = UUID.randomUUID();
        when(users.findById(id)).thenReturn(Optional.of(user));
        for (int i = 0; i < 3; i++) hub.open(id);
        drain();
        clearInvocations(users, notifications);

        hub.changed(new NotificationChanged(id));
        drain();

        verify(users).findById(id);
        verify(notifications).countUnreadNotifications(id);
    }

    @Test
    void heartbeatNeverQueriesDatabaseAndConnectionLimitEvictsOldest() {
        UUID id = UUID.randomUUID();
        when(users.findById(id)).thenReturn(Optional.of(user));
        for (int i = 0; i < 5; i++) hub.open(id);
        // Kết nối thứ 6 (vd. F5 khi kết nối cũ chưa bị dọn) vẫn mở được; kết nối cũ nhất bị đóng.
        assertThatCode(() -> hub.open(id)).doesNotThrowAnyException();
        drain();
        clearInvocations(users, notifications);

        hub.heartbeat();
        assertThat(queued).hasSizeLessThanOrEqualTo(NotificationStreamHub.MAX_CONNECTIONS_PER_USER);
        drain();

        verifyNoInteractions(users, notifications);
    }

    @Test
    void disabledAccountCannotReadCounts() {
        UUID id = UUID.randomUUID();
        when(users.findById(id)).thenReturn(Optional.of(user));
        hub.open(id);
        drain();
        clearInvocations(notifications);
        user.setIsActive(false);

        hub.changed(new NotificationChanged(id));
        drain();

        verifyNoInteractions(notifications);
    }

    @Test
    void eventForUserWithoutConnectionsQueuesNothing() {
        hub.changed(new NotificationChanged(UUID.randomUUID()));
        assertThat(queued).isEmpty();
    }
}
