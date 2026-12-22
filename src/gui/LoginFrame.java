package gui;

import java.awt.*;
import javax.swing.*;
import dao.TaiKhoanDAO;
import model.TaiKhoan;
import util.DBConnection;

public class LoginFrame extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin;

    public LoginFrame() {
        setTitle("ĐĂNG NHẬP HỆ THỐNG GYM");
        setSize(400, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("QUẢN LÝ PHÒNG GYM", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(lblTitle, BorderLayout.NORTH);

        JPanel pnlForm = new JPanel(new GridLayout(2, 2, 10, 15));
        pnlForm.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        pnlForm.add(new JLabel("Tên đăng nhập:"));
        txtUser = new JTextField("admin");
        pnlForm.add(txtUser);

        pnlForm.add(new JLabel("Mật khẩu:"));
        txtPass = new JPasswordField("123456");
        pnlForm.add(txtPass);

        add(pnlForm, BorderLayout.CENTER);

        JPanel pnlButton = new JPanel();
        pnlButton.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        btnLogin = new JButton("Đăng Nhập");
        btnLogin.setPreferredSize(new Dimension(130, 35));
        pnlButton.add(btnLogin);
        add(pnlButton, BorderLayout.SOUTH);

        btnLogin.addActionListener(e -> xuLyDangNhap());
        getRootPane().setDefaultButton(btnLogin);
    }

    private void xuLyDangNhap() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        TaiKhoanDAO dao = new TaiKhoanDAO();
        TaiKhoan tk = dao.kiemTraDangNhap(user, pass);

        if (tk != null) {
            dispose();
            new MainFrame(tk).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Sai tên đăng nhập hoặc mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        DBConnection.khoiTaoDatabase();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}