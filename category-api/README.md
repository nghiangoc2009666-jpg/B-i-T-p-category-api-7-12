# Category API - Spring Boot 3.1.5 + Swagger 3

## Chạy
1. Tạo database `categorydb` (SQL Server) hoặc sửa `application.properties`.
2. `mvn spring-boot:run`
3. Swagger: http://localhost:8082/swagger-ui/index.html

## Endpoint
| Method | URL | Tham số (form-data) |
|---|---|---|
| GET | /api/category | |
| POST | /api/category/getCategory | id |
| POST | /api/category/addCategory | categoryName, icon (tùy chọn) |
| PUT | /api/category/updateCategory | categoryId, categoryName, icon (tùy chọn) |
| DELETE | /api/category/deleteCategory | categoryId |
| GET | /api/category/images/{filename} | |
