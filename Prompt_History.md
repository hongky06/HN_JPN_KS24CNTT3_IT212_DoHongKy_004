# Prompt History

## Prompt 1 - Phân tích yêu cầu

Tôi có một dự án Java Spring Boot về hệ thống E-Learning.

Hãy phân tích yêu cầu sau và trích xuất thành tài liệu SRS.

Yêu cầu:
- Xây dựng diễn đàn hỏi đáp cho từng khóa học.
- User có thể đặt câu hỏi.
- User có thể trả lời.
- User có thể Upvote hoặc Downvote câu trả lời.
- Upvote cộng +5 điểm Reputation.
- Downvote trừ -2 điểm Reputation.
- Nếu Reputation của User nhỏ hơn 0 thì User không được phép đăng thêm câu trả lời.

Hãy phân tích Business Rule, Trigger Logic và Penalty Rule.

---

## Prompt 2 - Thiết kế dữ liệu

Từ tài liệu SRS vừa phân tích, hãy thiết kế cơ sở dữ liệu.

Base Code hiện có gồm:

- User
- Course

Hãy xác định:

- Thuộc tính cần bổ sung vào User
- Entity mới cần tạo
- Quan hệ giữa các Entity
- Khóa chính
- Khóa ngoại

---

## Prompt 3 - Thiết kế ERD

Từ các Entity đã phân tích, hãy tạo sơ đồ ERD bằng Mermaid.

Yêu cầu:

- Đầy đủ Entity
- Quan hệ One-To-Many
- Có User, Course, Question, Answer, VoteHistory.

---

## Prompt 4 - Thiết kế Repository

Dựa trên các Entity vừa tạo, hãy viết Repository cho:

- QuestionRepository
- AnswerRepository
- VoteHistoryRepository

Sử dụng Spring Data JPA.

---

## Prompt 5 - Thiết kế Service

Hãy xây dựng tầng Service.

Bao gồm:

QuestionService

AnswerService

VoteService

Yêu cầu:

- Đăng câu hỏi
- Đăng câu trả lời
- Upvote
- Downvote
- Kiểm tra Reputation
- Không cho User trả lời nếu Reputation < 0
- Sử dụng @Transactional trong VoteService.

---

## Prompt 6 - Thiết kế Controller

Hãy xây dựng REST API cho:

QuestionController

AnswerController

VoteController

Bao gồm:

POST /questions

POST /answers

POST /vote/upvote

POST /vote/downvote

Trả về ApiResponse.

---

## Prompt 7 - Thiết kế Entity

Hãy viết đầy đủ các Entity:

Question

Answer

VoteHistory

Sử dụng:

- JPA
- Lombok
- Quan hệ ManyToOne
- Quan hệ OneToMany
- Foreign Key đầy đủ.

---

## Prompt 8 - Cập nhật User

Hãy cập nhật Entity User.

Bổ sung:

Integer reputation

Boolean canAnswer

Khởi tạo:

reputation = 0

canAnswer = true

---

## Prompt 9 - Kiểm tra nghiệp vụ

Hãy kiểm tra toàn bộ nghiệp vụ.

Các trường hợp cần kiểm thử:

- Đăng câu hỏi
- Đăng câu trả lời
- Upvote
- Downvote
- Reputation tăng đúng
- Reputation giảm đúng
- User bị khóa quyền trả lời khi Reputation nhỏ hơn 0
- Một User chỉ được Vote một lần.

---

## Prompt 10 - Kiểm tra Project

Hãy rà soát toàn bộ project.

Kiểm tra:

- Entity
- Repository
- Service
- Controller
- API
- Quan hệ Database
- Annotation
- Transaction
- Compile
- Logic nghiệp vụ.
