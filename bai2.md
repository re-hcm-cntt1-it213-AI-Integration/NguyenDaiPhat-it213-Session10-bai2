# Báo cáo: Dò Lỗi & Tối Ưu Code Tích Hợp SDK Tracing (Langfuse)

## Phần 1: Tiêu đề bài tập và tóm tắt yêu cầu
- **Tên bài tập:** Bài 2: Dò Lỗi & Tối Ưu Code Tích Hợp SDK Tracing.
- **Tóm tắt yêu cầu:**
  - Phát hiện và phân tích các rủi ro bảo mật nghiêm trọng (hardcode API Keys, rò rỉ dữ liệu cá nhân PII) và lỗi logic tracing (thiếu sessionId/userId để quản lý tập trung) trong mã nguồn cấu hình Langfuse hiện tại.
  - Thực hiện tái cấu trúc (refactoring) mã nguồn Java để loại bỏ các điểm yếu này.
  - Đưa cấu hình thông tin kết nối vào tệp cấu hình an toàn `application.yml` dùng `@ConfigurationProperties`.
  - Phát triển module mặt nạ hóa dữ liệu nhạy cảm (PII Masking) trước khi đẩy dữ liệu lên hệ thống tracing từ xa.
  - Chuẩn hóa cấu trúc trace để có khả năng tìm kiếm nâng cao thông qua việc tích hợp các thuộc tính định danh Session và User.

## Phần 2: Giả lập cuộc hội thoại thực tế với AI

### 1. Câu lệnh Prompt gửi cho AI
```text
Tôi có hai tệp mã nguồn Java trong dự án Spring Boot thực hiện tích hợp Langfuse Java SDK để giám sát giao dịch chuyển tiền. Tuy nhiên, mã nguồn này đang gặp lỗi bảo mật nghiêm trọng và thiết kế kiến trúc tracing chưa chuẩn. 

Yêu cầu dành cho bạn:
1. Hãy phân tích toàn bộ lỗi bảo mật và lỗi logic hiện diện trong hai file cấu hình (LangfuseConfig) và nghiệp vụ (TransferService).
2. Thực hiện refactor lại mã nguồn:
   - Tách API keys ra khỏi code nguồn và đưa vào file cấu hình application.yml sử dụng @ConfigurationProperties.
   - Viết cơ chế lọc/che giấu thông tin cá nhân nhạy cảm (PII Masking) của khách hàng trước khi đẩy dữ liệu sang Langfuse để tuân thủ bảo mật thông tin tài chính cá nhân.
   - Bổ sung cấu trúc sessionId và userId một cách có hệ thống vào các đối tượng trace để dễ dàng tìm kiếm tập trung.
3. Cung cấp file cấu hình yml mẫu an toàn và file báo cáo chi tiết.
```

### 2. Tóm tắt phản hồi của AI
- **Đánh giá & Phân tích lỗi:**
  - **Lỗi Hardcoded API keys:** Việc phơi bày trực tiếp `publicKey` và `secretKey` trong mã nguồn có thể dẫn tới rò rỉ tài khoản trên hệ thống kiểm soát phiên bản (Git), tạo điều kiện cho kẻ xấu lợi dụng hạ tầng cloud.
  - **Rò rỉ dữ liệu nhạy cảm (PII):** Trực tiếp đẩy tên người dùng, số tài khoản đích lên môi trường Langfuse Cloud dưới dạng plain-text vi phạm các tiêu chuẩn bảo mật khắt khe như PCI-DSS và GDPR.
  - **Thiếu định danh tập trung:** Không khai báo trường `userId` và `sessionId` của SDK làm mất đi khả năng liên kết các sự kiện trong cùng một phiên giao dịch của người dùng.
- **Giải pháp tối ưu đề xuất:**
  - Xây dựng lớp `LangfuseProperties` map dữ liệu từ cấu hình `application.yml` kèm theo biến môi trường dự phòng.
  - Thiết kế tiện ích `PiiMasker` hỗ trợ che dấu chuỗi ký tự động (đối với tên và số tài khoản ngân hàng).
  - Sửa đổi phương thức `processTransfer` để nhận diện định danh `userId` và `sessionId` đồng thời gán trực tiếp vào cấu hình `Trace` của Langfuse.
  - Khai báo trọn bộ mã nguồn hoàn chỉnh có cấu trúc thư mục rõ ràng từ cấu hình, tiện ích đến dịch vụ nghiệp vụ.