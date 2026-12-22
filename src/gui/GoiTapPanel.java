package gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.GoiTapDAO;
import model.GoiTap;

public class GoiTapPanel extends JPanel {
    private JTextField txtMaGoi, txtTenGoi, txtThoiHan, txtSoBuoi, txtGiaTien, txtMoTa;
    private JComboBox<String> cboLoaiGoi;
    private JTable tblGoiTap;
    private DefaultTableModel tableModel;
    private GoiTapDAO dao = new GoiTapDAO();

    public GoiTapPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel("QUẢN LÝ CÁC GÓI TẬP & GÓI PT PHÒNG GYM", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        add(lblTitle, BorderLayout.NORTH);

        JPanel pnlTop = new JPanel(new BorderLayout(10, 10));
        JPanel pnlForm = new JPanel(new GridLayout(4, 4, 10, 8));
        pnlForm.setBorder(BorderFactory.createTitledBorder("Thông tin gói dịch vụ"));

        pnlForm.add(new JLabel("Mã gói (Tự động):"));
        txtMaGoi = new JTextField();
        txtMaGoi.setEditable(false);
        pnlForm.add(txtMaGoi);

        pnlForm.add(new JLabel("Tên gói tập:"));
        txtTenGoi = new JTextField();
        pnlForm.add(txtTenGoi);

        pnlForm.add(new JLabel("Hình thức gói:"));
        cboLoaiGoi = new JComboBox<>(new String[]{"THEO_THANG - Tập tự do theo tháng", "THEO_BUOI - Gói PT / Lớp theo buổi"});
        pnlForm.add(cboLoaiGoi);

        pnlForm.add(new JLabel("Số buổi (Nếu gói theo buổi):"));
        txtSoBuoi = new JTextField("0");
        txtSoBuoi.setEnabled(false);
        pnlForm.add(txtSoBuoi);

        pnlForm.add(new JLabel("Thời hạn sử dụng (Tháng):"));
        txtThoiHan = new JTextField("1");
        pnlForm.add(txtThoiHan);

        pnlForm.add(new JLabel("Giá tiền (VNĐ):"));
        txtGiaTien = new JTextField();
        pnlForm.add(txtGiaTien);

        pnlForm.add(new JLabel("Mô tả quyền lợi:"));
        txtMoTa = new JTextField();
        pnlForm.add(txtMoTa);

        pnlTop.add(pnlForm, BorderLayout.CENTER);

        cboLoaiGoi.addActionListener(e -> {
            boolean laTheoBuoi = cboLoaiGoi.getSelectedIndex() == 1;
            txtSoBuoi.setEnabled(laTheoBuoi);
            if (!laTheoBuoi) txtSoBuoi.setText("0");
            else if ("0".equals(txtSoBuoi.getText().trim())) txtSoBuoi.setText("12");
        });

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnThem = new JButton("Thêm Gói");
        JButton btnSua = new JButton("Cập Nhật");
        JButton btnXoa = new JButton("Xóa Gói");
        JButton btnLamMoi = new JButton("Làm Mới Form");

        pnlButtons.add(btnThem);
        pnlButtons.add(btnSua);
        pnlButtons.add(btnXoa);
        pnlButtons.add(btnLamMoi);
        pnlTop.add(pnlButtons, BorderLayout.SOUTH);

        String[] cols = {"Mã Gói", "Tên Gói Tập", "Loại Gói", "Số Buổi", "Thời Hạn (Tháng)", "Giá Tiền (VNĐ)", "Mô Tả"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblGoiTap = new JTable(tableModel);
        tblGoiTap.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(tblGoiTap);

        JPanel pnlCenter = new JPanel(new BorderLayout(10, 10));
        pnlCenter.add(pnlTop, BorderLayout.NORTH);
        pnlCenter.add(scrollPane, BorderLayout.CENTER);
        add(pnlCenter, BorderLayout.CENTER);

        taiDuLieuLenBang();

        tblGoiTap.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblGoiTap.getSelectedRow();
                if (row >= 0) {
                    txtMaGoi.setText(tableModel.getValueAt(row, 0).toString());
                    txtTenGoi.setText(tableModel.getValueAt(row, 1).toString());
                    String loai = tableModel.getValueAt(row, 2).toString();
                    cboLoaiGoi.setSelectedIndex("THEO_BUOI".equals(loai) ? 1 : 0);
                    txtSoBuoi.setText(tableModel.getValueAt(row, 3).toString());
                    txtThoiHan.setText(tableModel.getValueAt(row, 4).toString());
                    String gia = tableModel.getValueAt(row, 5).toString().replace(",", "");
                    txtGiaTien.setText(gia);
                    txtMoTa.setText(tableModel.getValueAt(row, 6) != null ? tableModel.getValueAt(row, 6).toString() : "");
                }
            }
        });

        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnXoa.addActionListener(e -> xuLyXoa());
        btnLamMoi.addActionListener(e -> lamMoiForm());
    }

    private void taiDuLieuLenBang() {
        tableModel.setRowCount(0);
        List<GoiTap> danhSach = dao.layTatCaGoiTap();
        for (GoiTap gt : danhSach) {
            tableModel.addRow(new Object[]{
                gt.getMaGoi(),
                gt.getTenGoi(),
                gt.getLoaiGoi(),
                "THEO_BUOI".equals(gt.getLoaiGoi()) ? gt.getSoBuoi() : 0,
                gt.getThoiHanThang(),
                String.format("%,.0f", gt.getGiaTien()),
                gt.getMoTa()
            });
        }
    }

    private void xuLyThem() {
        try {
            String ten = txtTenGoi.getText().trim();
            String loaiGoi = cboLoaiGoi.getSelectedIndex() == 1 ? "THEO_BUOI" : "THEO_THANG";
            int soBuoi = "THEO_BUOI".equals(loaiGoi) ? Integer.parseInt(txtSoBuoi.getText().trim()) : 0;
            int thang = Integer.parseInt(txtThoiHan.getText().trim());
            double gia = Double.parseDouble(txtGiaTien.getText().trim());
            String moTa = txtMoTa.getText().trim();

            if (ten.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tên gói không được để trống!");
                return;
            }
            if ("THEO_BUOI".equals(loaiGoi) && soBuoi <= 0) {
                JOptionPane.showMessageDialog(this, "Gói theo buổi phải có số buổi > 0!");
                return;
            }

            if (dao.themGoiTap(new GoiTap(0, ten, thang, gia, moTa, loaiGoi, soBuoi))) {
                JOptionPane.showMessageDialog(this, "Thêm gói tập thành công!");
                taiDuLieuLenBang();
                lamMoiForm();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số buổi, Thời hạn và Giá tiền phải nhập số hợp lệ!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLySua() {
        if (txtMaGoi.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một gói tập trên bảng để sửa!");
            return;
        }
        try {
            int ma = Integer.parseInt(txtMaGoi.getText());
            String ten = txtTenGoi.getText().trim();
            String loaiGoi = cboLoaiGoi.getSelectedIndex() == 1 ? "THEO_BUOI" : "THEO_THANG";
            int soBuoi = "THEO_BUOI".equals(loaiGoi) ? Integer.parseInt(txtSoBuoi.getText().trim()) : 0;
            int thang = Integer.parseInt(txtThoiHan.getText().trim());
            double gia = Double.parseDouble(txtGiaTien.getText().trim());
            String moTa = txtMoTa.getText().trim();

            if (dao.suaGoiTap(new GoiTap(ma, ten, thang, gia, moTa, loaiGoi, soBuoi))) {
                JOptionPane.showMessageDialog(this, "Cập nhật gói tập thành công!");
                taiDuLieuLenBang();
                lamMoiForm();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số buổi, Thời hạn và Giá tiền phải nhập số hợp lệ!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyXoa() {
        if (txtMaGoi.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một gói tập trên bảng để xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa gói tập này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int ma = Integer.parseInt(txtMaGoi.getText());
            if (dao.xoaGoiTap(ma)) {
                JOptionPane.showMessageDialog(this, "Đã xóa gói tập!");
                taiDuLieuLenBang();
                lamMoiForm();
            }
        }
    }

    private void lamMoiForm() {
        txtMaGoi.setText("");
        txtTenGoi.setText("");
        cboLoaiGoi.setSelectedIndex(0);
        txtSoBuoi.setText("0");
        txtThoiHan.setText("1");
        txtGiaTien.setText("");
        txtMoTa.setText("");
        tblGoiTap.clearSelection();
    }
}