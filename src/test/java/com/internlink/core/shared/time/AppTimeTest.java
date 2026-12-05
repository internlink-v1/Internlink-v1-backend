package com.internlink.core.shared.time;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/** M12: ngày nghiệp vụ tính theo giờ Việt Nam, không theo múi giờ của giá trị/máy chủ. */
class AppTimeTest {

    @Test
    void utcEveningIsNextDayInVietnam() {
        OffsetDateTime utc = OffsetDateTime.of(2026, 3, 1, 18, 30, 0, 0, ZoneOffset.UTC); // 01:30 ngày 2/3 giờ VN
        assertThat(AppTime.localDate(utc)).isEqualTo(LocalDate.of(2026, 3, 2));
        assertThat(utc.toLocalDate()).isEqualTo(LocalDate.of(2026, 3, 1));
    }

    @Test
    void nullSafeAndZoneIdConsistent() {
        assertThat(AppTime.localDate(null)).isNull();
        assertThat(AppTime.ZONE.getId()).isEqualTo(AppTime.ZONE_ID);
    }
}
