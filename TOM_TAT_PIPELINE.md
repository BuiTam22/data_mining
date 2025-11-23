# 📋 TÓM TẮT PIPELINE DATA MINING

## 🔄 LUỒNG DỮ LIỆU NGẮN GỌN

```
Online Judge → Collector → Analyzer → Recommender → UI
   (Raw)      (Clean)    (Stats)    (Recs)      (Display)
```

---

## 📥 INPUT (Dữ Liệu Đầu Vào)

**Raw Events từ Online Judge:**
- Usage Events: `SUBMIT`, `LOGIN`, `VIEW_PROBLEM`, `LOGOUT`
- Activity Logs: `VIEW_PROBLEM_DETAIL`, `COMMENT`, `LIKE`, `BOOKMARK`
- Metadata: `language`, `result`, `executionTime`, `memoryUsed`

---

## 🧹 DATA CLEANING (Làm Sạch)

**Service:** Collector Service (Port 8081)

**Các bước:**
1. ✅ Validation: Kiểm tra userId, problemId, eventType
2. ✅ Normalization: Chuyển metadata → JSON string
3. ✅ Indexing: Tạo index cho truy vấn nhanh
4. ✅ Soft Delete: Sử dụng deletedAt thay vì xóa vật lý

**Output:** Dữ liệu sạch trong `collector.usage_event`

---

## 🔬 DATA ANALYSIS (Phân Tích)

**Service:** Analyzer Service (Port 8082)

### Thuật Toán:

**1. User Analysis:**
- Filter: Lọc events `SUBMIT`/`SUBMIT_SOLUTION`
- Aggregate: Đếm submissions, accepted
- Calculate: `successRate = accepted / total`
- Classify: `BEGINNER` / `INTERMEDIATE` / `ADVANCED`
- Extract: `favoriteLang` (ngôn ngữ dùng nhiều nhất)

**2. Problem Analysis:**
- Calculate: `difficultyScore = 1.0 - acceptanceRate`
- Aggregate: `totalAttempts`, `acceptedCount`

**Output:** 
- `UserSummary`: Thống kê user
- `ProblemStats`: Thống kê bài tập

---

## 💡 OUTPUT (Kết Quả)

**Service:** Recommender Service (Port 8083)

### Thuật Toán: Content-Based Filtering

**Bước 1:** Tính target difficulty dựa trên skill level
```
BEGINNER:     0.2 - 0.4
INTERMEDIATE: 0.4 - 0.7
ADVANCED:     0.7 - 1.0
```

**Bước 2:** Tính score phù hợp
```
score = 1.0 - |problemDifficulty - targetDifficulty|
```

**Bước 3:** Filter & Rank
- Chỉ recommend nếu `score > 0.3`
- Sắp xếp theo score giảm dần
- Lấy top N

**Output:** Danh sách bài tập được gợi ý với score

---

## 🎯 TÁC DỤNG

1. **Personalized Learning:** Gợi ý bài tập phù hợp trình độ
2. **Behavior Analysis:** Phân tích hành vi user
3. **Difficulty Assessment:** Đánh giá độ khó bài tập
4. **System Optimization:** Cải thiện trải nghiệm

---

## 📊 PIPELINE CHUẨN DATA MINING

1. ✅ **Data Collection** → Collector Service
2. ✅ **Data Cleaning** → Collector Service
3. ✅ **Data Analysis** → Analyzer Service
4. ✅ **Pattern Discovery** → Recommender Service
5. ✅ **Knowledge Application** → Demo UI

---

## 🔧 CÔNG NGHỆ SỬ DỤNG

- **Backend:** Spring Boot, Java 17
- **Database:** PostgreSQL (3 schemas riêng biệt)
- **Communication:** Feign Client (REST API)
- **Frontend:** HTML/CSS/JavaScript
- **Architecture:** Microservices

---

## 📝 API ENDPOINTS CHÍNH

**Collector:**
- `POST /api/collector/events` - Thu thập event
- `POST /api/collector/mock/generate` - Tạo mock data

**Analyzer:**
- `POST /api/analyzer/users/{id}/analyze` - Phân tích user
- `GET /api/analyzer/users/{id}/summary` - Lấy thống kê

**Recommender:**
- `GET /api/recommender/users/{id}/recommendations` - Lấy gợi ý
- `POST /api/recommender/feedback` - Gửi feedback

---

## 🚀 CHẠY THỬ

1. Generate mock data: `POST /api/collector/mock/generate?users=50&eventsPerUser=100`
2. Analyze user: `POST /api/analyzer/users/{userId}/analyze`
3. Get recommendations: `GET /api/recommender/users/{userId}/recommendations?limit=10`

