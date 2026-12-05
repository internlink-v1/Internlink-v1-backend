package com.internlink.core.infrastructure.persistence.jdbc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

import com.internlink.core.application.system.notification.NotificationReminderService;
import com.internlink.core.application.system.notification.ReminderScheduler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicInteger;

import javax.sql.DataSource;

/** M9: chạy nhiều instance thì mỗi lượt lịch chỉ một instance chạy job. */
class ClusterJobLockTest {

    private final DataSource dataSource = mock(DataSource.class);
    private final Connection connection = mock(Connection.class);
    private final PreparedStatement tryLock = mock(PreparedStatement.class);
    private final PreparedStatement unlock = mock(PreparedStatement.class);
    private final ResultSet tryLockResult = mock(ResultSet.class);
    private final ClusterJobLock lock = new ClusterJobLock(dataSource);
    private final AtomicInteger runs = new AtomicInteger();

    @BeforeEach
    void setUp() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(contains("pg_try_advisory_lock"))).thenReturn(tryLock);
        when(connection.prepareStatement(contains("pg_advisory_unlock"))).thenReturn(unlock);
        when(tryLock.executeQuery()).thenReturn(tryLockResult);
        when(unlock.executeQuery()).thenReturn(mock(ResultSet.class));
        when(tryLockResult.next()).thenReturn(true);
    }

    private void lockAvailable(boolean available) throws SQLException {
        when(tryLockResult.getBoolean(1)).thenReturn(available);
    }

    @Test
    void runsJobAndReleasesLockWhenAcquired() throws SQLException {
        lockAvailable(true);

        assertThat(lock.runExclusively("reminders", runs::incrementAndGet)).isTrue();

        assertThat(runs).hasValue(1);
        verify(tryLock).setString(1, "internlink-job:reminders");
        verify(unlock).executeQuery();
        verify(connection).close();
    }

    @Test
    void skipsJobWhenAnotherInstanceHoldsTheLock() throws SQLException {
        lockAvailable(false);

        assertThat(lock.runExclusively("reminders", runs::incrementAndGet)).isFalse();

        assertThat(runs).hasValue(0);
        verify(unlock, never()).executeQuery();
        verify(connection).close();
    }

    @Test
    void releasesLockEvenWhenJobFails() throws SQLException {
        lockAvailable(true);

        assertThatThrownBy(() -> lock.runExclusively("offer-expiry", () -> {
            throw new IllegalStateException("lỗi job");
        })).isInstanceOf(IllegalStateException.class);

        verify(unlock).executeQuery();
        verify(connection).close();
    }

    @Test
    void databaseUnavailableSkipsThisRound() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("pool cạn"));

        assertThat(lock.runExclusively("r2-cleanup", runs::incrementAndGet)).isFalse();
        assertThat(runs).hasValue(0);
    }

    @Test
    void schedulerDoesNothingWithoutTheLock() throws SQLException {
        lockAvailable(false);
        NotificationReminderService service = mock(NotificationReminderService.class);

        new ReminderScheduler(service, lock).tick();

        verifyNoInteractions(service);
        verify(connection, never()).prepareStatement(contains("unlock"));
        verify(connection, atLeastOnce()).prepareStatement(anyString());
    }
}
