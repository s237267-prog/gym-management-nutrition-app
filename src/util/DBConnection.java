package util;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static final String URL = khoiTaoDuongDanDB();

    private static String khoiTaoDuongDanDB() {
        String thuMucLuu = "C:" + File.separator + "ProgramData" + File.separator + "HunLam" + File.separator + "QuanLyPhongGym";
        File folder = new File(thuMucLuu);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        return "jdbc:sqlite:" + thuMucLuu + File.separator + "gym_database.db";
    }

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection(URL);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return conn;
    }

    private static void themCotNeuChuaCo(Statement stmt, String tenBang, String tenCot, String dinhNghiaCot) {
        try {
            stmt.execute("ALTER TABLE " + tenBang + " ADD COLUMN " + tenCot + " " + dinhNghiaCot);
        } catch (SQLException ignored) {
            // Bỏ qua nếu cột đã tồn tại
        }
    }

    public static void khoiTaoDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Bảng Tài Khoản
            stmt.execute("CREATE TABLE IF NOT EXISTS TaiKhoan (" +
                    "TenDangNhap TEXT PRIMARY KEY, " +
                    "MatKhau TEXT NOT NULL, " +
                    "QuyenHan TEXT NOT NULL)");

            // 2. Bảng Gói Tập (Hỗ trợ gói theo tháng & gói theo buổi PT)
            stmt.execute("CREATE TABLE IF NOT EXISTS GoiTap (" +
                    "MaGoi INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "TenGoi TEXT NOT NULL, " +
                    "ThoiHanThang INTEGER NOT NULL, " +
                    "GiaTien REAL NOT NULL, " +
                    "MoTa TEXT, " +
                    "LoaiGoi TEXT NOT NULL DEFAULT 'THEO_THANG', " +
                    "SoBuoi INTEGER NOT NULL DEFAULT 0)");
            themCotNeuChuaCo(stmt, "GoiTap", "LoaiGoi", "TEXT NOT NULL DEFAULT 'THEO_THANG'");
            themCotNeuChuaCo(stmt, "GoiTap", "SoBuoi", "INTEGER NOT NULL DEFAULT 0");

            // 3. Bảng Hội Viên
            stmt.execute("CREATE TABLE IF NOT EXISTS HoiVien (" +
                    "MaHV INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "HoTen TEXT NOT NULL, " +
                    "GioiTinh TEXT NOT NULL, " +
                    "NamSinh INTEGER NOT NULL, " +
                    "SoDienThoai TEXT, " +
                    "MaGoi INTEGER, " +
                    "NgayBatDau TEXT, " +
                    "NgayHetHan TEXT, " +
                    "FOREIGN KEY (MaGoi) REFERENCES GoiTap(MaGoi))");

            // 3b. Bảng Đăng Ký Gói Tập (Quan hệ N-N: 1 Hội viên mua nhiều gói)
            stmt.execute("CREATE TABLE IF NOT EXISTS DangKyGoiTap (" +
                    "MaDK INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "MaHV INTEGER NOT NULL, " +
                    "MaGoi INTEGER NOT NULL, " +
                    "NgayDangKy TEXT NOT NULL, " +
                    "NgayBatDau TEXT NOT NULL, " +
                    "NgayHetHan TEXT NOT NULL, " +
                    "SoBuoiConLai INTEGER NOT NULL DEFAULT 0, " +
                    "GiaApDung REAL NOT NULL, " +
                    "DaThanhToan REAL NOT NULL, " +
                    "ConNo REAL NOT NULL, " +
                    "TrangThai TEXT NOT NULL, " +
                    "GhiChu TEXT, " +
                    "FOREIGN KEY (MaHV) REFERENCES HoiVien(MaHV), " +
                    "FOREIGN KEY (MaGoi) REFERENCES GoiTap(MaGoi))");
            themCotNeuChuaCo(stmt, "DangKyGoiTap", "SoBuoiConLai", "INTEGER NOT NULL DEFAULT 0");

            // Tự động đồng bộ dữ liệu cũ từ HoiVien nếu DangKyGoiTap trống
            ResultSet rsCheckDK = stmt.executeQuery("SELECT COUNT(*) FROM DangKyGoiTap");
            if (rsCheckDK.next() && rsCheckDK.getInt(1) == 0) {
                stmt.execute("INSERT INTO DangKyGoiTap (MaHV, MaGoi, NgayDangKy, NgayBatDau, NgayHetHan, SoBuoiConLai, GiaApDung, DaThanhToan, ConNo, TrangThai, GhiChu) " +
                        "SELECT hv.MaHV, hv.MaGoi, COALESCE(hv.NgayBatDau, date('now')), hv.NgayBatDau, hv.NgayHetHan, " +
                        "COALESCE(gt.SoBuoi, 0), COALESCE(gt.GiaTien, 0), COALESCE(gt.GiaTien, 0), 0, " +
                        "CASE WHEN date(hv.NgayHetHan) < date('now') THEN 'Hết hạn' ELSE 'Đang hiệu lực' END, " +
                        "'Dữ liệu chuyển đổi từ hồ sơ cũ' " +
                        "FROM HoiVien hv LEFT JOIN GoiTap gt ON hv.MaGoi = gt.MaGoi " +
                        "WHERE hv.MaGoi IS NOT NULL AND hv.MaGoi > 0 AND hv.NgayBatDau IS NOT NULL AND hv.NgayHetHan IS NOT NULL");
            }

            // 4. Bảng Chỉ Số Sức Khỏe
            stmt.execute("CREATE TABLE IF NOT EXISTS ChiSoSucKhoe (" +
                    "MaChiSo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "MaHV INTEGER, " +
                    "NgayDo TEXT NOT NULL, " +
                    "ChieuCao REAL NOT NULL, " +
                    "CanNang REAL NOT NULL, " +
                    "TangNguoi TEXT NOT NULL, " +
                    "CaloMucTieu REAL NOT NULL, " +
                    "Carb REAL NOT NULL, " +
                    "Protein REAL NOT NULL, " +
                    "Fat REAL NOT NULL, " +
                    "FOREIGN KEY (MaHV) REFERENCES HoiVien(MaHV))");

            // 5. Bảng Thực Phẩm Việt Nam
            stmt.execute("CREATE TABLE IF NOT EXISTS ThucPham (" +
                    "MaTP INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "TenThucPham TEXT NOT NULL, " +
                    "NhomChat TEXT NOT NULL, " +
                    "Calo REAL NOT NULL, " +
                    "Carb REAL NOT NULL, " +
                    "Protein REAL NOT NULL, " +
                    "Fat REAL NOT NULL, " +
                    "DonViTinh TEXT)");

            // 6. Bảng Điểm Danh
            stmt.execute("CREATE TABLE IF NOT EXISTS DiemDanh (" +
                    "MaDD INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "MaHV INTEGER NOT NULL, " +
                    "ThoiGianCheckIn TEXT NOT NULL, " +
                    "TrangThai TEXT NOT NULL, " +
                    "FOREIGN KEY (MaHV) REFERENCES HoiVien(MaHV))");

            // 7. Bảng Máy Móc
            stmt.execute("CREATE TABLE IF NOT EXISTS MayMoc (" +
                    "MaMay INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "TenMay TEXT NOT NULL, " +
                    "LoaiMay TEXT, " +
                    "GiaMua REAL NOT NULL, " +
                    "SoLuong INTEGER NOT NULL, " +
                    "TinhTrang TEXT NOT NULL, " +
                    "HinhAnh TEXT)");

            // 8. Bảng Thu Chi & Công Nợ (Gắn MaDK để đồng bộ trả nợ 2 chiều)
            stmt.execute("CREATE TABLE IF NOT EXISTS ThuChi (" +
                    "MaGD INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "LoaiGD TEXT NOT NULL, " +
                    "DanhMuc TEXT NOT NULL, " +
                    "DoiTuong TEXT, " +
                    "TongTien REAL NOT NULL, " +
                    "DaThanhToan REAL NOT NULL, " +
                    "ConNo REAL NOT NULL, " +
                    "NgayGD TEXT NOT NULL, " +
                    "NguoiThucHien TEXT, " +
                    "GhiChu TEXT, " +
                    "MaDK INTEGER DEFAULT 0)");
            themCotNeuChuaCo(stmt, "ThuChi", "MaDK", "INTEGER DEFAULT 0");

            stmt.execute("INSERT OR IGNORE INTO TaiKhoan VALUES ('admin', '123456', 'Admin')");

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM ThucPham");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO ThucPham (TenThucPham, NhomChat, Calo, Carb, Protein, Fat, DonViTinh) VALUES " +
                        "('Cơm trắng (gạo tẻ nấu chín)', 'CARB', 130, 28.0, 2.7, 0.3, '100g chín')," +
                        "('Khoai lang luộc', 'CARB', 86, 20.0, 1.6, 0.1, '100g chín')," +
                        "('Bánh mì trắng Việt Nam', 'CARB', 249, 49.0, 8.0, 1.0, '100g')," +
                        "('Ức gà phi lê (áp chảo/luộc)', 'PROTEIN', 165, 0.0, 31.0, 3.6, '100g chín')," +
                        "('Thịt thăn bò', 'PROTEIN', 250, 0.0, 26.0, 15.0, '100g chín')," +
                        "('Trứng gà ta (nguyên quả)', 'PROTEIN', 155, 1.1, 13.0, 11.0, '100g (~2 quả)')," +
                        "('Cá lóc / Cá rô phi hấp', 'PROTEIN', 128, 0.0, 26.0, 2.7, '100g chín')," +
                        "('Đậu hũ trắng', 'PROTEIN', 76, 1.9, 8.0, 4.8, '100g')," +
                        "('Dầu ô liu / Dầu thực vật', 'FAT', 884, 0.0, 0.0, 100.0, '100ml')," +
                        "('Hạt điều / Đậu phộng rang', 'FAT', 567, 16.0, 25.0, 49.0, '100g')," +
                        "('Rau muống / Bông cải xanh luộc', 'RAU', 30, 5.0, 2.5, 0.3, '100g')");
            }

            System.out.println("Kết nối và khởi tạo Database SQLite thành công!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        khoiTaoDatabase();
    }
}