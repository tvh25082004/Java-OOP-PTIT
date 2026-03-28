# KẾ HOẠCH PHÁT TRIỂN HỆ THỐNG LMS (LEARNING MANAGEMENT SYSTEM)

## 1. MÔ TẢ DỰ ÁN
Hệ thống LMS (Học trực tuyến) - một nền tảng cung cấp khóa học toàn diện với các tính năng như: quản lý tài khoản, xem video bài giảng, đính kèm tài liệu, diễn đàn hỏi đáp (Q&A), hệ thống bài tập trắc nghiệm (Quiz), thanh toán khoá học và cấp chứng chỉ. Hệ thống sử dụng Java Spring Boot (Backend) và chuẩn giao tiếp hỗn hợp (REST API + GraphQL).

## 2. HIỆN TRẠNG CODEBASE VÀ KIẾN TRÚC
Dự án được ứng dụng kiến trúc **Domain-Driven Design (mức cơ bản)** và **Layered Architecture** (Controller/Resolver -> Service -> Repository).

**Quy tắc thiết kế API (REST vs GraphQL):**
- **Sử dụng REST API cho:**
  - Các luồng Authentication & Security (Login, Register, Refresh Token, Phân quyền JWT).
  - Webhook nhận thanh toán giao dịch (VNPay, Momo).
  - Các luồng Upload/Download File Streaming (Upload Video, lưu Tài liệu PDF, cập nhật Avatar).
- **Sử dụng GraphQL cho:**
  - Lấy dữ liệu dạng Cây lồng nhau (Nested Data) siêu tốc: *Từ danh mục (Category) -> Khóa học (Course) -> Bài giảng (Lesson) -> Tài liệu (Document) & Bài kiểm tra (Quiz).*
  - Các thao tác Thêm/Sửa/Xóa (Mutations) thông tin hệ thống (Course, Lesson, Q&A,...). Mọi API sẽ check Authorization Header (chứa JWT) bằng Spring Security.

## 3. SƠ ĐỒ CƠ SỞ DỮ LIỆU (ERD) TỔNG THỂ VÀ HOÀN CHỈNH

Dưới đây là sơ đồ cơ sở dữ liệu (Database Schema) làm chuẩn cho toàn bộ dự án. Mọi người bắt buộc dựa vào cấu trúc này để định nghĩa Entity JPA và phát triển tính năng.

```mermaid
erDiagram
    CATEGORY {
        UUID id PK
        String name
        String description
    }

    USER {
        UUID id PK
        String username
        String email
        String password
        String role "ADMIN, INSTRUCTOR, STUDENT"
        DateTime created_at
    }

    COURSE {
        UUID id PK
        String title
        String description
        UUID category_id FK
        UUID instructor_id FK
        Float price
        String status "DRAFT, PUBLISHED"
        String thumbnail_url
        DateTime created_at
    }

    ENROLLMENT {
        UUID id PK
        UUID user_id FK
        UUID course_id FK
        Float progress_percentage
        DateTime enrolled_at
    }

    PAYMENT_TRANSACTION {
        UUID id PK
        UUID user_id FK
        UUID course_id FK
        Float amount
        String status "PENDING, SUCCESS, FAILED"
        String payment_method
        DateTime transaction_date
    }

    CERTIFICATE {
        UUID id PK
        UUID user_id FK
        UUID course_id FK
        DateTime issue_date
        String certificate_url
    }

    LESSON {
        UUID id PK
        UUID course_id FK
        String title
        String content_text
        String video_url
        Int order_index
    }

    DOCUMENT {
        UUID id PK
        UUID lesson_id FK
        String name
        String file_url
        String type "PDF, DOCX"
    }

    QUIZ {
        UUID id PK
        UUID lesson_id FK
        String title
        Int passing_score
    }

    QUIZ_QUESTION {
        UUID id PK
        UUID quiz_id FK
        String question_text
        String options_json "Danh sách 4 đáp án dạng mảng"
        String correct_answer "Mã đáp án đúng"
    }

    QUIZ_ATTEMPT {
        UUID id PK
        UUID quiz_id FK
        UUID user_id FK
        Float score
        Boolean passed
        DateTime attempt_date
    }

    QNA_QUESTION {
        UUID id PK
        UUID lesson_id FK
        UUID user_id FK
        String detail
        DateTime created_at
    }

    QNA_ANSWER {
        UUID id PK
        UUID question_id FK
        UUID user_id FK
        String answer_text
        Boolean is_accepted
        DateTime created_at
    }

    REVIEW {
        UUID id PK
        UUID course_id FK
        UUID user_id FK
        Int rating "1 to 5"
        String comment
        DateTime created_at
    }

    %% Thiết lập Relationships
    CATEGORY ||--o{ COURSE : "thuộc về"
    
    USER ||--o{ ENROLLMENT : "đăng ký học"
    USER ||--o{ COURSE : "giảng dạy"
    USER ||--o{ PAYMENT_TRANSACTION : "mua khóa học"
    USER ||--o{ CERTIFICATE : "nhận chứng chỉ"
    USER ||--o{ QUIZ_ATTEMPT : "làm bài thi"
    USER ||--o{ QNA_QUESTION : "đặt câu hỏi"
    USER ||--o{ QNA_ANSWER : "câu trả lời"
    USER ||--o{ REVIEW : "đánh giá"
    
    COURSE ||--o{ ENROLLMENT : "danh sách học viên"
    COURSE ||--o{ PAYMENT_TRANSACTION : "các giao dịch"
    COURSE ||--o{ CERTIFICATE : "chứng nhận"
    COURSE ||--o{ LESSON : "bao gồm bài giảng"
    COURSE ||--o{ REVIEW : "các đánh giá"
    
    LESSON ||--o{ DOCUMENT : "tài liệu đính kèm"
    LESSON ||--o{ QUIZ : "mở bài kiểm tra"
    LESSON ||--o{ QNA_QUESTION : "khu vực trao đổi"
    
    QUIZ ||--o{ QUIZ_QUESTION : "chứa các câu hỏi"
    QUIZ ||--o{ QUIZ_ATTEMPT : "lịch sử làm bài"

    QNA_QUESTION ||--o{ QNA_ANSWER : "chi tiết thảo luận"
```

## 4. CHIẾN LƯỢC PHÂN CHIA NHIỆM VỤ (TEAM 4 NGƯỜI)

Để chia nhỏ khối lượng công việc khổng lồ, hạn chế Conflict Code Git, dự án được quy hoạch thành 4 phần biệt lập để 4 người dễ thao tác (từ database Entity lên đến GraphQL Schema):

### 👤 Người Thứ 1: Security & Auth Module (Chủ Trị Dự Án)
*Phụ trách móng nền, đăng nhập, phân quyền, cấu hình Security cho toàn thể API hệ thống (Chính là Bạn).*
- **Nhiệm vụ:**
  - Khởi tạo thư mục gốc, cấu hình DB, setup Gateway/SecurityFilterChain.
  - Phụ trách luồng User / Registration / Login / JWT Token / Refresh Token (dùng REST API).
  - Phân quyền (Role: ADMIN, INSTRUCTOR, STUDENT) - cấu hình chặn request bảo mật để 3 người còn lại ráp Annotations (`@PreAuthorize`) vào Resolver.
  - Thiết lập Entity JPA cho bảng `USER` chuẩn xác nhất để làm gốc.
- **Nơi làm việc:** `auth`, `user` (Account Info), `security`, thư mục config hệ thống.

### 👤 Người Thứ 2: Content & Core Learning (Course Manager)
*Phụ trách xương sống nội dung học tập và thiết lập Bài Giảng.*
- **Nhiệm vụ:**
  - Viết Model, Repository, Service và GraphQL Resolver của 4 bảng chính: `CATEGORY`, `COURSE`, `LESSON`, `DOCUMENT`.
  - Quản lý Upload File luồng (REST API riêng biệt đưa lên AWS S3 hoặc cục bộ) để hứng `video_url` và `file_url`.
  - Làm luồng Queries: Cây dữ liệu lồng ghép (từ Category -> Course -> danh sách Lesson -> tài liệu đính kèm).
- **Nơi làm việc:** `course`, `lesson`, `category`, `upload`.

### 👤 Người Thứ 3: Student Interaction, Payment & Tracking (User Experience)
*Quản lý giao dịch mua bán, tiến trình học và các tương tác của Học Viên dưới khóa học.*
- **Nhiệm vụ:**
  - Quản lý `ENROLLMENT` (Ghi danh khoá học) và theo dõi tiến trình (Tỉ lệ % hoàn thành).
  - Tích hợp cổng Thanh toán REST API (`PAYMENT_TRANSACTION`), khi người dùng trả tiền xong bằng VNPay => gọi tự động đổi cờ `ENROLLMENT`.
  - Quản lý luồng Bình luận/Hỏi Đáp bài giảng (GraphQL Mutation/Query cho `QNA_QUESTION`, `QNA_ANSWER` trong từng Lesson).
  - Mục Đánh giá khóa học (`REVIEW`).
- **Nơi làm việc:** `enrollment`, `payment`, `qna`, `review`.

### 👤 Người Thứ 4: Evaluation, Quiz & Certification (Assessment System)
*Phụ trách hệ thống chấm điểm bài kiểm tra tự động và cấp phát giấy chứng nhận.*
- **Nhiệm vụ:**
  - Khởi tạo hệ thống kiểm tra `QUIZ`, ngân hàng `QUIZ_QUESTION`.
  - Theo dõi kết quả của User gửi bài nộp: ghi nhận vào `QUIZ_ATTEMPT`, chấm tự động lấy điểm (Score).
  - Xây dựng API (REST hoặc Graph) Cấp phát chứng chỉ `CERTIFICATE` dạng PDF trả về cho User đối với Học Viên hoàn thành 100% Course (Passed mọi Quiz).
  - (Tính năng Nâng cao AI): Gọi API sang OpenAI/Gemini để auto gen bảng `QUIZ_QUESTION` từ nội dung text của Bài giảng (`content_text`).
- **Nơi làm việc:** `quiz`, `certificate`, (nếu có: `ai_service`).

---

> **Lưu ý Thống Nhất Core Backend:**
> 1. Người số 1 (Auth/JWT) đóng vai trò chốt chặn đầu tiên. Hãy setup chuẩn JWT Auth và push lên `main` để 3 người còn lại kéo (pull) về.
> 2. Các bạn nên thống nhất kiểu Date dùng chung: ISO Serialization hay Timestamp trên file `schema.graphqls`.
> 3. Tuyệt đối chỉ chỉnh code trong Domain Package được phân chia, không chắp vá sang code Package của người khác để phòng rủi ro gãy Logic liên đới.
