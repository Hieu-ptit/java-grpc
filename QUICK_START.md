# HƯỚNG DẪN NHANH - ORDER SERVICE

## Bước 1: Kiểm tra yêu cầu hệ thống

```bash
# Kiểm tra Java version (cần Java 21+)
java -version

# Kiểm tra Maven
mvn -version
```

## Bước 2: Build project

```bash
# Di chuyển vào thư mục project
cd order-service

# Build với Maven
mvn clean install
```

## Bước 3: Chạy ứng dụng

### Cách 1: Sử dụng script có sẵn (Khuyến nghị)
```bash
./run.sh
```

### Cách 2: Chạy bằng Maven
```bash
mvn spring-boot:run
```

### Cách 3: Chạy JAR trực tiếp
```bash
java -jar target/order-service-1.0.0.jar
```

## Bước 4: Test ứng dụng

### Test REST API
```bash
# Chạy script test tự động
./test-api.sh

# Hoặc test thủ công
curl http://localhost:8080/api/orders
```

### Test gRPC
```bash
# Cài đặt grpcurl (nếu chưa có)
# macOS: brew install grpcurl
# Linux: go install github.com/fullstorydev/grpcurl/cmd/grpcurl@latest

# List services
grpcurl -plaintext localhost:9090 list

# Get order
grpcurl -plaintext -d '{"id": 1}' localhost:9090 order.OrderService/GetOrder
```

## Bước 5: Import Postman Collection

1. Mở Postman
2. Import file: `Order-Service-API.postman_collection.json`
3. Bắt đầu test các API

## Các URL quan trọng

- REST API: http://localhost:8080/api/orders
- gRPC: localhost:9090
- Swagger (nếu có): http://localhost:8080/swagger-ui.html

## Các API endpoints chính

### 1. Tạo đơn hàng
```
POST http://localhost:8080/api/orders
```

### 2. Xem đơn hàng
```
GET http://localhost:8080/api/orders/{id}
```

### 3. Danh sách đơn hàng
```
GET http://localhost:8080/api/orders?page=0&size=10
```

### 4. Cập nhật đơn hàng
```
PUT http://localhost:8080/api/orders/{id}
```

### 5. Xóa đơn hàng
```
DELETE http://localhost:8080/api/orders/{id}
```

## Troubleshooting

### Lỗi port đã được sử dụng
```bash
# Tìm process đang dùng port 8080
lsof -i :8080

# Kill process
kill -9 <PID>
```

### Lỗi Java version
```bash
# Set JAVA_HOME đến Java 21
export JAVA_HOME=/path/to/java21
export PATH=$JAVA_HOME/bin:$PATH
```

### Build lỗi
```bash
# Clean và rebuild
mvn clean install -U -DskipTests
```

## Docker Deployment

```bash
# Build Docker image
docker build -t order-service:1.0.0 .

# Run với docker-compose
docker-compose up -d

# Xem logs
docker-compose logs -f

# Stop
docker-compose down
```

## Tính năng chính

✅ Spring Boot 4.0
✅ WebFlux (Reactive)
✅ gRPC Server
✅ Virtual Threads (Java 21)
✅ R2DBC + H2 Database
✅ CRUD đầy đủ
✅ REST & gRPC API
✅ Sample data sẵn có

## Cấu trúc dữ liệu mẫu

Project đã có sẵn 3 đơn hàng mẫu:
- Order ID 1: Laptop Dell XPS + Mouse
- Order ID 2: iPhone 15
- Order ID 3: Samsung TV + HDMI Cable

## Support

Nếu gặp vấn đề, kiểm tra:
1. Java version >= 21
2. Maven đã cài đặt
3. Port 8080 và 9090 chưa bị chiếm
4. Đọc logs trong terminal

Happy Coding! 🚀
