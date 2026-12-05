package com.internlink.core.shared.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** L2: email trong log được che, vẫn giữ tên miền để đối chiếu. */
class LogMasksTest {

    @Test
    void masksLocalPartButKeepsDomain() {
        assertThat(LogMasks.email("nguyenvana@ctu.edu.vn")).isEqualTo("n***@ctu.edu.vn");
    }

    @Test
    void invalidOrMissingEmailIsFullyMasked() {
        assertThat(LogMasks.email(null)).isEqualTo("***");
        assertThat(LogMasks.email("khong-phai-email")).isEqualTo("***");
        assertThat(LogMasks.email("@ctu.edu.vn")).isEqualTo("***");
        assertThat(LogMasks.email("abc@")).isEqualTo("***");
    }
}
