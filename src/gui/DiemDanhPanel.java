package gui;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import util.DBConnection;

public class DiemDanhPanel extends JPanel {
    private DefaultTableModel tableModel;

    public DiemDanhPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel("LỊCH SỬ ĐIỂM DANH (CHECK-IN) HỘI VIÊN RA / VÀO PHÒNG GYM", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 19));
        add(lblTitle, BorderLayout.NORTH);

        String[] cols = {"Mã Check-in", "Mã HV", "Họ Tên Hội Viên", "Số Điện Thoại", "Thời Gian Check-in", "Kết Quả Kiểm Tra"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable tblDiemDanh = new JTable(tableModel);
        tblDiemDanh.setRowHeight(26);

        // Tô màu phân biệt lượt Check-in thành công và bị từ chối do hết hạn
        tblDiemDanh.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String ketQua = table.getValueAt(row, 5).toString();
                    if (ketQua.startsWith("Thành công")) {
                        c.setBackground(new Color(213, 245, 227));
                        c.setForeground(new Color(24, 106, 59));
                    } else {
                        c.setBackground(new Color(250, 219, 216));
                        c.setForeground(new Color(146, 43, 33));
                    }
                }
                return c;
            }
        });

        add(new JScrollPane(tblDiemDanh), BorderLayout.CENTER);

        JButton btnLamMoi = new JButton("Làm Mới Danh Sách Điểm Danh");
        btnLamMoi.setFont(new Font("Arial", Font.BOLD, 13));
        btnLamMoi.addActionListener(e -> taiLichSuDiemDanh());
        add(btnLamMoi, BorderLayout.SOUTH);

        taiLichSuDiemDanh();
    }

    public void taiLichSuDiemDanh() {
        tableModel.setRowCount(0);
        String sql = "SELECT dd.MaDD, hv.MaHV, hv.HoTen, hv.SoDienThoai, dd.ThoiGianCheckIn, dd.TrangThai " +
                     "FROM DiemDanh dd JOIN HoiVien hv ON dd.MaHV = hv.MaHV " +
                     "ORDER BY dd.MaDD DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("MaDD"),
                    rs.getInt("MaHV"),
                    rs.getString("HoTen"),
                    rs.getString("SoDienThoai"),
                    rs.getString("ThoiGianCheckIn"),
                    rs.getString("TrangThai")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}