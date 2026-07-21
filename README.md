# Event-Driven Microservices Architecture (Order & Inventory System)

Dự án minh họa kiến trúc hệ thống Microservices hướng sự kiện (Event-Driven Architecture) hoàn chỉnh, giải quyết bài toán đặt hàng và đồng bộ kho hàng bất đồng bộ sử dụng **Spring Boot 3**, **Apache Kafka**, **MySQL** và đóng gói bằng **Docker/Docker Compose**.

## 🏗️ Sơ đồ kiến trúc hệ thống (System Architecture)
```mermaid
sequenceDiagram
    autonumber
    actor Client as Khách hàng (Postman/Frontend)
    participant OS as Order Service (Port 8081)
    participant ODB as Order DB (MySQL :3306)
    participant K as Apache Kafka (Topic: order-events)
    participant IS as Inventory Service (Port 8082)
    participant IDB as Inventory DB (MySQL :3307)

    Client->>OS: POST /api/orders (Đặt hàng)
    Note over OS: Khởi tạo Entity Order<br/>Trạng thái: PLACED
    OS->>ODB: Lưu thông tin đơn hàng xuống Database
    OS->>K: Phát sự kiện (Order Placed Event) dạng JSON
    OS-->>Client: Trả về HTTP 201 (Created)
    
    Note over IS: Lắng nghe bất đồng bộ từ Kafka
    K->>IS: Consume sự kiện đơn hàng
    Note over IS: Phân tích thông tin SKU & số lượng
    IS->>IDB: Kiểm tra & Trừ kho (Deduct Stock)
```

🚀 Các công nghệ sử dụng (Tech Stack)

Back-end: Java 17, Spring Boot 3.2.4, Spring Data JPA, Lombok, Validation.

Message Broker: Apache Kafka (Confluent Platform).

Database: Multi-Database MySQL (Tách biệt hoàn toàn cho từng Service).

DevOps & Containers: Docker, Docker Compose (Multi-stage build).

Kiểm thử: Postman, Swagger/OpenAPI.

🛠️ Hướng dẫn cài đặt và chạy hệ thống

1. Yêu cầu hệ thống

Đã cài đặt Docker và Docker Compose.

Đã cài đặt Git.

2. Khởi chạy bằng Docker Compose

Chỉ cần chạy một câu lệnh duy nhất tại thư mục gốc để tự động build mã nguồn và khởi chạy toàn bộ 6 containers (Zookeeper, Kafka, 2 MySQLs, 2 Spring Services):

docker compose up --build -d


3. Khởi tạo dữ liệu mẫu (Seed Data)

Do sử dụng cơ chế tách biệt database (Database-per-service), bạn cần kết nối vào database kho hàng (inventory_db) tại cổng 3307 và thêm sản phẩm mẫu để test:

-- Kết nối vào localhost:3307 (Username: root / Password: root)
INSERT INTO inventories (sku_code, stock_quantity, updated_at) 
VALUES ('IPHONE15', 10, NOW());


4. Kiểm thử luồng nghiệp vụ (API Testing)

Sử dụng Postman gửi một request tạo đơn hàng mới:

Endpoint: POST http://localhost:8081/api/orders

Headers: Content-Type: application/json

Body:

{
  "skuCode": "IPHONE15",
  "price": 1000.00,
  "quantity": 2
}


Kết quả kỳ vọng:

API trả về mã đơn hàng thành công (HTTP Status 201 Created).

Kiểm tra database inventory_db (localhost:3307), số lượng mặt hàng IPHONE15 tự động bị trừ từ 10 xuống 8 nhờ cơ chế xử lý sự kiện bất đồng bộ qua Kafka.

