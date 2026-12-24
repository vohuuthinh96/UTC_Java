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
 * Hop thoai doi mat khau cua tai khoan dang dang nhap.
 */
public class ChangePasswordDialog extends JDialog {

    private final AccountDAO accountDAO = new AccountDAO();
    private final JPasswordField txtOldPass = new JPasswordField(20);
    private final JPasswordField txtNewPass = new JPasswordField(20);
    private final JPasswordField txtConfirmPass = new JPasswordField(20);

    public ChangePasswordDialog(Frame owner) {
        super(owner, "Đổi mật khẩu", true);
        initUI();
        pack();
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, g, 0, "Mật khẩu hiện tại:", txtOldPass);
        addRow(form, g, 1, "Mật khẩu mới (>= 6 ký tự):", txtNewPass);
        addRow(form, g, 2, "Xác nhận mật khẩu mới:", txtConfirmPass);
        root.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnSave = UIHelper.createButton("Cập nhật", UIHelper.PRIMARY, "✓");
        JButton btnCancel = UIHelper.createSecondaryButton("Hủy");
        btnSave.addActionListener(e -> onChangePassword());
        btnCancel.addActionListener(e -> dispose());

        buttons.add(btnSave);
        buttons.add(btnCancel);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnSave);
    }

    private void addRow(JPanel form, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridx = 0;
        g.gridy = row;
        g.weightx = 0;
        form.add(new JLabel(label), g);
        g.gridx = 1;
        g.weightx = 1;
        form.add(field, g);
    }

    private void onChangePassword() {
        String oldP = new String(txtOldPass.getPassword());
        String newP = new String(txtNewPass.getPassword());
        String confirmP = new String(txtConfirmPass.getPassword());

        if (ValidationUtil.isBlank(oldP) || ValidationUtil.isBlank(newP) || ValidationUtil.isBlank(confirmP)) {
            UIHelper.showWarning(this, "Vui lòng nhập đầy đủ các trường mật khẩu.");
            return;
        }
        if (newP.length() < 6 || newP.length() > 50) {
            UIHelper.showWarning(this, "Mật khẩu mới phải từ 6 đến 50 ký tự.");
            return;
        }
        if (!newP.equals(confirmP)) {
            UIHelper.showWarning(this, "Xác nhận mật khẩu mới không khớp.");
            return;
        }

        Account current = SessionManager.getCurrentAccount();
        if (current == null) {
            UIHelper.showError(this, "Phiên đăng nhập không hợp lệ.");
            return;
        }

        try {
            boolean ok = accountDAO.changePassword(current.getMaTk(), oldP, newP);
            if (ok) {
                UIHelper.showInfo(this, "Đổi mật khẩu thành công!");
                dispose();
            } else {
                UIHelper.showError(this, "Mật khẩu hiện tại không đúng.");
            }
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể đổi mật khẩu", ex);
        }
    }
}
