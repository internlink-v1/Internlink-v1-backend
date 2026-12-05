package com.internlink.core.infrastructure.persistence.jdbc;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.DataSource;

/**
 * M9: khóa phân tán cho tác vụ định kỳ bằng {@code pg_try_advisory_lock} của PostgreSQL. Khi chạy nhiều
 * instance backend, mỗi lượt lịch chỉ một instance được chạy job; các instance khác bỏ qua lượt đó
 * thay vì gửi trùng nhắc nhở/thông báo.
 *
 * <p>Khóa mức session gắn với một kết nối riêng giữ suốt thời gian job chạy (không dùng khóa mức
 * transaction, vì các job tự mở nhiều transaction ngắn bên trong). Nếu instance chết, PostgreSQL đóng
 * kết nối và tự nhả khóa, nên không có khóa "treo".
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ClusterJobLock {
    private final DataSource dataSource;

    /** Chạy {@code job} nếu giành được khóa {@code name}; trả về false nếu instance khác đang chạy. */
    public boolean runExclusively(String name, Runnable job) {
        try (Connection connection = dataSource.getConnection()) {
            if (!call(connection, "SELECT pg_try_advisory_lock(hashtextextended(?,0))", name)) {
                log.debug("Bỏ qua job {}: instance khác đang giữ khóa", name);
                return false;
            }
            try {
                job.run();
                return true;
            } finally {
                call(connection, "SELECT pg_advisory_unlock(hashtextextended(?,0))", name);
            }
        } catch (SQLException e) {
            // Không lấy được kết nối/khóa thì bỏ lượt này; lượt lịch kế tiếp sẽ thử lại.
            log.warn("Không lấy được khóa job {}: {}", name, e.getMessage());
            return false;
        }
    }

    private static boolean call(Connection connection, String sql, String name) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "internlink-job:" + name);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        }
    }
}
