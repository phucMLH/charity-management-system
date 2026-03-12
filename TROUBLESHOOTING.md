# Hướng dẫn khắc phục sự cố

## Vấn đề phổ biến và cách giải quyết

### 1. Application không start được

#### Lỗi: Port 8080 already in use

```
Web server failed to start. Port 8080 was already in use.
```

**Giải pháp:**

```bash
# Windows: Tìm và kill process
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac: Tìm và kill process
lsof -ti:8080 | xargs kill -9

# Hoặc thay đổi port trong application.yml
server:
  port: 8081
```

#### Lỗi: Cannot connect to database

```
Connection to localhost:5432 refused
```

**Giải pháp:**

- Kiểm tra PostgreSQL đang chạy
- Kiểm tra credentials trong application.yml
- Nếu dùng Docker: Đảm bảo container database đã start

```bash
# Kiểm tra Docker containers
docker-compose ps

# Xem logs của database
docker-compose logs postgres

# Restart database
docker-compose restart postgres
```

### 2. Docker issues

#### Lỗi: docker-compose command not found

**Giải pháp:** Cài đặt Docker Compose

```bash
# Windows: Cài Docker Desktop (đã bao gồm docker-compose)
# Linux:
sudo apt-get install docker-compose

# Mac:
brew install docker-compose
```

#### Lỗi: Port conflicts

```
ERROR: for postgres  Cannot start service postgres:
Ports are not available: exposing port TCP 0.0.0.0:5432
```

**Giải pháp:** Thay đổi port mapping trong docker-compose.yml

```yaml
ports:
  - "5433:5432" # Thay vì 5432:5432
```

#### Lỗi: Volume permission denied

**Giải pháp:**

```bash
# Linux: Sửa permissions
sudo chown -R $USER:$USER ./volumes

# Hoặc xóa và tạo lại volumes
docker-compose down -v
docker-compose up -d
```

### 3. Maven build issues

#### Lỗi: Tests fail during build

```bash
# Skip tests để build
mvn clean install -DskipTests

# Chạy tests với verbose output
mvn test -X
```

#### Lỗi: Dependencies download failed

```bash
# Clear Maven cache và build lại
mvn dependency:purge-local-repository
mvn clean install
```

#### Lỗi: Java version mismatch

```
[ERROR] Failed to execute goal ...
(default-compile) on project: Compilation failure
```

**Giải pháp:** Kiểm tra Java version

```bash
java -version
# Phải là Java 17 hoặc cao hơn

# Set JAVA_HOME nếu cần
# Windows:
set JAVA_HOME=C:\Program Files\Java\jdk-17

# Linux/Mac:
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
```

### 4. Authentication issues

#### Lỗi: 401 Unauthorized

**Nguyên nhân:** Token không hợp lệ hoặc đã hết hạn

**Giải pháp:**

- Login lại để lấy token mới
- Kiểm tra token được gửi trong header đúng format

```
Authorization: Bearer <your-token-here>
```

#### Lỗi: 403 Forbidden

**Nguyên nhân:** Không có quyền truy cập

**Giải pháp:**

- Kiểm tra role của user
- Đảm bảo user có role phù hợp (ORGANIZER, ADMIN)

### 5. Database migration issues

#### Lỗi: Table already exists

**Giải pháp:**

```yaml
# Trong application.yml, thay đổi:
spring:
  jpa:
    hibernate:
      ddl-auto: update # hoặc validate
```

#### Reset database hoàn toàn

```bash
# Nếu dùng Docker
docker-compose down -v
docker-compose up -d

# Hoặc drop và tạo lại database
dropdb charity_db
createdb charity_db
```

### 6. Swagger UI không hiển thị

**Kiểm tra:**

1. URL đúng chưa: `http://localhost:8080/api/swagger-ui.html`
2. Application context path: `/api`

**Giải pháp:**

- Clear browser cache
- Kiểm tra SpringDoc dependency trong pom.xml
- Xem logs để tìm lỗi

### 7. CORS issues khi test từ Frontend

**Giải pháp:** Cập nhật CORS configuration

```java
@CrossOrigin(origins = "http://localhost:3000", maxAge = 3600)
// Hoặc trong SecurityConfig
```

### 8. JWT Token issues

#### Token không được tạo

```java
// Kiểm tra JWT_SECRET có đủ dài (minimum 256 bits)
jwt.secret=your-very-long-secret-key-at-least-256-bits-long
```

#### Token expire quá nhanh

```yaml
jwt:
  expiration: 86400000 # 24 hours in milliseconds
```

### 9. Performance issues

#### Application chạy chậm

**Giải pháp:**

```yaml
# Tắt SQL logging trong production
spring:
  jpa:
    show-sql: false
    properties:
      hibernate:
        format_sql: false

# Tăng connection pool
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
```

### 10. Testing issues

#### Tests fail với H2 database

**Giải pháp:** Đảm bảo có file `application-test.yml`:

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
```

Chạy tests với profile:

```bash
mvn test -Dspring.profiles.active=test
```

## Logs và Debugging

### Xem logs chi tiết

```yaml
# application.yml
logging:
  level:
    com.charity: DEBUG
    org.springframework: INFO
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

### Docker logs

```bash
# Xem logs của tất cả services
docker-compose logs

# Xem logs của một service cụ thể
docker-compose logs app

# Follow logs real-time
docker-compose logs -f app

# Xem 100 dòng cuối
docker-compose logs --tail=100 app
```

### Debug trong IDE

#### IntelliJ IDEA

1. Right click on `CharityManagementApplication.java`
2. Select "Debug 'CharityManagementApplication'"
3. Set breakpoints như bình thường

#### VS Code

1. Install "Java Extension Pack"
2. Set breakpoints
3. Press F5 to start debugging

## Liên hệ hỗ trợ

Nếu vấn đề vẫn chưa được giải quyết:

1. Kiểm tra logs chi tiết
2. Tìm kiếm issues tương tự trên GitHub
3. Tạo issue mới với:
   - Mô tả chi tiết vấn đề
   - Steps to reproduce
   - Error logs
   - Environment info (OS, Java version, Docker version)

## Resources hữu ích

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Docker Documentation](https://docs.docker.com/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [JWT.io](https://jwt.io/) - Debug JWT tokens
