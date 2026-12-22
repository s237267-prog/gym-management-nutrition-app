package gui;

import java.awt.*;
import javax.swing.*;
import dao.DiemDanhDAO;
import dao.DiemDanhDAO.KetQuaCheckIn;
import model.TaiKhoan;

public class MainFrame extends JFrame {
    private TaiKhoan taiKhoanHienTai;
    private JPanel pnlNoiDung;
    private CardLayout cardLayout;

    // Thành phần cho thanh điểm danh nhanh
    private JTextField txtSDTCheckIn;
    private JLabel lblTrangThaiCheckIn;
    private DiemDanhDAO ddDao = new DiemDanhDAO();

    public MainFrame(TaiKhoan tk) {
        this.taiKhoanHienTai = tk;
        setTitle("HỆ THỐNG QUẢN LÝ PHÒNG GYM & TƯ VẤN DINH DƯỠNG");
        setSize(1120, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- THANH ĐIỂM DANH NHANH PHÍA TRÊN (GIỮ NGUYÊN) ---
        JPanel pnlCheckIn = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        pnlCheckIn.setBackground(new Color(44, 62, 80));
        pnlCheckIn.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(26, 188, 156)));

        JLabel lblCheckIn = new JLabel("ĐIỂM DANH NHANH (SĐT):");
        lblCheckIn.setForeground(new Color(26, 188, 156));
        lblCheckIn.setFont(new Font("Arial", Font.BOLD, 14));
        pnlCheckIn.add(lblCheckIn);

        txtSDTCheckIn = new JTextField(15);
        txtSDTCheckIn.setFont(new Font("Arial", Font.BOLD, 14));
        pnlCheckIn.add(txtSDTCheckIn);

        JButton btnCheckIn = new JButton("Check-in");
        btnCheckIn.setFont(new Font("Arial", Font.BOLD, 13));
        btnCheckIn.setFocusPainted(false);
        pnlCheckIn.add(btnCheckIn);

        lblTrangThaiCheckIn = new JLabel("Nhập SĐT hội viên và nhấn Enter để kiểm tra hạn gói tập...");
        lblTrangThaiCheckIn.setForeground(Color.LIGHT_GRAY);
        lblTrangThaiCheckIn.setFont(new Font("Arial", Font.ITALIC, 13));
        pnlCheckIn.add(lblTrangThaiCheckIn);

        add(pnlCheckIn, BorderLayout.NORTH);

        // --- THANH MENU BÊN TRÁI ---
        JPanel pnlMenu = new JPanel();
        pnlMenu.setBackground(new Color(33, 47, 61));
        pnlMenu.setPreferredSize(new Dimension(250, 0));
        pnlMenu.setLayout(new BoxLayout(pnlMenu, BoxLayout.Y_AXIS));

        JLabel lblUser = new JLabel("Xin chào: " + tk.getTenDangNhap() + " (" + tk.getQuyenHan() + ")");
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("Arial", Font.BOLD, 14));
        lblUser.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        pnlMenu.add(lblUser);

        JButton btnGoiTap = taoNutMenu("1. Quản Lý Gói Tập");
        JButton btnHoiVien = taoNutMenu("2. Quản Lý Hội Viên");
        JButton btnTinhCalo = taoNutMenu("3. Tính Calo & Thực Đơn");
        JButton btnThongKe = taoNutMenu("4. Thống Kê & Lịch Sử");
        JButton btnMayMoc = taoNutMenu("5. Quản Lý Máy Móc");
        JButton btnThuChi = taoNutMenu("6. Thu Chi & Công Nợ");
        JButton btnDangXuat = taoNutMenu("Đăng Xuất");

        pnlMenu.add(btnGoiTap);
        pnlMenu.add(Box.createRigidArea(new Dimension(0, 12)));
        pnlMenu.add(btnHoiVien);
        pnlMenu.add(Box.createRigidArea(new Dimension(0, 12)));
        pnlMenu.add(btnTinhCalo);
        pnlMenu.add(Box.createRigidArea(new Dimension(0, 12)));
        pnlMenu.add(btnThongKe);
        pnlMenu.add(Box.createRigidArea(new Dimension(0, 12)));
        pnlMenu.add(btnMayMoc);
        pnlMenu.add(Box.createRigidArea(new Dimension(0, 12)));
        pnlMenu.add(btnThuChi);
        pnlMenu.add(Box.createVerticalGlue());
        pnlMenu.add(btnDangXuat);
        pnlMenu.add(Box.createRigidArea(new Dimension(0, 20)));

        add(pnlMenu, BorderLayout.WEST);

        // --- VÙNG HIỂN THỊ NỘI DUNG CHÍNH ---
        cardLayout = new CardLayout();
        pnlNoiDung = new JPanel(cardLayout);

        ThuChiPanel thuChiPanel = new ThuChiPanel(tk.getTenDangNhap());

        pnlNoiDung.add(new GoiTapPanel(), "GOI_TAP");
        pnlNoiDung.add(new HoiVienPanel(), "HOI_VIEN");
        pnlNoiDung.add(new TinhCaloPanel(), "TINH_CALO");
        pnlNoiDung.add(new ThongKePanel(), "THONG_KE");
        pnlNoiDung.add(new MayMocPanel(), "MAY_MOC");
        pnlNoiDung.add(thuChiPanel, "THU_CHI");

        add(pnlNoiDung, BorderLayout.CENTER);

        // --- SỰ KIỆN ĐIỂM DANH (GIỮ NGUYÊN) ---
        btnCheckIn.addActionListener(e -> xuLyCheckInNhanh());
        txtSDTCheckIn.addActionListener(e -> xuLyCheckInNhanh());

        // --- SỰ KIỆN CHUYỂN TAB ---
        btnGoiTap.addActionListener(e -> cardLayout.show(pnlNoiDung, "GOI_TAP"));
        btnHoiVien.addActionListener(e -> cardLayout.show(pnlNoiDung, "HOI_VIEN"));
        btnTinhCalo.addActionListener(e -> cardLayout.show(pnlNoiDung, "TINH_CALO"));
        btnThongKe.addActionListener(e -> cardLayout.show(pnlNoiDung, "THONG_KE"));
        btnMayMoc.addActionListener(e -> cardLayout.show(pnlNoiDung, "MAY_MOC"));
        btnThuChi.addActionListener(e -> {
            thuChiPanel.taiDuLieuTuDB();
            cardLayout.show(pnlNoiDung, "THU_CHI");
        });
        
        btnDangXuat.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private void xuLyCheckInNhanh() {
        String sdt = txtSDTCheckIn.getText().trim();
        if (sdt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số điện thoại hội viên!");
            return;
        }

        KetQuaCheckIn kq = ddDao.xuLyCheckInTheoSDT(sdt);
        Toolkit.getDefaultToolkit().beep();

        lblTrangThaiCheckIn.setFont(new Font("Arial", Font.BOLD, 13));
        lblTrangThaiCheckIn.setText(kq.thongBaoNgan);

        if (kq.hopLe) {
            lblTrangThaiCheckIn.setForeground(kq.sapHetHan ? Color.ORANGE : new Color(46, 204, 113));
            JOptionPane.showMessageDialog(this, kq.chiTietPopup, "Thông Báo Điểm Danh",
                    kq.sapHetHan ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
        } else {
            lblTrangThaiCheckIn.setForeground(new Color(231, 76, 60));
            JOptionPane.showMessageDialog(this, kq.chiTietPopup, "Cảnh Báo Điểm Danh", JOptionPane.ERROR_MESSAGE);
        }

        txtSDTCheckIn.setText("");
        txtSDTCheckIn.requestFocus();
    }

    private JButton taoNutMenu(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(230, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);
        return btn;
    }
}