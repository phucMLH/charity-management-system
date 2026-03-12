# API Testing với Postman/cURL

## Các bước test API

### 1. Khởi động ứng dụng

```bash
docker-compose up -d
# hoặc
mvn spring-boot:run
```

### 2. Đăng ký tài khoản Organizer

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "organizer1",
    "email": "organizer1@example.com",
    "password": "Password123",
    "fullName": "Nguyen Van A",
    "phoneNumber": "0901234567",
    "roles": ["organizer"]
  }'
```

### 3. Đăng nhập để lấy JWT Token

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "organizer1",
    "password": "Password123"
  }'
```

**Lưu token từ response để sử dụng cho các request tiếp theo!**

### 4. Tạo chiến dịch từ thiện

```bash
curl -X POST http://localhost:8080/api/campaigns \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "title": "Giúp đỡ trẻ em vùng cao 2024",
    "description": "Chiến dịch quyên góp sách vở và học bổng cho trẻ em nghèo vùng cao",
    "targetAmount": 100000000,
    "startDate": "2024-01-01",
    "endDate": "2024-12-31",
    "imageUrl": "https://example.com/campaign.jpg"
  }'
```

### 5. Xem danh sách chiến dịch (không cần đăng nhập)

```bash
curl -X GET "http://localhost:8080/api/campaigns?page=0&size=10"
```

### 6. Xem chi tiết một chiến dịch

```bash
curl -X GET http://localhost:8080/api/campaigns/1
```

### 7. Quyên góp cho chiến dịch (có thể ẩn danh)

```bash
# Quyên góp công khai
curl -X POST http://localhost:8080/api/donations/campaigns/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "amount": 1000000,
    "message": "Chúc các em học giỏi!",
    "anonymous": false,
    "paymentMethod": "Bank Transfer"
  }'

# Quyên góp ẩn danh (không cần token)
curl -X POST http://localhost:8080/api/donations/campaigns/1 \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 500000,
    "message": "Ủng hộ chiến dịch",
    "anonymous": true,
    "paymentMethod": "Cash"
  }'
```

### 8. Xem danh sách donations của một chiến dịch

```bash
curl -X GET "http://localhost:8080/api/donations/campaigns/1?page=0&size=10"
```

### 9. Xem chiến dịch của tôi

```bash
curl -X GET "http://localhost:8080/api/campaigns/my-campaigns?page=0&size=10" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 10. Cập nhật trạng thái chiến dịch

```bash
curl -X PATCH "http://localhost:8080/api/campaigns/1/status?status=ACTIVE" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 11. Cập nhật thông tin chiến dịch

```bash
curl -X PUT http://localhost:8080/api/campaigns/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "title": "Giúp đỡ trẻ em vùng cao 2024 - Updated",
    "description": "Mô tả đã được cập nhật",
    "targetAmount": 150000000,
    "startDate": "2024-01-01",
    "endDate": "2024-12-31",
    "imageUrl": "https://example.com/new-image.jpg"
  }'
```

### 12. Đăng ký tài khoản User thông thường

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "donor1",
    "email": "donor1@example.com",
    "password": "Password123",
    "fullName": "Tran Thi B",
    "phoneNumber": "0912345678"
  }'
```

### 13. Xem donations của tôi (cần đăng nhập)

```bash
curl -X GET "http://localhost:8080/api/donations/my-donations?page=0&size=10" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 14. Xem chiến dịch theo status

```bash
# Active campaigns
curl -X GET "http://localhost:8080/api/campaigns/status/ACTIVE?page=0&size=10"

# Pending campaigns
curl -X GET "http://localhost:8080/api/campaigns/status/PENDING?page=0&size=10"

# Completed campaigns
curl -X GET "http://localhost:8080/api/campaigns/status/COMPLETED?page=0&size=10"
```

### 15. Xóa chiến dịch (chỉ owner hoặc admin)

```bash
curl -X DELETE http://localhost:8080/api/campaigns/1 \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## Test Error Handling

### 1. Đăng nhập sai password

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "organizer1",
    "password": "wrongpassword"
  }'
```

### 2. Truy cập endpoint cần quyền mà không có token

```bash
curl -X POST http://localhost:8080/api/campaigns \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Campaign"
  }'
```

### 3. Validation error - thiếu required field

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test",
    "email": "invalid-email"
  }'
```

### 4. Truy cập resource không tồn tại

```bash
curl -X GET http://localhost:8080/api/campaigns/99999
```

## Kiểm tra Health

```bash
# Health check
curl http://localhost:8080/api/actuator/health

# Info endpoint
curl http://localhost:8080/api/actuator/info
```

## Import vào Postman

Bạn có thể import các cURL commands trên vào Postman bằng cách:

1. Mở Postman
2. Click "Import" button
3. Chọn tab "Raw text"
4. Paste cURL command
5. Click "Continue" và "Import"

Hoặc truy cập Swagger UI để test trực tiếp:
**http://localhost:8080/api/swagger-ui.html**
