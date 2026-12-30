package com.minisupermarket.view;

import com.minisupermarket.dao.AccountDAO;
import com.minisupermarket.model.Account;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Tab Quan ly Tai khoan (chi danh cho ADMIN).
 */
public class AccountPanel extends JPanel {

    private final Account currentAccount;
    private final AccountDAO accountDAO = new AccountDAO();

    private final JTextField txtUser = new JTextField(12);
    private final JTextField txtPass = new JTextField(12);
    private final JTextField txtHoTen = new JTextField(16);
    private final JComboBox<String> cboRole = new JComboBox<>(new String[]{"NHAN_VIEN", "ADMIN"});
    private final DefaultTableModel model;
    private final JTable table;

    public AccountPanel(Account currentAccount) {
        this.currentAccount = currentAccount;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin tài khoản"));
        form.add(new JLabel("Tên đăng nhập (*):"));
        form.add(txtUser);
        form.add(new JLabel("Mật khẩu (*):"));
        form.add(txtPass);
        form.add(new JLabel("Họ và tên (*):"));
        form.add(txtHoTen);
        form.add(new JLabel("Vai trò:"));
        form.add(cboRole);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> lamMoi());

        buttons.add(btnThem);
        buttons.add(btnSua);
        buttons.add(btnXoa);
        buttons.add(btnLamMoi);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Tên đăng nhập", "Mật khẩu", "Họ và tên", "Vai trò"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                txtUser.setText(model.getValueAt(r, 0).toString());
                txtUser.setEditable(false);
                txtPass.setText(model.getValueAt(r, 1).toString());
                txtHoTen.setText(model.getValueAt(r, 2).toString());
                cboRole.setSelectedItem(model.getValueAt(r, 3).toString());
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadData() {
        try {
            List<Account> list = accountDAO.findAll();
            model.setRowCount(0);
            for (Account a : list) {
                model.addRow(new Object[]{a.getTenDangNhap(), a.getMatKhau(), a.getHoTen(), a.getVaiTro()});
            }
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Lỗi tải danh sách tài khoản", ex);
        }
    }

    private void them() {
        String u = txtUser.getText().trim();
        String p = txtPass.getText().trim();
        String name = txtHoTen.getText().trim();
        if (ValidationUtil.isEmpty(u) || ValidationUtil.isEmpty(p) || ValidationUtil.isEmpty(name)) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin tài khoản!");
            return;
        }
        if (p.length() < 6) {
            JOptionPane.showMessageDialog(this, "Mật khẩu phải từ 6 ký tự trở lên!");
            return;
        }
        try {
            ValidationUtil.checkMax(u, 50, "Tên đăng nhập");
            ValidationUtil.checkMax(p, 100, "Mật khẩu");
            ValidationUtil.checkMax(name, 100, "Họ tên");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }
        try {
            if (accountDAO.exists(u)) {
                JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại!");
                return;
            }
            accountDAO.insert(new Account(u, p, name, cboRole.getSelectedItem().toString()));
            JOptionPane.showMessageDialog(this, "Thêm tài khoản thành công!");
            lamMoi();
            loadData();
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Thêm tài khoản thất bại", ex);
        }
    }

    private void sua() {
        if (txtUser.isEditable()) {
            JOptionPane.showMessageDialog(this, "Chọn một tài khoản trong bảng để sửa!");
            return;
        }
        String p = txtPass.getText().trim();
        String name = txtHoTen.getText().trim();
        if (ValidationUtil.isEmpty(p) || ValidationUtil.isEmpty(name)) {
            JOptionPane.showMessageDialog(this, "Không được để trống mật khẩu hoặc họ tên!");
            return;
        }
        try {
            ValidationUtil.checkMax(p, 100, "Mật khẩu");
            ValidationUtil.checkMax(name, 100, "Họ tên");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }
        try {
            accountDAO.update(new Account(txtUser.getText(), p, name, cboRole.getSelectedItem().toString()));
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            lamMoi();
            loadData();
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Cập nhật thất bại", ex);
        }
    }

    private void xoa() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Chọn tài khoản cần xóa!");
            return;
        }
        String u = model.getValueAt(r, 0).toString();
        if (u.equals(currentAccount.getTenDangNhap())) {
            JOptionPane.showMessageDialog(this, "Không thể xóa tài khoản đang đăng nhập!");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Xác nhận xóa tài khoản " + u + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            accountDAO.delete(u);
            JOptionPane.showMessageDialog(this, "Đã xóa tài khoản!");
            lamMoi();
            loadData();
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Không thể xóa tài khoản", ex);
        }
    }

    private void lamMoi() {
        txtUser.setText("");
        txtUser.setEditable(true);
        txtPass.setText("");
        txtHoTen.setText("");
        cboRole.setSelectedIndex(0);
        table.clearSelection();
    }
}
