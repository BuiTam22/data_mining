# Demo UI - User Usage Mining

Giao diện demo để thể hiện khả năng mining và phân tích dữ liệu sử dụng của người dùng trong hệ thống Online Judge.

## Tính năng

- 🎲 **Generate Mock Data**: Tạo dữ liệu mẫu để test
- 📊 **User Statistics**: Hiển thị thống kê chi tiết về user (submissions, success rate, skill level, etc.)
- 📝 **Usage Events**: Xem các events sử dụng của user
- 🔬 **User Analysis**: Phân tích dữ liệu user để tạo user summary
- 💡 **Recommendations**: Lấy gợi ý bài tập phù hợp cho user
- 📈 **Charts & Visualizations**: Biểu đồ trực quan hóa dữ liệu

## Cách sử dụng

### 1. Khởi động các services

Đảm bảo tất cả 3 services đã được khởi động:
- Collector Service (Port 8081)
- Analyzer Service (Port 8082)
- Recommender Service (Port 8083)

### 2. Mở giao diện demo

Mở file `index.html` trong trình duyệt web. Bạn có thể:
- Mở trực tiếp file HTML
- Hoặc sử dụng một web server đơn giản:

```bash
# Sử dụng Python
cd demo-ui
python -m http.server 8000

# Hoặc sử dụng Node.js
npx http-server demo-ui -p 8000
```

Sau đó truy cập: `http://localhost:8000`

### 3. Workflow demo

1. **Generate Mock Data**: 
   - Nhập số lượng users và events per user
   - Click "Generate Mock Data"
   
2. **Load User Data**:
   - Nhập User ID (hoặc để trống để tự động chọn)
   - Click "Load User Data" để xem thống kê và events

3. **Analyze User**:
   - Click "Analyze User" để phân tích dữ liệu user
   - Sau khi analyze, reload user data để xem kết quả

4. **Get Recommendations**:
   - Click "Get Recommendations" để lấy gợi ý bài tập

## Giao diện

Giao diện bao gồm:
- **Header**: Hiển thị trạng thái các services
- **Controls**: Các nút điều khiển và input
- **User Summary Card**: Thống kê chi tiết về user
- **Usage Statistics Chart**: Biểu đồ phân bố submissions
- **Recent Usage Events**: Danh sách các events gần đây
- **Recommendations**: Danh sách bài tập được gợi ý
- **Event Type Distribution Chart**: Biểu đồ phân bố loại events

## Lưu ý

- Đảm bảo các services đã được cấu hình CORS để frontend có thể truy cập
- Nếu gặp lỗi CORS, kiểm tra lại cấu hình trong các service
- User cần được analyze trước khi có thể xem summary và recommendations
