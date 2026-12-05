package com.internlink.core.shared.util;

/** Che dữ liệu cá nhân trước khi ghi log (L2): log vẫn đủ để đối chiếu nhưng không lộ email đầy đủ. */
public final class LogMasks {
    private LogMasks() {}

    /** "nguyenvana@ctu.edu.vn" → "n***@ctu.edu.vn"; chuỗi không phải email → "***". */
    public static String email(String email) {
        if (email == null) return "***";
        int at = email.indexOf('@');
        if (at <= 0 || at == email.length() - 1) return "***";
        return email.charAt(0) + "***" + email.substring(at);
    }
}
