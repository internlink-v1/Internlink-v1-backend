package com.internlink.core.shared.time;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * M12: một nguồn múi giờ nghiệp vụ duy nhất (giờ Việt Nam). Mọi phép tính "hôm nay", hạn chót theo ngày,
 * gom nhóm theo ngày đều dùng ZONE thay vì múi giờ mặc định của JVM/máy chủ.
 */
public final class AppTime {
    /** Dạng chuỗi để dùng trong annotation (vd. {@code @Scheduled(zone = AppTime.ZONE_ID)}). */
    public static final String ZONE_ID = "Asia/Ho_Chi_Minh";
    public static final ZoneId ZONE = ZoneId.of(ZONE_ID);

    private AppTime() {
    }

    public static LocalDate today() {
        return LocalDate.now(ZONE);
    }

    /** Ngày theo giờ Việt Nam của một thời điểm (null-safe). */
    public static LocalDate localDate(OffsetDateTime instant) {
        return instant == null ? null : instant.atZoneSameInstant(ZONE).toLocalDate();
    }
}
