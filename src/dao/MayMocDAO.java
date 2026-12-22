package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.MayMoc;
import util.DBConnection;

public class MayMocDAO {

    public List<MayMoc> layTatCaMayMoc() {
        List<MayMoc> list = new ArrayList<>();
        String sql = "SELECT * FROM MayMoc ORDER BY MaMay DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new MayMoc(
                    rs.getInt("MaMay"),
                    rs.getString("TenMay"),
                    rs.getString("LoaiMay"),
                    rs.getDouble("GiaMua"),
                    rs.getInt("SoLuong"),
                    rs.getString("TinhTrang"),
                    rs.getString("HinhAnh")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean themMayMoc(MayMoc mm) {
        String sql = "INSERT INTO MayMoc (TenMay, LoaiMay, GiaMua, SoLuong, TinhTrang, HinhAnh) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, mm.getTenMay());
            pstmt.setString(2, mm.getLoaiMay());
            pstmt.setDouble(3, mm.getGiaMua());
            pstmt.setInt(4, mm.getSoLuong());
            pstmt.setString(5, mm.getTinhTrang());
            pstmt.setString(6, mm.getHinhAnh());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean suaMayMoc(MayMoc mm) {
        String sql = "UPDATE MayMoc SET TenMay = ?, LoaiMay = ?, GiaMua = ?, SoLuong = ?, TinhTrang = ?, HinhAnh = ? WHERE MaMay = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, mm.getTenMay());
            pstmt.setString(2, mm.getLoaiMay());
            pstmt.setDouble(3, mm.getGiaMua());
            pstmt.setInt(4, mm.getSoLuong());
            pstmt.setString(5, mm.getTinhTrang());
            pstmt.setString(6, mm.getHinhAnh());
            pstmt.setInt(7, mm.getMaMay());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean xoaMayMoc(int maMay) {
        String sql = "DELETE FROM MayMoc WHERE MaMay = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maMay);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}