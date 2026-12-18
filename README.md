# Đồ án Quản lý quán trà sữa - Microservices

## Thông tin
- Sinh viên: Trần Thị Ngọc Nhung
- Đề tài: Quản lý quán trà sữa
- Công nghệ: ReactJS, Spring Boot 4, JPA, MySQL, SQL Server, RabbitMQ

## Kiến trúc

| Microservice | Port | Database | Chức năng chính |
|---|---:|---|---|
| menu-service | 8081 | MySQL `menu_db` | Loại đồ uống, đồ uống, size, topping |
| order-service | 8082 | SQL Server `order_db` | Giỏ hàng, đơn hàng, trạng thái, thanh toán |
| frontend | 5173 | - | Giao diện khách hàng và quản trị |

## Giao tiếp
- Đồng bộ: `Order Service -> Menu Service` bằng Spring `RestClient`.
- Bất đồng bộ: `order.created` qua exchange `order.exchange`, queue `order.created.queue`.
- Consumer Menu Service cập nhật `sold_count`.
- Message trùng lặp được bỏ qua bằng bảng `processed_order_events`.

## Chạy dự án

### 1. Cơ sở dữ liệu
Tạo database `menu_db` trên MySQL và `order_db` trên SQL Server.
Cấu hình mật khẩu bằng biến môi trường:
- `MYSQL_PASSWORD`
- `SQLSERVER_PASSWORD`

Các script khởi tạo dữ liệu mẫu nằm trong `database/`.

### 2. RabbitMQ
Khởi động RabbitMQ local tại `localhost:5672` bằng tài khoản `guest/guest`.

### 3. Backend
```bash
cd backend/menu-service
.\mvnw.cmd spring-boot:run

cd ../order-service
.\mvnw.cmd spring-boot:run
```

### 4. Frontend
```bash
cd frontend
npm install
npm run dev
```
Sao chép `.env.example` thành `.env` nếu cần đổi địa chỉ API.

## Quy trình chính
Đặt món -> gọi Menu Service kiểm tra món, size, topping và tính giá -> lưu đơn ->
gửi `order.created` qua RabbitMQ -> Menu Service cập nhật số ly đã bán.

## Quản trị đồ uống
- Thêm, sửa và xóa đồ uống có hộp xác nhận tùy chỉnh.
- Đồ uống bị xóa được chuyển vào thùng rác và có thể khôi phục.
- Ảnh đồ uống được tải từ máy tính; hệ thống lưu file trong thư mục `backend/menu-service/uploads`.

## Kiểm thử
- Maven tests: chạy `./mvnw.cmd test` trong từng backend.
- Frontend build: chạy `npm run build`.
- API mẫu: import Postman Collection trong `postman/`.