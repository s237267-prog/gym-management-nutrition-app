package gui;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import bus.DangKyGoiTapBUS;
import dao.GoiTapDAO;
import dao.HoiVienDAO;
import model.DangKyGoiTap;
import model.GoiTap;
import model.HoiVien;

public class HoiVienPanel extends JPanel {
    private JTextField txtMaHV, txtHoTen, txtNamSinh, txtSDT, txtNgayBatDau, txtNgayHetHan, txtTimKiem;
    private JComboBox<String> cboGioiTinh, cboLocTrangThai;
    private JComboBox<GoiTap> cboGoiTap;

    private JTable tblHoiVien, tblChiTietGoi;
    private DefaultTableModel modelHoiVien, modelChiTietGoi;
    private JLabel lblTieuDeChiTiet;

    private final HoiVienDAO hvDao = new HoiVienDAO();
    private final GoiTapDAO gtDao = new GoiTapDAO();
    private final DangKyGoiTapBUS dkBus = new DangKyGoiTapBUS();

    private List<HoiVien> danhSachGoc = new ArrayList<>();
    private List<DangKyGoiTap> dsGoiCuaHVHienTai = new ArrayList<>();

    public HoiVienPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel lblTitle = new JLabel("QUẢN LÝ HỘI VIÊN & ĐĂNG KÝ ĐA GÓI TẬP", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 19));
        add(lblTitle, BorderLayout.NORTH);

        // --- FORM NHẬP LIỆU ---
        JPanel pnlTop = new JPanel(new BorderLayout(8, 5));
        JPanel pnlForm = new JPanel(new GridLayout(4, 4, 10, 5));
        pnlForm.setBorder(BorderFactory.createTitledBorder("1. Thông tin hồ sơ hội viên & Gói đăng ký"));

        pnlForm.add(new JLabel("Mã HV (Tự động):"));
        txtMaHV = new JTextField();
        txtMaHV.setEditable(false);
        pnlForm.add(txtMaHV);

        pnlForm.add(new JLabel("Họ và tên:"));
        txtHoTen = new JTextField();
        pnlForm.add(txtHoTen);

        pnlForm.add(new JLabel("Giới tính:"));
        cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
        pnlForm.add(cboGioiTinh);

        pnlForm.add(new JLabel("Năm sinh:"));
        txtNamSinh = new JTextField("2000");
        pnlForm.add(txtNamSinh);

        pnlForm.add(new JLabel("Số điện thoại:"));
        txtSDT = new JTextField();
        pnlForm.add(txtSDT);

        pnlForm.add(new JLabel("Chọn gói tập (khi đăng ký):"));
        cboGoiTap = new JComboBox<>();
        pnlForm.add(cboGoiTap);

        pnlForm.add(new JLabel("Ngày bắt đầu (YYYY-MM-DD):"));
        txtNgayBatDau = new JTextField(LocalDate.now().toString());
        pnlForm.add(txtNgayBatDau);

        pnlForm.add(new JLabel("Ngày hết hạn (Tự động tính):"));
        txtNgayHetHan = new JTextField();
        txtNgayHetHan.setEditable(false);
        pnlForm.add(txtNgayHetHan);

        pnlTop.add(pnlForm, BorderLayout.NORTH);

        // --- CÁC NÚT CHỨC NĂNG HỘI VIÊN ---
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 3));
        JButton btnThem = new JButton("Đăng Ký Hội Viên Mới");
        btnThem.setFont(new Font("Arial", Font.BOLD, 12));
        JButton btnSua = new JButton("Sửa Thông Tin Cá Nhân");
        JButton btnXoa = new JButton("Xóa Hội Viên");
        JButton btnLamMoi = new JButton("Làm Mới Form");
        JButton btnTaiLaiGoi = new JButton("Tải Lại DS Gói");

        pnlButtons.add(btnThem);
        pnlButtons.add(btnSua);
        pnlButtons.add(btnXoa);
        pnlButtons.add(btnLamMoi);
        pnlButtons.add(btnTaiLaiGoi);
        pnlTop.add(pnlButtons, BorderLayout.CENTER);

        // --- THANH TÌM KIẾM & LỌC ---
        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 3));
        pnlFilter.setBorder(BorderFactory.createTitledBorder("Tìm kiếm & Lọc danh sách hội viên"));
        pnlFilter.add(new JLabel("Tìm theo Tên hoặc SĐT:"));
        txtTimKiem = new JTextField(22);
        pnlFilter.add(txtTimKiem);

        pnlFilter.add(new JLabel("   Lọc trạng thái:"));
        cboLocTrangThai = new JComboBox<>(new String[]{
            "Tất cả hội viên",
            "Đang còn hạn",
            "Sắp hết hạn (<= 5 ngày)",
            "Đã hết hạn / Chưa có gói"
        });
        pnlFilter.add(cboLocTrangThai);
        pnlTop.add(pnlFilter, BorderLayout.SOUTH);

        // --- BẢNG TRÊN (MASTER): DANH SÁCH HỘI VIÊN ---
        String[] colsHV = {"Mã HV", "Họ Tên", "Giới Tính", "Năm Sinh", "SĐT", "Các Gói Đang Hiệu Lực", "Bắt Đầu Sớm Nhất", "Hết Hạn Trễ Nhất", "Trạng Thái Chung"};
        modelHoiVien = new DefaultTableModel(colsHV, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblHoiVien = new JTable(modelHoiVien);
        tblHoiVien.setRowHeight(24);

        tblHoiVien.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String trangThai = table.getValueAt(row, 8).toString();
                    if (trangThai.startsWith("Đã hết hạn") || trangThai.startsWith("Chưa có")) {
                        c.setBackground(new Color(250, 219, 216));
                        c.setForeground(new Color(146, 43, 33));
                    } else if (trangThai.startsWith("Sắp hết hạn")) {
                        c.setBackground(new Color(253, 235, 208));
                        c.setForeground(new Color(156, 100, 12));
                    } else {
                        c.setBackground(new Color(213, 245, 227));
                        c.setForeground(new Color(24, 106, 59));
                    }
                }
                return c;
            }
        });

        // --- BẢNG DƯỚI (DETAIL): CHI TIẾT CÁC GÓI TẬP CỦA HỘI VIÊN ĐANG CHỌN ---
        JPanel pnlDetail = new JPanel(new BorderLayout(4, 4));
        pnlDetail.setBorder(BorderFactory.createTitledBorder("2. Chi tiết tất cả gói tập đã mua của hội viên đang chọn (Hỗ trợ mua nhiều gói song song / nối tiếp)"));

        // Chia 2 dòng rõ ràng để không bị đè chữ bởi các nút bấm
        JPanel pnlDetailHeader = new JPanel(new GridLayout(2, 1, 2, 2));

        lblTieuDeChiTiet = new JLabel("  >> Chọn một hội viên ở bảng trên để xem hoặc mua thêm gói tập...");
        lblTieuDeChiTiet.setFont(new Font("Arial", Font.BOLD, 13));
        lblTieuDeChiTiet.setForeground(new Color(31, 97, 141));
        pnlDetailHeader.add(lblTieuDeChiTiet);

        JPanel pnlDetailBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton btnMuaThemGoi = new JButton("+ Mua Thêm / Gia Hạn Gói Mới");
        btnMuaThemGoi.setFont(new Font("Arial", Font.BOLD, 12));
        btnMuaThemGoi.setBackground(new Color(39, 174, 96));
        btnMuaThemGoi.setForeground(Color.WHITE);

        JButton btnBaoLuu = new JButton("Bảo Lưu / Mở Lại Gói");
        JButton btnXoaGoiDK = new JButton("Xóa Gói Này");

        pnlDetailBtns.add(btnMuaThemGoi);
        pnlDetailBtns.add(btnBaoLuu);
        pnlDetailBtns.add(btnXoaGoiDK);
        pnlDetailHeader.add(pnlDetailBtns);

        pnlDetail.add(pnlDetailHeader, BorderLayout.NORTH);

        String[] colsDK = {"Mã ĐK", "Tên Gói Tập", "Buổi Còn Lại", "Ngày Mua", "Ngày Bắt Đầu", "Ngày Hết Hạn", "Giá Gói", "Đã Trả", "Còn Nợ", "Trạng Thái", "Ghi Chú"};
        modelChiTietGoi = new DefaultTableModel(colsDK, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblChiTietGoi = new JTable(modelChiTietGoi);
        tblChiTietGoi.setRowHeight(23);
        pnlDetail.add(new JScrollPane(tblChiTietGoi), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tblHoiVien), pnlDetail);
        splitPane.setResizeWeight(0.50);

        JPanel pnlCenter = new JPanel(new BorderLayout(6, 6));
        pnlCenter.add(pnlTop, BorderLayout.NORTH);
        pnlCenter.add(splitPane, BorderLayout.CENTER);
        add(pnlCenter, BorderLayout.CENTER);

        // Load dữ liệu ban đầu
        taiDanhSachGoiTap();
        taiDuLieuTuDB();

        cboGoiTap.addActionListener(e -> tinhNgayHetHanTuDong());

        txtTimKiem.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) { locVaHienThiLenBang(); }
        });
        cboLocTrangThai.addActionListener(e -> locVaHienThiLenBang());

        tblHoiVien.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblHoiVien.getSelectedRow();
                if (row >= 0) {
                    int maHV = Integer.parseInt(modelHoiVien.getValueAt(row, 0).toString());
                    String hoTen = modelHoiVien.getValueAt(row, 1).toString();
                    txtMaHV.setText(String.valueOf(maHV));
                    txtHoTen.setText(hoTen);
                    cboGioiTinh.setSelectedItem(modelHoiVien.getValueAt(row, 2).toString());
                    txtNamSinh.setText(modelHoiVien.getValueAt(row, 3).toString());
                    txtSDT.setText(modelHoiVien.getValueAt(row, 4).toString());

                    taiChiTietGoiCuaHoiVien(maHV, hoTen);
                }
            }
        });

        btnThem.addActionListener(e -> xuLyThemHoiVienMoi());
        btnSua.addActionListener(e -> xuLySuaThongTinHoiVien());
        btnXoa.addActionListener(e -> xuLyXoaHoiVien());
        btnLamMoi.addActionListener(e -> lamMoiForm());
        btnTaiLaiGoi.addActionListener(e -> taiDanhSachGoiTap());

        btnMuaThemGoi.addActionListener(e -> xuLyMuaThemGoiChoHoiVien());
        btnBaoLuu.addActionListener(e -> xuLyBaoLuuGoi());
        btnXoaGoiDK.addActionListener(e -> xuLyXoaGoiDangKy());
    }

    private void taiDanhSachGoiTap() {
        cboGoiTap.removeAllItems();
        for (GoiTap gt : gtDao.layTatCaGoiTap()) {
            cboGoiTap.addItem(gt);
        }
        tinhNgayHetHanTuDong();
    }

    private void tinhNgayHetHanTuDong() {
        GoiTap goiChon = (GoiTap) cboGoiTap.getSelectedItem();
        if (goiChon != null) {
            try {
                LocalDate batDau = LocalDate.parse(txtNgayBatDau.getText().trim());
                LocalDate hetHan = batDau.plusMonths(goiChon.getThoiHanThang());
                txtNgayHetHan.setText(hetHan.toString());
            } catch (Exception ex) {
                txtNgayHetHan.setText("");
            }
        }
    }

    private void taiDuLieuTuDB() {
        danhSachGoc = hvDao.layTatCaHoiVien();
        locVaHienThiLenBang();
    }

    private void taiChiTietGoiCuaHoiVien(int maHV, String hoTen) {
        dsGoiCuaHVHienTai = dkBus.layDanhSachGoiCuaHoiVien(maHV);
        double tongNo = dkBus.kiemTraCongNoCu(maHV);
        lblTieuDeChiTiet.setText(String.format("  >> Hội viên: %s (Mã #%d) | Tổng số gói đã mua: %d | Tổng công nợ: %,.0f đ",
                hoTen, maHV, dsGoiCuaHVHienTai.size(), tongNo));

        modelChiTietGoi.setRowCount(0);
        for (DangKyGoiTap dk : dsGoiCuaHVHienTai) {
            String hienThiBuoi = "THEO_BUOI".equals(dk.getLoaiGoi())
                    ? dk.getSoBuoiConLai() + " buổi"
                    : "Không giới hạn";
            modelChiTietGoi.addRow(new Object[]{
                dk.getMaDK(),
                dk.getTenGoi(),
                hienThiBuoi,
                dk.getNgayDangKy(),
                dk.getNgayBatDau(),
                dk.getNgayHetHan(),
                String.format("%,.0f đ", dk.getGiaApDung()),
                String.format("%,.0f đ", dk.getDaThanhToan()),
                String.format("%,.0f đ", dk.getConNo()),
                dk.getTrangThai(),
                dk.getGhiChu() != null ? dk.getGhiChu() : ""
            });
        }
    }

    private String xacDinhTrangThaiChung(HoiVien hv) {
        if ("Chưa có gói hiệu lực".equals(hv.getTenGoi()) || hv.getNgayHetHan() == null || hv.getNgayHetHan().equals("---") || hv.getNgayHetHan().isEmpty()) {
            return "Chưa có gói hiệu lực";
        }
        try {
            LocalDate homNay = LocalDate.now();
            LocalDate hetHan = LocalDate.parse(hv.getNgayHetHan());
            long soNgayConLai = ChronoUnit.DAYS.between(homNay, hetHan);

            if (soNgayConLai < 0) {
                return "Đã hết hạn (" + Math.abs(soNgayConLai) + " ngày)";
            } else if (soNgayConLai <= 5) {
                return "Sắp hết hạn (còn " + soNgayConLai + " ngày)";
            } else {
                return "Đang còn hạn (tới " + hv.getNgayHetHan() + ")";
            }
        } catch (Exception e) {
            return "Không xác định";
        }
    }

    private void locVaHienThiLenBang() {
        modelHoiVien.setRowCount(0);
        String tuKhoa = txtTimKiem.getText().trim().toLowerCase();
        int cheDoLoc = cboLocTrangThai.getSelectedIndex();

        for (HoiVien hv : danhSachGoc) {
            String trangThai = xacDinhTrangThaiChung(hv);

            if (cheDoLoc == 1 && !trangThai.startsWith("Đang còn hạn")) continue;
            if (cheDoLoc == 2 && !trangThai.startsWith("Sắp hết hạn")) continue;
            if (cheDoLoc == 3 && !(trangThai.startsWith("Đã hết hạn") || trangThai.startsWith("Chưa có"))) continue;

            boolean khopTuKhoa = hv.getHoTen().toLowerCase().contains(tuKhoa) ||
                                 (hv.getSoDienThoai() != null && hv.getSoDienThoai().contains(tuKhoa));
            if (!khopTuKhoa) continue;

            boolean chuaCoGoi = "Chưa có gói hiệu lực".equals(hv.getTenGoi());
            modelHoiVien.addRow(new Object[]{
                hv.getMaHV(),
                hv.getHoTen(),
                hv.getGioiTinh(),
                hv.getNamSinh(),
                hv.getSoDienThoai(),
                hv.getTenGoi(),
                chuaCoGoi ? "---" : hv.getNgayBatDau(),
                chuaCoGoi ? "---" : hv.getNgayHetHan(),
                trangThai
            });
        }
    }

    private void xuLyThemHoiVienMoi() {
        try {
            String ten = txtHoTen.getText().trim();
            String gioiTinh = cboGioiTinh.getSelectedItem().toString();
            int namSinh = Integer.parseInt(txtNamSinh.getText().trim());
            String sdt = txtSDT.getText().trim();
            GoiTap goi = (GoiTap) cboGoiTap.getSelectedItem();

            if (ten.isEmpty() || goi == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập họ tên và chọn gói tập!");
                return;
            }

            String tienTraStr = JOptionPane.showInputDialog(this,
                    "Giá gói tập: " + String.format("%,.0f VNĐ", goi.getGiaTien()) +
                    "\nNhập số tiền hội viên thanh toán ngay (trả thiếu sẽ tự ghi công nợ):",
                    String.format("%.0f", goi.getGiaTien()));
            if (tienTraStr == null) return;

            double daTra = Double.parseDouble(tienTraStr.trim());
            tinhNgayHetHanTuDong();
            LocalDate batDau = LocalDate.parse(txtNgayBatDau.getText().trim());
            String hetHan = txtNgayHetHan.getText().trim();

            HoiVien hvMoi = new HoiVien(0, ten, gioiTinh, namSinh, sdt, goi.getMaGoi(), batDau.toString(), hetHan);
            int maHVMoi = hvDao.themHoiVienTraVeID(hvMoi);

            if (maHVMoi > 0) {
                hvMoi.setMaHV(maHVMoi);
                String kq = dkBus.dangKyGoiMoi(hvMoi, goi, batDau, daTra, "Hệ thống", "Đăng ký hội viên mới");
                if ("OK".equals(kq)) {
                    double conNo = goi.getGiaTien() - daTra;
                    JOptionPane.showMessageDialog(this, conNo > 0
                            ? "Đăng ký hội viên thành công! Đã ghi nhận công nợ: " + String.format("%,.0f đ", conNo)
                            : "Đăng ký hội viên & Thu tiền hoàn tất!");
                    taiDuLieuTuDB();
                    taiChiTietGoiCuaHoiVien(maHVMoi, ten);
                    lamMoiForm();
                } else {
                    JOptionPane.showMessageDialog(this, kq, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Dữ liệu nhập chưa hợp lệ (Năm sinh, Ngày YYYY-MM-DD hoặc Số tiền)!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyMuaThemGoiChoHoiVien() {
        if (txtMaHV.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hội viên ở bảng trên trước khi mua thêm gói!");
            return;
        }
        int maHV = Integer.parseInt(txtMaHV.getText());
        String hoTen = txtHoTen.getText().trim();
        String sdt = txtSDT.getText().trim();

        double noCu = dkBus.kiemTraCongNoCu(maHV);
        if (noCu > 0) {
            int tiepTuc = JOptionPane.showConfirmDialog(this,
                    "CẢNH BÁO CÔNG NỢ: Hội viên " + hoTen + " đang còn nợ cũ " + String.format("%,.0f VNĐ", noCu) + "!\n" +
                    "Bạn có chắc chắn muốn cho phép đăng ký thêm gói mới không?",
                    "Kiểm tra công nợ hội viên", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (tiepTuc != JOptionPane.YES_OPTION) return;
        }

        List<GoiTap> dsGoi = gtDao.layTatCaGoiTap();
        if (dsGoi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa có gói tập nào trong hệ thống!");
            return;
        }

        JComboBox<GoiTap> cboChonGoi = new JComboBox<>(dsGoi.toArray(new GoiTap[0]));
        JTextField txtNgayBD = new JTextField(dkBus.tinhNgayBatDauDeXuat(maHV, dsGoi.get(0).getMaGoi()).toString());
        JTextField txtTienTra = new JTextField(String.format("%.0f", dsGoi.get(0).getGiaTien()));
        JTextField txtGhiChu = new JTextField();
        JLabel lblGoiY = new JLabel(" ");
        lblGoiY.setForeground(new Color(31, 97, 141));

        Runnable capNhatGoiY = () -> {
            GoiTap g = (GoiTap) cboChonGoi.getSelectedItem();
            if (g != null) {
                LocalDate deXuat = dkBus.tinhNgayBatDauDeXuat(maHV, g.getMaGoi());
                txtNgayBD.setText(deXuat.toString());
                txtTienTra.setText(String.format("%.0f", g.getGiaTien()));
                if (deXuat.isAfter(LocalDate.now())) {
                    lblGoiY.setText("<html><i>* Hội viên đang có gói này còn hạn -> Tự động nối tiếp từ " + deXuat + "</i></html>");
                } else {
                    lblGoiY.setText("<html><i>* Kích hoạt ngay hôm nay (Chạy song song với các gói hiện có)</i></html>");
                }
            }
        };
        cboChonGoi.addActionListener(e -> capNhatGoiY.run());
        capNhatGoiY.run();

        JPanel pnlDialog = new JPanel(new GridLayout(5, 2, 8, 8));
        pnlDialog.add(new JLabel("Chọn gói tập muốn mua thêm:"));
        pnlDialog.add(cboChonGoi);
        pnlDialog.add(new JLabel("Ngày bắt đầu (YYYY-MM-DD):"));
        pnlDialog.add(txtNgayBD);
        pnlDialog.add(new JLabel("Chế độ áp dụng:"));
        pnlDialog.add(lblGoiY);
        pnlDialog.add(new JLabel("Số tiền thanh toán ngay (VNĐ):"));
        pnlDialog.add(txtTienTra);
        pnlDialog.add(new JLabel("Ghi chú hợp đồng:"));
        pnlDialog.add(txtGhiChu);

        int res = JOptionPane.showConfirmDialog(this, pnlDialog,
                "ĐĂNG KÝ THÊM GÓI TẬP CHO: " + hoTen.toUpperCase(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                GoiTap goiChon = (GoiTap) cboChonGoi.getSelectedItem();
                LocalDate ngayBD = LocalDate.parse(txtNgayBD.getText().trim());
                double daTra = Double.parseDouble(txtTienTra.getText().trim());
                String ghiChu = txtGhiChu.getText().trim();

                HoiVien hv = new HoiVien();
                hv.setMaHV(maHV);
                hv.setHoTen(hoTen);
                hv.setSoDienThoai(sdt);

                String kq = dkBus.dangKyGoiMoi(hv, goiChon, ngayBD, daTra, "Hệ thống", ghiChu);
                if ("OK".equals(kq)) {
                    JOptionPane.showMessageDialog(this, "Đã đăng ký thêm gói [" + goiChon.getTenGoi() + "] thành công!");
                    taiDuLieuTuDB();
                    taiChiTietGoiCuaHoiVien(maHV, hoTen);
                } else {
                    JOptionPane.showMessageDialog(this, kq, "Lỗi đăng ký", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ngày bắt đầu hoặc số tiền nhập chưa đúng định dạng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void xuLyBaoLuuGoi() {
        int row = tblChiTietGoi.getSelectedRow();
        if (row < 0 || row >= dsGoiCuaHVHienTai.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng gói tập ở bảng chi tiết phía dưới để Bảo lưu / Mở lại!");
            return;
        }
        DangKyGoiTap dk = dsGoiCuaHVHienTai.get(row);
        String thongBao = dkBus.chuyenTrangThaiBaoLuu(dk);
        JOptionPane.showMessageDialog(this, thongBao);
        taiDuLieuTuDB();
        taiChiTietGoiCuaHoiVien(dk.getMaHV(), txtHoTen.getText());
    }

    private void xuLyXoaGoiDangKy() {
        int row = tblChiTietGoi.getSelectedRow();
        if (row < 0 || row >= dsGoiCuaHVHienTai.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng gói tập ở bảng phía dưới để xóa!");
            return;
        }
        DangKyGoiTap dk = dsGoiCuaHVHienTai.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xóa lượt đăng ký gói [" + dk.getTenGoi() + "] (Mã ĐK #" + dk.getMaDK() + ")?",
                "Xác nhận xóa gói", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && dkBus.xoaGoiDaDangKy(dk.getMaDK())) {
            JOptionPane.showMessageDialog(this, "Đã xóa gói đăng ký!");
            taiDuLieuTuDB();
            taiChiTietGoiCuaHoiVien(dk.getMaHV(), txtHoTen.getText());
        }
    }

    private void xuLySuaThongTinHoiVien() {
        if (txtMaHV.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hội viên trên bảng để sửa thông tin cá nhân!");
            return;
        }
        try {
            int ma = Integer.parseInt(txtMaHV.getText());
            String ten = txtHoTen.getText().trim();
            String gioiTinh = cboGioiTinh.getSelectedItem().toString();
            int namSinh = Integer.parseInt(txtNamSinh.getText().trim());
            String sdt = txtSDT.getText().trim();

            if (ten.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Họ tên không được để trống!");
                return;
            }

            HoiVien hv = new HoiVien();
            hv.setMaHV(ma);
            hv.setHoTen(ten);
            hv.setGioiTinh(gioiTinh);
            hv.setNamSinh(namSinh);
            hv.setSoDienThoai(sdt);

            if (hvDao.suaHoiVien(hv)) {
                JOptionPane.showMessageDialog(this, "Đã cập nhật thông tin cá nhân hội viên!");
                taiDuLieuTuDB();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Năm sinh phải là số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyXoaHoiVien() {
        if (txtMaHV.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hội viên trên bảng để xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xóa hội viên này sẽ xóa toàn bộ lịch sử đăng ký gói của họ. Bạn chắc chắn chứ?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int ma = Integer.parseInt(txtMaHV.getText());
            if (hvDao.xoaHoiVien(ma)) {
                JOptionPane.showMessageDialog(this, "Đã xóa hội viên!");
                taiDuLieuTuDB();
                lamMoiForm();
            }
        }
    }

    private void lamMoiForm() {
        txtMaHV.setText("");
        txtHoTen.setText("");
        txtNamSinh.setText("2000");
        txtSDT.setText("");
        txtNgayBatDau.setText(LocalDate.now().toString());
        tinhNgayHetHanTuDong();
        tblHoiVien.clearSelection();
        modelChiTietGoi.setRowCount(0);
        dsGoiCuaHVHienTai.clear();
        lblTieuDeChiTiet.setText("  >> Chọn một hội viên ở bảng trên để xem hoặc mua thêm gói tập...");
    }
}