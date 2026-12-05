package com.internlink.core.application.system.impl;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;

import java.util.regex.Pattern;

/**
 * L10: làm sạch HTML bài hướng nghiệp ở BE (defense in depth, FE vẫn DOMPurify khi hiển thị). Giữ các thẻ
 * mà trình soạn TipTap sinh ra (tiêu đề, danh sách, trích dẫn, code, liên kết, ảnh), bỏ script, iframe,
 * thuộc tính on*, và liên kết javascript:.
 */
final class CareerGuideHtml {
    private CareerGuideHtml() {}

    /** Cùng quy tắc với FE (media-rich-content): có thẻ HTML thì hiển thị như HTML, không thì như văn bản. */
    private static final Pattern LOOKS_LIKE_HTML = Pattern.compile("<[a-z][\\s\\S]*>", Pattern.CASE_INSENSITIVE);

    private static final Safelist ALLOWED = Safelist.relaxed()
            .addTags("s", "hr", "span")
            .addAttributes(":all", "class", "style")
            .addAttributes("a", "target", "rel")
            .addProtocols("img", "src", "data")
            .preserveRelativeLinks(true);

    // Chỉ dùng để Jsoup phân giải link tương đối (/api/v1/media/...); link vẫn được giữ dạng tương đối.
    private static final String BASE_URI = "https://internlink.invalid/";

    static String sanitize(String content) {
        if (content == null) return null;
        // Văn bản thuần/markdown: FE hiển thị như text (React tự escape). Không đưa qua Jsoup để khỏi
        // biến "a < b" hay "&" thành thực thể HTML hiện nguyên văn.
        if (!LOOKS_LIKE_HTML.matcher(content).find()) return content;
        Document.OutputSettings output = new Document.OutputSettings().prettyPrint(false);
        return Jsoup.clean(content, BASE_URI, ALLOWED, output);
    }
}
