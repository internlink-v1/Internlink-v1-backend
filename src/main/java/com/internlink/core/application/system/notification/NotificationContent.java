package com.internlink.core.application.system.notification;

import java.util.Locale;

/**
 * Chuẩn hóa nội dung thông báo cho vừa cột DB thay vì ném lỗi. Thông báo là hiệu ứng phụ của nghiệp vụ
 * (công bố kết quả, mời phỏng vấn…): tiêu đề quá dài vì tên vị trí dài không được làm hủy cả nghiệp vụ.
 */
public record NotificationContent(String type, String title, String message) {

    public static final int MAX_TYPE = 50;      // notifications.notification_type VARCHAR(50)
    public static final int MAX_TITLE = 255;    // notifications.title VARCHAR(255)
    public static final int MAX_MESSAGE = 50_000;
    static final String FALLBACK_TYPE = "GENERAL";
    static final String FALLBACK_TITLE = "Thông báo";

    public static NotificationContent of(String type, String title, String message) {
        String safeMessage = truncate(message == null ? "" : message, MAX_MESSAGE);
        String safeTitle = title == null || title.isBlank() ? FALLBACK_TITLE : truncate(title.strip(), MAX_TITLE);
        return new NotificationContent(normalizeType(type), safeTitle, safeMessage);
    }

    /** Mã loại chỉ gồm A-Z, 0-9, _ (tối đa 50 ký tự); mã hỏng thì dùng GENERAL. */
    static String normalizeType(String type) {
        if (type == null) return FALLBACK_TYPE;
        String cleaned = type.strip().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9_]", "_");
        if (cleaned.replace("_", "").isEmpty()) return FALLBACK_TYPE;
        return cleaned.length() > MAX_TYPE ? cleaned.substring(0, MAX_TYPE) : cleaned;
    }

    /** Cắt theo số ký tự thật (code point, như VARCHAR của PostgreSQL), thêm "…" ở cuối. */
    static String truncate(String value, int max) {
        if (value.codePointCount(0, value.length()) <= max) return value;
        int end = value.offsetByCodePoints(0, max - 1);
        return value.substring(0, end) + "…";
    }
}
