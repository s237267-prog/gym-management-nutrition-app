package gui;

import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.DangKyGoiTapDAO;
import dao.HoiVienDAO;
import model.HoiVien;
import util.DBConnection;

public class ThongKePanel extends JPanel {
    private JLabel lblTongHV, lblConHan, lblHetHan, lblDoanhThu, lblTienDoCanNang;
    private JComboBox<HoiVien> cboLocHoiVien;
    private DefaultTableModel modelLichSu;
    private HoiVienDAO hvDao = new HoiVienDAO();

    public ThongKePanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel("BÁO CÁO THỐNG KÊ DOANH THU & THEO DÕI TIẾN ĐỘ HỘI VIÊN", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 19));
        add(lblTitle, BorderLayout.NORTH);

        // --- 4 THẺ THỐNG KÊ TỔNG QUAN ---
        JPanel pnlCards = new JPanel(new GridLayout(1, 4, 15, 10));
        pnlCards.setPreferredSize(new Dimension(0, 105));

        lblTongHV = taoCardThongKe(pnlCards, "TỔNG HỘI VIÊN", "0", new Color(41, 128, 185));
        lblConHan = taoCardThongKe(pnlCards, "HV CÓ GÓI HIỆU LỰC", "0", new Color(39, 174, 96));
        lblHetHan = taoCardThongKe(pnlCards, "HV HẾT HẠN / CHƯA MUA", "0", new Color(192, 57, 43));
        lblDoanhThu = taoCardThongKe(pnlCards, "DOANH THU THỰC THU", "0 đ", new Color(142, 68, 173));

        // --- THANH LỌC THEO DÕI TIẾN ĐỘ TỪNG HỘI VIÊN ---
        JPanel pnlTracker = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        pnlTracker.setBorder(BorderFactory.createTitledBorder("Theo dõi tiến độ cân nặng & BMI từng hội viên"));
        pnlTracker.add(new JLabel("Chọn hội viên cần xem tiến độ:"));

        cboLocHoiVien = new JComboBox<>();
        pnlTracker.add(cboLocHoiVien);

        lblTienDoCanNang = new JLabel("Chọn một hội viên cụ thể để xem biến động cân nặng qua các lần đo.");
        lblTienDoCanNang.setFont(new Font("Arial", Font.BOLD, 13));
        lblTienDoCanNang.setForeground(new Color(31, 97, 141));
        pnlTracker.add(lblTienDoCanNang);

        // --- BẢNG LỊCH SỬ ĐO CHỈ SỐ CALO CỦA HỘI VIÊN ---
        String[] cols = {"Mã Đo", "Tên Hội Viên", "Ngày Đo", "Chiều Cao (cm)", "Cân Nặng (kg)", "Chỉ Số BMI", "Tạng Người", "Calo Mục Tiêu", "Carb / Pro / Fat"};
        modelLichSu = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tblLichSu = new JTable(modelLichSu);
        tblLichSu.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(tblLichSu);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Chi tiết lịch sử đo chỉ số cơ thể & lộ trình Calo"));

        JButton btnLamMoi = new JButton("Cập Nhật Toàn Bộ Số Liệu Mới Nhất");
        btnLamMoi.setFont(new Font("Arial", Font.BOLD, 13));
        btnLamMoi.addActionListener(e -> {
            taiDanhSachHoiVienLoc();
            taiDuLieuThongKe();
        });

        JPanel pnlBottom = new JPanel(new BorderLayout(10, 10));
        pnlBottom.add(pnlTracker, BorderLayout.NORTH);
        pnlBottom.add(scrollPane, BorderLayout.CENTER);
        pnlBottom.add(btnLamMoi, BorderLayout.SOUTH);

        JPanel pnlCenter = new JPanel(new BorderLayout(12, 12));
        pnlCenter.add(pnlCards, BorderLayout.NORTH);
        pnlCenter.add(pnlBottom, BorderLayout.CENTER);
        add(pnlCenter, BorderLayout.CENTER);

        cboLocHoiVien.addActionListener(e -> locLichSuTheoHoiVien());

        taiDanhSachHoiVienLoc();
        taiDuLieuThongKe();
    }

    private void taiDanhSachHoiVienLoc() {
        cboLocHoiVien.removeAllItems();
        cboLocHoiVien.addItem(new HoiVien(0, "-- Tất cả hội viên --", "Nam", 2000, "", 0, "", ""));
        for (HoiVien hv : hvDao.layTatCaHoiVien()) {
            cboLocHoiVien.addItem(hv);
        }
    }

    private JLabel taoCardThongKe(JPanel parent, String tieuDe, String giaTriMacDinh, Color bgColor) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(bgColor);
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblT = new JLabel(tieuDe, SwingConstants.CENTER);
        lblT.setForeground(Color.WHITE);
        lblT.setFont(new Font("Arial", Font.BOLD, 13));

        JLabel lblV = new JLabel(giaTriMacDinh, SwingConstants.CENTER);
        lblV.setForeground(Color.WHITE);
        lblV.setFont(new Font("Arial", Font.BOLD, 22));

        card.add(lblT);
        card.add(lblV);
        parent.add(card);
        return lblV;
    }

    private void taiDuLieuThongKe() {
        new DangKyGoiTapDAO().capNhatTrangThaiTuDong();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            int tong = 0, conHan = 0;
            double doanhThu = 0;

            ResultSet rsTong = stmt.executeQuery("SELECT COUNT(*) FROM HoiVien");
            if (rsTong.next()) tong = rsTong.getInt(1);

            ResultSet rsConHan = stmt.executeQuery("SELECT COUNT(DISTINCT MaHV) FROM DangKyGoiTap WHERE TrangThai IN ('Đang hiệu lực', 'Chờ kích hoạt')");
            if (rsConHan.next()) conHan = rsConHan.getInt(1);

            int hetHan = Math.max(0, tong - conHan);

            ResultSet rsThu = stmt.executeQuery("SELECT SUM(DaThanhToan) AS TongThucThu FROM ThuChi WHERE LoaiGD = 'THU'");
            if (rsThu.next()) {
                doanhThu = rsThu.getDouble("TongThucThu");
            }

            lblTongHV.setText(String.valueOf(tong));
            lblConHan.setText(String.valueOf(conHan));
            lblHetHan.setText(String.valueOf(hetHan));
            lblDoanhThu.setText(String.format("%,.0f đ", doanhThu));

            locLichSuTheoHoiVien();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void locLichSuTheoHoiVien() {
        HoiVien hvChon = (HoiVien) cboLocHoiVien.getSelectedItem();
        int maHVLoc = (hvChon != null) ? hvChon.getMaHV() : 0;

        String sql = "SELECT cs.*, hv.HoTen FROM ChiSoSucKhoe cs JOIN HoiVien hv ON cs.MaHV = hv.MaHV " +
                     (maHVLoc > 0 ? "WHERE cs.MaHV = " + maHVLoc + " " : "") +
                     "ORDER BY cs.MaChiSo DESC";

        modelLichSu.setRowCount(0);
        List<Double> dsCanNang = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                double cao = rs.getDouble("ChieuCao");
                double nang = rs.getDouble("CanNang");
                double bmi = nang / Math.pow(cao / 100.0, 2);
                dsCanNang.add(nang);

                String macroStr = Math.round(rs.getDouble("Carb")) + "g / " +
                                  Math.round(rs.getDouble("Protein")) + "g / " +
                                  Math.round(rs.getDouble("Fat")) + "g";

                modelLichSu.addRow(new Object[]{
                    rs.getInt("MaChiSo"),
                    rs.getString("HoTen"),
                    rs.getString("NgayDo"),
                    cao,
                    nang,
                    String.format("%.1f", bmi),
                    rs.getString("TangNguoi"),
                    Math.round(rs.getDouble("CaloMucTieu")) + " kcal",
                    macroStr
                });
            }

            if (maHVLoc == 0) {
                lblTienDoCanNang.setText("   (Đang hiển thị lịch sử của tất cả hội viên)");
                lblTienDoCanNang.setForeground(new Color(31, 97, 141));
            } else if (dsCanNang.isEmpty()) {
                lblTienDoCanNang.setText("   Hội viên này chưa có dữ liệu đo chỉ số.");
                lblTienDoCanNang.setForeground(Color.DARK_GRAY);
            } else if (dsCanNang.size() == 1) {
                lblTienDoCanNang.setText("   Mới đo 1 lần (" + dsCanNang.get(0) + " kg) - Hãy lưu thêm lần đo sau để so sánh tiến độ!");
                lblTienDoCanNang.setForeground(new Color(31, 97, 141));
            } else {
                double moiNhat = dsCanNang.get(0);
                double banDau = dsCanNang.get(dsCanNang.size() - 1);
                double chenhLech = moiNhat - banDau;
                if (chenhLech > 0) {
                    lblTienDoCanNang.setText(String.format("   Tiến độ: Tăng +%.1f kg (từ %.1f kg lên %.1f kg qua %d lần đo)", chenhLech, banDau, moiNhat, dsCanNang.size()));
                    lblTienDoCanNang.setForeground(new Color(39, 174, 96));
                } else if (chenhLech < 0) {
                    lblTienDoCanNang.setText(String.format("   Tiến độ: Giảm %.1f kg (từ %.1f kg xuống %.1f kg qua %d lần đo)", chenhLech, banDau, moiNhat, dsCanNang.size()));
                    lblTienDoCanNang.setForeground(new Color(192, 57, 43));
                } else {
                    lblTienDoCanNang.setText(String.format("   Tiến độ: Giữ nguyên mức %.1f kg qua %d lần đo", moiNhat, dsCanNang.size()));
                    lblTienDoCanNang.setForeground(new Color(31, 97, 141));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}