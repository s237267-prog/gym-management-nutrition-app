package gui;

import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import bus.DinhDuongBUS;
import bus.DinhDuongBUS.BuoiTapGoiY;
import bus.DinhDuongBUS.KetQuaDinhDuong;
import bus.DinhDuongBUS.MonAnGoiY;
import bus.DinhDuongBUS.TangNguoi;
import dao.ChiSoSucKhoeDAO;
import dao.HoiVienDAO;
import model.ChiSoSucKhoe;
import model.HoiVien;

public class TinhCaloPanel extends JPanel {
    private JComboBox<HoiVien> cboHoiVien;
    private JComboBox<String> cboGioiTinh, cboVanDong;
    private JTextField txtTuoi, txtChieuCao, txtCanNang;
    private JRadioButton rdoEcto, rdoMeso, rdoEndo;
    private JLabel lblKetQuaCalo, lblKetQuaMacro;
    private JTable tblThucDon, tblLichTap;
    private DefaultTableModel modelThucDon, modelLichTap;
    private JTabbedPane tabbedPane;

    private HoiVienDAO hvDao = new HoiVienDAO();
    private ChiSoSucKhoeDAO csDao = new ChiSoSucKhoeDAO();
    private DinhDuongBUS ddBus = new DinhDuongBUS();

    private KetQuaDinhDuong ketQuaHienTai = null;
    private int lanTaoThucDon = 0;

    public TinhCaloPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel lblTitle = new JLabel("TƯ VẤN DINH DƯỠNG (VIỆT NAM) & LỘ TRÌNH TẬP LUYỆN THEO 3 TẠNG NGƯỜI", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        add(lblTitle, BorderLayout.NORTH);

        // --- PHẦN TRÊN: FORM NHẬP THÔNG SỐ & CHỌN TẠNG NGƯỜI ---
        JPanel pnlTop = new JPanel(new BorderLayout(8, 8));

        JPanel pnlInput = new JPanel(new GridLayout(3, 4, 10, 6));
        pnlInput.setBorder(BorderFactory.createTitledBorder("1. Thông số cơ thể người tập"));

        pnlInput.add(new JLabel("Chọn hội viên (Tùy chọn):"));
        cboHoiVien = new JComboBox<>();
        pnlInput.add(cboHoiVien);

        pnlInput.add(new JLabel("Giới tính:"));
        cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
        pnlInput.add(cboGioiTinh);

        pnlInput.add(new JLabel("Tuổi:"));
        txtTuoi = new JTextField("23");
        pnlInput.add(txtTuoi);

        pnlInput.add(new JLabel("Chiều cao (cm):"));
        txtChieuCao = new JTextField("170");
        pnlInput.add(txtChieuCao);

        pnlInput.add(new JLabel("Cân nặng (kg):"));
        txtCanNang = new JTextField("65");
        pnlInput.add(txtCanNang);

        pnlInput.add(new JLabel("Mức độ vận động:"));
        cboVanDong = new JComboBox<>(new String[]{
            "1.2 - Ít vận động (Văn phòng)",
            "1.375 - Tập nhẹ (1-3 buổi/tuần)",
            "1.55 - Tập vừa (3-5 buổi/tuần)",
            "1.725 - Tập nặng (6-7 buổi/tuần)"
        });
        cboVanDong.setSelectedIndex(1);
        pnlInput.add(cboVanDong);

        pnlTop.add(pnlInput, BorderLayout.NORTH);

        // Chọn 3 tạng người (Tự động phân tích theo Chiều cao & Cân nặng)
        JPanel pnlTangNguoi = new JPanel(new GridLayout(1, 3, 10, 5));
        pnlTangNguoi.setBorder(BorderFactory.createTitledBorder("2. Tạng người (Somatotype) - Tự động xác định theo Chiều cao, Cân nặng (BMI chuẩn Á)"));

        rdoEcto = new JRadioButton("<html><b>Ectomorph (Tạng gầy)</b><br>Ưu tiên món giàu năng lượng (+450 kcal)</html>");
        rdoMeso = new JRadioButton("<html><b>Mesomorph (Tạng trung bình)</b><br>Cân bằng đa dạng thực phẩm (Giữ TDEE)</html>", true);
        rdoEndo = new JRadioButton("<html><b>Endomorph (Tạng dễ béo)</b><br>Ưu tiên tinh bột chậm & đạm nạc (-450 kcal)</html>");

        // Khóa chọn thủ công để buộc xác định tự động theo logic nhân trắc học
        rdoEcto.setEnabled(false);
        rdoMeso.setEnabled(false);
        rdoEndo.setEnabled(false);

        ButtonGroup group = new ButtonGroup();
        group.add(rdoEcto);
        group.add(rdoMeso);
        group.add(rdoEndo);

        pnlTangNguoi.add(rdoEcto);
        pnlTangNguoi.add(rdoMeso);
        pnlTangNguoi.add(rdoEndo);
        pnlTop.add(pnlTangNguoi, BorderLayout.CENTER);

        // Lắng nghe thay đổi Chiều cao & Cân nặng để tự động cập nhật Tạng người ngay lập tức
        DocumentListener autoDetectListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { tuDongCapNhatTangNguoi(); }
            @Override
            public void removeUpdate(DocumentEvent e) { tuDongCapNhatTangNguoi(); }
            @Override
            public void changedUpdate(DocumentEvent e) { tuDongCapNhatTangNguoi(); }
        };
        txtChieuCao.getDocument().addDocumentListener(autoDetectListener);
        txtCanNang.getDocument().addDocumentListener(autoDetectListener);
        tuDongCapNhatTangNguoi();

        // Nút bấm tính toán
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        JButton btnTinh = new JButton("Tính Calo, Thực Đơn & Lịch Tập");
        btnTinh.setFont(new Font("Arial", Font.BOLD, 13));
        JButton btnDoiThucDon = new JButton("Đổi Tổ Hợp Món Khác");
        JButton btnLuu = new JButton("Lưu Hồ Sơ Hội Viên");
        JButton btnXuatFile = new JButton("Xuất Lộ Trình (.TXT)");
        JButton btnTaiLaiHV = new JButton("Tải Lại DS Hội Viên");

        pnlActions.add(btnTinh);
        pnlActions.add(btnDoiThucDon);
        pnlActions.add(btnLuu);
        pnlActions.add(btnXuatFile);
        pnlActions.add(btnTaiLaiHV);
        pnlTop.add(pnlActions, BorderLayout.SOUTH);

        // --- PHẦN GIỮA & DƯỚI: KẾT QUẢ BMI/MACRO + 2 TAB (THỰC ĐƠN & LỊCH TẬP) ---
        JPanel pnlBottom = new JPanel(new BorderLayout(8, 8));

        JPanel pnlKetQua = new JPanel(new GridLayout(2, 1, 4, 4));
        pnlKetQua.setBorder(BorderFactory.createTitledBorder("3. Kết quả đánh giá thể trạng (BMI) & dinh dưỡng mục tiêu / ngày"));
        pnlKetQua.setBackground(new Color(235, 245, 251));

        lblKetQuaCalo = new JLabel("BMI: ---  |  BMR: --- kcal  |  TDEE: --- kcal  |  CALO MỤC TIÊU: --- kcal/ngày", SwingConstants.CENTER);
        lblKetQuaCalo.setFont(new Font("Arial", Font.BOLD, 14));
        lblKetQuaCalo.setForeground(new Color(192, 57, 43));

        lblKetQuaMacro = new JLabel("Tỷ lệ dinh dưỡng: Carb (Tinh bột): --- g  |  Protein (Đạm): --- g  |  Fat (Chất béo): --- g", SwingConstants.CENTER);
        lblKetQuaMacro.setFont(new Font("Arial", Font.BOLD, 14));
        lblKetQuaMacro.setForeground(new Color(31, 97, 141));

        pnlKetQua.add(lblKetQuaCalo);
        pnlKetQua.add(lblKetQuaMacro);
        pnlBottom.add(pnlKetQua, BorderLayout.NORTH);

        // TabbedPane chứa 2 bảng: Thực đơn & Lịch tập
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 13));

        // Tab 1: Thực đơn Việt Nam
        String[] colsThucDon = {"Bữa Ăn Trong Ngày", "Thực Phẩm Việt Nam Gợi Ý", "Khối Lượng", "Quy Đổi Thực Tế & Ghi Chú Dinh Dưỡng"};
        modelThucDon = new DefaultTableModel(colsThucDon, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblThucDon = new JTable(modelThucDon);
        tblThucDon.setRowHeight(24);
        tabbedPane.addTab("Thực Đơn Việt Nam Trong Ngày", new JScrollPane(tblThucDon));

        // Tab 2: Lộ trình tập luyện
        String[] colsLichTap = {"Buổi Tập", "Nhóm Cơ Mục Tiêu", "Các Bài Tập Chính Gợi Ý", "Số Hiệp / Số Lần & Cardio"};
        modelLichTap = new DefaultTableModel(colsLichTap, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblLichTap = new JTable(modelLichTap);
        tblLichTap.setRowHeight(26);
        tblLichTap.getColumnModel().getColumn(0).setPreferredWidth(110);
        tblLichTap.getColumnModel().getColumn(1).setPreferredWidth(160);
        tblLichTap.getColumnModel().getColumn(2).setPreferredWidth(350);
        tblLichTap.getColumnModel().getColumn(3).setPreferredWidth(250);
        tabbedPane.addTab("Lộ Trình Tập Luyện (Workout Plan)", new JScrollPane(tblLichTap));

        pnlBottom.add(tabbedPane, BorderLayout.CENTER);

        JPanel pnlMain = new JPanel(new BorderLayout(8, 8));
        pnlMain.add(pnlTop, BorderLayout.NORTH);
        pnlMain.add(pnlBottom, BorderLayout.CENTER);
        add(pnlMain, BorderLayout.CENTER);

        taiDanhSachHoiVien();

        cboHoiVien.addActionListener(e -> {
            HoiVien hv = (HoiVien) cboHoiVien.getSelectedItem();
            if (hv != null && hv.getMaHV() > 0) {
                cboGioiTinh.setSelectedItem(hv.getGioiTinh());
                int tuoi = LocalDate.now().getYear() - hv.getNamSinh();
                txtTuoi.setText(String.valueOf(tuoi));
                tuDongCapNhatTangNguoi();
            }
        });

        btnTinh.addActionListener(e -> xuLyTinhCalo(true));
        btnDoiThucDon.addActionListener(e -> xuLyTinhCalo(false));
        btnLuu.addActionListener(e -> xuLyLuuHoSo());
        btnXuatFile.addActionListener(e -> xuLyXuatFileThucDon());
        btnTaiLaiHV.addActionListener(e -> taiDanhSachHoiVien());
    }

    private void taiDanhSachHoiVien() {
        cboHoiVien.removeAllItems();
        cboHoiVien.addItem(new HoiVien(0, "-- Khách vãng lai / Nhập tay --", "Nam", 2000, "", 0, "", ""));
        for (HoiVien hv : hvDao.layTatCaHoiVien()) {
            cboHoiVien.addItem(hv);
        }
    }

    private void tuDongCapNhatTangNguoi() {
        try {
            double chieuCao = Double.parseDouble(txtChieuCao.getText().trim());
            double canNang = Double.parseDouble(txtCanNang.getText().trim());
            if (chieuCao >= 100 && chieuCao <= 250 && canNang >= 30 && canNang <= 250) {
                TangNguoi tangDeXuat = ddBus.deXuatTangNguoi(canNang, chieuCao);
                if (tangDeXuat == TangNguoi.ECTOMORPH) rdoEcto.setSelected(true);
                else if (tangDeXuat == TangNguoi.ENDOMORPH) rdoEndo.setSelected(true);
                else rdoMeso.setSelected(true);
            }
        } catch (NumberFormatException ignored) {
            // Bỏ qua trong lúc người dùng đang gõ dở số
        }
    }

    private TangNguoi layTangNguoiDangChon() {
        if (rdoEcto.isSelected()) return TangNguoi.ECTOMORPH;
        if (rdoEndo.isSelected()) return TangNguoi.ENDOMORPH;
        return TangNguoi.MESOMORPH;
    }

    private void xuLyTinhCalo(boolean kiemTraCanhBao) {
        try {
            String gioiTinh = cboGioiTinh.getSelectedItem().toString();
            int tuoi = Integer.parseInt(txtTuoi.getText().trim());
            double chieuCao = Double.parseDouble(txtChieuCao.getText().trim());
            double canNang = Double.parseDouble(txtCanNang.getText().trim());

            if (chieuCao < 100 || chieuCao > 250 || canNang < 30 || canNang > 250) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập Chiều cao (cm) từ 100-250 và Cân nặng (kg) từ 30-250!", "Thông số chưa hợp lý", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Đồng bộ tạng người tự động theo chiều cao & cân nặng trước khi tính
            tuDongCapNhatTangNguoi();

            String vdStr = cboVanDong.getSelectedItem().toString();
            double heSoVD = Double.parseDouble(vdStr.split(" - ")[0]);
            TangNguoi tang = layTangNguoiDangChon();

            ketQuaHienTai = ddBus.tinhToanDinhDuong(gioiTinh, canNang, chieuCao, tuoi, heSoVD, tang);

            if (kiemTraCanhBao && !ketQuaHienTai.canhBaoAnToan.isEmpty()) {
                JOptionPane.showMessageDialog(this, ketQuaHienTai.canhBaoAnToan, "Khuyến nghị an toàn sức khỏe", JOptionPane.WARNING_MESSAGE);
            }

            lblKetQuaCalo.setText(String.format("BMI: %.1f (%s)  |  BMR: %d kcal  |  TDEE: %d kcal  |  MỤC TIÊU: %d kcal/ngày",
                    ketQuaHienTai.bmi, ketQuaHienTai.danhGiaBMI, ketQuaHienTai.bmr, ketQuaHienTai.tdee, ketQuaHienTai.caloMucTieu));
            lblKetQuaMacro.setText(String.format("Tỷ lệ dinh dưỡng: Carb (Tinh bột): %dg  |  Protein (Đạm): %dg  |  Fat (Chất béo): %dg",
                    ketQuaHienTai.carb, ketQuaHienTai.protein, ketQuaHienTai.fat));

            lanTaoThucDon++;
            tabbedPane.setTitleAt(0, "Thực Đơn Việt Nam (" + tang.name() + " - Phương án #" + lanTaoThucDon + ")");
            tabbedPane.setTitleAt(1, "Lộ Trình Tập Luyện (" + tang.name() + ")");

            // Đổ thực đơn
            modelThucDon.setRowCount(0);
            for (MonAnGoiY mon : ddBus.taoThucDonThongMinh(ketQuaHienTai, tang)) {
                String donVi = mon.tenMon.contains("Sữa tươi") ? " ml" : " g";
                modelThucDon.addRow(new Object[]{mon.buaAn, mon.tenMon, mon.khoiLuongGram + donVi, mon.quyDoiDanDa});
            }

            // Đổ lịch tập
            modelLichTap.setRowCount(0);
            for (BuoiTapGoiY buoi : ddBus.taoLichTapLuyen(tang)) {
                modelLichTap.addRow(new Object[]{buoi.ngayTap, buoi.nhomCo, buoi.baiTapChiTiet, buoi.hiepVaCardio});
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Tuổi, Chiều cao, Cân nặng bằng số hợp lệ!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyLuuHoSo() {
        HoiVien hv = (HoiVien) cboHoiVien.getSelectedItem();
        if (hv == null || hv.getMaHV() == 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một Hội viên cụ thể (không phải khách vãng lai) để lưu hồ sơ!");
            return;
        }
        if (ketQuaHienTai == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng bấm 'Tính Calo, Thực Đơn & Lịch Tập' trước khi lưu!");
            return;
        }

        double chieuCao = Double.parseDouble(txtChieuCao.getText().trim());
        double canNang = Double.parseDouble(txtCanNang.getText().trim());
        String tang = layTangNguoiDangChon().name();

        ChiSoSucKhoe cs = new ChiSoSucKhoe(0, hv.getMaHV(), LocalDate.now().toString(),
                chieuCao, canNang, tang, ketQuaHienTai.caloMucTieu,
                ketQuaHienTai.carb, ketQuaHienTai.protein, ketQuaHienTai.fat);

        if (csDao.luuChiSoSucKhoe(cs)) {
            JOptionPane.showMessageDialog(this, "Đã lưu chỉ số BMI, Calo và lộ trình cho hội viên " + hv.getHoTen() + "!");
        }
    }

    private void xuLyXuatFileThucDon() {
        if (ketQuaHienTai == null || modelThucDon.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng bấm 'Tính Calo, Thực Đơn & Lịch Tập' trước khi xuất file!");
            return;
        }
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn nơi lưu lộ trình dinh dưỡng & tập luyện");
        fileChooser.setSelectedFile(new File("LoTrinh_Gym_" + LocalDate.now() + ".txt"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {
                HoiVien hv = (HoiVien) cboHoiVien.getSelectedItem();
                pw.println("=========================================================================");
                pw.println("        LỘ TRÌNH DINH DƯỠNG & TẬP LUYỆN PHÒNG GYM (VIỆT NAM)             ");
                pw.println("=========================================================================");
                pw.println("Ngày lập  : " + LocalDate.now());
                pw.println("Hội viên  : " + (hv != null ? hv.toString() : "Khách vãng lai"));
                pw.println("Thông số  : " + cboGioiTinh.getSelectedItem() + " | " + txtTuoi.getText() + " tuổi | Cao: " + txtChieuCao.getText() + "cm | Nặng: " + txtCanNang.getText() + "kg");
                pw.println("Tạng người: " + layTangNguoiDangChon().name());
                pw.println("-------------------------------------------------------------------------");
                pw.println(lblKetQuaCalo.getText());
                pw.println(lblKetQuaMacro.getText());
                pw.println("=========================================================================");
                pw.println("PHẦN I: THỰC ĐƠN DINH DƯỠNG TRONG NGÀY");
                pw.println("-------------------------------------------------------------------------");
                for (int i = 0; i < modelThucDon.getRowCount(); i++) {
                    pw.printf("%-24s | %-30s | %-10s | %s%n",
                            modelThucDon.getValueAt(i, 0),
                            modelThucDon.getValueAt(i, 1),
                            modelThucDon.getValueAt(i, 2),
                            modelThucDon.getValueAt(i, 3));
                }
                pw.println("=========================================================================");
                pw.println("PHẦN II: LỊCH TẬP LUYỆN ĐỀ XUẤT");
                pw.println("-------------------------------------------------------------------------");
                for (int i = 0; i < modelLichTap.getRowCount(); i++) {
                    pw.printf("[%s - %s]: %s (%s)%n",
                            modelLichTap.getValueAt(i, 0),
                            modelLichTap.getValueAt(i, 1),
                            modelLichTap.getValueAt(i, 2),
                            modelLichTap.getValueAt(i, 3));
                }
                pw.println("=========================================================================");
                JOptionPane.showMessageDialog(this, "Xuất file lộ trình thành công tại:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi xuất file: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}