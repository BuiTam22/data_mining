# 📊 Luồng Dự Án Data Mining - Online Judge User Usage Analysis

## 📑 MỤC LỤC

- [🎯 Tổng Quan Dự Án](#-tổng-quan-dự-án)
- [📥 1. DATA ĐẦU VÀO (Input Data)](#-1-data-đầu-vào-input-data)
  - [1.1. Raw Data từ Online Judge](#11-raw-data-từ-online-judge)
  - [1.2. Cấu Trúc Dữ Liệu Thô](#12-cấu-trúc-dữ-liệu-thô)
- [🧹 2. LÀM SẠCH DỮ LIỆU (Data Cleaning/Preprocessing)](#-2-làm-sạch-dữ-liệu-data-cleaningpreprocessing)
  - [2.1. Service: Collector Service (Port 8081)](#21-service-collector-service-port-8081)
- [🔬 3. PHÂN TÍCH DỮ LIỆU (Data Analysis)](#-3-phân-tích-dữ-liệu-data-analysis)
  - [3.1. Service: Analyzer Service (Port 8082)](#31-service-analyzer-service-port-8082)
  - [3.2. Các Thuật Toán Phân Tích](#32-các-thuật-toán-phân-tích)
    - [A. User Analysis (Phân tích người dùng)](#a-user-analysis-phân-tích-người-dùng)
    - [B. Problem Analysis (Phân tích bài tập)](#b-problem-analysis-phân-tích-bài-tập)
- [💡 4. OUTPUT (Kết Quả)](#-4-output-kết-quả)
  - [4.1. Service: Recommender Service (Port 8083)](#41-service-recommender-service-port-8083)
  - [4.2. Recommendation Algorithm](#42-recommendation-algorithm)
- [🔄 5. PIPELINE HOÀN CHỈNH (Data Mining Pipeline)](#-5-pipeline-hoàn-chỉnh-data-mining-pipeline)
  - [5.1. Sơ Đồ Luồng Dữ Liệu](#51-sơ-đồ-luồng-dữ-liệu)
  - [5.2. Các Bước Trong Pipeline](#52-các-bước-trong-pipeline)
- [🎯 6. TÁC DỤNG VÀ ỨNG DỤNG](#-6-tác-dụng-và-ứng-dụng)
  - [6.1. Mục Đích Chính](#61-mục-đích-chính)
  - [6.2. Use Cases](#62-use-cases)
- [📊 7. CÁC KỸ THUẬT DATA MINING ĐƯỢC SỬ DỤNG](#-7-các-kỹ-thuật-data-mining-được-sử-dụng)
  - [7.1. Data Preprocessing](#71-data-preprocessing)
  - [7.2. Data Analysis](#72-data-analysis)
  - [7.3. Pattern Discovery](#73-pattern-discovery)
  - [7.4. Evaluation](#74-evaluation)
- [🚀 8. WORKFLOW THỰC TẾ](#-8-workflow-thực-tế)
  - [8.1. Quy Trình Sử Dụng](#81-quy-trình-sử-dụng)
  - [8.2. Daily Analysis Job](#82-daily-analysis-job)
- [📈 9. MỞ RỘNG TƯƠNG LAI](#-9-mở-rộng-tương-lai)
  - [9.1. Thuật Toán Có Thể Thêm](#91-thuật-toán-có-thể-thêm)
  - [9.2. Cải Thiện Pipeline](#92-cải-thiện-pipeline)
- [📝 10. KẾT LUẬN](#-10-kết-luận)

---

## 🎯 Tổng Quan Dự Án

Dự án này là một hệ thống **Data Mining** để phân tích hành vi sử dụng của người dùng trên Online Judge (OJ) và đưa ra gợi ý bài tập phù hợp. Hệ thống được xây dựng theo kiến trúc **microservices** với 3 service chính.

---

## 📥 1. DATA ĐẦU VÀO (Input Data)

### 1.1. Raw Data từ Online Judge

**Nguồn dữ liệu:**
- **Usage Events** (Sự kiện sử dụng):
  - `SUBMIT`: Người dùng nộp bài giải
  - `SUBMIT_SOLUTION`: Nộp solution
  - `LOGIN`: Đăng nhập hệ thống
  - `VIEW_PROBLEM`: Xem đề bài
  - `LOGOUT`: Đăng xuất

- **Activity Logs** (Nhật ký hoạt động):
  - `VIEW_PROBLEM_DETAIL`: Xem chi tiết bài tập
  - `COMMENT`: Bình luận
  - `LIKE`: Thích bài
  - `BOOKMARK`: Đánh dấu
  - `SHARE`: Chia sẻ

### 1.2. Cấu Trúc Dữ Liệu Thô

**UsageEvent:**
```json
{
  "userId": "uuid",
  "problemId": "uuid",
  "eventType": "SUBMIT",
  "metadata": {
    "language": "JAVA|PYTHON|CPP|C|JAVASCRIPT",
    "result": "ACCEPTED|WRONG_ANSWER|TIME_LIMIT_EXCEEDED|RUNTIME_ERROR|COMPILATION_ERROR",
    "executionTime": 1234,
    "memoryUsed": 256000
  },
  "createdAt": "2024-01-15T10:30:00"
}
```

**ActivityLog:**
```json
{
  "userId": "uuid",
  "action": "VIEW_PROBLEM_DETAIL",
  "targetId": "problem-uuid",
  "metadata": {
    "duration": 300
  },
  "createdAt": "2024-01-15T10:30:00"
}
```

---

## 🧹 2. LÀM SẠCH DỮ LIỆU (Data Cleaning/Preprocessing)

### 2.1. Service: **Collector Service** (Port 8081)

**Chức năng:**
- Thu thập và lưu trữ dữ liệu thô từ Online Judge
- Tiền xử lý dữ liệu cơ bản

**Các bước làm sạch:**

1. **Validation (Kiểm tra tính hợp lệ):**
   - Kiểm tra `userId` và `problemId` không null
   - Kiểm tra `eventType` hợp lệ
   - Validate format của metadata JSON

2. **Data Normalization (Chuẩn hóa dữ liệu):**
   - Chuyển đổi metadata từ Map/Object → JSON string
   - Đảm bảo timestamp được lưu đúng format

3. **Soft Delete Pattern:**
   - Sử dụng `deletedAt` thay vì xóa vật lý
   - Cho phép khôi phục dữ liệu nếu cần

4. **Indexing (Đánh chỉ mục):**
   - Index trên `user_id` để truy vấn nhanh
   - Index trên `event_type` để filter hiệu quả

**Code tham khảo:**
```java
// collector-service/src/main/java/com/ojmining/collector_service/service/CollectorService.java
// Dòng 28-40: Thu thập và validate dữ liệu
```

---

## 🔬 3. PHÂN TÍCH DỮ LIỆU (Data Analysis)

### 3.1. Service: **Analyzer Service** (Port 8082)

**Chức năng:**
- Phân tích dữ liệu từ Collector Service
- Tạo các thống kê và tổng hợp (aggregations)
- Xác định skill level của user

### 3.2. Các Thuật Toán Phân Tích

#### A. **User Analysis (Phân tích người dùng)**

**Thuật toán:**
1. **Filtering (Lọc dữ liệu):**
   - Lọc các events có `eventType = "SUBMIT"` hoặc `"SUBMIT_SOLUTION"`
   - Loại bỏ các events không liên quan

2. **Aggregation (Tổng hợp):**
   - Đếm tổng số submissions: `totalSubmissions`
   - Đếm số accepted: `acceptedSubmissions`
   - Tính success rate: `successRate = acceptedSubmissions / totalSubmissions`

3. **Language Analysis:**
   - Đếm số lần sử dụng mỗi ngôn ngữ
   - Xác định ngôn ngữ yêu thích: `favoriteLang = max(languageCount)`

4. **Skill Level Classification (Phân loại trình độ):**
   ```java
   if (totalSubmissions < 10) → "BEGINNER"
   else if (successRate < 0.3) → "BEGINNER"
   else if (successRate < 0.7) → "INTERMEDIATE"
   else → "ADVANCED"
   ```

**Output: UserSummary**
```json
{
  "userId": "uuid",
  "totalSubmission": 150,
  "acceptedSubmission": 100,
  "successRate": 0.67,
  "favoriteLang": "JAVA",
  "skillLevel": "INTERMEDIATE",
  "lastActive": "2024-01-15T10:30:00"
}
```

#### B. **Problem Analysis (Phân tích bài tập)**

**Thuật toán:**
1. **Difficulty Score Calculation:**
   ```java
   acceptanceRate = acceptedCount / totalAttempts
   difficultyScore = 1.0 - acceptanceRate
   // Score cao = bài khó hơn
   ```

2. **Statistics Aggregation:**
   - Tổng số lần thử: `totalAttempts`
   - Số lần accepted: `acceptedCount`
   - Độ khó: `difficultyScore` (0.0 - 1.0)

**Output: ProblemStats**
```json
{
  "problemId": "uuid",
  "totalAttempts": 500,
  "acceptedCount": 200,
  "difficultyScore": 0.6,
  "lastUpdated": "2024-01-15T10:30:00"
}
```

**Code tham khảo:**
```java
// analyzer-service/src/main/java/com/ojmining/analyzer_service/service/AnalyzerService.java
// Dòng 32-97: Phân tích user
// Dòng 99-121: Phân tích problem
```

---

## 💡 4. OUTPUT (Kết Quả)

### 4.1. Service: **Recommender Service** (Port 8083)

**Chức năng:**
- Sinh gợi ý bài tập phù hợp cho từng user
- Lưu trữ kết quả recommendation
- Thu thập feedback từ user

### 4.2. Recommendation Algorithm

#### **Content-Based Filtering**

**Thuật toán:**

1. **Target Difficulty Calculation (Tính độ khó mục tiêu):**
   ```java
   BEGINNER:     targetDifficulty = 0.2 + successRate * 0.2  // 0.2 - 0.4
   INTERMEDIATE: targetDifficulty = 0.4 + successRate * 0.3  // 0.4 - 0.7
   ADVANCED:     targetDifficulty = 0.7 + successRate * 0.3  // 0.7 - 1.0
   ```

2. **Score Calculation (Tính điểm phù hợp):**
   ```java
   difficultyMatch = 1.0 - |problemDifficulty - targetDifficulty|
   score = max(0.0, difficultyMatch)
   ```

3. **Filtering & Ranking:**
   - Chỉ recommend nếu `score > 0.3`
   - Sắp xếp theo score giảm dần
   - Lấy top N recommendations

**Output: RecommendationDTO**
```json
{
  "problemId": "uuid",
  "score": 0.85,
  "algorithm": "CONTENT_BASED"
}
```

**Code tham khảo:**
```java
// recommender-service/src/main/java/com/ojmining/recommender_service/service/RecommenderService.java
// Dòng 55-175: Thuật toán recommendation
```

---

## 🔄 5. PIPELINE HOÀN CHỈNH (Data Mining Pipeline)

### 5.1. Sơ Đồ Luồng Dữ Liệu

```
┌─────────────────┐
│  Online Judge   │
│   (Data Source) │
└────────┬────────┘
         │ Raw Events
         ▼
┌─────────────────────────────────────┐
│  1. COLLECTOR SERVICE (Port 8081)   │
│  - Thu thập dữ liệu thô             │
│  - Data Cleaning & Validation       │
│  - Lưu vào Database (schema:       │
│    collector)                       │
└────────┬────────────────────────────┘
         │ Cleaned Data
         ▼
┌───────────────────────────────────┐
│  PostgreSQL Database               │
│  - collector.usage_event           │
│  - collector.activity_log          │
└────────┬───────────────────────────┘
         │
         │ Feign Client API Call
         ▼
┌─────────────────────────────────────┐
│  2. ANALYZER SERVICE (Port 8082)    │
│  - Phân tích dữ liệu                │
│  - Tính toán thống kê               │
│  - Phân loại skill level            │
│  - Lưu vào Database (schema:        │
│    analyzer)                        │
└────────┬────────────────────────────┘
         │ Analyzed Data
         │ (UserSummary, ProblemStats)
         ▼
┌─────────────────────────────────────┐
│  PostgreSQL Database                 │
│  - analyzer.user_summary            │
│  - analyzer.problem_stats           │
└────────┬─────────────────────────────┘
         │
         │ Feign Client API Call
         ▼
┌─────────────────────────────────────┐
│  3. RECOMMENDER SERVICE (Port 8083) │
│  - Content-Based Filtering          │
│  - Tính điểm phù hợp                │
│  - Sinh recommendations             │
│  - Lưu vào Database (schema:        │
│    recommender)                     │
└────────┬────────────────────────────┘
         │ Recommendations
         ▼
┌─────────────────────────────────────┐
│  PostgreSQL Database                 │
│  - recommender.recommendation_result│
│  - recommender.feedback             │
└────────┬────────────────────────────┘
         │
         │ REST API
         ▼
┌─────────────────────────────────────┐
│  4. DEMO UI (Frontend)              │
│  - Hiển thị thống kê                │
│  - Hiển thị recommendations         │
│  - Thu thập feedback                │
└─────────────────────────────────────┘
```

### 5.2. Các Bước Trong Pipeline

#### **Bước 1: Data Collection (Thu thập dữ liệu)**
- **Input:** Raw events từ Online Judge
- **Process:** Validation, normalization, indexing
- **Output:** Cleaned data trong `collector.usage_event`

#### **Bước 2: Data Preprocessing (Tiền xử lý)**
- **Input:** Cleaned events từ Collector
- **Process:** 
  - Filter events theo type
  - Parse metadata JSON
  - Extract features (language, result, etc.)
- **Output:** Structured data ready for analysis

#### **Bước 3: Data Analysis (Phân tích)**
- **Input:** Structured events
- **Process:**
  - Aggregation (count, sum, average)
  - Classification (skill level)
  - Statistical calculations (success rate)
- **Output:** `UserSummary`, `ProblemStats`

#### **Bước 4: Pattern Discovery (Khám phá mẫu)**
- **Input:** UserSummary, ProblemStats
- **Process:**
  - Matching difficulty với skill level
  - Score calculation
  - Ranking
- **Output:** Recommendations với scores

#### **Bước 5: Knowledge Application (Ứng dụng tri thức)**
- **Input:** Recommendations
- **Process:**
  - Hiển thị cho user
  - Thu thập feedback
  - Cải thiện model (future work)
- **Output:** User experience được cải thiện

---

## 🎯 6. TÁC DỤNG VÀ ỨNG DỤNG

### 6.1. Mục Đích Chính

1. **Personalized Learning (Học tập cá nhân hóa):**
   - Gợi ý bài tập phù hợp với trình độ của từng user
   - Tránh bài quá dễ hoặc quá khó

2. **User Behavior Analysis (Phân tích hành vi):**
   - Hiểu được pattern sử dụng của user
   - Xác định skill level tự động
   - Theo dõi tiến độ học tập

3. **Problem Difficulty Assessment (Đánh giá độ khó):**
   - Tính toán độ khó bài tập dựa trên acceptance rate
   - Giúp quản trị viên phân loại bài tập

4. **System Optimization (Tối ưu hệ thống):**
   - Phân tích dữ liệu để cải thiện trải nghiệm
   - Tối ưu recommendation algorithm

### 6.2. Use Cases

- **Online Judge Platforms:** Gợi ý bài tập cho competitive programmers
- **E-Learning Systems:** Đề xuất bài tập phù hợp với học sinh
- **Coding Practice Apps:** Cá nhân hóa lộ trình học lập trình
- **Educational Analytics:** Phân tích hiệu quả học tập

---

## 📊 7. CÁC KỸ THUẬT DATA MINING ĐƯỢC SỬ DỤNG

### 7.1. Data Preprocessing
- ✅ **Data Cleaning:** Validation, normalization
- ✅ **Data Transformation:** JSON parsing, feature extraction
- ✅ **Data Integration:** Aggregating from multiple sources

### 7.2. Data Analysis
- ✅ **Descriptive Statistics:** Count, average, rate calculations
- ✅ **Classification:** Skill level classification (BEGINNER/INTERMEDIATE/ADVANCED)
- ✅ **Clustering:** K-means clustering để nhóm users theo behavior và skill level
- ✅ **Correlation Analysis:** Phân tích tương quan giữa programming language và success rate

### 7.3. Pattern Discovery
- ✅ **Association Rule Mining:** Thuật toán Apriori đơn giản để tìm luật kết hợp giữa các problems
  - Support: Tần suất xuất hiện của itemset
  - Confidence: Xác suất consequent xuất hiện khi antecedent xuất hiện
  - Lift: Độ mạnh của association rule
- ✅ **Frequent Pattern Mining:** Tìm các patterns thường xuyên (single items, pairs, triplets)
- ✅ **Recommendation Systems:** 
  - Content-Based Filtering: Dựa trên difficulty matching
  - Collaborative Filtering: Dựa trên users tương tự
  - Hybrid Approach: Kết hợp cả hai phương pháp
- ✅ **Scoring & Ranking:** Difficulty matching algorithm

### 7.4. Evaluation
- ✅ **Feedback Collection:** User feedback về recommendations
- ✅ **Performance Metrics:** Score calculation, accuracy tracking

---

## 🚀 8. WORKFLOW THỰC TẾ

### 8.1. Quy Trình Sử Dụng Cơ Bản

1. **Generate Mock Data:**
   ```bash
   POST /api/collector/mock/generate?users=50&eventsPerUser=100
   ```
   → Tạo dữ liệu mẫu để test

2. **Analyze User:**
   ```bash
   POST /api/analyzer/users/{userId}/analyze
   ```
   → Phân tích dữ liệu user, tạo UserSummary

3. **Get Recommendations:**
   ```bash
   GET /api/recommender/users/{userId}/recommendations?limit=10
   ```
   → Lấy top 10 bài tập được gợi ý (sử dụng Hybrid: Content-Based + Collaborative Filtering)

4. **Submit Feedback:**
   ```bash
   POST /api/recommender/feedback
   ```
   → User phản hồi về recommendations

### 8.2. Data Mining Endpoints (Mới)

#### **Association Rule Mining:**
```bash
GET /api/analyzer/mining/association-rules?minSupport=0.1&minConfidence=0.5
```
→ Tìm luật kết hợp giữa các problems
- **Output:** Danh sách rules với support, confidence, lift
- **Ví dụ:** "Users who solved Problem A also solved Problem B" (confidence: 75%)

#### **Clustering:**
```bash
GET /api/analyzer/mining/clusters?k=3
```
→ Nhóm users thành k clusters dựa trên behavior
- **Output:** Danh sách clusters với userIds, avgSuccessRate, description
- **Clusters:** BEGINNER, INTERMEDIATE, ADVANCED

#### **Frequent Pattern Mining:**
```bash
GET /api/analyzer/mining/frequent-patterns?minSupport=0.1
```
→ Tìm patterns thường xuyên (problems được giải cùng nhau)
- **Output:** Danh sách patterns với frequency, support, patternType (SINGLE/PAIR/TRIPLE)

#### **Language Correlation Analysis:**
```bash
GET /api/analyzer/mining/language-correlation
```
→ Phân tích tương quan giữa programming language và success rate
- **Output:** Map<Language, AvgSuccessRate>
- **Ví dụ:** JAVA: 0.65, PYTHON: 0.72, CPP: 0.58

### 8.3. Daily Analysis Job

```bash
POST /api/analyzer/jobs/daily
```
→ Chạy phân tích hàng ngày cho tất cả users (batch processing)

---

## 📈 9. MỞ RỘNG TƯƠNG LAI

### 9.1. Thuật Toán Có Thể Thêm

1. **Collaborative Filtering:**
   - "Users who solved X also solved Y"
   - User-based hoặc Item-based CF

2. **Machine Learning Models:**
   - Neural Networks cho recommendation
   - Deep Learning để predict difficulty

3. **Association Rule Mining:**
   - Apriori algorithm
   - Tìm pattern: "Problem A → Problem B"

4. **Clustering:**
   - K-means để group users
   - Group problems by difficulty

### 9.2. Cải Thiện Pipeline

- Real-time processing với Kafka
- Batch processing với Spark
- Model training và retraining
- A/B testing cho recommendations

---

## 📝 10. KẾT LUẬN

Dự án này triển khai một **Data Mining Pipeline hoàn chỉnh** từ:
- **Input:** Raw events từ Online Judge
- **Processing:** Data cleaning, analysis, pattern discovery
- **Output:** Personalized recommendations

Pipeline tuân theo các bước chuẩn của Data Mining:
1. ✅ Data Collection
2. ✅ Data Cleaning & Preprocessing
3. ✅ Data Analysis & Transformation
4. ✅ Pattern Discovery
5. ✅ Knowledge Application

Đây là một dự án điển hình cho môn **Data Mining**, thể hiện đầy đủ các khái niệm và kỹ thuật quan trọng trong lĩnh vực này.

