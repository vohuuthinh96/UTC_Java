package com.minisupermarket.view;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.util.UIHelper;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Hop thoai cau hinh thong so ket noi MySQL (luu ra file db_config.properties).
 */
public class DbConfigDialog extends JDialog {

    private final JTextField txtHost = new JTextField(DBConnection.getHost(), 20);
    private final JTextField txtPort = new JTextField(DBConnection.getPort(), 20);
    private final JTextField txtDbName = new JTextField(DBConnection.getDbName(), 20);
    private final JTextField txtUser = new JTextField(DBConnection.getUser(), 20);
    private final JPasswordField txtPassword = new JPasswordField(DBConnection.getPassword(), 20);

    public DbConfigDialog(Frame owner) {
        super(owner, "Cấu hình kết nối MySQL (JDBC)", true);
        initUI();
        pack();
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, g, 0, "Máy chủ (Host):", txtHost);
        addRow(form, g, 1, "Cổng (Port):", txtPort);
        addRow(form, g, 2, "Tên CSDL:", txtDbName);
        addRow(form, g, 3, "Tài khoản MySQL:", txtUser);
        addRow(form, g, 4, "Mật khẩu:", txtPassword);

        root.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnTest = UIHelper.createButton("Kiểm tra kết nối", UIHelper.PRIMARY, "✓");
        JButton btnSave = UIHelper.createButton("Lưu cấu hình", UIHelper.SUCCESS, "S");
        JButton btnCancel = UIHelper.createSecondaryButton("Đóng");

        btnTest.addActionListener(e -> onTestConnection());
        btnSave.addActionListener(e -> onSave());
        btnCancel.addActionListener(e -> dispose());

        buttons.add(btnTest);
        buttons.add(btnSave);
        buttons.add(btnCancel);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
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

    private boolean validateFields() {
        if (ValidationUtil.isBlank(txtHost.getText()) || ValidationUtil.isBlank(txtPort.getText())
                || ValidationUtil.isBlank(txtDbName.getText()) || ValidationUtil.isBlank(txtUser.getText())) {
            UIHelper.showWarning(this, "Vui lòng nhập đầy đủ Host, Port, Tên CSDL và Tài khoản.");
            return false;
        }
        return true;
    }

    private void onTestConnection() {
        if (!validateFields()) return;
        try {
            DBConnection.testConnection(
                    txtHost.getText(), txtPort.getText(), txtDbName.getText(),
                    txtUser.getText(), new String(txtPassword.getPassword())
            );
            UIHelper.showInfo(this, "Kết nối MySQL thành công!");
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Kết nối thất bại", ex);
        }
    }

    private void onSave() {
        if (!validateFields()) return;
        try {
            DBConnection.saveConfig(
                    txtHost.getText(), txtPort.getText(), txtDbName.getText(),
                    txtUser.getText(), new String(txtPassword.getPassword())
            );
            UIHelper.showInfo(this, "Đã lưu cấu hình kết nối CSDL thành công.");
            dispose();
        } catch (Exception ex) {
            UIHelper.showError(this, "Không thể lưu file cấu hình: " + ex.getMessage());
        }
    }
}
