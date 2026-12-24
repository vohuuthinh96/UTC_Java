package com.minisupermarket.view;

import com.minisupermarket.dao.AccountDAO;
import com.minisupermarket.model.Account;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;

/**
 * Form dang nhap don gian.
 */
public class LoginFrame extends JFrame {

    private final AccountDAO accountDAO = new AccountDAO();
    private final JTextField txtUser = new JTextField("admin", 18);
    private final JPasswordField txtPass = new JPasswordField("123456", 18);

    public LoginFrame() {
        setTitle("Đăng nhập - Quản lý Siêu thị Mini");
        setSize(380, 220);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("ĐĂNG NHẬP HỆ THỐNG", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 8, 10));
        formPanel.add(new JLabel("Tên đăng nhập:"));
        formPanel.add(txtUser);
        formPanel.add(new JLabel("Mật khẩu:"));
        formPanel.add(txtPass);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        JButton btnLogin = new JButton("Đăng nhập");
        JButton btnExit = new JButton("Thoát");

        btnLogin.addActionListener(e -> xuLyDangNhap());
        btnExit.addActionListener(e -> System.exit(0));

        btnPanel.add(btnLogin);
        btnPanel.add(btnExit);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void xuLyDangNhap() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (ValidationUtil.isEmpty(user) || ValidationUtil.isEmpty(pass)) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Account acc = accountDAO.login(user, pass);
            if (acc == null) {
                JOptionPane.showMessageDialog(this, "Sai tên đăng nhập hoặc mật khẩu!",
                        "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
                txtPass.setText("");
                txtPass.requestFocus();
                return;
            }
            new MainFrame(acc).setVisible(true);
            dispose();
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Không thể đăng nhập", ex);
        }
    }
}
