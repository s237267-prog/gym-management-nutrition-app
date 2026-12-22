package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.GoiTap;
import util.DBConnection;

public class GoiTapDAO {

    public List<GoiTap> layTatCaGoiTap() {
        List<GoiTap> list = new ArrayList<>();
        String sql = "SELECT * FROM GoiTap";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new GoiTap(
                    rs.getInt("MaGoi"),
                    rs.getString("TenGoi"),
                    rs.getInt("ThoiHanThang"),
                    rs.getDouble("GiaTien"),
                    rs.getString("MoTa"),
                    rs.getString("LoaiGoi"),
                    rs.getInt("SoBuoi")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean themGoiTap(GoiTap gt) {
        String sql = "INSERT INTO GoiTap (TenGoi, ThoiHanThang, GiaTien, MoTa, LoaiGoi, SoBuoi) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, gt.getTenGoi());
            pstmt.setInt(2, gt.getThoiHanThang());
            pstmt.setDouble(3, gt.getGiaTien());
            pstmt.setString(4, gt.getMoTa());
            pstmt.setString(5, gt.getLoaiGoi());
            pstmt.setInt(6, gt.getSoBuoi());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean suaGoiTap(GoiTap gt) {
        String sql = "UPDATE GoiTap SET TenGoi = ?, ThoiHanThang = ?, GiaTien = ?, MoTa = ?, LoaiGoi = ?, SoBuoi = ? WHERE MaGoi = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, gt.getTenGoi());
            pstmt.setInt(2, gt.getThoiHanThang());
            pstmt.setDouble(3, gt.getGiaTien());
            pstmt.setString(4, gt.getMoTa());
            pstmt.setString(5, gt.getLoaiGoi());
            pstmt.setInt(6, gt.getSoBuoi());
            pstmt.setInt(7, gt.getMaGoi());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean xoaGoiTap(int maGoi) {
        String sql = "DELETE FROM GoiTap WHERE MaGoi = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maGoi);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}