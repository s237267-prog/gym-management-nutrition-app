package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ThuChi;
import util.DBConnection;

public class ThuChiDAO {

    public List<ThuChi> layTatCaGiaoDich() {
        List<ThuChi> list = new ArrayList<>();
        String sql = "SELECT * FROM ThuChi ORDER BY MaGD DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new ThuChi(
                    rs.getInt("MaGD"),
                    rs.getString("LoaiGD"),
                    rs.getString("DanhMuc"),
                    rs.getString("DoiTuong"),
                    rs.getDouble("TongTien"),
                    rs.getDouble("DaThanhToan"),
                    rs.getDouble("ConNo"),
                    rs.getString("NgayGD"),
                    rs.getString("NguoiThucHien"),
                    rs.getString("GhiChu"),
                    rs.getInt("MaDK")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean themGiaoDich(ThuChi tc) {
        String sql = "INSERT INTO ThuChi (LoaiGD, DanhMuc, DoiTuong, TongTien, DaThanhToan, ConNo, NgayGD, NguoiThucHien, GhiChu, MaDK) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tc.getLoaiGD());
            pstmt.setString(2, tc.getDanhMuc());
            pstmt.setString(3, tc.getDoiTuong());
            pstmt.setDouble(4, tc.getTongTien());
            pstmt.setDouble(5, tc.getDaThanhToan());
            pstmt.setDouble(6, tc.getConNo());
            pstmt.setString(7, tc.getNgayGD());
            pstmt.setString(8, tc.getNguoiThucHien());
            pstmt.setString(9, tc.getGhiChu());
            pstmt.setInt(10, tc.getMaDK());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Thanh toán nợ ở Sổ Quỹ -> Tự động đồng bộ giảm nợ bên DangKyGoiTap nếu có gắn MaDK
    public boolean thanhToanCongNo(int maGD, double soTienTraThem, String ghiChuMoi) {
        String sqlThuChi = "UPDATE ThuChi SET DaThanhToan = DaThanhToan + ?, ConNo = MAX(0, ConNo - ?), GhiChu = ? WHERE MaGD = ?";
        String sqlGetMaDK = "SELECT MaDK FROM ThuChi WHERE MaGD = ?";
        String sqlSyncDK = "UPDATE DangKyGoiTap SET DaThanhToan = DaThanhToan + ?, ConNo = MAX(0, ConNo - ?) WHERE MaDK = ?";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps1 = conn.prepareStatement(sqlThuChi)) {
                ps1.setDouble(1, soTienTraThem);
                ps1.setDouble(2, soTienTraThem);
                ps1.setString(3, ghiChuMoi);
                ps1.setInt(4, maGD);
                if (ps1.executeUpdate() <= 0) return false;
            }

            int maDK = 0;
            try (PreparedStatement ps2 = conn.prepareStatement(sqlGetMaDK)) {
                ps2.setInt(1, maGD);
                ResultSet rs = ps2.executeQuery();
                if (rs.next()) maDK = rs.getInt(1);
            }

            if (maDK > 0) {
                try (PreparedStatement ps3 = conn.prepareStatement(sqlSyncDK)) {
                    ps3.setDouble(1, soTienTraThem);
                    ps3.setDouble(2, soTienTraThem);
                    ps3.setInt(3, maDK);
                    ps3.executeUpdate();
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean xoaGiaoDich(int maGD) {
        String sql = "DELETE FROM ThuChi WHERE MaGD = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maGD);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}