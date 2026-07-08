# Software Requirement Specification (SRS)

### 1.1 Mục tiêu

Xây dựng chức năng diễn đàn hỏi đáp cho từng khóa học.

Người dùng có thể:

- Đặt câu hỏi.
- Trả lời câu hỏi.
- Upvote hoặc Downvote câu trả lời.
- Hệ thống tính điểm Uy tín (Reputation).
- Nếu Reputation nhỏ hơn 0 thì người dùng bị khóa quyền trả lời.


# 2. Entity hiện có

## User

| Thuộc tính |
|------------|
| id |
| fullName |
| email |
| password |
| role |

## Course

| Thuộc tính |
|------------|
| id |
| title |
| description |
| instructor |

---

# 3. Thiết kế dữ liệu

## 3.1 Bổ sung User

| Thuộc tính | Kiểu |
|------------|------|
| reputation | Integer |
| canAnswer | Boolean |

Ý nghĩa:

- reputation: điểm uy tín.
- canAnswer: quyền trả lời.

---

## 3.2 Question

| Thuộc tính |
|------------|
| id |
| title |
| content |
| createdAt |
| author |
| course |

---

## 3.3 Answer

| Thuộc tính |
|------------|
| id |
| content |
| upvoteCount |
| downvoteCount |
| createdAt |
| author |
| question |

---

## 3.4 VoteHistory

| Thuộc tính |
|------------|
| id |
| voteType |
| createdAt |
| user |
| answer |

voteType:

- UPVOTE
- DOWNVOTE

Mỗi User chỉ được Vote một lần trên một Answer.

---

# 4. Quan hệ giữa các Entity

- User 1 - N Question
- Course 1 - N Question
- Question 1 - N Answer
- User 1 - N Answer
- User 1 - N VoteHistory
- Answer 1 - N VoteHistory

---

# 5. Quy tắc nghiệp vụ

## Đặt câu hỏi

Điều kiện:

- Người dùng đã đăng nhập.
- Khóa học tồn tại.

---

## Trả lời câu hỏi

Điều kiện:

- Người dùng đã đăng nhập.
- canAnswer = true.

Nếu Reputation < 0 thì không được trả lời.

---

## Upvote

- Mỗi Upvote cộng 5 điểm Reputation.
- Tăng upvoteCount.

---

## Downvote

- Mỗi Downvote trừ 2 điểm Reputation.
- Tăng downvoteCount.

---

## Vote

Một User chỉ được Vote một lần trên một Answer.

---

# 6. Trigger/Cascade Logic

Khi Upvote:

- Lưu VoteHistory.
- Tăng upvoteCount.
- Reputation +5.

Khi Downvote:

- Lưu VoteHistory.
- Tăng downvoteCount.
- Reputation -2.

Sau mỗi lần Vote:

Nếu Reputation < 0

→ canAnswer = false

Ngược lại

→ canAnswer = true

---

# 7. Penalty Rule

Nếu Reputation nhỏ hơn 0:

- Người dùng bị khóa quyền trả lời.
- Không được tạo Answer mới.
- Trả về thông báo lỗi khi gửi Answer.

---

# 8. Quy tắc tính Reputation

| Hành động | Điểm |
|-----------|------|
| Upvote | +5 |
| Downvote | -2 |

Nếu Reputation < 0 thì User bị khóa quyền trả lời.