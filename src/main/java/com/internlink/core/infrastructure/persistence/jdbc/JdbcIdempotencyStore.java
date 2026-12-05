package com.internlink.core.infrastructure.persistence.jdbc;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/** Lưu trữ khóa idempotency (bảng {@code idempotency_keys}). Chỉ làm SQL, không chứa nghiệp vụ. */
@Repository
@RequiredArgsConstructor
public class JdbcIdempotencyStore {
    private final JdbcTemplate jdbc;

    public record StoredKey(String requestHash, String status, UUID resourceId) {}

    /**
     * Giữ chỗ khóa ở trạng thái IN_PROGRESS. Trả false nếu khóa (còn hạn) đã tồn tại.
     * Khóa hết hạn được dọn trước để có thể dùng lại.
     */
    public boolean reserve(UUID userId, String scope, String key, String requestHash, Duration ttl) {
        jdbc.update(
                "DELETE FROM idempotency_keys WHERE user_id=? AND scope=? AND idem_key=? AND expires_at < NOW()",
                userId, scope, key);
        return jdbc.update(
                        """
                        INSERT INTO idempotency_keys(id,user_id,scope,idem_key,request_hash,status,expires_at)
                        VALUES(?,?,?,?,?,'IN_PROGRESS',NOW() + (? * INTERVAL '1 second'))
                        ON CONFLICT (user_id,scope,idem_key) DO NOTHING
                        """,
                        UUID.randomUUID(), userId, scope, key, requestHash, ttl.toSeconds())
                > 0;
    }

    public Optional<StoredKey> find(UUID userId, String scope, String key) {
        return jdbc.query(
                        "SELECT request_hash,status,resource_id FROM idempotency_keys"
                                + " WHERE user_id=? AND scope=? AND idem_key=?",
                        (rs, i) -> new StoredKey(
                                rs.getString("request_hash"),
                                rs.getString("status"),
                                rs.getObject("resource_id", UUID.class)),
                        userId, scope, key)
                .stream()
                .findFirst();
    }

    public void complete(UUID userId, String scope, String key, UUID resourceId) {
        jdbc.update(
                "UPDATE idempotency_keys SET status='COMPLETED', resource_id=?"
                        + " WHERE user_id=? AND scope=? AND idem_key=?",
                resourceId, userId, scope, key);
    }

    public void release(UUID userId, String scope, String key) {
        jdbc.update(
                "DELETE FROM idempotency_keys WHERE user_id=? AND scope=? AND idem_key=? AND status='IN_PROGRESS'",
                userId, scope, key);
    }

    public int deleteExpired() {
        return jdbc.update("DELETE FROM idempotency_keys WHERE expires_at < NOW()");
    }
}
