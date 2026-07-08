# Entity Relationship Diagram (ERD)

## Mermaid ERD

```mermaid
erDiagram

    USER ||--o{ COURSE : teaches
    USER ||--o{ QUESTION : creates
    COURSE ||--o{ QUESTION : contains
    QUESTION ||--o{ ANSWER : has
    USER ||--o{ ANSWER : writes
    USER ||--o{ VOTE_HISTORY : votes
    ANSWER ||--o{ VOTE_HISTORY : receives

    USER {
        Long id PK
        String fullName
        String email
        String password
        String role
        Integer reputation
        Boolean canAnswer
    }

    COURSE {
        Long id PK
        String title
        String description
        Long instructor_id FK
    }

    QUESTION {
        Long id PK
        String title
        String content
        LocalDateTime createdAt
        Long author_id FK
        Long course_id FK
    }

    ANSWER {
        Long id PK
        String content
        Integer upvoteCount
        Integer downvoteCount
        LocalDateTime createdAt
        Long author_id FK
        Long question_id FK
    }

    VOTE_HISTORY {
        Long id PK
        String voteType
        LocalDateTime createdAt
        Long user_id FK
        Long answer_id FK
    }
```

---

## Quan hệ giữa các Entity

| Entity | Quan hệ | Entity |
|---------|----------|---------|
| User | 1 - N | Course |
| User | 1 - N | Question |
| Course | 1 - N | Question |
| Question | 1 - N | Answer |
| User | 1 - N | Answer |
| User | 1 - N | VoteHistory |
| Answer | 1 - N | VoteHistory |

---

## Mô tả

### User

- Quản lý thông tin người dùng.
- Có điểm Reputation.
- Có quyền trả lời (canAnswer).

### Course

- Quản lý khóa học.
- Mỗi khóa học thuộc một giảng viên.

### Question

- Câu hỏi trong khóa học.
- Do User tạo.

### Answer

- Câu trả lời cho Question.
- Có số lượng Upvote và Downvote.

### VoteHistory

- Lưu lịch sử Vote.
- Đảm bảo mỗi User chỉ Vote một lần trên một Answer.