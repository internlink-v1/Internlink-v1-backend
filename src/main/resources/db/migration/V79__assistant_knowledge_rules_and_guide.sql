-- Tri thức bổ sung cho trợ lý CapyLink:
--   1. Quy tắc nghiệp vụ thực tập InternLink đang áp dụng (khớp với kiểm tra ở backend).
--   2. Hướng dẫn sử dụng InternLink theo từng vai trò.
-- Mỗi mục "##" là một đoạn truy hồi riêng (chunker tách theo đề mục markdown), nên mỗi mục tự đủ nghĩa.

INSERT INTO assistant_knowledge_documents (id, title, source_url, issued_on, content)
VALUES ('5e2a7c1d-8b4f-4f0a-a6d3-91c27e4b8f10', 'Quy tắc nghiệp vụ thực tập và câu hỏi thường gặp (InternLink)', NULL, NULL, $doc$
## Điều kiện để được thực tập trên InternLink
Chỉ sinh viên có tên trong danh sách học phần thực tập của kỳ (roster do Khoa nhập từ danh sách đăng ký học phần) mới được ứng tuyển tin Thực tập và nộp Phiếu tiếp nhận. Danh sách phải có mã học phần của sinh viên. Nếu hệ thống báo "chưa có tên trong danh sách học phần thực tập của kỳ", hãy liên hệ Khoa để kiểm tra việc đăng ký học phần. Điều kiện tiên quyết về số tín chỉ tích lũy xem trong đề cương học phần thực tập của ngành.

## Thời lượng thực tập và số buổi mỗi tuần
Học phần thực tập 2–3 tín chỉ yêu cầu tối thiểu 8 tuần; học phần 5 tín chỉ yêu cầu tối thiểu 12 tuần. Số tuần tính theo số tín chỉ ghi trong danh sách học phần. Sinh viên phải thực tập từ 6 buổi/tuần trở lên. Thời gian thực tập phải nằm trong kỳ thực tập; tuần cuối được phép kết thúc vào thứ Sáu. Phiếu tiếp nhận không đạt các điều kiện này sẽ bị chặn khi lưu.

## Giới hạn khi ứng tuyển tin thực tập
Mỗi kỳ, một sinh viên có tối đa 5 hồ sơ ứng tuyển tin Thực tập đang được xử lý. Không thể ứng tuyển hai lần vào cùng một tin. Không nộp được khi tin chưa được duyệt, đã hết hạn nộp hồ sơ, đã đóng sớm hoặc đã đủ chỉ tiêu. Trước khi ứng tuyển cần hoàn thiện hồ sơ sinh viên và tải CV. Với tin "ứng tuyển ngoài hệ thống", sinh viên nộp hồ sơ theo link, email hoặc hướng dẫn của doanh nghiệp ghi trong tin.

## Các trạng thái của hồ sơ ứng tuyển
SUBMITTED: đã nộp, chờ doanh nghiệp xem. REVIEWING: doanh nghiệp đang xem hồ sơ. INTERVIEWING: được mời phỏng vấn. OFFERED: doanh nghiệp đã gửi lời mời thực tập (offer). REJECTED: không được chọn hoặc sinh viên đã từ chối offer. WITHDRAWN: hồ sơ đã rút, thường do sinh viên đã chấp nhận một offer thực tập khác trong kỳ.

## Nhận hoặc từ chối offer thực tập
Offer có hạn phản hồi; quá hạn thì offer hết hiệu lực (EXPIRED). Mỗi kỳ sinh viên chỉ chấp nhận được một offer thực tập và chỉ có một lần thực tập đang hoạt động. Khi chấp nhận một offer Thực tập, các offer còn chờ khác trong kỳ tự bị từ chối và các hồ sơ đang xử lý khác tự chuyển sang đã rút. Khi từ chối offer, hồ sơ chuyển REJECTED và chỗ được trả lại cho tin tuyển dụng.

## Việc làm Fresher có được tính là thực tập không
Có. Sinh viên trúng tuyển vị trí Fresher (nhân viên khởi đầu) được tính là đi thực tập nếu đi đủ quy trình: thỏa thuận ba bên, Phiếu tiếp nhận, lần thực tập, đánh giá và chấm điểm, và được ghi nhận tín chỉ như tin Thực tập. Khi ứng tuyển tin Fresher không bị giới hạn bởi trạng thái kỳ, danh sách học phần hay mức 5 hồ sơ. Nhưng khi lập thỏa thuận và khi Khoa duyệt phiếu, sinh viên vẫn phải có tên trong danh sách học phần và chưa có lần thực tập khác trong kỳ.

## Đã có nơi thực tập nhưng nhận được offer Fresher khác
Chấp nhận offer Fresher không tự hủy nơi thực tập hiện tại. Sinh viên tự chọn một trong hai cách. Giữ nơi cũ: offer Fresher dừng ở trạng thái đã chấp nhận, không lập thỏa thuận, sinh viên tiếp tục thực tập ở nơi cũ. Chuyển sang nơi mới: gửi "Đơn xin chuyển đơn vị thực tập khác" (TRANSFER_REQUEST). Khoa duyệt và chuyển lần thực tập cũ sang TRANSFERRED, sau đó sinh viên lập thỏa thuận và nộp Phiếu tiếp nhận thay thế cho nơi mới.

## Tự tìm nơi thực tập ngoài hệ thống
Sinh viên tự liên hệ được doanh nghiệp vẫn thực tập hợp lệ. Cách làm: điền Phiếu tiếp nhận online (đơn vị, địa chỉ, cán bộ hướng dẫn, thời gian, số buổi/tuần, công việc từng tuần) và đính kèm bản scan phiếu có xác nhận của doanh nghiệp, rồi nộp. Nếu doanh nghiệp cần giấy giới thiệu, sinh viên gửi yêu cầu và nhận giấy do Văn phòng Trường cấp. Mỗi kỳ chỉ có một Phiếu tiếp nhận. Phiếu đã nộp thì không sửa được, trừ khi bị trả lại để sửa.

## Các trạng thái của Phiếu tiếp nhận
DRAFT: đang soạn. SUBMITTED: sinh viên đã nộp. RECEIVED: Văn phòng Trường đã đối chiếu bản giấy. APPROVED: Khoa đã duyệt và gán giảng viên hướng dẫn. PUBLISHED: Khoa đã công bố danh sách sinh viên đủ điều kiện thực tập. REVISION_REQUIRED: bị trả lại kèm lý do, sinh viên sửa rồi nộp lại. REJECTED: Khoa từ chối. Khoa chỉ duyệt được phiếu sau khi Văn phòng Trường đã xác nhận bản giấy.

## Trúng tuyển qua hệ thống có cần nộp Phiếu tiếp nhận không
Có. Sau khi chấp nhận offer, sinh viên lập Thỏa thuận học tập ba bên. Thỏa thuận cần đủ chữ ký của sinh viên, doanh nghiệp và xác nhận của Khoa. Sau đó sinh viên vẫn nộp Phiếu tiếp nhận như mọi sinh viên khác. Hệ thống kiểm tra thỏa thuận đã ký đủ và thuộc đúng kỳ.

## Khi nào lần thực tập chính thức bắt đầu
Sau khi Khoa duyệt phiếu, lần thực tập ở trạng thái PREPARING (chờ bắt đầu). Lần thực tập chỉ chuyển sang ACTIVE (đang thực tập) khi phiếu đã nằm trong danh sách Khoa công bố và học phần đã có phương án đánh giá được duyệt. Khoa là bên xác nhận bắt đầu thực tập; sinh viên và giảng viên hướng dẫn nhận thông báo. Các trạng thái khác: PAUSED (tạm hoãn), COMPLETED (hoàn thành), TERMINATED (chấm dứt), TRANSFERRED (đã chuyển nơi).

## Bộ hồ sơ thực tập cần nộp
Hồ sơ bắt buộc gồm năm mục. Mẫu 04: Phiếu tiếp nhận có ký và đóng dấu của doanh nghiệp. M-TT-01: Phiếu giao việc do mentor lập. M-TT-02: Phiếu theo dõi tiến độ. M-TT-03: Phiếu đánh giá của cơ quan tiếp nhận. M-TT-05: Báo cáo tổng kết thực tập. M-TT-04 là phiếu đánh giá của giảng viên hướng dẫn, chỉ dùng tham khảo. Thiếu mục bắt buộc nào thì giảng viên chưa chấm điểm được. Biểu mẫu tải tại trang Hồ sơ của sinh viên.

## Nộp báo cáo thực tập
Sinh viên nộp báo cáo cuối kỳ (PDF hoặc DOCX) tại trang Báo cáo thực tập. Trang hiện hạn nộp, số ngày còn lại và trạng thái. Hạn nộp tính theo học phần, nên học phần 8 tuần và 12 tuần có hạn riêng. Nộp sau hạn vẫn được nhận nhưng bị gắn cờ trễ hạn. Giảng viên có thể yêu cầu sửa, kèm nhận xét bắt buộc; sinh viên sửa rồi nộp lại. Báo cáo đã được duyệt thì không nộp lại được. Hệ thống không bắt buộc nhật ký tuần; theo quy trình của Khoa, sinh viên chỉ nộp báo cáo cuối kỳ.

## Cách tính điểm thực tập
Điểm tổng bằng tổng (điểm thành phần × trọng số), làm tròn 1 chữ số thập phân. Trọng số lấy từ phương án đánh giá (đề cương) đã duyệt của mã học phần, nên mọi sinh viên cùng học phần được tính như nhau; không ai được nhập tay điểm tổng hay trọng số. Điểm doanh nghiệp lấy từ phiếu M-TT-03: là trung bình các tiêu chí có điểm, mỗi tiêu chí từ 1 đến 10. Kết quả đã công bố thì không tự tính lại.

## Quy đổi điểm chữ
Điểm hệ 10 được quy đổi theo thang của Trường Đại học Cần Thơ: từ 9,0 là A; từ 8,0 là B+; từ 7,0 là B; từ 6,0 là C+; từ 5,0 là C; từ 4,5 là D+; từ 4,0 là D; dưới 4,0 là F (không đạt).

## Phiếu đánh giá giấy M-TT-03 được số hóa thế nào
Giảng viên hướng dẫn tải ảnh hoặc PDF phiếu M-TT-03 lên. AI đọc điểm 10 tiêu chí và gắn cảnh báo khi: không phải mẫu M-TT-03, thiếu điểm, chữ khó đọc, dòng Cộng lệch tổng, sai MSSV hoặc họ tên, thiếu mộc hoặc thiếu chữ ký. AI chỉ gợi ý. Giảng viên soát và sửa từng ô, rồi bấm xác nhận thì điểm mới được lưu. Ảnh phiếu được giữ làm minh chứng.

## Gửi sự cố, yêu cầu chuyển nơi, kết thúc sớm hoặc phúc khảo
Trong lúc thực tập, sinh viên, mentor hoặc giảng viên gửi yêu cầu từ trang Hồ sơ thực tập (nút báo sự cố). Có các loại: sự cố tại nơi làm việc, đơn xin chuyển đơn vị thực tập, đơn xin kết thúc thực tập sớm, thay đổi thời gian hoặc nhiệm vụ, khiếu nại điểm danh, phúc khảo điểm đánh giá. Mỗi yêu cầu có mức độ khẩn cấp và nội dung nguyện vọng. Khoa xử lý và ghi lịch sử; các bên liên quan nhận thông báo.

## Nhắc hạn tự động theo Kế hoạch TTTT
Khi Văn phòng Trường công bố Kế hoạch thực tập thực tế, các mốc hiện trên dashboard: mốc đã qua màu xanh, mốc đang diễn ra hoặc còn tối đa 7 ngày màu vàng. Hệ thống chỉ nhắc người còn thiếu việc. Ví dụ, sinh viên chưa có nơi thực tập và chưa nộp Phiếu tiếp nhận sẽ được nhắc hạn nộp phiếu; Khoa được nhắc khi còn phiếu chờ duyệt hoặc chờ công bố. Mỗi người chỉ nhận một lần nhắc cho mỗi mốc.
$doc$)
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, content = EXCLUDED.content, updated_at = now();

INSERT INTO assistant_knowledge_documents (id, title, source_url, issued_on, content)
VALUES ('8c41d9e7-2f6a-4b83-9e15-3a7d0b6c2e54', 'Hướng dẫn sử dụng InternLink theo vai trò', NULL, NULL, $doc$
## Tài khoản và đăng nhập
Tài khoản sinh viên được cấp tự động khi Khoa nhập danh sách học phần thực tập; sinh viên không tự đăng ký. Doanh nghiệp tự đăng ký tại trang Đăng ký và chờ Văn phòng Trường duyệt rồi mới đăng tin được. Giảng viên, Khoa và Văn phòng Trường dùng tài khoản do quản trị viên cấp. Quên mật khẩu thì dùng chức năng Quên mật khẩu ở trang đăng nhập. Khách chưa đăng nhập vẫn xem được tin tuyển dụng, hồ sơ doanh nghiệp và cẩm nang nghề nghiệp.

## Sinh viên: tìm việc và ứng tuyển
Bước 1: vào Hồ sơ cá nhân (/student/profile) cập nhật kỹ năng và tải CV dạng PDF. Bước 2: vào Việc làm (/jobs), lọc theo kỹ năng, địa điểm, hình thức; mục "Gợi ý cho bạn" xếp tin theo độ phù hợp kỹ năng. Bước 3: mở tin để lưu (xem lại ở /student/saved-jobs) hoặc bấm Ứng tuyển và chọn CV. Bước 4: theo dõi trạng thái hồ sơ và phản hồi offer tại /student/applications. Muốn biết CV đã hợp tin chưa, dùng Phân tích CV và tin (/student/ai/cv-jd): xem điểm phù hợp, kỹ năng còn thiếu và gợi ý sửa CV.

## Sinh viên: thỏa thuận ba bên và Phiếu tiếp nhận
Trúng tuyển qua hệ thống: sau khi chấp nhận offer, vào Thỏa thuận học tập (/student/learning-agreement) để ký; doanh nghiệp ký và Khoa xác nhận. Tất cả sinh viên, kể cả người tự tìm nơi thực tập, đều vào Phiếu tiếp nhận (/student/acceptance-form): điền thông tin đơn vị, đính kèm bản scan phiếu có xác nhận của doanh nghiệp, rồi bấm Nộp. Nếu phiếu bị trả lại, đọc lý do trong thông báo, sửa và nộp lại.

## Sinh viên: trong thời gian thực tập
Hồ sơ thực tập (/student/internship-record): xem việc mentor giao, cập nhật tiến độ, tải minh chứng và gửi sự cố hoặc yêu cầu. Hồ sơ (/student/documents): tải biểu mẫu, nộp các phiếu M-TT và xem mục nào còn thiếu. Thông báo của giảng viên ở /student/announcements, lịch họp ở /student/meetings. Cuối kỳ, nộp báo cáo và xem điểm, điểm chữ, nhận xét tại /student/final-report.

## Doanh nghiệp: đăng tin và tuyển dụng
Cập nhật thông tin công ty ở /company/profile. Đăng tin mới ở /company/jobs/new, chọn loại Thực tập hoặc Fresher; tin chờ Văn phòng Trường duyệt rồi mới hiện công khai. Nếu bị từ chối, doanh nghiệp nhận thông báo kèm lý do. Xử lý ứng viên ở /company/candidates: chuyển đang xem, mời phỏng vấn, rồi gửi offer có hạn phản hồi. Nhờ AI xếp hạng ứng viên cho một tin tại /company/ai. Ký thỏa thuận ba bên ở /company/agreements, xem danh sách thực tập sinh ở /company/interns.

## Mentor doanh nghiệp: hướng dẫn và đánh giá
Dashboard mentor (/mentor/dashboard) liệt kê sinh viên đang hướng dẫn. Giao việc và theo dõi tiến độ tại Hồ sơ thực tập (/mentor/internship-record). Cuối kỳ, đánh giá sinh viên tại /mentor/final-assessment; điểm doanh nghiệp được lưu và giảng viên hướng dẫn xem được. Nếu doanh nghiệp chấm trên phiếu giấy M-TT-03, hãy giao bản có chữ ký và mộc đỏ cho sinh viên để nộp giảng viên.

## Giảng viên hướng dẫn: theo dõi và chấm điểm
Xem danh sách và tiến độ sinh viên được phân công tại /lecturer/supervision. Gửi thông báo cho nhóm ở /lecturer/announcements, lên lịch họp ở /lecturer/meetings. Chấm điểm tại /lecturer/grading. Trong thẻ báo cáo có thể duyệt, hoặc yêu cầu sửa kèm nhận xét. Bấm Quét phiếu M-TT-03 để AI đọc điểm phiếu giấy rồi soát và xác nhận. Chấm theo phương án đánh giá đã duyệt, sau đó xem bảng kết quả của nhóm tại /lecturer/results.

## Khoa: chuẩn bị kỳ và duyệt Phiếu tiếp nhận
Nhập danh sách sinh viên học phần từ Excel hoặc Google Sheet ở /faculty/roster; dòng trùng hoặc sai định dạng được báo riêng. Quản lý biểu mẫu ở /faculty/templates, phương án đánh giá ở /faculty/evaluations/schemes. Duyệt phiếu ở /faculty/acceptance-forms: chọn duyệt (kèm giảng viên hướng dẫn cùng Khoa), yêu cầu sửa hoặc từ chối (bắt buộc có lý do). Bấm Công bố danh sách để chuyển các phiếu đã duyệt sang công bố, rồi Xuất Excel danh sách đủ điều kiện theo mẫu.

## Khoa: phân công, theo dõi và công bố kết quả
Phân công hoặc đổi giảng viên hướng dẫn ở /faculty/assignments. Sinh viên có phiếu đã công bố hiện nhãn "Chờ bắt đầu"; bấm Bắt đầu TT để chuyển sang đang thực tập. Lọc sinh viên theo trạng thái ở /faculty/internship-management. Xử lý sự cố và yêu cầu ở /faculty/cases. Xem và công bố bảng điểm ở /faculty/evaluations. Xem thống kê ở /faculty/analytics. Gửi thông báo theo đợt, ví dụ cho sinh viên chưa nộp phiếu, ở /faculty/notifications/campaigns.

## Văn phòng Trường: kỳ thực tập và Kế hoạch TTTT
Mở kỳ và lập Kế hoạch thực tập thực tế tại /school-office/terms. Nút "Điền theo mẫu" tự tính các mốc từ ngày bắt đầu kỳ. Lưu nháp thì chưa ai thấy; bấm Công bố thì kế hoạch hiện trên dashboard sinh viên, giảng viên, Khoa và các bên nhận thông báo. Khi lịch thay đổi, sửa và công bố lại. Duyệt doanh nghiệp mới ở /school-office/companies, duyệt hoặc từ chối tin tuyển dụng (kèm lý do) ở /school-office/job-approvals.

## Văn phòng Trường: giấy tờ và tin đăng hộ
Cấp giấy giới thiệu ở /school-office/introduction-letters. Đối chiếu bản giấy Phiếu tiếp nhận ở /school-office/acceptance-forms: bấm Đã nhận, hoặc Trả lại kèm lý do. Sau khi Khoa công bố danh sách, đánh dấu sinh viên đã nhận giấy tờ đi thực tập. Đăng hộ tin của doanh nghiệp gửi qua email tại /school-office/jobs; nếu doanh nghiệp chưa có tài khoản, tin dùng kênh ứng tuyển ngoài hệ thống. Đăng bài cẩm nang nghề nghiệp tại /school-office/posts.

## Trợ lý CapyLink trả lời được gì
CapyLink trả lời quy định, quy chế học vụ và đề cương học phần thực tập kèm trích dẫn nguồn. CapyLink cũng giải đáp lịch và mốc của Kế hoạch TTTT, gợi ý tin tuyển dụng hợp kỹ năng, xu hướng kỹ năng được tuyển nhiều, và thông tin của chính người hỏi như giảng viên hướng dẫn, mentor, trạng thái thực tập. Vì quyền riêng tư, CapyLink không cung cấp điểm, liên lạc hay hồ sơ của người khác. Khi không có nguồn, trợ lý nói rõ là không tìm thấy, thay vì tự đoán.
$doc$)
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, content = EXCLUDED.content, updated_at = now();
