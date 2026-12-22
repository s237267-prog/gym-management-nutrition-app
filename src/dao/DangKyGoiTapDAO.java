package dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.DangKyGoiTap;
import util.DBConnection;

public class DangKyGoiTapDAO {

    public void capNhatTrangThaiTuDong() {
        String homNay = LocalDate.now().toString();
        // Hết hạn theo ngày HOẶC hết buổi đối với gói THEO_BUOI
        String sqlExpireDate = "UPDATE DangKyGoiTap SET TrangThai = 'Hết hạn' " +
                               "WHERE TrangThai IN ('Đang hiệu lực', 'Chờ kích hoạt') AND date(NgayHetHan) < date(?)";
        String sqlExpireSession = "UPDATE DangKyGoiTap SET TrangThai = 'Hết hạn' " +
                                  "WHERE TrangThai = 'Đang hiệu lực' AND SoBuoiConLai <= 0 " +
                                  "AND MaGoi IN (SELECT MaGoi FROM GoiTap WHERE LoaiGoi = 'THEO_BUOI')";
        String sqlActivate = "UPDATE DangKyGoiTap SET TrangThai = 'Đang hiệu lực' " +
                             "WHERE TrangThai = 'Chờ kích hoạt' AND date(NgayBatDau) <= date(?) AND date(NgayHetHan) >= date(?)";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps1 = conn.prepareStatement(sqlExpireDate)) {
                ps1.setString(1, homNay);
                ps1.executeUpdate();
            }
            try (Statement st = conn.createStatement()) {
                st.executeUpdate(sqlExpireSession);
            }
            try (PreparedStatement ps2 = conn.prepareStatement(sqlActivate)) {
                ps2.setString(1, homNay);
                ps2.setString(2, homNay);
                ps2.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<DangKyGoiTap> layGoiTheoHoiVien(int maHV) {
        capNhatTrangThaiTuDong();
        List<DangKyGoiTap> list = new ArrayList<>();
        String sql = "SELECT dk.*, gt.TenGoi, gt.LoaiGoi, hv.HoTen " +
                     "FROM DangKyGoiTap dk " +
                     "JOIN GoiTap gt ON dk.MaGoi = gt.MaGoi " +
                     "JOIN HoiVien hv ON dk.MaHV = hv.MaHV " +
                     "WHERE dk.MaHV = ? ORDER BY dk.MaDK DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maHV);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                DangKyGoiTap dk = new DangKyGoiTap(
                    rs.getInt("MaDK"),
                    rs.getInt("MaHV"),
                    rs.getInt("MaGoi"),
                    rs.getString("NgayDangKy"),
                    rs.getString("NgayBatDau"),
                    rs.getString("NgayHetHan"),
                    rs.getInt("SoBuoiConLai"),
                    rs.getDouble("GiaApDung"),
                    rs.getDouble("DaThanhToan"),
                    rs.getDouble("ConNo"),
                    rs.getString("TrangThai"),
                    rs.getString("GhiChu")
                );
                dk.setTenGoi(rs.getString("TenGoi"));
                dk.setLoaiGoi(rs.getString("LoaiGoi"));
                dk.setTenHV(rs.getString("HoTen"));
                list.add(dk);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<DangKyGoiTap> layGoiDangHieuLuc(int maHV) {
        capNhatTrangThaiTuDong();
        List<DangKyGoiTap> list = new ArrayList<>();
        String sql = "SELECT dk.*, gt.TenGoi, gt.LoaiGoi, hv.HoTen " +
                     "FROM DangKyGoiTap dk " +
                     "JOIN GoiTap gt ON dk.MaGoi = gt.MaGoi " +
                     "JOIN HoiVien hv ON dk.MaHV = hv.MaHV " +
                     "WHERE dk.MaHV = ? AND dk.TrangThai = 'Đang hiệu lực' " +
                     "ORDER BY date(dk.NgayHetHan) ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maHV);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                DangKyGoiTap dk = new DangKyGoiTap(
                    rs.getInt("MaDK"),
                    rs.getInt("MaHV"),
                    rs.getInt("MaGoi"),
                    rs.getString("NgayDangKy"),
                    rs.getString("NgayBatDau"),
                    rs.getString("NgayHetHan"),
                    rs.getInt("SoBuoiConLai"),
                    rs.getDouble("GiaApDung"),
                    rs.getDouble("DaThanhToan"),
                    rs.getDouble("ConNo"),
                    rs.getString("TrangThai"),
                    rs.getString("GhiChu")
                );
                dk.setTenGoi(rs.getString("TenGoi"));
                dk.setLoaiGoi(rs.getString("LoaiGoi"));
                dk.setTenHV(rs.getString("HoTen"));
                list.add(dk);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Dùng chung Connection đang mở để tránh lỗi SQLite "database is locked"
    public int truMotBuoiTap(Connection conn, int maDK) throws SQLException {
        String sqlUpdate = "UPDATE DangKyGoiTap " +
                           "SET SoBuoiConLai = CASE WHEN SoBuoiConLai > 0 THEN SoBuoiConLai - 1 ELSE 0 END, " +
                           "    TrangThai = CASE WHEN SoBuoiConLai <= 1 THEN 'Hết hạn' ELSE TrangThai END " +
                           "WHERE MaDK = ?";
        String sqlSelect = "SELECT SoBuoiConLai FROM DangKyGoiTap WHERE MaDK = ?";

        try (PreparedStatement ps1 = conn.prepareStatement(sqlUpdate)) {
            ps1.setInt(1, maDK);
            ps1.executeUpdate();
        }
        try (PreparedStatement ps2 = conn.prepareStatement(sqlSelect)) {
            ps2.setInt(1, maDK);
            ResultSet rs = ps2.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public String layNgayHetHanCuoiCungCuaGoi(int maHV, int maGoi) {
        String sql = "SELECT MAX(NgayHetHan) FROM DangKyGoiTap " +
                     "WHERE MaHV = ? AND MaGoi = ? AND TrangThai IN ('Đang hiệu lực', 'Chờ kích hoạt')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maHV);
            pstmt.setInt(2, maGoi);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public double tinhTongNoHoiVien(int maHV) {
        String sql = "SELECT COALESCE(SUM(ConNo), 0) FROM DangKyGoiTap WHERE MaHV = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maHV);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Thêm đăng ký gói và trả về MaDK vừa sinh ra (để gắn sang ThuChi)
    public int themDangKyGoiTraVeID(DangKyGoiTap dk) {
        String sql = "INSERT INTO DangKyGoiTap (MaHV, MaGoi, NgayDangKy, NgayBatDau, NgayHetHan, SoBuoiConLai, GiaApDung, DaThanhToan, ConNo, TrangThai, GhiChu) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, dk.getMaHV());
            pstmt.setInt(2, dk.getMaGoi());
            pstmt.setString(3, dk.getNgayDangKy());
            pstmt.setString(4, dk.getNgayBatDau());
            pstmt.setString(5, dk.getNgayHetHan());
            pstmt.setInt(6, dk.getSoBuoiConLai());
            pstmt.setDouble(7, dk.getGiaApDung());
            pstmt.setDouble(8, dk.getDaThanhToan());
            pstmt.setDouble(9, dk.getConNo());
            pstmt.setString(10, dk.getTrangThai());
            pstmt.setString(11, dk.getGhiChu());
            if (pstmt.executeUpdate() > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean capNhatTrangThaiGoi(int maDK, String trangThaiMoi, String ngayHetHanMoi, String ghiChuMoi) {
        String sql = "UPDATE DangKyGoiTap SET TrangThai = ?, NgayHetHan = ?, GhiChu = ? WHERE MaDK = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, trangThaiMoi);
            pstmt.setString(2, ngayHetHanMoi);
            pstmt.setString(3, ghiChuMoi);
            pstmt.setInt(4, maDK);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean xoaDangKyGoi(int maDK) {
        String sql = "DELETE FROM DangKyGoiTap WHERE MaDK = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maDK);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}