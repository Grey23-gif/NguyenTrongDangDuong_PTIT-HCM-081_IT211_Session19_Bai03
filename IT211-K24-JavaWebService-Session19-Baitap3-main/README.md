# BT3 - Tối ưu hóa quy trình Refresh Token

## 1. Phân tích logic

Nếu hệ thống chỉ xóa một refresh token cụ thể khi logout, thì:

- đăng xuất trên điện thoại không ảnh hưởng phiên trên máy tính bảng
- người dùng mất thiết bị vẫn có nguy cơ bị truy cập trái phép
- hệ thống không quản lý được từng phiên riêng biệt nếu không có `deviceId`

Các hạn chế chính của mô hình cũ:

- Không định danh thiết bị hoặc phiên.
- Không có API logout tất cả thiết bị.
- Không có cơ chế dọn refresh token hết hạn.
- Khó audit và khó truy vết phiên nào đang còn hiệu lực.

## 2. Hướng cải tiến đã triển khai

### Entity `RefreshToken`

Đã bổ sung trường:

- `deviceId`

Ngoài ra entity còn có:

- `id`
- `tokenValue`
- `userId`
- `createdAt`
- `expiryAt`

### `createRefreshToken`

- Nhận `deviceId` từ request.
- Nếu client chưa gửi `deviceId`, service tự tạo bằng `UUID`.
- Mỗi refresh token gắn với đúng một phiên/thiết bị.

### Logout theo phiên hiện tại

Endpoint:

```http
POST /api/auth/logout
```

Body:

```json
{
  "userId": "u1",
  "deviceId": "mobile"
}
```

Chỉ token của đúng `userId + deviceId` bị vô hiệu hóa.

### Logout tất cả thiết bị

Endpoint:

```http
POST /api/auth/logoutAllDevices
```

Body:

```json
{
  "userId": "u1"
}
```

Toàn bộ refresh token của người dùng đó sẽ bị xóa.

### Dọn token hết hạn

Service có sẵn:

```java
cleanupExpiredTokens()
```

Ý tưởng triển khai thật:

1. Tạo service chuyên dọn dẹp hoặc dùng luôn `RefreshTokenService`.
2. Thêm `@Scheduled` để gọi định kỳ.
3. Bọc bằng `@Transactional`.
4. Ghi log số lượng token đã xóa.

Project có endpoint demo:

```http
POST /api/auth/cleanup-expired
```

## 3. API chính trong project

- `POST /api/auth/login`
- `POST /api/auth/logout`
- `POST /api/auth/logoutAllDevices`
- `GET /api/auth/sessions/{userId}`
- `POST /api/auth/cleanup-expired`
- `GET /api/auth/cleanup-plan`

## 4. Ý nghĩa của `deviceId`

`deviceId` là nền tảng để:

- quản lý phiên theo từng thiết bị
- logout đúng phiên hiện tại
- thu hồi chính xác khi thiết bị thất lạc
- hiển thị danh sách phiên đang hoạt động cho người dùng

Không có `deviceId`, hệ thống chỉ có thể thu hồi mơ hồ theo người dùng hoặc token đơn lẻ, không đủ tốt cho bài toán đa thiết bị.

## 5. Cách chạy

```bash
gradlew test
gradlew bootRun
```

Ứng dụng chạy mặc định tại:

```text
http://localhost:8080
```
