# Blog Platform API

REST API cho một blog cá nhân: admin quản lý bài viết, khách đọc bài và gửi bình luận mà không cần đăng nhập.

**Demo:** https://blog-web-delta-sooty.vercel.app (backend chạy trên gói miễn phí, lần đầu mở có thể chờ khoảng 1 phút)
**API chạy trên:** https://blog-api-ge1e.onrender.com
**Frontend:** [blog-web](https://github.com/Sonlevis/blog-web)

## Tính năng

- Đăng nhập bằng JWT, phân quyền ADMIN
- Admin: tạo, sửa, xóa bài viết; xóa bình luận
- Khách: xem danh sách bài (phân trang, sắp xếp), xem chi tiết, gửi bình luận
- Tìm bài viết theo tiêu đề (`?keyword=...`)
- Validation dữ liệu và xử lý lỗi tập trung, trả JSON thống nhất
- Cấu hình tách dev/prod, Actuator health check
- Unit test (JUnit 5, Mockito) và integration test (MockMvc)

## Công nghệ

Java 21, Spring Boot 4, Spring Security (JWT), Spring Data JPA, PostgreSQL, H2 (test), Maven, Docker, springdoc (Swagger), Lombok

## Chạy thử (dev)

Yêu cầu: Java 21, PostgreSQL.

1. Tạo database tên `blogdb`.
2. Nếu mật khẩu tài khoản `postgres` của bạn khác `postgres`, đặt biến môi trường `DB_PASSWORD`.
3. Chạy:

```bash
./mvnw spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Tài khoản thử (chỉ có ở dev): `admin` / `admin123`, `reader` / `reader123`

## API chính

| Method            | Đường dẫn                                | Ai dùng   |
| ----------------- | ---------------------------------------- | --------- |
| POST              | /api/v1/auth/login                       | Mọi người |
| GET               | /api/v1/posts?page=0&size=10             | Mọi người |
| GET               | /api/v1/posts?page=0&size=10&keyword=... | Mọi người |
| GET               | /api/v1/posts/{id}                       | Mọi người |
| POST, PUT, DELETE | /api/v1/posts, /api/v1/posts/{id}        | ADMIN     |
| GET, POST         | /api/v1/posts/{postId}/comments          | Mọi người |
| DELETE            | /api/v1/comments/{id}                    | ADMIN     |

Chi tiết xem ở Swagger UI.

## Chạy test

```bash
./mvnw test
```

## Chạy production

```bash
./mvnw -DskipTests package
java -jar target/blog-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

Cần đặt các biến môi trường:

| Biến                             | Ý nghĩa                            |
| -------------------------------- | ---------------------------------- |
| DB_URL, DB_USERNAME, DB_PASSWORD | Kết nối PostgreSQL                 |
| JWT_SECRET                       | Khóa ký JWT (tối thiểu 32 byte)    |
| CORS_ALLOWED_ORIGINS             | Địa chỉ frontend được phép gọi API |
| ADMIN_USERNAME, ADMIN_PASSWORD   | Tài khoản admin đầu tiên           |

## Triển khai

- Database: PostgreSQL trên [Neon](https://neon.com)
- Backend: Docker trên [Render](https://render.com) (gói miễn phí, tự ngủ sau 15 phút không có người dùng)
- Frontend: [Vercel](https://vercel.com)

Mật khẩu và khóa bí mật chỉ đặt qua biến môi trường trên Render, không có trong code.

## Hướng phát triển

- Gắn tag cho bài viết
- Cho khách sửa, xóa bình luận của mình
