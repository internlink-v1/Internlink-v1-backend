package com.internlink.core.application.system.impl;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** L10: HTML bài hướng nghiệp được làm sạch ở BE trước khi lưu. */
class CareerGuideHtmlTest {

    @Test
    void removesScriptsEventHandlersAndJavascriptLinks() {
        String dirty = "<p onclick=\"alert(1)\">Xin chào</p><script>alert(2)</script>"
                + "<a href=\"javascript:alert(3)\">bấm</a><img src=x onerror=\"alert(4)\">";

        String clean = CareerGuideHtml.sanitize(dirty);

        assertThat(clean).contains("<p>Xin chào</p>")
                .doesNotContain("script", "onclick", "onerror", "javascript:", "alert");
    }

    @Test
    void keepsEditorFormattingRelativeMediaAndDataImages() {
        String html = "<h2>Tiêu đề</h2><ul><li><strong>Ý 1</strong></li></ul><s>gạch</s><hr>"
                + "<img src=\"/api/v1/media/abc\"><img src=\"data:image/png;base64,AAAA\">"
                + "<a href=\"https://ctu.edu.vn\" target=\"_blank\" rel=\"noopener\">CTU</a>";

        String clean = CareerGuideHtml.sanitize(html);

        assertThat(clean).contains("<h2>Tiêu đề</h2>", "<strong>Ý 1</strong>", "<s>gạch</s>", "<hr>",
                "src=\"/api/v1/media/abc\"", "src=\"data:image/png;base64,AAAA\"", "target=\"_blank\"");
    }

    @Test
    void plainTextIsLeftUntouched() {
        String text = "Điểm a < b & c > d\n- gạch đầu dòng";
        assertThat(CareerGuideHtml.sanitize(text)).isEqualTo(text);
        assertThat(CareerGuideHtml.sanitize(null)).isNull();
    }
}
