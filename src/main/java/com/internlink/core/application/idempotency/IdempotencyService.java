package com.internlink.core.application.idempotency;

import com.internlink.core.infrastructure.persistence.jdbc.JdbcIdempotencyStore;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * Thực thi một thao tác tạo tài nguyên đúng một lần cho mỗi header {@code Idempotency-Key}.
 *
 * <ul>
 *   <li>Khóa mới → chạy thao tác, ghi nhận id tài nguyên.</li>
 *   <li>Khóa đã hoàn tất + cùng nội dung → không chạy lại, trả id cũ ({@code replayed=true}).</li>
 *   <li>Khóa đã dùng cho nội dung khác → 422.</li>
 *   <li>Request đầu còn đang chạy → 409 (client thử lại sau).</li>
 *   <li>Thao tác lỗi → nhả khóa để client sửa và gửi lại cùng khóa.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class IdempotencyService {
    public static final String HEADER = "Idempotency-Key";
    public static final String REPLAYED_HEADER = "Idempotent-Replayed";
    static final Duration TTL = Duration.ofHours(24);
    private static final Pattern KEY_FORMAT = Pattern.compile("[A-Za-z0-9_-]{8,100}");

    private final JdbcIdempotencyStore store;

    public record Outcome(UUID resourceId, boolean replayed) {}

    public Outcome execute(UUID userId, String scope, String key, String requestFingerprint, Supplier<UUID> action) {
        if (key == null || key.isBlank()) {
            return new Outcome(action.get(), false);
        }
        if (!KEY_FORMAT.matcher(key).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Idempotency-Key không hợp lệ (8–100 ký tự: chữ, số, '-', '_').");
        }
        String hash = sha256(requestFingerprint);
        if (store.reserve(userId, scope, key, hash, TTL)) {
            return runReserved(userId, scope, key, action);
        }
        var existing = store.find(userId, scope, key).orElseThrow(() -> inProgress());
        if (!existing.requestHash().equals(hash)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Idempotency-Key này đã được dùng cho một yêu cầu khác.");
        }
        if (!"COMPLETED".equals(existing.status()) || existing.resourceId() == null) {
            throw inProgress();
        }
        return new Outcome(existing.resourceId(), true);
    }

    private Outcome runReserved(UUID userId, String scope, String key, Supplier<UUID> action) {
        UUID resourceId;
        try {
            resourceId = action.get();
        } catch (RuntimeException ex) {
            store.release(userId, scope, key);
            throw ex;
        }
        store.complete(userId, scope, key, resourceId);
        return new Outcome(resourceId, false);
    }

    private static ResponseStatusException inProgress() {
        return new ResponseStatusException(HttpStatus.CONFLICT,
                "Yêu cầu với Idempotency-Key này đang được xử lý, vui lòng thử lại sau giây lát.");
    }

    static String sha256(String value) {
        try {
            var digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
