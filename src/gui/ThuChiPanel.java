package gui;

import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import dao.ThuChiDAO;
import model.ThuChi;

public class ThuChiPanel extends JPanel {
    private JLabel lblThucThu, lblThucChi, lblLoiNhuan, lblTongNo;
    private JComboBox<String> cboLoaiGD, cboDanhMuc, cboLocCheDo;
    private JTextField txtDoiTuong, txtTongTien, txtDaThanhToan, txtNgayGD, txtGhiChu, txtLocThang;
    private JTable tblThuChi;
    private DefaultTableModel tableModel;

    private ThuChiDAO dao = new ThuChiDAO();
    private List<ThuChi> dsGoc = new ArrayList<>();
    private String nguoiDungHienTai;

    public ThuChiPanel(String tenDangNhap) {
        this.nguoiDungHienTai = tenDangNhap;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel lblTitle = new JLabel("QUẢN LÝ THU - CHI SỔ QUỸ & THEO DÕI CÔNG NỢ PHÒNG GYM", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 19));
        add(lblTitle, BorderLayout.NORTH);

        // --- 4 THẺ TỔNG QUAN TÀI CHÍNH ---
        JPanel pnlCards = new JPanel(new GridLayout(1, 4, 12, 8));
        pnlCards.setPreferredSize(new Dimension(0, 90));

        lblThucThu = taoCard(pnlCards, "TỔNG THỰC THU (+)", "0 đ", new Color(39, 174, 96));
        lblThucChi = taoCard(pnlCards, "TỔNG THỰC CHI (-)", "0 đ", new Color(192, 57, 43));
        lblLoiNhuan = taoCard(pnlCards, "LỢI NHUẬN RÒNG", "0 đ", new Color(41, 128, 185));
        lblTongNo = taoCard(pnlCards, "CÔNG NỢ CHƯA THU", "0 đ", new Color(211, 84, 0));

        // --- FORM LẬP PHIẾU THU / CHI & CÔNG NỢ ---
        JPanel pnlForm = new JPanel(new GridLayout(4, 4, 10, 6));
        pnlForm.setBorder(BorderFactory.createTitledBorder("Lập phiếu Thu / Chi mới (Tự động tính công nợ nếu trả thiếu)"));

        pnlForm.add(new JLabel("Loại giao dịch:"));
        cboLoaiGD = new JComboBox<>(new String[]{"THU", "CHI"});
        pnlForm.add(cboLoaiGD);

        pnlForm.add(new JLabel("Danh mục:"));
        cboDanhMuc = new JComboBox<>(new String[]{
            "Đăng ký / Gia hạn gói tập",
            "Thuê PT / Dịch vụ bán lẻ (Nước, Whey)",
            "Mua sắm máy móc / Thiết bị",
            "Bảo trì / Sửa chữa thiết bị",
            "Tiền mặt bằng / Điện / Nước",
            "Lương nhân viên / PT"
        });
        pnlForm.add(cboDanhMuc);

        pnlForm.add(new JLabel("Hội viên / Nhà cung cấp:"));
        txtDoiTuong = new JTextField();
        pnlForm.add(txtDoiTuong);

        pnlForm.add(new JLabel("Tổng giá trị hóa đơn (VNĐ):"));
        txtTongTien = new JTextField();
        pnlForm.add(txtTongTien);

        pnlForm.add(new JLabel("Số tiền thực trả ngay (VNĐ):"));
        txtDaThanhToan = new JTextField();
        pnlForm.add(txtDaThanhToan);

        pnlForm.add(new JLabel("Ngày giao dịch (YYYY-MM-DD):"));
        txtNgayGD = new JTextField(LocalDate.now().toString());
        pnlForm.add(txtNgayGD);

        pnlForm.add(new JLabel("Ghi chú chi tiết:"));
        txtGhiChu = new JTextField();
        pnlForm.add(txtGhiChu);

        pnlForm.add(new JLabel("Người lập phiếu:"));
        JTextField txtNguoiLap = new JTextField(nguoiDungHienTai);
        txtNguoiLap.setEditable(false);
        pnlForm.add(txtNguoiLap);

        // --- THANH NÚT THAO TÁC & BỘ LỌC ---
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnLuuPhieu = new JButton("Lưu Phiếu Thu/Chi");
        btnLuuPhieu.setFont(new Font("Arial", Font.BOLD, 13));
        JButton btnTraNo = new JButton("Thanh Toán / Tất Toán Nợ");
        btnTraNo.setForeground(new Color(180, 60, 0));
        btnTraNo.setFont(new Font("Arial", Font.BOLD, 12));
        JButton btnXoa = new JButton("Xóa Phiếu");
        JButton btnXuatBaoCao = new JButton("Xuất Sổ Quỹ (.TXT)");
        JButton btnTaiLai = new JButton("Tải Lại Dữ Liệu");

        pnlActions.add(btnLuuPhieu);
        pnlActions.add(btnTraNo);
        pnlActions.add(btnXoa);
        pnlActions.add(btnXuatBaoCao);
        pnlActions.add(btnTaiLai);

        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        pnlFilter.add(new JLabel("Lọc trạng thái:"));
        cboLocCheDo = new JComboBox<>(new String[]{
            "Tất cả giao dịch",
            "Chỉ khoản THU (+)",
            "Chỉ khoản CHI (-)",
            "Danh sách ĐANG CÒN NỢ"
        });
        pnlFilter.add(cboLocCheDo);

        pnlFilter.add(new JLabel("   Lọc theo tháng (VD: 2026-12, để trống = tất cả):"));
        txtLocThang = new JTextField(10);
        pnlFilter.add(txtLocThang);
        JButton btnLoc = new JButton("Lọc");
        pnlFilter.add(btnLoc);

        JPanel pnlTopArea = new JPanel(new BorderLayout(8, 8));
        pnlTopArea.add(pnlCards, BorderLayout.NORTH);
        pnlTopArea.add(pnlForm, BorderLayout.CENTER);

        JPanel pnlBar = new JPanel(new BorderLayout());
        pnlBar.add(pnlActions, BorderLayout.NORTH);
        pnlBar.add(pnlFilter, BorderLayout.SOUTH);
        pnlTopArea.add(pnlBar, BorderLayout.SOUTH);

        // --- BẢNG SỔ QUỸ THU CHI & CÔNG NỢ ---
        String[] cols = {"Mã GD", "Loại", "Danh Mục", "Đối Tượng", "Tổng Tiền", "Đã Thanh Toán", "Còn Nợ", "Ngày GD", "Người Lập", "Ghi Chú"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblThuChi = new JTable(tableModel);
        tblThuChi.setRowHeight(25);

        // Tô màu nổi bật: Dòng còn nợ màu cam nhạt, Thu màu xanh, Chi màu đỏ nhạt
        tblThuChi.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String loai = table.getValueAt(row, 1).toString();
                    String noStr = table.getValueAt(row, 6).toString().replace(",", "");
                    double no = Double.parseDouble(noStr);

                    if (no > 0) {
                        c.setBackground(new Color(253, 235, 208)); // Cam nhạt cảnh báo nợ
                        c.setForeground(new Color(156, 100, 12));
                    } else if (loai.equals("THU")) {
                        c.setBackground(new Color(213, 245, 227)); // Xanh lá nhạt
                        c.setForeground(new Color(24, 106, 59));
                    } else {
                        c.setBackground(new Color(250, 219, 216)); // Đỏ nhạt
                        c.setForeground(new Color(146, 43, 33));
                    }
                }
                return c;
            }
        });

        JPanel pnlMain = new JPanel(new BorderLayout(8, 8));
        pnlMain.add(pnlTopArea, BorderLayout.NORTH);
        pnlMain.add(new JScrollPane(tblThuChi), BorderLayout.CENTER);
        add(pnlMain, BorderLayout.CENTER);

        taiDuLieuTuDB();

        // Sự kiện
        btnLuuPhieu.addActionListener(e -> xuLyThemPhieu());
        btnTraNo.addActionListener(e -> xuLyThanhToanNo());
        btnXoa.addActionListener(e -> xuLyXoaPhieu());
        btnXuatBaoCao.addActionListener(e -> xuLyXuatFile());
        btnTaiLai.addActionListener(e -> taiDuLieuTuDB());
        btnLoc.addActionListener(e -> hienThiLenBang());
        cboLocCheDo.addActionListener(e -> hienThiLenBang());
    }

    private JLabel taoCard(JPanel parent, String tieuDe, String giaTri, Color bg) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel lblT = new JLabel(tieuDe, SwingConstants.CENTER);
        lblT.setForeground(Color.WHITE);
        lblT.setFont(new Font("Arial", Font.BOLD, 12));

        JLabel lblV = new JLabel(giaTri, SwingConstants.CENTER);
        lblV.setForeground(Color.WHITE);
        lblV.setFont(new Font("Arial", Font.BOLD, 19));

        card.add(lblT);
        card.add(lblV);
        parent.add(card);
        return lblV;
    }

    public void taiDuLieuTuDB() {
        dsGoc = dao.layTatCaGiaoDich();
        hienThiLenBang();
    }

    private void hienThiLenBang() {
        tableModel.setRowCount(0);
        int cheDo = cboLocCheDo.getSelectedIndex();
        String thangLoc = txtLocThang.getText().trim();

        double tongThu = 0, tongChi = 0, tongNoThu = 0;

        for (ThuChi tc : dsGoc) {
            if (!thangLoc.isEmpty() && !tc.getNgayGD().startsWith(thangLoc)) continue;

            // Cộng dồn thống kê tổng quan
            if (tc.getLoaiGD().equals("THU")) {
                tongThu += tc.getDaThanhToan();
                tongNoThu += tc.getConNo();
            } else {
                tongChi += tc.getDaThanhToan();
            }

            // Lọc hiển thị bảng
            if (cheDo == 1 && !tc.getLoaiGD().equals("THU")) continue;
            if (cheDo == 2 && !tc.getLoaiGD().equals("CHI")) continue;
            if (cheDo == 3 && tc.getConNo() <= 0) continue;

            tableModel.addRow(new Object[]{
                tc.getMaGD(),
                tc.getLoaiGD(),
                tc.getDanhMuc(),
                tc.getDoiTuong(),
                String.format("%,.0f", tc.getTongTien()),
                String.format("%,.0f", tc.getDaThanhToan()),
                String.format("%,.0f", tc.getConNo()),
                tc.getNgayGD(),
                tc.getNguoiThucHien(),
                tc.getGhiChu()
            });
        }

        lblThucThu.setText(String.format("%,.0f đ", tongThu));
        lblThucChi.setText(String.format("%,.0f đ", tongChi));
        lblLoiNhuan.setText(String.format("%,.0f đ", (tongThu - tongChi)));
        lblTongNo.setText(String.format("%,.0f đ", tongNoThu));
    }

    private void xuLyThemPhieu() {
        try {
            String loai = cboLoaiGD.getSelectedItem().toString();
            String danhMuc = cboDanhMuc.getSelectedItem().toString();
            String doiTuong = txtDoiTuong.getText().trim();
            double tong = Double.parseDouble(txtTongTien.getText().trim());
            double daTra = txtDaThanhToan.getText().trim().isEmpty() ? tong : Double.parseDouble(txtDaThanhToan.getText().trim());
            String ngay = txtNgayGD.getText().trim();
            String ghiChu = txtGhiChu.getText().trim();

            if (daTra > tong) {
                JOptionPane.showMessageDialog(this, "Số tiền thực trả không được lớn hơn tổng giá trị hóa đơn!");
                return;
            }
            double conNo = tong - daTra;

            ThuChi tc = new ThuChi(0, loai, danhMuc, doiTuong, tong, daTra, conNo, ngay, nguoiDungHienTai, ghiChu);
            if (dao.themGiaoDich(tc)) {
                JOptionPane.showMessageDialog(this, conNo > 0
                    ? "Đã lưu phiếu và ghi nhận công nợ: " + String.format("%,.0f đ", conNo)
                    : "Đã lưu phiếu " + loai + " hoàn tất!");
                txtDoiTuong.setText("");
                txtTongTien.setText("");
                txtDaThanhToan.setText("");
                txtGhiChu.setText("");
                taiDuLieuTuDB();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số tiền hợp lệ!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyThanhToanNo() {
        int row = tblThuChi.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng đang có nợ (màu cam) trên bảng để thanh toán!");
            return;
        }
        int maGD = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        double conNo = Double.parseDouble(tableModel.getValueAt(row, 6).toString().replace(",", ""));
        String ghiChuCu = tableModel.getValueAt(row, 9) != null ? tableModel.getValueAt(row, 9).toString() : "";

        if (conNo <= 0) {
            JOptionPane.showMessageDialog(this, "Giao dịch này đã thanh toán đủ, không còn công nợ!");
            return;
        }

        String input = JOptionPane.showInputDialog(this,
                "Số tiền đang nợ: " + String.format("%,.0f VNĐ", conNo) + "\nNhập số tiền thanh toán đợt này:",
                String.format("%.0f", conNo));
        if (input != null && !input.trim().isEmpty()) {
            try {
                double traThem = Double.parseDouble(input.trim());
                if (traThem <= 0 || traThem > conNo) {
                    JOptionPane.showMessageDialog(this, "Số tiền trả phải lớn hơn 0 và không vượt quá số nợ hiện tại!");
                    return;
                }
                String ghiChuMoi = ghiChuCu + " [Trả thêm " + String.format("%,.0fđ", traThem) + " ngày " + LocalDate.now() + "]";
                if (dao.thanhToanCongNo(maGD, traThem, ghiChuMoi)) {
                    JOptionPane.showMessageDialog(this, "Cập nhật thanh toán công nợ thành công!");
                    taiDuLieuTuDB();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Số tiền nhập không hợp lệ!");
            }
        }
    }

    private void xuLyXoaPhieu() {
        int row = tblThuChi.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phiếu cần xóa trên bảng!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa giao dịch này khỏi sổ quỹ?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int maGD = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
            if (dao.xoaGiaoDich(maGD)) {
                taiDuLieuTuDB();
            }
        }
    }

    private void xuLyXuatFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("BaoCao_ThuChi_CongNo_" + LocalDate.now() + ".txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(chooser.getSelectedFile()), "UTF-8"))) {
                pw.println("=====================================================================================");
                pw.println("                 BÁO CÁO SỔ QUỸ THU - CHI & CÔNG NỢ PHÒNG GYM                        ");
                pw.println("=====================================================================================");
                pw.println("Ngày xuất báo cáo : " + LocalDate.now() + " | Người xuất: " + nguoiDungHienTai);
                pw.println("Tổng Thực Thu     : " + lblThucThu.getText());
                pw.println("Tổng Thực Chi     : " + lblThucChi.getText());
                pw.println("Lợi Nhuận Ròng    : " + lblLoiNhuan.getText());
                pw.println("Công Nợ Chưa Thu  : " + lblTongNo.getText());
                pw.println("=====================================================================================");
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    pw.printf("#%-3s | %-4s | %-25s | %-18s | Tổng: %-10s | Trả: %-10s | Nợ: %-10s | %s%n",
                            tableModel.getValueAt(i, 0), tableModel.getValueAt(i, 1), tableModel.getValueAt(i, 2),
                            tableModel.getValueAt(i, 3), tableModel.getValueAt(i, 4), tableModel.getValueAt(i, 5),
                            tableModel.getValueAt(i, 6), tableModel.getValueAt(i, 7));
                }
                JOptionPane.showMessageDialog(this, "Xuất báo cáo Thu - Chi thành công!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi xuất file: " + ex.getMessage());
            }
        }
    }
}