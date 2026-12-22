package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import model.ChiSoSucKhoe;
import util.DBConnection;

public class ChiSoSucKhoeDAO {
    public boolean luuChiSoSucKhoe(ChiSoSucKhoe cs) {
        String sql = "INSERT INTO ChiSoSucKhoe (MaHV, NgayDo, ChieuCao, CanNang, TangNguoi, CaloMucTieu, Carb, Protein, Fat) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, cs.getMaHV());
            pstmt.setString(2, cs.getNgayDo());
            pstmt.setDouble(3, cs.getChieuCao());
            pstmt.setDouble(4, cs.getCanNang());
            pstmt.setString(5, cs.getTangNguoi());
            pstmt.setDouble(6, cs.getCaloMucTieu());
            pstmt.setDouble(7, cs.getCarb());
            pstmt.setDouble(8, cs.getProtein());
            pstmt.setDouble(9, cs.getFat());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}