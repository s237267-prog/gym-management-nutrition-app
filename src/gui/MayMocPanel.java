package gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.*;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import dao.MayMocDAO;
import model.MayMoc;

public class MayMocPanel extends JPanel {
    private JTextField txtMaMay, txtTenMay, txtGiaMua, txtSoLuong, txtDuongDanAnh;
    private JComboBox<String> cboLoaiMay, cboTinhTrang;
    private JLabel lblHinhAnhPreview, lblTongGiaTri;
    private JTable tblMayMoc;
    private DefaultTableModel tableModel;

    private MayMocDAO dao = new MayMocDAO();
    private final String THU_MUC_ANH = "images_maymoc";

    public MayMocPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Đảm bảo thư mục lưu ảnh luôn tồn tại
        new File(THU_MUC_ANH).mkdirs();

        JLabel lblTitle = new JLabel("QUẢN LÝ MÁY MÓC & TRANG THIẾT BỊ PHÒNG GYM", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        add(lblTitle, BorderLayout.NORTH);

        // --- KHU VỰC NHẬP LIỆU + KHUNG XEM TRƯỚC HÌNH ẢNH ---
        JPanel pnlTop = new JPanel(new BorderLayout(15, 10));

        JPanel pnlForm = new JPanel(new GridLayout(4, 4, 10, 8));
        pnlForm.setBorder(BorderFactory.createTitledBorder("Thông tin máy móc / thiết bị"));

        pnlForm.add(new JLabel("Mã máy (Tự động):"));
        txtMaMay = new JTextField();
        txtMaMay.setEditable(false);
        pnlForm.add(txtMaMay);

        pnlForm.add(new JLabel("Tên máy / Thiết bị:"));
        txtTenMay = new JTextField();
        pnlForm.add(txtTenMay);

        pnlForm.add(new JLabel("Phân loại:"));
        cboLoaiMay = new JComboBox<>(new String[]{
            "Máy Cardio (Chạy bộ, Đạp xe)",
            "Máy Tập Cơ Ngực / Vai",
            "Máy Tập Lưng Xô",
            "Máy Tập Chân / Mông",
            "Tạ Đơn / Tạ Đòn / Ghế Tập",
            "Phụ Kiện Khác"
        });
        pnlForm.add(cboLoaiMay);

        pnlForm.add(new JLabel("Giá mua / chiếc (VNĐ):"));
        txtGiaMua = new JTextField();
        pnlForm.add(txtGiaMua);

        pnlForm.add(new JLabel("Số lượng (Chiếc):"));
        txtSoLuong = new JTextField("1");
        pnlForm.add(txtSoLuong);

        pnlForm.add(new JLabel("Tình trạng hoạt động:"));
        cboTinhTrang = new JComboBox<>(new String[]{
            "Hoạt động tốt",
            "Cần bảo trì",
            "Đang sửa chữa",
            "Hư hỏng / Thanh lý"
        });
        pnlForm.add(cboTinhTrang);

        pnlForm.add(new JLabel("File hình ảnh:"));
        txtDuongDanAnh = new JTextField();
        txtDuongDanAnh.setEditable(false);
        pnlForm.add(txtDuongDanAnh);

        pnlForm.add(new JLabel("Tải ảnh từ máy tính:"));
        JButton btnChonAnh = new JButton("Chọn Hình Ảnh...");
        pnlForm.add(btnChonAnh);

        pnlTop.add(pnlForm, BorderLayout.CENTER);

        // Khung hiển thị hình ảnh bên phải form
        JPanel pnlAnh = new JPanel(new BorderLayout(5, 5));
        pnlAnh.setBorder(BorderFactory.createTitledBorder("Hình ảnh thiết bị"));
        pnlAnh.setPreferredSize(new Dimension(210, 185));

        lblHinhAnhPreview = new JLabel("Chưa có ảnh", SwingConstants.CENTER);
        lblHinhAnhPreview.setOpaque(true);
        lblHinhAnhPreview.setBackground(new Color(236, 240, 241));
        pnlAnh.add(lblHinhAnhPreview, BorderLayout.CENTER);

        pnlTop.add(pnlAnh, BorderLayout.EAST);

        // --- CÁC NÚT CHỨC NĂNG ---
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnThem = new JButton("Thêm Máy Mới");
        JButton btnSua = new JButton("Cập Nhật Máy");
        JButton btnXoa = new JButton("Xóa Máy");
        JButton btnLamMoi = new JButton("Làm Mới Form");

        pnlButtons.add(btnThem);
        pnlButtons.add(btnSua);
        pnlButtons.add(btnXoa);
        pnlButtons.add(btnLamMoi);
        pnlTop.add(pnlButtons, BorderLayout.SOUTH);

        // --- BẢNG DANH SÁCH MÁY MÓC ---
        String[] cols = {"Mã Máy", "Tên Máy / Thiết Bị", "Phân Loại", "Đơn Giá (VNĐ)", "Số Lượng", "Thành Tiền (VNĐ)", "Tình Trạng", "Hình Ảnh"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblMayMoc = new JTable(tableModel);
        tblMayMoc.setRowHeight(25);

        JPanel pnlBottom = new JPanel(new BorderLayout(5, 5));
        pnlBottom.add(new JScrollPane(tblMayMoc), BorderLayout.CENTER);

        lblTongGiaTri = new JLabel("Tổng giá trị tài sản thiết bị phòng gym: 0 VNĐ", SwingConstants.RIGHT);
        lblTongGiaTri.setFont(new Font("Arial", Font.BOLD, 14));
        lblTongGiaTri.setForeground(new Color(142, 68, 173));
        pnlBottom.add(lblTongGiaTri, BorderLayout.SOUTH);

        JPanel pnlMain = new JPanel(new BorderLayout(10, 10));
        pnlMain.add(pnlTop, BorderLayout.NORTH);
        pnlMain.add(pnlBottom, BorderLayout.CENTER);
        add(pnlMain, BorderLayout.CENTER);

        taiDuLieuLenBang();

        // Sự kiện chọn ảnh
        btnChonAnh.addActionListener(e -> xuLyChonAnh());

        // Sự kiện click dòng trên bảng
        tblMayMoc.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblMayMoc.getSelectedRow();
                if (row >= 0) {
                    txtMaMay.setText(tableModel.getValueAt(row, 0).toString());
                    txtTenMay.setText(tableModel.getValueAt(row, 1).toString());
                    cboLoaiMay.setSelectedItem(tableModel.getValueAt(row, 2).toString());
                    txtGiaMua.setText(tableModel.getValueAt(row, 3).toString().replace(",", ""));
                    txtSoLuong.setText(tableModel.getValueAt(row, 4).toString());
                    cboTinhTrang.setSelectedItem(tableModel.getValueAt(row, 6).toString());

                    String pathAnh = tableModel.getValueAt(row, 7) != null ? tableModel.getValueAt(row, 7).toString() : "";
                    txtDuongDanAnh.setText(pathAnh);
                    hienThiHinhAnh(pathAnh);
                }
            }
        });

        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnXoa.addActionListener(e -> xuLyXoa());
        btnLamMoi.addActionListener(e -> lamMoiForm());
    }

    private void xuLyChonAnh() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn hình ảnh máy tập");
        chooser.setFileFilter(new FileNameExtensionFilter("Hình ảnh (JPG, PNG, JPEG)", "jpg", "png", "jpeg"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File fileGoc = chooser.getSelectedFile();
            try {
                // Copy ảnh vào thư mục images_maymoc trong project để lưu trữ cố định
                String tenFileMoi = System.currentTimeMillis() + "_" + fileGoc.getName();
                Path dichDen = Paths.get(THU_MUC_ANH, tenFileMoi);
                Files.copy(fileGoc.toPath(), dichDen, StandardCopyOption.REPLACE_EXISTING);

                String duongDanTuongDoi = THU_MUC_ANH + "/" + tenFileMoi;
                txtDuongDanAnh.setText(duongDanTuongDoi);
                hienThiHinhAnh(duongDanTuongDoi);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi tải ảnh: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void hienThiHinhAnh(String path) {
        if (path == null || path.isEmpty() || !new File(path).exists()) {
            lblHinhAnhPreview.setIcon(null);
            lblHinhAnhPreview.setText("Chưa có ảnh");
            return;
        }
        ImageIcon icon = new ImageIcon(path);
        Image imgScaled = icon.getImage().getScaledInstance(190, 150, Image.SCALE_SMOOTH);
        lblHinhAnhPreview.setText("");
        lblHinhAnhPreview.setIcon(new ImageIcon(imgScaled));
    }

    private void taiDuLieuLenBang() {
        tableModel.setRowCount(0);
        List<MayMoc> ds = dao.layTatCaMayMoc();
        double tongTaiSan = 0;

        for (MayMoc mm : ds) {
            double thanhTien = mm.getGiaMua() * mm.getSoLuong();
            tongTaiSan += thanhTien;

            tableModel.addRow(new Object[]{
                mm.getMaMay(),
                mm.getTenMay(),
                mm.getLoaiMay(),
                String.format("%,.0f", mm.getGiaMua()),
                mm.getSoLuong(),
                String.format("%,.0f", thanhTien),
                mm.getTinhTrang(),
                mm.getHinhAnh()
            });
        }
        lblTongGiaTri.setText(String.format("Tổng giá trị tài sản thiết bị phòng gym: %,.0f VNĐ", tongTaiSan));
    }

    private void xuLyThem() {
        try {
            String ten = txtTenMay.getText().trim();
            String loai = cboLoaiMay.getSelectedItem().toString();
            double gia = Double.parseDouble(txtGiaMua.getText().trim());
            int sl = Integer.parseInt(txtSoLuong.getText().trim());
            String tinhTrang = cboTinhTrang.getSelectedItem().toString();
            String anh = txtDuongDanAnh.getText().trim();

            if (ten.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tên máy không được để trống!");
                return;
            }

            if (dao.themMayMoc(new MayMoc(0, ten, loai, gia, sl, tinhTrang, anh))) {
                JOptionPane.showMessageDialog(this, "Thêm thiết bị thành công!");
                taiDuLieuLenBang();
                lamMoiForm();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá mua và Số lượng phải nhập số hợp lệ!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLySua() {
        if (txtMaMay.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một thiết bị trên bảng để cập nhật!");
            return;
        }
        try {
            int ma = Integer.parseInt(txtMaMay.getText());
            String ten = txtTenMay.getText().trim();
            String loai = cboLoaiMay.getSelectedItem().toString();
            double gia = Double.parseDouble(txtGiaMua.getText().trim());
            int sl = Integer.parseInt(txtSoLuong.getText().trim());
            String tinhTrang = cboTinhTrang.getSelectedItem().toString();
            String anh = txtDuongDanAnh.getText().trim();

            if (dao.suaMayMoc(new MayMoc(ma, ten, loai, gia, sl, tinhTrang, anh))) {
                JOptionPane.showMessageDialog(this, "Cập nhật thông tin máy thành công!");
                taiDuLieuLenBang();
                lamMoiForm();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá mua và Số lượng phải nhập số hợp lệ!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyXoa() {
        if (txtMaMay.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một thiết bị trên bảng để xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa máy móc này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int ma = Integer.parseInt(txtMaMay.getText());
            if (dao.xoaMayMoc(ma)) {
                JOptionPane.showMessageDialog(this, "Đã xóa thiết bị!");
                taiDuLieuLenBang();
                lamMoiForm();
            }
        }
    }

    private void lamMoiForm() {
        txtMaMay.setText("");
        txtTenMay.setText("");
        txtGiaMua.setText("");
        txtSoLuong.setText("1");
        txtDuongDanAnh.setText("");
        hienThiHinhAnh("");
        tblMayMoc.clearSelection();
    }
}