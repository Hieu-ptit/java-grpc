# Order Service - Spring Boot 4.0 + WebFlux + gRPC + Virtual Threads

## Tổng quan
Đây là một ứng dụng Spring Boot 4.0 hoàn chỉnh với các tính năng:
- ✅ Spring WebFlux (Reactive Programming)
- ✅ gRPC Server
- ✅ Virtual Threads (Java 21)
- ✅ R2DBC với H2 Database
- ✅ CRUD hoàn chỉnh cho đơn hàng (Order)
- ✅ REST API và gRPC API

## Yêu cầu hệ thống
- Java 21 hoặc cao hơn
- Maven 3.8+

## Cấu trúc project
```
order-service/
├── src/main/
│   ├── java/com/example/orderservice/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST Controllers
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── grpc/           # gRPC Service Implementation
│   │   ├── model/          # Entity Models
│   │   ├── repository/     # R2DBC Repositories
│   │   └── service/        # Business Logic
│   ├── proto/              # Protocol Buffer definitions
│   └── resources/
│       ├── application.yml # Application configuration
│       └── schema.sql      # Database schema
└── pom.xml
```

## Cài đặt và chạy

### 1. Build project
```bash
mvn clean install
```

### 2. Chạy ứng dụng
```bash
mvn spring-boot:run
```

Hoặc chạy file JAR:
```bash
java -jar target/order-service-1.0.0.jar
```

## Các cổng (Ports)
- **REST API**: http://localhost:8080
- **gRPC Server**: localhost:9090

## REST API Endpoints

### 1. Tạo đơn hàng mới
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Nguyen Van A",
    "customerEmail": "nguyenvana@example.com",
    "items": [
      {
        "productName": "Laptop Dell XPS",
        "quantity": 1,
        "price": 1500.0
      },
      {
        "productName": "Mouse Logitech",
        "quantity": 2,
        "price": 25.0
      }
    ],
    "shippingAddress": "123 Nguyen Hue, Ho Chi Minh City"
  }'
```

### 2. Lấy thông tin đơn hàng
```bash
curl http://localhost:8080/api/orders/1
```

### 3. Cập nhật đơn hàng
```bash
curl -X PUT http://localhost:8080/api/orders/1 \
  -H "Content-Type: application/json" \
  -d '{
    "status": "SHIPPED",
    "shippingAddress": "456 Le Loi, Hanoi"
  }'
```

### 4. Xóa đơn hàng
```bash
curl -X DELETE http://localhost:8080/api/orders/1
```

### 5. Danh sách đơn hàng (với phân trang)
```bash
curl "http://localhost:8080/api/orders?page=0&size=10"
```

## gRPC Testing

### Sử dụng grpcurl

#### 1. Cài đặt grpcurl
```bash
# macOS
brew install grpcurl

# Linux
go install github.com/fullstorydev/grpcurl/cmd/grpcurl@latest

# Windows
scoop install grpcurl
```

#### 2. Liệt kê các services
```bash
grpcurl -plaintext localhost:9090 list
```

#### 3. Tạo đơn hàng qua gRPC
```bash
grpcurl -plaintext -d '{
  "customer_name": "Tran Van B",
  "customer_email": "tranvanb@example.com",
  "items": [
    {
      "product_name": "iPhone 15 Pro",
      "quantity": 1,
      "price": 1200.0
    }
  ],
  "shipping_address": "789 Tran Hung Dao, Da Nang"
}' localhost:9090 order.OrderService/CreateOrder
```

#### 4. Lấy thông tin đơn hàng qua gRPC
```bash
grpcurl -plaintext -d '{"id": 1}' localhost:9090 order.OrderService/GetOrder
```

#### 5. Danh sách đơn hàng qua gRPC
```bash
grpcurl -plaintext -d '{"page": 0, "size": 10}' localhost:9090 order.OrderService/ListOrders
```

## Virtual Threads

Project này sử dụng Virtual Threads của Java 21 để cải thiện hiệu năng và khả năng mở rộng:
- Cấu hình trong `VirtualThreadConfig.java`
- Virtual Thread Executor cho xử lý bất đồng bộ
- Tối ưu hóa cho high-concurrency scenarios

## Database

Project sử dụng H2 in-memory database với R2DBC:
- Tự động khởi tạo schema khi start
- Có sẵn 3 đơn hàng mẫu
- Console H2 (nếu cần): http://localhost:8080/h2-console

## Kiến trúc Reactive

- **WebFlux**: Xử lý request reactive với Mono/Flux
- **R2DBC**: Database driver reactive
- **Non-blocking I/O**: Tối ưu hiệu năng và resource

## Order Status Flow
- `PENDING` → Đơn hàng mới tạo
- `PROCESSING` → Đang xử lý
- `SHIPPED` → Đã gửi hàng
- `DELIVERED` → Đã giao hàng
- `CANCELLED` → Đã hủy

## Troubleshooting

### Lỗi Port đã được sử dụng
```bash
# Đổi port trong application.yml
server:
  port: 8081  # Thay đổi port
```

### Lỗi Java version
Đảm bảo đang sử dụng Java 21:
```bash
java -version
```

### Build lỗi
```bash
# Clean và rebuild
mvn clean install -U
```

## Tính năng nâng cao

1. **Validation**: Tự động validate input với Bean Validation
2. **Error Handling**: Xử lý lỗi thống nhất cho REST và gRPC
3. **Logging**: Structured logging với SLF4J
4. **Reactive Streams**: Full reactive stack từ controller đến database

## License
MIT License
