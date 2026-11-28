-- Bổ sung 6 đề cương học phần thực tập CTU vào kho tri thức trợ lý CapyLink.
-- Trích xuất tự động từ docs/file_decuong/*.pdf, chuẩn hóa font, gộp mục 1-3 và mở rộng ký hiệu TC.

INSERT INTO assistant_knowledge_documents (id, title, source_url, issued_on, content)
VALUES ('771fa221-d6d6-58c0-be20-c0054d2cdb2a', 'Đề cương học phần Thực tập doanh nghiệp - Kỹ thuật phần mềm (CT458)', NULL, NULL, $doc$
## Thông tin chung và điều kiện tiên quyết
Tên học phần : Thực tập doanh nghiệp - Kỹ thuật phần mềm (Internship for
Software Engineering)
- Mã số học phần : CT458
- Số tín chỉ học phần : 05 tín chỉ
- Số tiết học phần : 150 tiết thực tế.
Điều kiện
- Điều kiện tiên quyết: ≥120 tín chỉ (TC)
- Điều kiện song hành:
Đơn vị phụ trách học phần:
- Khoa : Khoa Công nghệ phần mềm
- Trường: Trường Công nghệ Thông tin và Truyền thông
## 4. Mục tiêu của học phần
Hoàn thành học phần này, sinh viên có thể:
Mục
tiêu
Nội dung mục tiêu CĐR CTĐT
4.1 Hiểu được tầm quan trọng của yêu cầu về tính kỷ luật khi
làm việc trong môi trường thực tế.
2.3a, 2.3b
4.2 Có khả năng phân tích được các bài toán thực tế, từ đó mô
hình hóa bài toán và vận dụng kiến thức đã học để thiết kế
giải pháp.
2.1.3a, 2.1.3b,
2.2.1a
4.3 Có khả năng học các mô hình, kỹ thuật, công nghệ mới, và
có nhận thức về sự cần thiết để phấn đấu học tập.
2.2.2b, 2.3a
4.4 Có kỹ năng thích ứng, giao tiếp và làm việc nhóm 2.2.2a, 2.2.2b,
2.2.2c
4.5 Có khả năng trình bày và lập báo cáo kết quả đúng quy
cách, rõ ràng, dễ hiểu.
2.2.2a, 2.2.1b,
2.2.2c

## 5. Chuẩn đầu ra của học phần
CĐR
HP
Nội dung chuẩn đầu ra Mục
tiêu
CĐR
CTĐT
Kiến thức
CO1 Hiểu được tầm quan trọng của yêu cầu về tính kỷ luật khi 4.1 2.3a,

làm việc trong môi trường thực tế. 2.3b
CO2 Biết cách thích ứng với môi trường, giao tiếp hiệu quả với
các thành viên khác trong nhóm làm việc.
4.4,
4.5
2.2.2a,
2.2.2b,
2.2.2c
Kỹ năng
CO3 Có khả năng hiểu và áp dụng các lý thuyết, mô hình, và
công nghệ hiện có làm cơ sở cho việc xác định, phân tích
và đánh giá vấn đề, thiết kế, cài đặt, đảm bảo chất lượng
và kiểm thử, bảo trì và lập tài liệu cho phần mềm.
4.2 2.1.3a,
2.1.3b,
2.2.1a
CO4 Có khả năng học các mô hình, kỹ thuật, công nghệ mới, và
có nhận thức về sự cần thiết để phấn đấu học tập.
4.3,
4.4
2.2.2a,
2.2.2b,
2.2.2c,
2.3a,
2.3b
CO5 Có khả năng làm việc độc lập và làm việc theo nhóm để
tạo ra các sản phẩm có chất lượng.
4.5 2.2.2a,
2.2.2b,
2.2.2c
CO6 Có khả năng mô tả vấn đề và giải pháp bằng một báo cáo
có cấu trúc tốt, rõ ràng, dễ hiểu.
4.6 2.2.2a,
2.2.1b,
2.2.2c
Thái độ/Mức độ tự chủ và trách nhiệm
CO7 Có ý thức kỷ luật cao: thực hiện đúng nội quy của Khoa và
của cơ quan/công ty mà sinh viên đến thực tập; chấp hành
giờ giấc làm việc; có thái độ giao tiếp tốt với cán bộ của cơ
quan/công ty; tích cực trong công việc; thường xuyên báo
cáo tiến độ công việc cho cán bộ hướng dẫn.
4.1,
4.7
2.2.2b,
2.2.2c,
2.3a,
2.3b
CO8 Có tinh thần học tập để nâng cao khả năng chuyên môn,
nghiệp vụ: cố gắng học tập, tìm tòi để đáp ứng được yêu
cầu của công việc được giao; biết lắng nghe ý kiến đóng
góp của tập thể và thành viên khác để rút kinh nghiệm cải
thiện bản thâ n; chủ động đề xuất, có sáng kiến và năng
động trong công việc.
4.3,
4.4,
4.5,
4.7
2.2.2a,
2.2.2b,
2.2.2c,
2.3a,
2.3b
## 5. Mô tả tóm tắt nội dung học phần
Sinh viên sẽ trải qua 8 tuần thực tập trong môi trường làm việc thực tế. Mục đích của
đợt thực tập này là để giúp sinh viên: (1) củng cố kiến thức đã được trang bị trong nhà
trường, vận dụng những kiến thức đó và kết hợp với kiến thức mới vào việc phát triển
phần mềm thực tế, (2) rèn luyện kỹ năng thực hành kỹ thuật phần mềm , tích lũy kinh
nghiệm làm việc thông qua việc thực hiện các công việc thực tiễn mà cơ quan/công ty
tiếp nhận sinh viên thực tập giao cho, (3) rèn luyện ý thức chấp hành kỷ luật lao động,
thái độ giao tiếp với mọi người, phát huy tinh thần học hỏi, chủ động sáng tạo trong
công việc giải quyết các vấn đề của thực tiễn, lao động và cuộc sống. Kết quả thực tập

sẽ được đánh giá phù hợp với các m ục tiêu của chương trình đào tạo ngành Kỹ thuật
phần mềm.
## 6. Cấu trúc nội dung học phần
6.1. Lý thuyết
STT Nội dung Số tiết CĐR HP
1 Các tài liệu h ọc tập chứa đựng kiến thức lý thuyết,
hướng dẫn thực hành, hướng dẫn lập trình, ..., được
cung cấp bởi các bộ hướng dẫn để sinh viên tự đọc.
CO3
6.2. Thực hành
STT Nội dung Số tiết CĐR HP
1 Tiến hành thực hiện công việc được giao Tất cả CO

2 Viết báo cáo Tất cả CO
## 7. Phương pháp giảng dạy
- Lý thuyết: Cán bộ hướng dẫn sẽ cung cấp hoặc giới thiệu các tài liệu học tập cần
thiết để sinh viên tự học.
- Thực hành: Sinh viên sẽ thực hiện các công việc được cán bộ hướng dẫn giao.
## 8. Nhiệm vụ của sinh viên
Sinh viên phải thực hiện các nhiệm vụ như sau:
- Đăng ký thực tập thực tế và đóng học phí (học kỳ hè) như những môn học khác.
Nếu không đăng ký thì kết quả thực tập thực tế sẽ không được công nhận.
- Tham dự buổi họp sinh viên để nghe phổ biến các qui định và xem danh sách
phân công chính thức nơi thực tập. Sinh viên nhận các giấy tờ có liên quan để đi
thực tập.
- Thực tập ở cơ quan/công ty theo đúng thời gian và nội dung công việc được giao.
- Nộp một quyển báo cáo thực tập về cho cán bộ hướng dẫn ở Khoa s au khi kết
thúc đợt thực tập (mỗi sinh viên viết một quyển báo cáo).
## 9. Đánh giá kết quả học tập của sinh viên
9.1. Cách đánh giá
Sinh viên được đánh giá tích lũy học phần như sau:
TT Điểm thành
phần
Quy định Trọn
g số
CĐR
HP
1 Điểm do cán bộ
hướng dẫn tại cơ
quan/công ty
chấm trong Phiếu
đánh giá kết quả
thực tập
Tổng điểm từ 0-10.0, cụ thể như sau:

I. Tinh thần kỷ luật: 4.0đ
I.1. Thực hiện nội quy cơ quan: 1.0đ
I.2. Chấp nhận giờ giấc làm việc: 1.0đ
I.3. Thái độ giao tiếp với cán bộ trong cơ
quan: 1.0đ
I.4. Tích cực trong công việc: 1.0đ
CO1-
CO2,
CO7-
CO8

II. Khả năng chuyên môn, nghiệp vụ:
3.0đ
II.1. Đáp ứng yêu cầu công việc: 1.0đ
II.2. Tinh thần học hỏi nâng cao trình độ
chuyên môn, nghiệp vụ: 1.0đ
II.3. Có đề xuất, sáng kiến, năng động
trong công việc: 1.0đ

60%
CO3-
CO5
III. Kết quả công tác: 3.0đ
III.1. Báo cáo tiến độ công việc cho cán bộ
hướng dẫn mỗi tuần 1 lần: 1.0đ
III.2. Hoàn thành công việc được giao: 1.0đ
III.3. Kết quả công việc có đóng góp cho cơ
quan nơi thực tập: 1.0đ
Tất cả
các
CĐR
2 Điểm do cán bộ
hướng dẫn tại
Khoa chấm trong
Phiếu đánh giá
báo cáo kết quả
thực tập
Tổng điểm từ 0-10.0, cụ thể như sau:

40%

I. Hình thức trình bày: 1.0đ
I.1 Đúng định dạng của Khoa: 0.5đ
I.2 Trình bày mạch lạc súc tích, không có
lỗi chính tả: 0.5đ
CO6
II. Phiếu theo dõi: 4.75đ
II.1. Có lịch làm việc đầy đủ cho 8 tuần:
0.25đ
II.2. Số buổi thực tập tại cơ quan trong 1
tuần >=6: 1.0đ
II.3. Hoàn thành tốt kế hoạch công tác đã
được ghi trong lịch làm việc. Cách
tính= (Điểm cộng từ các cán bộ
hướng dẫn/100)x3.5: 3.5đ
Tất cả
các
CĐR
III. Nội dung thực tập (quyển báo cáo):
4.25đ
III.1. Có được sự hiểu biết tốt về cơ quan –
nơi thực tập: 0.5đ
III.2. Phương pháp thực hiện phù hợp với
nội dung công việc được giao: 1.0đ
III.3. Kết quả củng cố lý thuyết: 0.5đ
III.4. Kết quả rèn luyện kỹ năng thực hành:
0.5đ
III.5. Kinh nghiệm thực tiễn thu nhận được:
0.5đ
III.6. Kết quả công việc có đóng góp cho cơ
quan nơi thực tập: 1.25đ

VI. Điểm trừ: -2.0đ
VI.1. Không tham dự buổi phổ biến Thực
tập thực tế: -1.0đ
VI.2. Không gửi phiếu giao việc về Khoa
đúng hạn: -1.0đ
CO1,
CO7

9.2. Cách tính điểm
- Điểm do cán bộ hướng dẫn tại cơ quan/công ty và cán bộ hướng dẫn tại Khoa
được chấm theo thang điểm 10 (từ 0 đến 10), làm tròn đến một chữ số thập phân.
- Điểm học phần là tổng điểm của tất cả các điểm đánh giá thành phần của học
phần nhân với trọng số tương ứng. Điểm học phần theo thang điểm 10 làm tròn
đến một chữ số thập phân, sau đó được quy đổi sang điểm chữ và điểm số theo
thang điểm 4 theo quy định về công tác học vụ của Trường.
## 10. Tài liệu học tập
Thông tin về tài liệu Số đăng ký cá biệt
[1] Tài liệu học tập: các sách, giáo trình, trang web cần thiết cho
công việc của sinh viên sẽ do các cán bộ hướng dẫn giới thiệu.

Cần Thơ, ngày 23 tháng 04 năm 2023

TRƯỞNG KHOA
$doc$)
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, content = EXCLUDED.content, updated_at = now();

INSERT INTO assistant_knowledge_documents (id, title, source_url, issued_on, content)
VALUES ('2248daad-adad-5d12-abb6-fa6a75810839', 'Đề cương học phần Thực tập thực tế An toàn thông tin (CT493)', NULL, NULL, $doc$
## Thông tin chung và điều kiện tiên quyết
Tên học phần: Thực tập thực tế An toàn thông tin
(Internships in Information Security)
- Mã số học phần: CT493
- Số tín chỉ học phần: 5 tín chỉ
- Số tiết học phần: 250 đi thực tế.
Điều kiện:
- Điều kiện tiên quyết: số tín chỉ đã tích lũy ≥ 120 và đã tích lũy các học phần Lập trình Web
(CT…), An ninh mạng (CT211), Phân tích và thiết kế hệ thống (CT296), Thiết kế và cài
đặt mạng (CT335)
- Điều kiện song hành:
Đơn vị phụ trách học phần:
- Bộ môn: Mạng máy tính và truyền thông
- Khoa: Công Nghệ Thông Tin và Truyền Thông
## 4. Mục tiêu của học phần
Mục
tiêu Nội dung mục tiêu CĐR CTĐT
4.1 Hệ thống các kiến thức cơ sở và chuyên ngành đã học trong chương trình đào tạo. 2.1.2b,c,d; 2.1.3b,c,d
4.2 Vận dụng kỹ năng thực hành vào thực tiễn 2.2.1b,c
4.3 Vận dụng kỹ năng mềm trong thực tế làm việc 2.2.2
4.4 Làm quen với tính chuyên nghiệp của ngành nghề trong thực tế 2.3
## 5. Chuẩn đầu ra của học phần
CĐR
HP Nội dung chuẩn đầu ra Mục tiêu CĐR CTĐT
Kiến thức
CO1
Củng cố các kiến thức cơ sở và chuyên ngành đã được
trang bị trong nhà trường và vận dụng những kiến thức
đó vào thực tế.
4.1 2.1.2bcd 2.1.3bcd
Kỹ năng
CO2
Rèn luyện kỹ năng thực hành thông qua việc thực hiện
các công việc thực tiễn mà cơ quan tiếp nhận sinh viên
thực tập giao cho.
4.2 2.2.1b,c
CO3 Đọc và nghiên cứu tài liệu kỹ thuật (nếu có yêu cầu) 4.3 2.2.2a
CO4 Giao tiếp với mọi người trong cơ quan 4.3 2.2.2b
CO5 Làm việc nhóm hiệu quả 4.3 2.2.2b
CO6 Báo cáo kết quả thực tập Trình bày một quyển báo cáo thực tập. 4.3 2.2.2c
Mức độ tự chủ và trách nhiệm

CĐR
HP Nội dung chuẩn đầu ra Mục tiêu CĐR CTĐT
CO7 Rèn luyện ý thức chấp hành kỷ luật lao động 4.4 2.3ab
CO8
Phát huy tinh thần học hỏi, chủ động sáng tạo trong việc
giải quyết các vấn đề của thực tiễn sản xuất, lao động và
cuộc sống
4.4 2.3a
CO9 Hiểu được trách nhiệm với nghề nghiệp sau này 4.4 2.3a
## 6. Mô tả tóm tắt nội dung học phần
Trong chương trình đào tạo chuyên ngành An toàn thông tin, sinh viên phải trải qua 8 tuần
thực tập thực tế nhằm để sinh viên : vận dụng kiến thức được trang bị trong nhà trường vào thực
tế ; rèn luyện kỹ năng thực hành thông qua việc thực hiện các công việc thực tiễn ; rèn luyện ý
thức chấp hành kỷ luật lao động ; học tập kinh nghiệm về giao tiếp với mọi người, làm việc
trong môi trường tương tác . Tùy theo các chuyên ngành và yêu cầu của nơi thực tập mà sinh
viên có nội dung thực tập tương ứng. Sau khi kết thúc đợt thực tập mỗi sinh viên/ nhóm sinh
viên thực tập phải nộp một báo cáo thực tập theo mẫu báo cáo thực tập.
## 7. Cấu trúc nội dung học phần
Nội dung thực tập phải đạt ít nhất 1 trong các công việc sau:
- Tham gia thiết kế, lắp đặt, cấu hình các mạng LAN, WAN.
- Cấu hình các dịch vụ Internet trên Server và Client.
- Nghiên cứu, cài đặt các giải pháp an ninh mạng.
- Xây dựng cơ chế an toàn cho ứng dụng mạng, hệ thống thông tin.
- Lập trình Web, xây dựng ứng dụng phân tán, IoT, …
Ngoài ra, sinh viên còn có thể tham gia các hoạt động khác như:
- Tin học hóa văn phòng
- Lắp ráp, cài đặt, cấu hình và sửa chữa các hệ thống máy tính.
- Tìm hiểu các công nghệ mới, giải pháp CNTT mới.
## 8. Phương pháp giảng dạy
Cán bộ hướng dẫn tại cơ quan thực tập hỗ trợ chuyên môn để sinh viên giải quyết các vấn đề,
công việc trong thời gian thực tập.
## 9. Nhiệm vụ của sinh viên
Sinh viên phải thực hiện các nhiệm vụ như sau:
- Lập kế hoạch thực tập theo quy định.
- Tham dự đủ số tuần quy định của thời gian thực tập.
- Hoàn thành các công việc được giao từ cán bộ hướng dẫn của cơ quan tiếp nhận thực tập.
- Nộp quyển báo thực tập vào cuối kỳ.
## 10. Đánh giá kết quả học tập của sinh viên
10.1. Cách đánh giá
Sinh viên được đánh giá tích lũy học phần như sau:
TT Điểm thành phần Quy định Trọng số CĐR HP

TT Điểm thành phần Quy định Trọng số CĐR HP
1 Điểm đánh giá của
cán bộ hướng dẫn
thực tập
- Hoàn thành các công việc được
giao.
- Thực tập đủ thời gian.
- Ý thức kỷ luật tại cơ quan
- Mối quan hệ tại cơ quan
50% CO2; CO3;
CO4; CO5;
CO7; CO8;
CO9
2 Quyển báo cáo - Đúng định dạng.
- Đã có điểm đánh giá của CBHD
TTTT.
- Đúng đề cương thực tập.
50% CO1; CO2;
CO5; CO6
10.2. Cách tính điểm
- Điểm đánh giá thành phần và điểm thi kết thúc học phần được chấm theo thang điểm 10 (từ
0 đến 10), làm tròn đến một chữ số thập phân.
- Điểm học phần là tổng điểm của tất cả các điểm đánh giá thành phần của học phần nhân với
trọng số tương ứng. Điểm học phần theo thang điểm 10 làm tròn đến một chữ số thập phân,
sau đó được quy đổi sang điểm chữ và điểm số theo thang điểm 4 theo quy định về công tác
học vụ của Trường.
## 11. Tài liệu học tập
Cán bộ hướng dẫn thực tập tại cơ quan sẽ cung cấp hoặc giới thiệu cho
sinh viên.
## 12. Hướng dẫn sinh viên tự học
Cán bộ hướng dẫn tại cơ quan hướng dẫn tùy thuộc vào từng
nội dung công việc tại nơi tiếp nhận sinh viên.
Cần Thơ, ngày 28 tháng 12 năm 2021
TL. HIỆU TRƯỞNG TRƯỞNG BỘ MÔN
TRƯỞNG KHOA

Nguyễn Hữu Hòa Đỗ Thanh Nghị
$doc$)
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, content = EXCLUDED.content, updated_at = now();

INSERT INTO assistant_knowledge_documents (id, title, source_url, issued_on, content)
VALUES ('11c614ac-32fa-538e-a676-3c160a7c31ce', 'Đề cương học phần Thực tập doanh nghiệp - Hệ thống thông tin (CT511)', NULL, NULL, $doc$
## Thông tin chung và điều kiện tiên quyết
Tên học phần: Thực tập doanh nghiệp - HTTT
- Mã số học phần: CT511
- Số tín chỉ học phần: 5 tín chỉ
- Số tiết học phần: 150 tiết thực tập thực tế.
Điều kiện:
- Điều kiện tiên quyết: >125 tín chỉ (TC), CT296 và CT430.
Đơn vị phụ trách học phần:
- Bộ môn: Hệ thống thông tin
- Khoa/Viện/Trung tâm/Bộ môn: Công nghệ Thông tin & Truyền thông
## 4. Mục tiêu của học phần
Mục
tiêu Nội dung mục tiêu CĐR CTĐT
4.1
- Cùng cố và hoàn thiện kiến thức, khả năng phân tích và quản
trị yêu cầu người dùng cho một hệ thống thông tin.
- Nâng cao khả năng tiếp cận các kỹ thuật, công nghệ mới được
vận dụng tại cơ quan, tổ chức, công ty tư vấn và phát triển phần
mềm.
2.2.1.a;
2.2.1.b;
2.2.1.c
4.2
- Khả năng đánh giá, lựa chọn và triển khai giải pháp công nghệ
phù hợp với yêu cầu của cơ quan, tổ chức.
- Khả năng thiết kế các thành phần của một hệ thống thông tin.
- Khả năng thiết kế các thuật toán để giải quyết vấn đề của một
hệ thống thông tin.
- Khả năng thiết kế các giao diện người - máy từ đơn giản đến
phức tạp của một hệ thống thông tin.
- Khả năng lập trình để xây dựng một hệ thống thông tin.
2.2.1.a;
2.2.1.b;
2.2.1.c
4.3
- Khả năng giao tiếp, làm việc nhóm.
- Khả năng xây dựng tài liệu kỹ thuật về hệ thống xây dựng và
thuyết trình, giới thiệu về hệ thống đã xây dựng.
- Khả năng giao tiếp thông dụng và đọc hiểu các tài liệu chuyên
ngành bằng tiếng Anh.
2.2.2.a;
2.2.2.b;
2.2.2.c
4.4
- Hình thành đạo đức nghề nghiệp, ý thức kỹ luật và tinh thần
trách nhiệm.
- Khả năng xây dựng kế hoạch, quản lý tốt các công việc và
chấp hành sự phân công của người quản lý.
2.2.3.a;
2.2.3.b;
2.2.3.c

Mục
tiêu Nội dung mục tiêu CĐR CTĐT
- Ý thức hoàn thành tốt nhiệm vụ được giao và định hướng
phát triển nghề nghiệp cho bản thân.
## 5. Chuẩn đầu ra của học phần
CĐR
HP Nội dung chuẩn đầu ra Mục tiêu CĐR CTĐT
Kỹ năng
CO1 Có khả năng phân tích hệ thống thông tin. 4.1
2.2.1.a;
2.2.1.b;
2.2.1.c
CO2
Có khả năng tiếp cận các kỹ thuật, công nghệ mới được
vận dụng tại cơ quan, tổ chức, công ty tư vấn và phát
triển phần mềm nơi sinh viên thực tập để xây dựng hệ
thống thông tin.
4.1
2.2.1.a;
2.2.1.b;
2.2.1.c
CO3 Có khả năng đánh giá, lựa chọn giải pháp công nghệ để triển khai một hệ thống thông tin hoàn chỉnh. 4.2 2.2.1.a; 2.2.1.b; 2.2.1.c
CO4 Hoàn thiện khả năng giao tiếp, làm việc nhóm. 4.2
2.2.1.a;
2.2.1.b;
2.2.1.c
CO5 Có khả năng viết tài liệu phân tích, thiết kế hệ thống theo mẫu và thuyết trình về hệ thống xây dựng được. 4.2 2.2.1.a; 2.2.1.b; 2.2.1.c
CO6 Có khả năng giao tiếp thông dụng và đọc hiểu các tài liệu chuyên ngành bằng tiếng Anh. 4.3
2.2.2.a;
2.2.2.b;
2.2.2.c
Thái độ/Mức độ tự chủ và trách nhiệm
CO7 Có đạo đức nghề nghiệp, có ý thức kỹ luật và tinh thần trách nhiệm trong công việc được giao. 4.4
2.2.3.a;
2.2.3.b;
2.2.3.c
CO8 Có khả năng xây dựng kế hoạch và quản lý tốt các công
việc và chấp hành sự phân công của người quản lý.
4.4
2.2.3.a;
2.2.3.b;
2.2.3.c
CO9 Ý thức chủ động thực hiện tốt các công việc đề ra và định hướng phát triển nghề nghiệp cho bản thân. 4.4
2.2.3.a;
2.2.3.b;
2.2.3.c

## 6. Mô tả tóm tắt nội dung học phần
Học phần này là cơ hội để sinh viên vận dụng những kiến thức (lý thuyết, thực
hành) mà mình đã học tại trường vào giải quyết những vấn đề thực tiễn trong lĩnh vực
hệ thống thông tin tại các đơn vị, tổ chức, doanh nghiệp hoạt động trong lĩnh vực máy
tinh và công nghệ thông tin nói chung hoặc có ứng dụng công nghệ thông tin trong
hoạt động của mình. Sinh viên sẽ được rèn luyện kỹ năng phân tích vấn đề, đánh giá
hiện trạng các hệ thống đang được triển khai tại đơn vị, tổ chức, doanh nghiệp từ đó
tìm ra hướng giải quyết phù hợp cho yêu cầu mới. Làm việc trong môi trường thực tế
sẽ giúp sinh viên hoàn thiện các kỹ năng còn thiếu, còn yếu như kỹ năng làm việc
nhóm, kỹ năng vận dụng, tổng hợp các kiến thức đã học, kỹ năng chủ động, sáng tạo
trong công việc. Cơ quan tiếp nhận sinh viên thực tập sẽ đánh giá, nhận xét về năng
lực cùng khối lượng công việc được hoành thành so với yêu cầu đặt ra ban đầu. Song
hành với đó là các đánh giá có yếu tố chuyên môn của giảng viên hướng dẫn.
## 7. Cấu trúc nội dung học phần
Nội dung Số tiết CĐR HP
Nội dung 1. Viết đề cương và lập kế hoạch thực hiện 10 CO7 - CO8
Nội dung 2. Thực hiện công việc theo yêu cầu của
nơi thực tập
Nội dung công việc cụ thể sẽ do cán bộ
hướng dẫn thực tập tại đơn vị tiếp nhận
sinh viên giao phó, tuy nhiên cần xoay
quanh các chủ đề sau:
- Ứng dụng, triển khai các hệ thống thông
tin phục vụ quản lý, điều hành tại một đơn
vị, tổ chức.
- Tham giá các dự án phát triển phần
mềm, các dự án tư vấn, chuyển giao công
nghệ của đơn vị.
- Phân tích, thiết kế, xây dựng hệ thống
thông tin phục vụ tiến trình chuyển đổi số
theo nhu cầu của đơn vị.
- Xây dựng hoàn chỉnh hoặc một số mô-
đun của hệ thống theo yêu cầu của đơn vị
thuộc các lĩnh vực: hệ thống thông tin
quản lý; thương mại điện tử; hệ thống
quản lý và truy xuất nguồn gốc; hệ thống
thông tin địa lý; hệ thống thông minh cho:
giáo dục, y tế, nông nghiệp, thủy sản …
CO1- CO9.

Nội dung 3. Viết báo cáo kết quả thực tập thực tế 30 CO5
## 8. Phương pháp giảng dạy
- Thảo luận
- Hướng dẫn thực tập thực tế
## 9. Nhiệm vụ của sinh viên
Sinh viên phải thực hiện các nhiệm vụ như sau:

- Đảm bảo đúng thời gian thực tập tại đơn vị.
- Tuân thủ quy định, nội quy của đơn vị.
- Thực hiện công việc theo phiếu giao việc của cán bộ hướng dẫn thực tập tại đơn
vị.
- Tích cực, chủ động trong việc tìm kiếm giải pháp để hoàn thành tốt nhất công việc
được giao.
- Báo cáo định kỳ hàng tuần (hoặc theo yêu cầu cụ thể của cán bộ hướng dẫn) kết
quả công việc với cán bộ hướng dẫn thực tập tại đơn vị.
- Viết báo cáo công việc thực hiện theo mẫu quy định của Khoa Công nghệ Thông
tin & Truyền thông.
- Nộp lại phiếu đánh giá của cán bộ hướng dẫn thực tập tại đơn vị vào cuối đợt thực
tập.
## 10. Đánh giá kết quả học tập của sinh viên
10.1. Cách đánh giá
Sinh viên được đánh giá tích lũy học phần theo quy định về đánh giá học phần thực
tập doanh nghiệp của Khoa Công nghệ Thông tin & Truyền thông.
10.2. Cách tính điểm
- Điểm đánh giá thành phần và điểm thi kết thúc học phần được chấm theo thang
điểm 10 (từ 0 đến 10), làm tròn đến một chữ số thập phân.
- Điểm học phần là tổng điểm của tất cả các điểm đánh giá thành phần của học phần
nhân với trọng số tương ứng. Điểm học phần theo thang điểm 10 làm tròn đến một
chữ số thập phân, sau đó được quy đổi sang điểm chữ và điểm số theo thang điểm
4 theo quy định về công tác học vụ của Trường.
## 11. Tài liệu học tập
Thông tin về tài liệu Số đăng ký cá biệt
[1] Bergmann, Sebastian. Real-world solutions for developing high-
quality PHP frameworks and applications. Indianapolis, IN: Wiley
Pub., 2011
MOL.079192
MON.053041
[2] Phan Tấn Tài. Giáo trình phân tích thiết kế hệ thống thông tin.
Trường Đại học Cần Thơ, 2010
MOL.060903,
MOL.060904,
MOL.060905,
MOL.060906,
MOL.060907,
MOL.060908,
MOL.060909
[3] Nguyễn, Hữu Hòa, Hoàng, Minh Trí, Hồ, Văn Tú. Giáo trình lập
trình .Net. Thông tin xb: Cần Thơ: Nxb. Đại học Cần Thơ, 2017.
CNTT.003906-
CNTT.003910
MOL.083582-
MOL.083584
MON.058572-
MON.058573
[4] Nguyễn Thanh Hải, Nguyễn Thái Nghe, Phạm Thị Ngọc Diễm.
Giáo trình Nghiệp vụ thông minh 2021. ISBN: 978-604-965-592-0. MOL.092004,

MOL.092005,
MOL.092006,
MOL.092008,
MON.066022
[5] HBR's 10 must reads : On AI, analytics, and the new machine
age. Boston: Harvard Business Review Press, 2019
MON.063917
Tài liệu cần thiết cho công việc có thể sẽ được cán bộ hướng dẫn thực tập tại đơn
vị, giảng viên hướng dẫn tại trường cung cấp thêm.
## 12. Hướng dẫn sinh viên tự học
Sinh viên thực hiện theo sự hướng dẫn của cán bộ hướng dẫn tại cơ quan và
giảng viên hướng dẫn tại trường.
$doc$)
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, content = EXCLUDED.content, updated_at = now();

INSERT INTO assistant_knowledge_documents (id, title, source_url, issued_on, content)
VALUES ('afe19a97-1603-59ce-9b95-c45621fd8ff1', 'Đề cương học phần Thực tập doanh nghiệp - Khoa học máy tính (CT516)', NULL, NULL, $doc$
## Thông tin chung và điều kiện tiên quyết
Tên học phần: Thực tập doanh nghiệp - Khoa học máy tính (Computer Sciences
internship)
- Mã số học phần: CT516
- Số tín chỉ học phần: 05 tín chỉ
- Số tiết học phần: 225 tiết thực tập tại cơ sở.
Điều kiện:
- Điều kiện tiên quyết: số tín chỉ tích lũy ≥ 120
- Điều kiện song hành: không có.
Đơn vị phụ trách học phần:
- Bộ môn: Khoa học máy tính
- Khoa: Công nghệ thông tin và Truyền thông
## 4. Mục tiêu của học phần
Mục
tiêu Nội dung mục tiêu CĐR CTĐT
4.1
Hiểu được tầm quan trọng của yêu cầu về tính kỷ luật khi làm việc
việc trong môi trường thực tế.
Củng cố lý thuyết cũng như biết cách kết hợp các lý thuyết trong
những hướng chuyên ngành Hệ thống thông minh, Máy học & khai
khoáng dữ liệu, Đồ hoạ & thị giác máy tính và An toàn & bảo mật
thông tin.
2.1.3.b
4.2
Có khả năng tích hợp kiến thức hiện có với kiến thức mới để xây
dựng giải pháp cho ứng dụng được giao, trong bối cảnh cụ thể trong
thực tế.
Có khả năng mô tả vấn đề và giải pháp bằng một báo cáo có cấu trúc
rõ ràng, dễ hiểu.
2.2.1

4.3
Có khả năng đề xuất, đưa ra sáng kiến giải quyết vấn đề.
Có khả năng làm việc độc lập cũng như làm việc theo nhóm một cách
hiệu quả.
Có khả năng lập kế hoạch để hoàn thành công việc trong giới hạn về
thời gian, kiến thức và cơ sở vật chất hiện có.
2.2.2

4.4
Có ý thức kỹ luật cao: thực hiện đúng nội quy của Khoa và của đơn
vị/công ty mà sinh viên đến thực tập; chấp hành giờ giấc làm việc; có
thái độ giao tiếp tốt với cán bộ của đơn vị/công ty; tích cực trong
công việc; thường xuyên báo cáo tiến độ công việc cho cán bộ hướng
dẫn.
Có tinh thần học tập để nâng cao khả năng chuyên môn, nghiệp vụ:
cố gắng học tập, tìm tòi để đáp ứng được yêu cầu của công việc được
giao; biết lắng nghe ý kiến đóng góp của tập thể và thành viên khác
2.3

Mục
tiêu Nội dung mục tiêu CĐR CTĐT
để rút kinh nghiệm cải thiện bản thân; chủ động đề xuất, có sáng kiến
và năng động trong công việc.
## 5. Chuẩn đầu ra của học phần
CĐR
HP Nội dung chuẩn đầu ra Mục tiêu CĐR CTĐT
Kiến thức
CO1 Vận dụng kiến thức đã học để hoàn thành công việc được cơ
quan/công ty giao
4.1 2.1.3.b
Kỹ năng
CO2 Báo cáo nội dung khóa thực tập bằng quyển báo cáo và thuyết
trình với GV hướng dẫn theo tiêu chuẩn do khoa, trường ấn
định.
4.2 2.2.1
CO3 Lập và hoàn thành kế hoạch thực tập. 4.3 2.2.2
Thái độ/Mức độ tự chủ và trách nhiệm
CO4 Thực hiện nghiêm túc, đầy đủ nội quy của cơ quan/công ty
thức tập, quy định của khoa, trường
4.4 2.3
## 6. Mô tả tóm tắt nội dung học phần
Sinh viên sẽ trải qua 8 tuần thực tập trong môi trường làm việc thực tế. Mục đích của
đợt thực tập này là để giúp sinh viên:
- củng cố kiến thức đã được trang bị trong nhà trường, vận dụng những kiến thức đó
vào trong môi trường thực tế;
- rèn luyện ý thức chấp hành kỷ luật lao động, thái độ giao tiếp với mọi người, phát
huy tinh thần học hỏi, chủ động sáng tạo trong công việc.
## 7. Phương pháp giảng dạy
- Cán bộ hướng dẫn sẽ cung cấp hoặc giới thiệu các tài liệu học tập cần thiết để sinh viên tự
học.
- Sinh viên sẽ thực hiện các công việc được cán bộ hướng dẫn giao.
## 8. Nhiệm vụ của sinh viên
Sinh viên phải thực hiện các nhiệm vụ như sau:
- Đăng ký thực tập thực tế và đóng học phí (học kỳ hè) như những môn học khác. Nếu không
đăng ký thì kết quả thực tập thực tế sẽ không được công nhận. - Tham dự buổi họp sinh viên
để nghe phổ biến các qui định và xem danh sách phân công chính thức nơi thực tập. Sinh viên
nhận các giấy tờ có liên quan để đi thực tập.
- Thực tập ở cơ quan/công ty theo đúng thời gian và nội dung công việc được giao. - Nộp một
quyển báo cáo thực tập về cho cán bộ hướng dẫn ở Khoa sau khi kết thúc đợt thực tập (mỗi
nhóm sinh viên thực tập viết chung một quyển báo cáo nhưng ghi rõ các công việc mà mỗi
sinh viên đã thực hiện).
## 9. Đánh giá kết quả học tập của sinh viên
9.1. Cách đánh giá
Sinh viên được đánh giá tích lũy học phần như sau:

TT Điểm thành phần Quy định Trọng số CĐR HP
1 Điểm do cán bộ
hướng dẫn tại cơ
quan/công ty chấm
Điểm do cán bộ hướng dẫn tại cơ
quan/công ty chấm trong Phiếu đánh
giá kết quả thực tập
60% CO1, CO2,
CO3, CO4
2 Điểm do cán bộ
hướng dẫn tại
Khoa chấm
Điểm do cán bộ hướng dẫn tại Khoa
chấm trong Phiếu đánh giá báo cáo kết
quả thực tập
40% CO1, CO2,
CO3, CO4
9.2. Cách tính điểm
- Điểm do cán bộ hướng dẫn tại cơ quan/công ty và cán bộ hướng dẫn tại Khoa được chấm
theo thang điểm 10 (từ 0 đến 10), làm tròn đến một chữ số thập phân.
- Điểm học phần là tổng điểm của tất cả các điểm đánh giá thành phần của học phần nhân với
trọng số tương ứng. Điểm học phần theo thang điểm 10 làm tròn đến một chữ số thập phân,
sau đó được quy đổi sang điểm chữ và điểm số theo thang điểm 4 theo quy định về công tác
học vụ của Trường
## 10. Tài liệu học tập
- Tài liệu học tập: các sách, giáo trình, trang web cần thiết cho công việc của sinh viên sẽ do
các cán bộ hướng dẫn giới thiệu.
- Các quy định và mẫu báo cáo TTTT của khoa CNTT&TT
Cần Thơ, ngày tháng năm 2022
TL. HIỆU TRƯỞNG
TRƯỞNG KHOA

Nguyễn Hữu Hòa
TRƯỞNG BỘ MÔN

Trần Nguyễn Minh Thư
$doc$)
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, content = EXCLUDED.content, updated_at = now();

INSERT INTO assistant_knowledge_documents (id, title, source_url, issued_on, content)
VALUES ('fe3ca947-04ac-5b62-b3d3-9f4a95ea10b0', 'Đề cương học phần Thực tập thực tế Mạng máy tính và truyền thông (CT517)', NULL, NULL, $doc$
## Thông tin chung và điều kiện tiên quyết
Tên học phần: Thực tập thực tế Mạng máy tính và truyền thông
(Internships in Computer network and Data Communication)
- Mã số học phần: CT517
- Số tín chỉ học phần: 3 tín chỉ
- Số tiết học phần: 200 tiết đi thực tế.
Điều kiện:
- Điều kiện tiên quyết: số tín chỉ đã tích lũy ≥ 120 và đã tích lũy các học phần Lập
trình Web (CT428), Phân tích và thiết kế HTTT (CT109), Mạng máy tính
(CT112)
- Điều kiện song hành:
Đơn vị phụ trách học phần:
- Bộ môn: Mạng máy tính và truyền thông
- Khoa: Công Nghệ Thông Tin và Truyền Thông
## 4. Mục tiêu của học phần
Mục
tiêu Nội dung mục tiêu CĐR CTĐT
4.1 Hệ thống các kiến thức cơ sở và chuyên ngành đã học trong chương trình đào tạo. 2.1.2b,c,d; 2.1.3b,c,d
4.2 Vận dụng kỹ năng thực hành vào thực tiễn 2.2.1b,c
4.3 Vận dụng kỹ năng mềm trong thực tế làm việc 2.2.2
4.4 Làm quen với tính chuyên nghiệp của ngành nghề trong thực tế 2.3
## 5. Chuẩn đầu ra của học phần
CĐR
HP Nội dung chuẩn đầu ra Mục tiêu CĐR CTĐT
Kiến thức
CO1
Củng cố các kiến thức cơ sở và chuyên ngành đã được
trang bị trong nhà trường và vận dụng những kiến thức
đó vào thực tế.
4.1 2.1.2bcd 2.1.3bcd
Kỹ năng
CO2
Rèn luyện kỹ năng thực hành thông qua việc thực hiện
các công việc thực tiễn mà cơ quan tiếp nhận sinh viên
thực tập giao cho.
4.2 2.2.1b,c
CO3 Đọc và nghiên cứu tài liệu kỹ thuật (nếu có yêu cầu) 4.3 2.2.2a

CĐR
HP Nội dung chuẩn đầu ra Mục tiêu CĐR CTĐT
CO4 Giao tiếp với mọi người trong cơ quan 4.3 2.2.2b
CO5 Làm việc nhóm hiệu quả 4.3 2.2.2b
CO6 Báo cáo kết quả thực tập Trình bày một quyển báo cáo thực tập. 4.3 2.2.2c
Thái độ/Mức độ tự chủ và trách nhiệm
CO7 Rèn luyện ý thức chấp hành kỷ luật lao động 4.4 2.3ab
CO8
Phát huy tinh thần học hỏi, chủ động sáng tạo trong việc
giải quyết các vấn đề của thực tiễn sản xuất, lao động và
cuộc sống
4.4 2.3a
CO9 Hiểu được trách nhiệm với nghề nghiệp sau này 4.4 2.3a
## 6. Mô tả tóm tắt nội dung học phần
Trong chương trình đào tạo các chuyên ngành công nghệ thông tin và truyền thông,
sinh viên phải trải qua 8 tuần thực tập thực tế nhằm để sinh viên : vận dụng kiến thức
được trang bị trong nhà trường vào thực tế ; rèn luyện kỹ năng thực hành thông qua
việc thực hiện các công việc thực tiễn ; rèn luyện ý thức chấp hành kỷ luật lao động ;
học tập kinh nghiệm về giao tiếp với mọi người, làm việc trong môi trường tương tác .
Tùy theo các chuyên ngành và yêu cầu của nơi thực tập mà sinh viên có nội dung thực
tập tương ứng. Sau khi kết thúc đợt thực tập mỗi sinh viên/ nhóm sinh viên thực tập
phải nộp một báo cáo thực tập theo mẫu báo cáo thực tập.
## 7. Cấu trúc nội dung học phần
Nội dung thực tập phải đạt ít nhất 1 trong các công việc sau:
- Tham gia thiết kế, lắp đặt, cấu hình các mạng LAN, WAN.
- Cấu hình các dịch vụ Internet trên Server và Client.
- Nghiên cứu, cài đặt các giải pháp an ninh mạng.
- Lập trình mạng, lập trình Web, lập trình phân tán, …
- Lập trình trên các thiết bị di động.
Ngoài ra, sinh viên còn có thể tham gia các hoạt động khác như:
- Tin học hóa văn phòng
- Lắp ráp, cài đặt, cấu hình và sửa chữa các hệ thống máy tính.
- Tìm hiểu các công nghệ mới, giải pháp CNTT mới.
## 8. Phương pháp giảng dạy
Cán bộ hướng dẫn tại cơ quan thực tập hỗ trợ chuyên môn để sinh viên giải quyết
các vấn đề, công việc trong thời gian thực tập.
## 9. Nhiệm vụ của sinh viên
Sinh viên phải thực hiện các nhiệm vụ như sau:
- Lập kế hoạch thực tập theo quy định.
- Tham dự đủ số tuần quy định của thời gian thực tập.

- Hoàn thành các công việc được giao từ cán bộ hướng dẫn của cơ quan tiếp nhận
thực tập.
- Nộp quyển báo thực tập vào cuối kỳ.
## 10. Đánh giá kết quả học tập của sinh viên
10.1. Cách đánh giá
Sinh viên được đánh giá tích lũy học phần như sau:
TT Điểm thành phần Quy định Trọng số CĐR HP
1 Điểm đánh giá của
cán bộ hướng dẫn
thực tập
- Hoàn thành các công việc được
giao.
- Thực tập đủ thời gian.
- Ý thức kỷ luật tại cơ quan
- Mối quan hệ tại cơ quan
50% CO2; CO3;
CO4; CO5;
CO7; CO8;
CO9
2 Quyển báo cáo - Đúng định dạng.
- Đã có điểm đánh giá của CBHD
TTTT.
- Đúng đề cương thực tập.
50% CO1; CO2;
CO5; CO6
10.2. Cách tính điểm
- Điểm đánh giá thành phần và điểm thi kết thúc học phần được chấm theo thang
điểm 10 (từ 0 đến 10), làm tròn đến một chữ số thập phân.
- Điểm học phần là tổng điểm của tất cả các điểm đánh giá thành phần của học phần
nhân với trọng số tương ứng. Điểm học phần theo thang điểm 10 làm tròn đến một
chữ số thập phân, sau đó được quy đổi sang điểm chữ và điểm số theo thang điểm
4 theo quy định về công tác học vụ của Trường.
## 11. Tài liệu học tập
Cán bộ hướng dẫn thực tập tại cơ quan sẽ cung cấp hoặc giới
thiệu cho sinh viên.
## 12. Hướng dẫn sinh viên tự học
Cán bộ hướng dẫn tại cơ quan hướng dẫn tùy thuộc
vào từng nội dung công việc tại nơi tiếp nhận sinh viên.
Cần Thơ, ngày … tháng … năm 201…
TL. HIỆU TRƯỞNG
TRƯỞNG KHOA

Nguyễn Hữu Hòa
TRƯỞNG BỘ MÔN

Đỗ Thanh Nghị
$doc$)
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, content = EXCLUDED.content, updated_at = now();

INSERT INTO assistant_knowledge_documents (id, title, source_url, issued_on, content)
VALUES ('c82ae9b6-850e-5a43-b350-ac1a2450b762', 'Đề cương học phần Thực tập doanh nghiệp - Công nghệ thông tin (CT518)', NULL, NULL, $doc$
## Thông tin chung và điều kiện tiên quyết
Tên học phần: Thực tập doanh nghiệp - CNTT (Internship)
- Mã số học phần: CT518
- Số tín chỉ học phần: 5 tín chỉ
- Số tiết học phần: 150 tiết thực hành
Điều kiện:
- Điều kiện tiên quyết: Số tín chỉ đã hoàn thành ≥ 125 tín chỉ (TC)
- Điều kiện song hành:
Đơn vị phụ trách học phần:
- Bộ môn: Công nghệ thông tin
- Khoa: Công nghệ thông tin & Truyền thông
## 4. Mục tiêu của học phần
Mục
tiêu Nội dung mục tiêu CĐR CTĐT
4.1
Có khả năng vận dụng những kiến thức (lý thuyết, thực hành)
mà người học đã học tại trường vào giải quyết những vấn đề
thực tiễn trong lĩnh vực công nghệ thông tin tại đơn vị, tổ chức
và doanh nghiệp.
2.1.3.a,b,c,d;
2.2.1.a,b,c;
2.2.2.a,b;
2.3.a
## 5. Chuẩn đầu ra của học phần
CĐR
HP
Nội dung chuẩn đầu ra Mục
tiêu
CĐR
CTĐT
Kiến thức 4.1 2.1.3.a,b,c,d;
CO1 Nêu được một số ứng dụng của các kiến thức đã được
trang bị trong giải quyết các vấn đề thực tế.

CO2 Nêu được một số giải pháp, công nghệ được vận
dụng tại cơ quan, tổ chức, doanh nghiệp nơi sinh viên
thực tập.

Kỹ năng 4.1 2.2.1.a,b,c;
2.2.2.a,b;
CO3 Kỹ năng thực hành, kỹ năng lập trình, kỹ năng giải
quyết vấn đề thực tiễn tại đơn vị thực tập, kỹ nă ng
làm việc nhóm

CO4 Kỹ năng vận dụng các giải pháp CNTT và lựa chọn
giải pháp phù hợp để giải quyết vấn đề.

CO5 Kỹ năng trình bày, báo cáo đề án
Thái độ/Mức độ tự chủ và trách nhiệm 4.1 2.3.a
CO6 Ý thức chấp hành kỹ luật lao động, nội quy cơ quan
thực tập.

CO7 Tinh thần học hỏi, chủ động sáng tạo trong học tập và
giải quyết vấn đề thực tiễn.

CO8 Chịu khó và học tập suốt đời

## 6. Mô tả tóm tắt nội dung học phần
Học phần này là cơ hội để sinh viên thực hành vận dụng những kiến thức (lý
thuyết, thực hành) mà mình đã học tại trường vào giải quyết những vấn đề thực tiễn
trong lĩnh vực công nghệ thông tin tại đơn vị, tổ chức và doanh nghiệp. Sinh viên
sẽ được rèn luyện kỹ năng thực hành, lập trình, kỹ năng giải quyết vấn đề, kỹ năng
vận dụng các giải pháp CNTT phù hợp để giải quyết vấn đề thực tiễn. Ngoài ra,
sinh viên còn được rèn luyện các kỹ năng mềm như làm việc nhóm, kỹ năng giao
tiếp và kỹ năng trình bày.
## 7. Cấu trúc nội dung học phần
Nội dung công việc cụ thể sẽ do đơn vị tiếp nhận sinh viên thực tập giao với sự
thống nhất của Khoa CNTT&TT.
## 8. Phương pháp giảng dạy
## 9. Nhiệm vụ của sinh viên
Sinh viên phải thực hiện các nhiệm vụ như sau:
- Chủ động tổ chức thực hiện việc tìm đơn vị thực tập.
- Tuân thủ nội quy, quy định của đơn vị thực tập.
- Tuân thủ quy chế học vụ của Trường Đại học Cần Thơ.
## 10. Đánh giá kết quả học tập của sinh viên
10.1. Cách đánh giá
Sinh viên được đánh giá tích lũy học phần theo quy định về đánh giá học phần
thực tập của Khoa CNTT&TT.
10.2. Cách tính điểm
- Điểm đánh giá thành phần và điểm thi kết thúc học phần được chấm theo thang
điểm 10 (từ 0 đến 10), làm tròn đến một chữ số thập phân.
- Điểm học phần là tổng điểm của tất cả các điểm đánh giá thành phần của học phần
nhân với trọng số tương ứng. Điểm học phần theo thang điểm 10 làm tròn đến một
chữ số thập phân, sau đó được quy đổi sang điểm chữ và điểm số theo thang điểm
4 theo quy định về công tác học vụ của Trường.
## 11. Tài liệu học tập
Tài liệu cần thiết cho công việc do cán bộ hướng dẫn thực tập tại đơn vị cung cấp.

## 12. Hướng dẫn sinh viên tự học

Cần Thơ, ngày 10 tháng 07 năm 2022

TRƯỞNG BỘ MÔN

Phạm Thế Phi

- Điểm học phần theo thang điểm 10 làm tròn đến một chữ số thập phân, sau đó được quy
đổi sang điểm chữ và điểm số theo thang điểm 4 theo quy định về công tác học vụ của Trường.
$doc$)
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, content = EXCLUDED.content, updated_at = now();
