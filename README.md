Tên : Lâm Chấn Hưng
MSSV : 237267
Lớp : DH23TIN09
# 🏋️ Hệ Thống Quản Lý Phòng Gym & Tư Vấn Dinh Dưỡng (HunLam Gym)

Ứng dụng Desktop được phát triển bằng **Java Swing** và cơ sở dữ liệu **SQLite**, hỗ trợ số hóa toàn diện quy trình vận hành phòng tập thể hình kết hợp tính toán chỉ số sức khỏe và thực đơn dinh dưỡng cá nhân hóa.

---

## ✨ Tính Năng Nổi Bật

- **Quản lý Hội viên & Đa gói tập:** Hỗ trợ đăng ký đồng thời nhiều gói cho một hội viên (gói theo tháng và gói tập theo buổi cùng PT), tự động tính ngày hết hạn và số buổi còn lại.
- **Điểm danh thông minh (Check-in):** Kiểm tra trạng thái hiệu lực gói tập theo thời gian thực và tự động trừ số buổi PT khi hội viên check-in.
- **Quản lý Thu Chi & Công nợ 2 chiều:** Ghi nhận doanh thu, chi phí nhập thiết bị; tự động đồng bộ trạng thái thanh toán và trả nợ giữa hóa đơn Thu Chi với lịch sử đăng ký gói tập.
- **Tư vấn Dinh dưỡng & Chỉ số sức khỏe:** Tính toán BMI, Calo mục tiêu theo tạng người/mục tiêu và phân bổ tỷ lệ Macro (**Carb, Protein, Fat**) dựa trên bảng dữ liệu thực phẩm Việt Nam.
- **Quản lý Máy móc & Thống kê:** Theo dõi danh mục, số lượng, tình trạng bảo trì thiết bị phòng tập và trực quan hóa báo cáo doanh thu.

---

## 🏗️ Kiến Trúc & Công Nghệ Sử Dụng

- **Ngôn ngữ lập trình:** Java (JDK 17+)
- **Giao diện người dùng:** Java Swing
- **Cơ sở dữ liệu:** SQLite (`sqlite-jdbc-3.45.1.0`)
- **Mô hình tổ chức mã nguồn:** Phân tầng chuẩn 3 lớp (`gui` – `bus` – `dao` – `model` – `util`)
- **Đóng gói phần mềm:** Runnable JAR & Launch4j (`.exe` độc lập trên Windows)

---

## 📁 Cấu Trúc Thư Mục Dự Án

```text
QuanLyPhongGym/
├── src/
│   ├── model/       # Các lớp thực thể (HoiVien, GoiTap, DangKyGoiTap, ThuChi, MayMoc...)
│   ├── dao/         # Truy xuất dữ liệu SQLite (CRUD & đồng bộ công nợ)
│   ├── bus/         # Xử lý nghiệp vụ gói tập & tính toán dinh dưỡng
│   ├── gui/         # Giao diện người dùng Java Swing (LoginFrame, MainFrame, các Panel chức năng)
│   └── util/        # Kết nối và tự động khởi tạo cấu trúc SQLite (DBConnection)
├── lib/             # Thư viện ngoài (sqlite-jdbc, slf4j-api)
├── gym_database.db  # Cơ sở dữ liệu mẫu kèm theo dự án
└── README.md        # Tài liệu hướng dẫn dự án
