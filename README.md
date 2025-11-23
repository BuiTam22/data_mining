# Online Judge Data Mining Project

Dự án data mining để phân tích usage user của online judge, bao gồm 3 microservices:

## Kiến trúc

1. **collector-service** (Port 8081): Thu thập và tiền xử lý dữ liệu từ Online Judge
2. **analyzer-service** (Port 8082): Phân tích dữ liệu để tạo tri thức
3. **recommender-service** (Port 8083): Expose API để trả về recommendations cho Online Judge

## Cấu trúc Database

Mỗi service sử dụng schema riêng trong cùng một PostgreSQL database:

- `collector`: Lưu raw events và activity logs
- `analyzer`: Lưu user summaries và problem statistics
- `recommender`: Lưu recommendation results và feedback

## Yêu cầu

- Java 17+
- Maven 3.6+
- PostgreSQL 12+
- Spring Boot 3.2.3

## Setup

### 1. Tạo Database

```sql
CREATE DATABASE ojmining;
```

Sau đó chạy các file schema trong thư mục `sql/` của mỗi service:
- `collector-service/sql/schema.sql`
- `analyzer-service/sql/schema.sql`
- `recommender-service/sql/schema.sql`

### 2. Cấu hình

Cập nhật `application.properties` của mỗi service với thông tin database của bạn:
- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`

### 3. Chạy Services

```bash
# Terminal 1 - Collector Service
cd collector-service
mvn spring-boot:run

# Terminal 2 - Analyzer Service
cd analyzer-service
mvn spring-boot:run

# Terminal 3 - Recommender Service
cd recommender-service
mvn spring-boot:run
```

## API Endpoints

### Collector Service (http://localhost:8081)

- `POST /api/collector/events` - Thu thập usage event
- `POST /api/collector/activities` - Thu thập activity log
- `GET /api/collector/users/{userId}/events` - Lấy events của user
- `GET /api/collector/users/{userId}/activities` - Lấy activities của user
- `POST /api/collector/mock/generate?users=50&eventsPerUser=100` - Generate mock data

### Analyzer Service (http://localhost:8082)

- `POST /api/analyzer/users/{userId}/analyze` - Phân tích user
- `POST /api/analyzer/problems/{problemId}/analyze` - Phân tích problem
- `POST /api/analyzer/jobs/daily` - Chạy daily analysis job
- `GET /api/analyzer/users/{userId}/summary` - Lấy user summary
- `GET /api/analyzer/problems/{problemId}/stats` - Lấy problem stats

### Recommender Service (http://localhost:8083)

- `GET /api/recommender/users/{userId}/recommendations?limit=10` - Lấy recommendations cho user
- `POST /api/recommender/feedback` - Submit feedback về recommendation

## Workflow

1. **Generate Mock Data**: Gọi API generate mock data trong collector-service
2. **Analyze Users**: Gọi API analyze user trong analyzer-service để phân tích dữ liệu
3. **Get Recommendations**: Gọi API recommendations trong recommender-service để lấy gợi ý

## Ví dụ sử dụng

### 1. Generate Mock Data

```bash
curl -X POST "http://localhost:8081/api/collector/mock/generate?users=50&eventsPerUser=100"
```

### 2. Analyze a User

```bash
# Lấy một userId từ mock data, sau đó:
curl -X POST "http://localhost:8082/api/analyzer/users/{userId}/analyze"
```

### 3. Get Recommendations

```bash
curl "http://localhost:8083/api/recommender/users/{userId}/recommendations?limit=10"
```

## Swagger UI

Mỗi service có Swagger UI tại:
- Collector: http://localhost:8081/swagger-ui.html
- Analyzer: http://localhost:8082/swagger-ui.html
- Recommender: http://localhost:8083/swagger-ui.html

## Demo UI

Project bao gồm một giao diện web demo để thể hiện khả năng mining và phân tích dữ liệu:

### Chạy Demo UI

1. Mở file `demo-ui/index.html` trong trình duyệt web, hoặc:
2. Sử dụng web server đơn giản:

```bash
cd demo-ui
python -m http.server 8000
# Hoặc
npx http-server demo-ui -p 8000
```

Sau đó truy cập: `http://localhost:8000`

### Tính năng Demo UI

- 🎲 Generate Mock Data: Tạo dữ liệu mẫu để test
- 📊 User Statistics: Hiển thị thống kê chi tiết về user
- 📝 Usage Events: Xem các events sử dụng của user
- 🔬 User Analysis: Phân tích dữ liệu user
- 💡 Recommendations: Lấy gợi ý bài tập phù hợp
- 📈 Charts & Visualizations: Biểu đồ trực quan hóa dữ liệu

Xem thêm chi tiết trong `demo-ui/README.md`

## Lưu ý

- Hiện tại project sử dụng mock data vì chưa có Online Judge thật
- Các service giao tiếp với nhau qua Feign Client
- Database schema được tự động tạo khi chạy (hibernate.ddl-auto=update)
- CORS đã được cấu hình để frontend có thể truy cập các API

