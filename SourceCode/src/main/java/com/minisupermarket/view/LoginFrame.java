package com.minisupermarket.view;

import com.minisupermarket.dao.AccountDAO;
import com.minisupermarket.model.Account;
import com.minisupermarket.util.SessionManager;
import com.minisupermarket.util.UIHelper;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Man hinh dang nhap he thong Quan ly Sieu thi Mini.
 */
public class LoginFrame extends JFrame {

    private final AccountDAO accountDAO = new AccountDAO();
    private final JTextField txtUsername = new JTextField("admin", 22);
    private final JPasswordField txtPassword = new JPasswordField("123456", 22);
    private final JCheckBox chkShowPass = new JCheckBox("Hiện mật khẩu");

    public LoginFrame() {
        setTitle("Đăng nhập - Hệ thống Quản lý Siêu thị Mini");
        setIconImage(UIHelper.createAppIcon());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 455);
        setMinimumSize(new Dimension(700, 420));
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridLayout(1, 2));

        // Panel trai: Branding
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(UIHelper.SIDEBAR_BG);
        left.setBorder(new EmptyBorder(30, 28, 30, 28));

        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));

        JLabel lblIcon = new JLabel(new ImageIcon(UIHelper.createAppIcon()));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel("SIÊU THỊ MINI UTC MART");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("<html><div style='text-align:center;color:#CBD5E1;margin-top:8px;'>"
                + "Hệ thống Quản lý Bán hàng, Kho &amp; Thống kê<br><br>"
                + "<b>Học phần:</b> Công nghệ Java<br>"
                + "<b>Nhóm thực hiện:</b><br>"
                + "Võ Hữu Thịnh - 26T600573 (Nhóm trưởng)<br>"
                + "Nguyễn Trần Nhật Vũ - 26T600582<br>"
                + "Dương Thu Trang - 26T600577<br>"
                + "Nguyễn Tuấn Anh - 26T600512"
                + "</div></html>");
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandBox.add(lblIcon);
        brandBox.add(Box.createVerticalStrut(16));
        brandBox.add(lblTitle);
        brandBox.add(Box.createVerticalStrut(10));
        brandBox.add(lblSub);
        left.add(brandBox);

        // Panel phai: Form dang nhap
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(new EmptyBorder(24, 32, 24, 32));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(5, 0, 5, 0);

        JLabel lblLogin = new JLabel("ĐĂNG NHẬP HỆ THỐNG");
        lblLogin.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblLogin.setForeground(UIHelper.PRIMARY_DARK);
        g.gridy = 0;
        g.insets = new Insets(0, 0, 14, 0);
        right.add(lblLogin, g);

        g.insets = new Insets(4, 0, 2, 0);
        g.gridy = 1;
        right.add(new JLabel("Tên đăng nhập:"), g);

        g.gridy = 2;
        txtUsername.setPreferredSize(new Dimension(240, 34));
        right.add(txtUsername, g);

        g.gridy = 3;
        g.insets = new Insets(10, 0, 2, 0);
        right.add(new JLabel("Mật khẩu:"), g);

        g.gridy = 4;
        g.insets = new Insets(4, 0, 2, 0);
        txtPassword.setPreferredSize(new Dimension(240, 34));
        char defaultEcho = txtPassword.getEchoChar();
        right.add(txtPassword, g);

        g.gridy = 5;
        chkShowPass.setOpaque(false);
        chkShowPass.addActionListener(e -> txtPassword.setEchoChar(chkShowPass.isSelected() ? (char) 0 : defaultEcho));
        right.add(chkShowPass, g);

        JButton btnLogin = UIHelper.createButton("Đăng nhập", UIHelper.PRIMARY, "→");
        btnLogin.setPreferredSize(new Dimension(240, 38));
        btnLogin.addActionListener(e -> onLogin());
        g.gridy = 6;
        g.insets = new Insets(14, 0, 8, 0);
        right.add(btnLogin, g);

        JButton btnDbConfig = UIHelper.createSecondaryButton("Cấu hình kết nối MySQL...");
        btnDbConfig.addActionListener(e -> new DbConfigDialog(this).setVisible(true));
        g.gridy = 7;
        g.insets = new Insets(2, 0, 6, 0);
        right.add(btnDbConfig, g);

        JLabel lblHint = new JLabel("<html><div style='color:#64748B;font-size:11px;'>"
                + "Tài khoản mẫu: <b>admin</b> / <b>123456</b> (Quản trị)<br>"
                + "hoặc <b>thinh</b> / <b>123456</b> (Thu ngân)"
                + "</div></html>");
        g.gridy = 8;
        g.insets = new Insets(8, 0, 0, 0);
        right.add(lblHint, g);

        root.add(left);
        root.add(right);
        setContentPane(root);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void onLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (ValidationUtil.isBlank(username)) {
            UIHelper.showWarning(this, "Vui lòng nhập tên đăng nhập.");
            txtUsername.requestFocus();
            return;
        }
        if (ValidationUtil.isBlank(password)) {
            UIHelper.showWarning(this, "Vui lòng nhập mật khẩu.");
            txtPassword.requestFocus();
            return;
        }

        try {
            Account acc = accountDAO.authenticate(username, password);
            if (acc == null) {
                UIHelper.showError(this, "Sai tên đăng nhập hoặc mật khẩu. Vui lòng thử lại.");
                txtPassword.setText("");
                txtPassword.requestFocus();
                return;
            }
            SessionManager.setCurrentAccount(acc);
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
            dispose();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể đăng nhập", ex);
        }
    }
}
