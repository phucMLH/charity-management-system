# 🌟 Charity Management System - Backend API

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

Hệ thống quản lý từ thiện Backend RESTful API được xây dựng với Spring Boot, áp dụng kiến trúc MVC và nguyên tắc SOLID.

## Mục lục

- [Tính năng](#-tính-năng)
- [Công nghệ sử dụng](#-công-nghệ-sử-dụng)
- [Kiến trúc](#-kiến-trúc)
- [Cài đặt](#-cài-đặt)
- [Chạy với Docker](#-chạy-với-docker)
- [API Documentation](#-api-documentation)
- [Testing](#-testing)
- [Cấu trúc thư mục](#-cấu-trúc-thư-mục)

## Tính năng

### Authentication & Authorization

- JWT (JSON Web Token) authentication
- Role-based access control (USER, ORGANIZER, ADMIN)
- Secure password encryption với BCrypt
- Token-based session management

### Campaign Management

- Tạo, cập nhật, xóa chiến dịch từ thiện
- Quản lý trạng thái chiến dịch (PENDING, ACTIVE, COMPLETED, CANCELLED)
- Theo dõi tiến độ quyên góp
- Phân trang và sắp xếp kết quả

### Donation Management

- Quyên góp ẩn danh hoặc công khai
- Theo dõi lịch sử quyên góp
- Thống kê số tiền đóng góp theo chiến dịch
- Tích hợp nhiều phương thức thanh toán

### Beneficiary Management

- Quản lý người thụ hưởng
- Theo dõi trạng thái hỗ trợ
- Lưu trữ thông tin và câu chuyện

### Security Features

- CSRF protection
- XSS prevention
- SQL injection protection
- Input validation
- Secure headers

### API Documentation

- Swagger UI/OpenAPI 3.0
- Comprehensive endpoint documentation
- Interactive API testing
- Request/Response examples

## Công nghệ sử dụng

### Backend Framework

- **Spring Boot 3.2.0** - Core framework
- **Spring Security** - Authentication & Authorization
- **Spring Data JPA** - Database access layer
- **Hibernate** - ORM framework

### Database

- **PostgreSQL 16** - Production database
- **H2** - In-memory database for testing

### Security

- **JWT (jjwt 0.12.3)** - Token-based authentication
- **BCrypt** - Password hashing

### Documentation

- **Swagger/OpenAPI 3** - API documentation
- **SpringDoc OpenAPI** - Swagger integration

### Testing

- **JUnit 5** - Unit testing framework
- **Mockito** - Mocking framework
- **Spring Boot Test** - Integration testing

### DevOps

- **Docker** - Containerization
- **Docker Compose** - Multi-container orchestration
- **Maven** - Build automation

## Kiến trúc

Dự án áp dụng kiến trúc **MVC (Model-View-Controller)** và tuân thủ nguyên tắc **SOLID**:

```
├── model/           # Entities (Domain Models)
├── repository/      # Data Access Layer
├── service/         # Business Logic Layer
│   └── impl/        # Service implementations
├── controller/      # Presentation Layer (REST Controllers)
├── dto/             # Data Transfer Objects
│   ├── request/     # Request DTOs
│   └── response/    # Response DTOs
├── security/        # Security configurations
│   └── jwt/         # JWT utilities
├── exception/       # Exception handling
└── config/          # Application configurations
```

### SOLID Principles Applied

- **Single Responsibility**: Mỗi class có một nhiệm vụ rõ ràng
- **Open/Closed**: Mở rộng thông qua interface, đóng với modification
- **Liskov Substitution**: Interface và abstract class được sử dụng đúng cách
- **Interface Segregation**: Interface nhỏ gọn, tập trung
- **Dependency Inversion**: Phụ thuộc vào abstraction, không phụ thuộc vào implementation

## 💻 Cài đặt

### Yêu cầu

- Java 17 hoặc cao hơn
- Maven 3.6+
- PostgreSQL 12+ (nếu không dùng Docker)
- Docker & Docker Compose (tùy chọn)

### 1. Clone repository

```bash
git clone https://github.com/phucMLH/charity-management-system.git
cd charity-management-system
```

### 2. Cấu hình database

Tạo database PostgreSQL:

```sql
CREATE DATABASE charity_db;
```

Cập nhật file `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/charity_db
    username: your_username
    password: your_password
```

### 3. Build project

```bash
mvn clean install
```

### 4. Chạy application

```bash
mvn spring-boot:run
```

Application sẽ chạy tại `http://localhost:8080/api`

## Chạy với Docker

### Bước 1: Setup Configuration Files

**QUAN TRỌNG:** Tạo các file cần thiết từ template:

```bash
# Copy docker-compose template
cp docker-compose.example.yml docker-compose.yml

# Copy environment variables template
cp .env.example .env

# Hoặc trên Windows PowerShell
copy docker-compose.example.yml docker-compose.yml
copy .env.example .env
```

### Bước 2: Configure Environment Variables

**🔒 BẮT BUỘC:** Mở file `.env` và thay đổi các giá trị sau:

```env
# Đổi thành password phức tạp (minimum 16 ký tự)
DB_PASSWORD=YourStrongPassword123!

# Generate JWT secret mới (minimum 64 ký tự)
# Sử dụng: openssl rand -hex 32
JWT_SECRET=YourRandomSecretKey64CharactersMinimumForProductionUse

# Đổi password pgAdmin
PGADMIN_DEFAULT_PASSWORD=YourPgAdminPassword123!
```

### Bước 3: Start Services

```bash
# Build và start tất cả services
docker-compose up -d

# Xem logs
docker-compose logs -f app

# Stop services
docker-compose down

# Stop và xóa volumes
docker-compose down -v
```

Các services sẽ chạy tại:

- **Backend API**: http://localhost:8080/api
- **PostgreSQL**: localhost:5432
- **pgAdmin**: http://localhost:5050

### Cách 2: Docker riêng lẻ

```bash
# Build image
docker build -t charity-backend .

# Run container
docker run -d \
  -p 8080:8080 \
  -e DB_HOST=host.docker.internal \
  -e DB_PORT=5432 \
  -e DB_NAME=charity_db \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=postgres \
  --name charity-app \
  charity-backend
```

## API Documentation

### Swagger UI

Truy cập Swagger UI tại: http://localhost:8080/api/swagger-ui.html

### OpenAPI JSON

API specification: http://localhost:8080/api/v3/api-docs

### Các endpoint chính

#### Authentication

```
POST /api/auth/register  - Đăng ký tài khoản
POST /api/auth/login     - Đăng nhập
```

#### Campaigns

```
GET    /api/campaigns              - Danh sách tất cả chiến dịch
GET    /api/campaigns/{id}         - Chi tiết chiến dịch
POST   /api/campaigns              - Tạo chiến dịch mới (ORGANIZER/ADMIN)
PUT    /api/campaigns/{id}         - Cập nhật chiến dịch (Owner/ADMIN)
DELETE /api/campaigns/{id}         - Xóa chiến dịch (Owner/ADMIN)
GET    /api/campaigns/my-campaigns - Chiến dịch của tôi (ORGANIZER/ADMIN)
PATCH  /api/campaigns/{id}/status  - Cập nhật trạng thái (Owner/ADMIN)
```

#### Donations

```
GET  /api/donations/campaigns/{campaignId} - Danh sách donation theo chiến dịch
POST /api/donations/campaigns/{campaignId} - Tạo donation
GET  /api/donations/{id}                   - Chi tiết donation
GET  /api/donations/my-donations           - Donation của tôi (Authenticated)
```

### Example Usage

#### 1. Đăng ký tài khoản

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "organizer1",
    "email": "organizer1@example.com",
    "password": "password123",
    "fullName": "Nguyen Van A",
    "phoneNumber": "0123456789",
    "roles": ["organizer"]
  }'
```

#### 2. Đăng nhập

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "organizer1",
    "password": "password123"
  }'
```

Response:

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "organizer1",
  "email": "organizer1@example.com",
  "roles": ["ROLE_ORGANIZER"]
}
```

#### 3. Tạo chiến dịch (cần token)

```bash
curl -X POST http://localhost:8080/api/campaigns \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "title": "Giúp đỡ trẻ em vùng cao",
    "description": "Chiến dịch hỗ trợ học bổng cho trẻ em vùng cao",
    "targetAmount": 50000000,
    "startDate": "2024-01-01",
    "endDate": "2024-12-31",
    "imageUrl": "https://example.com/image.jpg"
  }'
```

#### 4. Quyên góp

```bash
curl -X POST http://localhost:8080/api/donations/campaigns/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "amount": 500000,
    "message": "Chúc chiến dịch thành công!",
    "anonymous": false,
    "paymentMethod": "Credit Card"
  }'
```

#### 5. Xem danh sách chiến dịch (có phân trang)

```bash
curl -X GET "http://localhost:8080/api/campaigns?page=0&size=10&sortBy=createdAt&sortDir=DESC"
```

## Testing

### Chạy tất cả tests

```bash
mvn test
```

### Chạy tests cụ thể

```bash
# Service tests
mvn test -Dtest=CampaignServiceTest

# Controller tests
mvn test -Dtest=CampaignControllerTest
```

### Test coverage

```bash
mvn clean test jacoco:report
```

Report sẽ được tạo tại: `target/site/jacoco/index.html`

### Test structure

```
src/test/java/
├── service/
│   ├── CampaignServiceTest.java
│   ├── DonationServiceTest.java
│   └── ...
└── controller/
    ├── CampaignControllerTest.java
    └── ...
```

## Cấu trúc thư mục

```
charity-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/charity/
│   │   │   ├── config/              # Configurations
│   │   │   ├── controller/          # REST Controllers
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   ├── exception/           # Exception handling
│   │   │   ├── model/               # JPA Entities
│   │   │   ├── repository/          # JPA Repositories
│   │   │   ├── security/            # Security configs
│   │   │   ├── service/             # Business logic
│   │   │   └── CharityManagementApplication.java
│   │   └── resources/
│   │       ├── application.yml      # Main configuration
│   │       └── application-test.yml # Test configuration
│   └── test/                        # Unit & Integration tests
├── Dockerfile                       # Docker image definition
├── docker-compose.yml              # Multi-container setup
├── pom.xml                         # Maven dependencies
├── .gitignore                      # Git ignore rules
├── .env.example                    # Environment variables template
└── README.md                       # Project documentation
```

## Security Best Practices

1. **JWT Secret**: Thay đổi JWT secret trong production (minimum 256 bits)
2. **Database Password**: Sử dụng password mạnh cho database
3. **HTTPS**: Luôn sử dụng HTTPS trong production
4. **Environment Variables**: Không commit sensitive data vào Git
5. **CORS**: Cấu hình CORS phù hợp với frontend domain
6. **Rate Limiting**: Cân nhắc thêm rate limiting cho production

## Environment Variables

Tạo file `.env` từ `.env.example`:

```bash
cp .env.example .env
```

Cập nhật các giá trị cần thiết:

```env
DB_HOST=postgres
DB_PORT=5432
DB_NAME=charity_db
DB_USERNAME=postgres
DB_PASSWORD=your-secure-password

JWT_SECRET=your-super-secret-jwt-key-minimum-256-bits

SPRING_PROFILES_ACTIVE=prod
```

## Deployment

### Deploy lên Cloud Platform

#### Heroku

```bash
heroku create charity-backend
heroku addons:create heroku-postgresql:hobby-dev
git push heroku main
```

#### AWS (Elastic Beanstalk)

```bash
eb init -p docker charity-backend
eb create charity-backend-env
eb deploy
```

#### Google Cloud Run

```bash
gcloud run deploy charity-backend \
  --source . \
  --platform managed \
  --region asia-southeast1
```

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## License

This project is licensed under the Apache License 2.0 - see the LICENSE file for details.
