package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.HoiVien;
import util.DBConnection;

public class HoiVienDAO {

    public List<HoiVien> layTatCaHoiVien() {
        new DangKyGoiTapDAO().capNhatTrangThaiTuDong();
        List<HoiVien> list = new ArrayList<>();
        String sql = "SELECT hv.MaHV, hv.HoTen, hv.GioiTinh, hv.NamSinh, hv.SoDienThoai, " +
                     "COALESCE(hv.MaGoi, 0) AS MaGoi, " +
                     "COALESCE((SELECT GROUP_CONCAT(gt.TenGoi, ' + ') " +
                     "          FROM DangKyGoiTap dk JOIN GoiTap gt ON dk.MaGoi = gt.MaGoi " +
                     "          WHERE dk.MaHV = hv.MaHV AND dk.TrangThai IN ('Đang hiệu lực', 'Chờ kích hoạt')), 'Chưa có gói hiệu lực') AS DanhSachGoi, " +
                     "(SELECT MIN(dk.NgayBatDau) FROM DangKyGoiTap dk WHERE dk.MaHV = hv.MaHV AND dk.TrangThai IN ('Đang hiệu lực', 'Chờ kích hoạt')) AS NgayBD, " +
                     "(SELECT MAX(dk.NgayHetHan) FROM DangKyGoiTap dk WHERE dk.MaHV = hv.MaHV AND dk.TrangThai IN ('Đang hiệu lực', 'Chờ kích hoạt')) AS NgayHH " +
                     "FROM HoiVien hv ORDER BY hv.MaHV DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                HoiVien hv = new HoiVien(
                    rs.getInt("MaHV"),
                    rs.getString("HoTen"),
                    rs.getString("GioiTinh"),
                    rs.getInt("NamSinh"),
                    rs.getString("SoDienThoai"),
                    rs.getInt("MaGoi"),
                    rs.getString("NgayBD") != null ? rs.getString("NgayBD") : "---",
                    rs.getString("NgayHH") != null ? rs.getString("NgayHH") : "---"
                );
                hv.setTenGoi(rs.getString("DanhSachGoi"));
                list.add(hv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Thêm hội viên mới và trả về MaHV vừa sinh ra (trả về -1 nếu lỗi)
    public int themHoiVienTraVeID(HoiVien hv) {
        String sql = "INSERT INTO HoiVien (HoTen, GioiTinh, NamSinh, SoDienThoai, MaGoi, NgayBatDau, NgayHetHan) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, hv.getHoTen());
            pstmt.setString(2, hv.getGioiTinh());
            pstmt.setInt(3, hv.getNamSinh());
            pstmt.setString(4, hv.getSoDienThoai());
            pstmt.setInt(5, hv.getMaGoi());
            pstmt.setString(6, hv.getNgayBatDau());
            pstmt.setString(7, hv.getNgayHetHan());
            if (pstmt.executeUpdate() > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean suaHoiVien(HoiVien hv) {
        String sql = "UPDATE HoiVien SET HoTen = ?, GioiTinh = ?, NamSinh = ?, SoDienThoai = ? WHERE MaHV = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, hv.getHoTen());
            pstmt.setString(2, hv.getGioiTinh());
            pstmt.setInt(3, hv.getNamSinh());
            pstmt.setString(4, hv.getSoDienThoai());
            pstmt.setInt(5, hv.getMaHV());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean xoaHoiVien(int maHV) {
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM DangKyGoiTap WHERE MaHV = ?")) {
                ps1.setInt(1, maHV);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement("DELETE FROM HoiVien WHERE MaHV = ?")) {
                ps2.setInt(1, maHV);
                return ps2.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}