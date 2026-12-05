package com.internlink.core.application.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.internlink.core.infrastructure.persistence.jdbc.JdbcIdempotencyStore;
import com.internlink.core.infrastructure.persistence.jdbc.JdbcIdempotencyStore.StoredKey;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

class IdempotencyServiceTest {
    private static final UUID USER = UUID.randomUUID();
    private static final String SCOPE = "job-application:create";
    private static final String KEY = "c0ffee00-1234-4abc-9def-000000000001";

    private final JdbcIdempotencyStore store = mock(JdbcIdempotencyStore.class);
    private final IdempotencyService service = new IdempotencyService(store);
    private final AtomicInteger calls = new AtomicInteger();
    private final UUID created = UUID.randomUUID();

    private UUID action() {
        calls.incrementAndGet();
        return created;
    }

    @Test
    void withoutKeyRunsActionDirectly() {
        var outcome = service.execute(USER, SCOPE, null, "body", this::action);

        assertThat(outcome).isEqualTo(new IdempotencyService.Outcome(created, false));
        assertThat(calls.get()).isEqualTo(1);
        verify(store, never()).reserve(any(), anyString(), anyString(), anyString(), any());
    }

    @Test
    void malformedKeyIsRejected() {
        assertThatThrownBy(() -> service.execute(USER, SCOPE, "bad key!", "body", this::action))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        assertThat(calls.get()).isZero();
    }

    @Test
    void newKeyRunsActionAndCompletes() {
        when(store.reserve(eq(USER), eq(SCOPE), eq(KEY), anyString(), any())).thenReturn(true);

        var outcome = service.execute(USER, SCOPE, KEY, "body", this::action);

        assertThat(outcome.replayed()).isFalse();
        assertThat(outcome.resourceId()).isEqualTo(created);
        verify(store).complete(USER, SCOPE, KEY, created);
    }

    @Test
    void completedKeyWithSameBodyReplaysWithoutRunningAction() {
        UUID previous = UUID.randomUUID();
        when(store.reserve(eq(USER), eq(SCOPE), eq(KEY), anyString(), any())).thenReturn(false);
        when(store.find(USER, SCOPE, KEY)).thenReturn(Optional.of(
                new StoredKey(IdempotencyService.sha256("body"), "COMPLETED", previous)));

        var outcome = service.execute(USER, SCOPE, KEY, "body", this::action);

        assertThat(outcome).isEqualTo(new IdempotencyService.Outcome(previous, true));
        assertThat(calls.get()).isZero();
    }

    @Test
    void sameKeyWithDifferentBodyIsUnprocessable() {
        when(store.reserve(eq(USER), eq(SCOPE), eq(KEY), anyString(), any())).thenReturn(false);
        when(store.find(USER, SCOPE, KEY)).thenReturn(Optional.of(
                new StoredKey(IdempotencyService.sha256("other"), "COMPLETED", UUID.randomUUID())));

        assertThatThrownBy(() -> service.execute(USER, SCOPE, KEY, "body", this::action))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY));
        assertThat(calls.get()).isZero();
    }

    @Test
    void keyStillInProgressIsConflict() {
        when(store.reserve(eq(USER), eq(SCOPE), eq(KEY), anyString(), any())).thenReturn(false);
        when(store.find(USER, SCOPE, KEY)).thenReturn(Optional.of(
                new StoredKey(IdempotencyService.sha256("body"), "IN_PROGRESS", null)));

        assertThatThrownBy(() -> service.execute(USER, SCOPE, KEY, "body", this::action))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void failedActionReleasesKeySoClientCanRetry() {
        when(store.reserve(eq(USER), eq(SCOPE), eq(KEY), anyString(), any())).thenReturn(true);

        assertThatThrownBy(() -> service.execute(USER, SCOPE, KEY, "body", () -> {
                    throw new IllegalStateException("boom");
                }))
                .isInstanceOf(IllegalStateException.class);
        verify(store).release(USER, SCOPE, KEY);
        verify(store, never()).complete(any(), anyString(), anyString(), any());
    }
}
