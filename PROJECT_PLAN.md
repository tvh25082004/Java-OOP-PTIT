# KẾ HOẠCH PHÁT TRIỂN HỆ THỐNG LMS (LEARNING MANAGEMENT SYSTEM)

## 1. MÔ TẢ DỰ ÁN
Đây là hệ thống LMS (Học trực tuyến) - một nền tảng cung cấp khóa học, bài giảng video, tài liệu đính kèm, diễn đàn hỏi đáp (Q&A) và hệ thống bài tập trắc nghiệm (Quiz). Hệ thống được lập trình với Java Spring Boot (Backend) và chuẩn giao tiếp hỗn hợp (REST API + GraphQL).

## 2. HIỆN TRẠNG CODEBASE VÀ KIẾN TRÚC
Dự án được ứng dụng kiến trúc **Domain-Driven Design (mức cơ bản)** và **Layered Architecture** (Controller/Resolver -> Service -> Repository).

**Cấu trúc thư mục hiện tại:**
- `security`: Chứa logic xác thực, cấu hình JWT do người dùng cấp, SecurityFilterChain chặn/mở quyền.
- `auth`: Chứa các REST API (Login, Register) cho việc cấp phát và làm mới Token.
- `user`: Chứa Model/Entity định nghĩa User và bộ GraphQL (UserResolver) để lấy danh sách/hồ sơ.
- (Bạn lưu ý mọi cấu trúc khởi tạo sẵn như `course`, `lesson` tôi đã clear sạch thư mục bên trong để các bạn tự tay đắp code).

**Quy tắc thiết kế API (REST vs GraphQL):**
- **Sử dụng REST API cho:**
  - Các luồng Authentication & Security (Login, Register, Refresh Token).
  - Các luồng Upload/Download File Streaming (Upload Video, lưu Tài liệu PDF, cập nhật Avatar) vì GraphQL không tương thích mạnh và xử lý nặng nề với dữ liệu nhị phân (binary/multipart).
- **Sử dụng GraphQL cho:**
  - Mọi thao tác Lấy dữ liệu (Queries), đặc biệt là dữ liệu lồng nhau (Nested Data) thế mạnh của dự án này. Ví dụ: *Chỉ một Query, Frontend có thể lấy toàn bộ `Course`, bao gồm danh sách `Lesson` bên trong, và trong từng `Lesson` lấy được `Quiz` và danh sách tài liệu (`Document`).*
  - Các thao tác Thêm/Sửa/Xóa (Mutations) như thêm khoá học, tạo bài giảng. Tại sao? Giúp định chuẩn dữ liệu 1 cách tự động (Type-safe) qua file `schema.graphqls`.

## 3. SƠ ĐỒ CƠ SỞ DỮ LIỆU (ERD) TỔNG THỂ

```mermaid
erDiagram
    %% Định nghĩa các bảng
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
        UUID instructor_id FK
        Float price
        String status "DRAFT, PUBLISHED"
        DateTime created_at
    }

    ENROLLMENT {
        UUID id PK
        UUID user_id FK
        UUID course_id FK
        Float progress_percentage
        DateTime enrolled_at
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

    %% Thiết lập Relationships
    USER ||--o{ ENROLLMENT : "đăng ký"
    USER ||--o{ COURSE : "giảng dạy"
    USER ||--o{ QUIZ_ATTEMPT : "thực hiện"
    USER ||--o{ QNA_QUESTION : "hỏi"
    USER ||--o{ QNA_ANSWER : "trả lời"
    
    COURSE ||--o{ ENROLLMENT : "sở hữu học viên"
    COURSE ||--o{ LESSON : "bao gồm"
    
    LESSON ||--o{ DOCUMENT : "đính kèm"
    LESSON ||--o{ QUIZ : "mở bài kiểm tra"
    LESSON ||--o{ QNA_QUESTION : "khu vực trao đổi"
    
    QUIZ ||--o{ QUIZ_QUESTION : "chứa các câu hỏi"
    QUIZ ||--o{ QUIZ_ATTEMPT : "lưu lịch sử làm bài"

    QNA_QUESTION ||--o{ QNA_ANSWER : "chứa các bình luận"
```

## 4. PHÂN CHIA NHIỆM VỤ (PHÙ HỢP TEAM 3 NGƯỜI)

Dựa trên cấu trúc phía trên, dự án backend này nên được cô lập và gán cho 3 cá nhân để hạn chế bị xung đột khi Git Merge:

### 👤 Người Thứ 1: Core System, Auth & Payment (Lead)
*Bao quát hệ thống dưới, phân quyền bảo mật, thanh toán và xử lý file.*
- **Nhiệm vụ:**
  - Hoàn thiện và chặn luồng phân quyền (Authorization) dựa vào token đã có (các Annotation check quyền: `@PreAuthorize("hasRole('ADMIN')")`).
  - Viết Service **Upload File** (Tích hợp MinIO, chuẩn file cứng trong Disk cục bộ hoặc AWS S3), cung cấp bộ API REST cho phép đính kèm ảnh, video gốc rồi trả ra `url`.
  - Phụ trách logic `Enrollment` (Học viên vào xem nếu không có record trong Enroll thì chặn API GraphQL báo lỗi 403).
  - Tương lai: Tích hợp REST nhận Webhook thanh toán (Payment - VNPay/Momo) để động chuyển trạng thái `Enrollment`.
- **Nơi làm việc (Packages):** `auth`, `core`, `payment`, `enrollment`.

### 👤 Người Thứ 2: Learning Management (Course & Lesson Dev)
*Phụ trách xương sống hiển thị trải nghiệm học trực tuyến của Hệ Thống LMS.*
- **Nhiệm vụ:**
  - Viết Model, Repository, Service và GraphQL Resolver của 3 bảng `Course`, `Lesson`, `Document`.
  - Xây dựng 2 luồng Queries:
    1. Các khoá học Public ngoài trang chủ (đơn giản, nhanh).
    2. Giao diện Cây bài giảng (TreeView Content) để FrontEnd load sau khi User truy cập. Dùng GraphQL lồng trọn `Lesson` bên trong `Course`, và `Document` bên trong `Lesson`.
  - Nắm chặt luồng Mutation cho Teacher/Admin Update cấu trúc bài giảng. Tái sử dụng File Service của "Người 1" để dán `video_url`.
- **Nơi làm việc (Packages):** `course`, `lesson`.
- **Quy tắc code:** Dùng GraphQL Type mạnh, chú trọng vào Entity Mapping.

### 👤 Người Thứ 3: Interactive, Evaluation & Gen-AI (Quiz & Q&A Dev)
*Đóng vai trò khiến LMS trở nên linh động (interactive) và ra tính năng lõi phục vụ đánh giá.*
- **Nhiệm vụ:**
  - Làm GraphQL Model và Mutatations cho mục Bình Luận / Hỏi Đáp (Học viện comment vào video `QnA_Question`, Teacher reply `QnA_Answer`).
  - Hệ thống Quiz: Giảng viên ra đề thủ công lưu vào `Quiz_Question`. Học viên gửi Mutation Submit làm bài -> Máy chấm -> Update vào `Quiz_Attempt` xem Pass hay Fail.
  - **Gen-AI Feature (Tùy chọn ăn điểm):** Xây dựng Service đọc nội dung `content_text` của `Lesson`, gửi prompt qua OpenAPI/Gemini theo khuôn khổ yêu cầu trả về chuẩn 1 mảng JSON. Mapping nó và tự lưu bộ câu hỏi vào database (Tạo Quiz tự động bằng AI).
- **Nơi làm việc (Packages):** `qna`, `quiz`, `ai`.
- **Quy tắc code:** Phối hợp với Người Thứ 2 để đính kèm (Resolve) danh sách `Quiz` vào `Lesson` trên file GraphQL schema.

---

> **Lưu ý Quản Lý Repo:**
> - Các bạn nên thống nhất cách format ngày giờ trước (`String` dạng ISO hay để UNIX Timestamp).
> - File `src/main/resources/graphql/schema.graphqls` là file chia sẻ chung. Vì GraphQL gom tụ một file tổng, các bạn phải chia Branch theo Feature và cẩn trọng khi Merge Pull Request vào Main để tránh xung đột định dạng Schema.
