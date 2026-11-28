-- Tài liệu hướng dẫn xử lý sự cố phát sinh và câu hỏi thường gặp trong quá trình thực tập trên InternLink.
INSERT INTO assistant_knowledge_documents (id, title, source_url, issued_on, content)
VALUES ('d9b6f2a4-5c31-4e8a-9b12-7f4e8c1a3b77', 'Hướng dẫn xử lý sự cố thực tập và câu hỏi thường gặp (InternLink)', NULL, NULL, $doc$
## Doanh nghiệp phá sản, ngừng hoạt động hoặc cần đổi nơi thực tập
Khi công ty phá sản, ngừng hoạt động hoặc cần đổi nơi thực tập: báo ngay GVHD và Khoa mở hồ sơ sự cố để chuyển trạng thái TRANSFERRED/TERMINATED, sau đó nộp Phiếu tiếp nhận thay thế cho đơn vị mới.

## Nộp trễ Phiếu tiếp nhận thực tập
Nếu quá hạn nộp Phiếu tiếp nhận theo Kế hoạch TTTT: tùy chính sách của kỳ, hệ thống cho phép nộp kèm đánh dấu Trễ hạn (LATE) để Khoa xét hoặc khóa nộp (LOCK); khi bị khóa hãy liên hệ ngay Khoa và VP Trường.

## Không liên hệ được Mentor doanh nghiệp
Nếu không liên hệ được Mentor tại doanh nghiệp hoặc công ty đổi người hướng dẫn: sinh viên báo ngay GVHD và Khoa để phối hợp nhân sự doanh nghiệp phân công hoặc cập nhật lại Mentor mới.

## Nộp phiếu đánh giá giấy M-TT-03
Khi doanh nghiệp chấm điểm trên phiếu giấy M-TT-03 (có chữ ký và mộc đỏ): sinh viên nộp bản giấy cho GVHD đúng hạn; GVHD quét ảnh phiếu lên InternLink để AI đọc điểm 10 tiêu chí và kiểm tra xác nhận.

## Xin tạm hoãn hoặc không thể tiếp tục đợt thực tập
Trường hợp bất khả kháng phải tạm hoãn hoặc ngừng thực tập: liên hệ sớm GVHD và Khoa mở hồ sơ sự cố xử lý PAUSED hoặc TERMINATED, đồng thời làm thủ tục rút học phần hoặc điểm I theo QĐ 3266/QĐ-ĐHCT.
$doc$)
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, content = EXCLUDED.content, updated_at = now();
