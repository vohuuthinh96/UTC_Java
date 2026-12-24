package com.minisupermarket.view;

import com.minisupermarket.dao.AccountDAO;
import com.minisupermarket.dao.EmployeeDAO;
import com.minisupermarket.model.Account;
import com.minisupermarket.model.Employee;
import com.minisupermarket.util.FormatUtil;
import com.minisupermarket.util.SessionManager;
import com.minisupermarket.util.UIHelper;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Man hinh Quan ly Nhan vien & Tai khoan phan quyen (chi danh cho ADMIN).
 */
public class EmployeeAccountPanel extends JPanel {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    // --- Tab Nhan vien ---
    private final JTextField txtMaNv = new JTextField(12);
    private final JTextField txtHoTen = new JTextField(18);
    private final JComboBox<String> cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
    private final JTextField txtNgaySinh = new JTextField(12);
    private final JTextField txtSdt = new JTextField(13);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtDiaChi = new JTextField(18);
    private final JTextField txtChucVu = new JTextField("Nhân viên thu ngân", 16);
    private final JTextField txtLuong = new JTextField("8000000", 12);
    private final JCheckBox chkDangLam = new JCheckBox("Đang làm việc", true);
    private final JTextField txtSearchNv = new JTextField(22);

    private final DefaultTableModel empModel;
    private final JTable tblEmployees;

    // --- Tab Tai khoan ---
    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JComboBox<String> cboRole = new JComboBox<>(new String[]{Account.ROLE_CASHIER, Account.ROLE_ADMIN});
    private final JComboBox<Employee> cboNhanVien = new JComboBox<>();
    private final JCheckBox chkAccActive = new JCheckBox("Hoạt động", true);

    private final DefaultTableModel accModel;
    private final JTable tblAccounts;
    private Integer selectedAccountId = null;

    public EmployeeAccountPanel() {
        setLayout(new BorderLayout());
        setBackground(UIHelper.SURFACE_BG);

        empModel = new DefaultTableModel(
                new String[]{"Mã NV", "Họ và tên", "Giới tính", "Ngày sinh", "SĐT", "Email", "Địa chỉ", "Chức vụ", "Lương cơ bản", "Trạng thái"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblEmployees = new JTable(empModel);

        accModel = new DefaultTableModel(
                new String[]{"Mã TK", "Tên đăng nhập", "Vai trò", "Mã NV", "Họ tên nhân viên", "Trạng thái"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblAccounts = new JTable(accModel);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Quản lý Nhân viên", buildEmployeeTab());
        tabs.addTab("Quản lý Tài khoản & Phân quyền", buildAccountTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildEmployeeTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIHelper.SURFACE_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formCard = UIHelper.createTitledCard("Thông tin nhân viên");
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        addField(grid, g, 0, 0, "Mã NV (*):", txtMaNv);
        addField(grid, g, 2, 0, "Họ tên (*):", txtHoTen);
        addField(grid, g, 4, 0, "Giới tính:", cboGioiTinh);

        addField(grid, g, 0, 1, "Ngày sinh (yyyy-MM-dd):", txtNgaySinh);
        addField(grid, g, 2, 1, "SĐT (*):", txtSdt);
        addField(grid, g, 4, 1, "Email:", txtEmail);

        addField(grid, g, 0, 2, "Địa chỉ:", txtDiaChi);
        addField(grid, g, 2, 2, "Chức vụ (*):", txtChucVu);
        addField(grid, g, 4, 2, "Lương cơ bản (*):", txtLuong);

        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        chkDangLam.setOpaque(false);
        grid.add(chkDangLam, g);
        g.gridwidth = 1;

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnBar.setOpaque(false);
        JButton btnAdd = UIHelper.createButton("Thêm", UIHelper.SUCCESS, "+");
        JButton btnUpdate = UIHelper.createButton("Cập nhật", UIHelper.PRIMARY, "✎");
        JButton btnDelete = UIHelper.createButton("Xóa", UIHelper.DANGER, "✕");
        JButton btnReset = UIHelper.createSecondaryButton("Làm mới form");

        btnAdd.addActionListener(e -> onAddEmployee());
        btnUpdate.addActionListener(e -> onUpdateEmployee());
        btnDelete.addActionListener(e -> onDeleteEmployee());
        btnReset.addActionListener(e -> clearEmployeeForm());

        btnBar.add(btnAdd);
        btnBar.add(btnUpdate);
        btnBar.add(btnDelete);
        btnBar.add(btnReset);

        formCard.add(grid, BorderLayout.CENTER);
        formCard.add(btnBar, BorderLayout.SOUTH);
        panel.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = UIHelper.createTitledCard(null);
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Tìm nhân viên (Mã / Tên / SĐT / Chức vụ):"));
        searchBar.add(txtSearchNv);
        JButton btnSearch = UIHelper.createButton("Tìm kiếm", UIHelper.PRIMARY, "⌕");
        JButton btnAll = UIHelper.createSecondaryButton("Tất cả");
        btnSearch.addActionListener(e -> loadEmployees(txtSearchNv.getText()));
        btnAll.addActionListener(e -> { txtSearchNv.setText(""); loadEmployees(""); });
        txtSearchNv.addActionListener(e -> loadEmployees(txtSearchNv.getText()));
        searchBar.add(btnSearch);
        searchBar.add(btnAll);
        tableCard.add(searchBar, BorderLayout.NORTH);

        UIHelper.styleTable(tblEmployees);
        FormatUtil.alignCenter(tblEmployees, 0, 2, 3, 4, 9);
        FormatUtil.alignRight(tblEmployees, 8);

        tblEmployees.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblEmployees.getSelectedRow() >= 0) {
                int r = tblEmployees.getSelectedRow();
                txtMaNv.setText(strVal(empModel, r, 0));
                txtMaNv.setEditable(false);
                txtHoTen.setText(strVal(empModel, r, 1));
                cboGioiTinh.setSelectedItem(strVal(empModel, r, 2));
                txtNgaySinh.setText(strVal(empModel, r, 3));
                txtSdt.setText(strVal(empModel, r, 4));
                txtEmail.setText(strVal(empModel, r, 5));
                txtDiaChi.setText(strVal(empModel, r, 6));
                txtChucVu.setText(strVal(empModel, r, 7));
                txtLuong.setText(strVal(empModel, r, 8).replace(",", ""));
                chkDangLam.setSelected("Đang làm".equals(strVal(empModel, r, 9)));
            }
        });

        tableCard.add(new JScrollPane(tblEmployees), BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAccountTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIHelper.SURFACE_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formCard = UIHelper.createTitledCard("Quản lý tài khoản đăng nhập & phân quyền");
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        addField(grid, g, 0, 0, "Tên đăng nhập (*):", txtUsername);
        addField(grid, g, 2, 0, "Mật khẩu (* khi tạo):", txtPassword);
        addField(grid, g, 4, 0, "Vai trò:", cboRole);

        addField(grid, g, 0, 1, "Nhân viên (*):", cboNhanVien);
        g.gridx = 2; g.gridy = 1; g.gridwidth = 2;
        chkAccActive.setOpaque(false);
        grid.add(chkAccActive, g);
        g.gridwidth = 1;

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnBar.setOpaque(false);
        JButton btnCreate = UIHelper.createButton("Tạo tài khoản", UIHelper.SUCCESS, "+");
        JButton btnUpdate = UIHelper.createButton("Cập nhật quyền/trạng thái", UIHelper.PRIMARY, "✎");
        JButton btnResetPw = UIHelper.createButton("Đặt lại MK (123456)", UIHelper.WARNING, "K");
        JButton btnDelete = UIHelper.createButton("Xóa", UIHelper.DANGER, "✕");
        JButton btnClear = UIHelper.createSecondaryButton("Làm mới");

        btnCreate.addActionListener(e -> onCreateAccount());
        btnUpdate.addActionListener(e -> onUpdateAccount());
        btnResetPw.addActionListener(e -> onResetPassword());
        btnDelete.addActionListener(e -> onDeleteAccount());
        btnClear.addActionListener(e -> clearAccountForm());

        btnBar.add(btnCreate);
        btnBar.add(btnUpdate);
        btnBar.add(btnResetPw);
        btnBar.add(btnDelete);
        btnBar.add(btnClear);

        formCard.add(grid, BorderLayout.CENTER);
        formCard.add(btnBar, BorderLayout.SOUTH);
        panel.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = UIHelper.createTitledCard("Danh sách tài khoản hệ thống");
        UIHelper.styleTable(tblAccounts);
        FormatUtil.alignCenter(tblAccounts, 0, 2, 3, 5);

        tblAccounts.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblAccounts.getSelectedRow() >= 0) {
                int r = tblAccounts.getSelectedRow();
                selectedAccountId = Integer.parseInt(strVal(accModel, r, 0));
                txtUsername.setText(strVal(accModel, r, 1));
                txtUsername.setEditable(false);
                txtPassword.setText("");
                cboRole.setSelectedItem(strVal(accModel, r, 2));
                String maNv = strVal(accModel, r, 3);
                for (int i = 0; i < cboNhanVien.getItemCount(); i++) {
                    if (cboNhanVien.getItemAt(i).getMaNv().equals(maNv)) {
                        cboNhanVien.setSelectedIndex(i);
                        break;
                    }
                }
                cboNhanVien.setEnabled(false);
                chkAccActive.setSelected("Hoạt động".equals(strVal(accModel, r, 5)));
            }
        });

        tableCard.add(new JScrollPane(tblAccounts), BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints g, int x, int y, String label, JComponent field) {
        g.gridx = x;
        g.gridy = y;
        g.weightx = 0;
        panel.add(new JLabel(label), g);
        g.gridx = x + 1;
        g.weightx = 1;
        panel.add(field, g);
    }

    private String strVal(DefaultTableModel model, int r, int c) {
        Object v = model.getValueAt(r, c);
        return v == null ? "" : v.toString();
    }

    public void refreshData() {
        loadEmployees(txtSearchNv.getText());
        loadAccounts();
    }

    private void loadEmployees(String keyword) {
        try {
            List<Employee> list = employeeDAO.search(keyword);
            empModel.setRowCount(0);
            for (Employee e : list) {
                empModel.addRow(new Object[]{
                        e.getMaNv(), e.getHoTen(), e.getGioiTinh(),
                        FormatUtil.formatIsoDate(e.getNgaySinh()),
                        e.getSoDienThoai(), e.getEmail(), e.getDiaChi(),
                        e.getChucVu(), FormatUtil.formatNumber(e.getLuongCoBan()),
                        e.isTrangThai() ? "Đang làm" : "Đã nghỉ"
                });
            }

            List<Employee> all = employeeDAO.findAll();
            cboNhanVien.removeAllItems();
            for (Employee e : all) {
                cboNhanVien.addItem(e);
            }
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải danh sách nhân viên", ex);
        }
    }

    private Employee buildEmployeeFromForm() {
        String ma = txtMaNv.getText().trim().toUpperCase();
        String ten = txtHoTen.getText().trim();
        String sdt = txtSdt.getText().trim();
        String email = txtEmail.getText().trim();
        String chucVu = txtChucVu.getText().trim();

        if (!ValidationUtil.isValidCode(ma)) {
            throw new IllegalArgumentException("Mã nhân viên phải từ 2-20 ký tự (VD: NV005).");
        }
        if (ValidationUtil.isBlank(ten)) {
            throw new IllegalArgumentException("Họ tên nhân viên không được để trống.");
        }
        if (!ValidationUtil.isValidPhone(sdt)) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Email không đúng định dạng.");
        }
        if (ValidationUtil.isBlank(chucVu)) {
            throw new IllegalArgumentException("Chức vụ không được để trống.");
        }
        LocalDate ns = ValidationUtil.parseOptionalDate(txtNgaySinh.getText(), "Ngày sinh");
        BigDecimal luong = ValidationUtil.parsePositiveDecimal(txtLuong.getText(), "Lương cơ bản");

        Employee e = new Employee();
        e.setMaNv(ma);
        e.setHoTen(ten);
        e.setGioiTinh(String.valueOf(cboGioiTinh.getSelectedItem()));
        e.setNgaySinh(ns);
        e.setSoDienThoai(sdt);
        e.setEmail(email);
        e.setDiaChi(txtDiaChi.getText().trim());
        e.setChucVu(chucVu);
        e.setLuongCoBan(luong);
        e.setTrangThai(chkDangLam.isSelected());
        return e;
    }

    private void onAddEmployee() {
        try {
            Employee e = buildEmployeeFromForm();
            if (employeeDAO.existsById(e.getMaNv())) {
                UIHelper.showWarning(this, "Mã nhân viên " + e.getMaNv() + " đã tồn tại.");
                return;
            }
            employeeDAO.insert(e);
            UIHelper.showInfo(this, "Thêm nhân viên thành công!");
            clearEmployeeForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Thêm nhân viên thất bại", ex);
        }
    }

    private void onUpdateEmployee() {
        if (txtMaNv.isEditable()) {
            UIHelper.showWarning(this, "Vui lòng chọn một nhân viên để cập nhật.");
            return;
        }
        try {
            Employee e = buildEmployeeFromForm();
            employeeDAO.update(e);
            UIHelper.showInfo(this, "Cập nhật nhân viên thành công!");
            clearEmployeeForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Cập nhật nhân viên thất bại", ex);
        }
    }

    private void onDeleteEmployee() {
        int r = tblEmployees.getSelectedRow();
        if (r < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn nhân viên cần xóa.");
            return;
        }
        String ma = strVal(empModel, r, 0);
        String ten = strVal(empModel, r, 1);
        if (!UIHelper.confirmDelete(this, "nhân viên \"" + ten + "\" (" + ma + ")")) {
            return;
        }
        try {
            employeeDAO.delete(ma);
            UIHelper.showInfo(this, "Đã xóa nhân viên.");
            clearEmployeeForm();
            refreshData();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể xóa nhân viên", ex);
        }
    }

    private void clearEmployeeForm() {
        txtMaNv.setText("");
        txtMaNv.setEditable(true);
        txtHoTen.setText("");
        cboGioiTinh.setSelectedIndex(0);
        txtNgaySinh.setText("");
        txtSdt.setText("");
        txtEmail.setText("");
        txtDiaChi.setText("");
        txtChucVu.setText("Nhân viên thu ngân");
        txtLuong.setText("8000000");
        chkDangLam.setSelected(true);
        tblEmployees.clearSelection();
    }

    // --- Account handlers ---
    private void loadAccounts() {
        try {
            List<Account> list = accountDAO.findAll();
            accModel.setRowCount(0);
            for (Account a : list) {
                accModel.addRow(new Object[]{
                        a.getMaTk(), a.getTenDangNhap(), a.getVaiTro(),
                        a.getMaNv(), a.getHoTenNv(),
                        a.isTrangThai() ? "Hoạt động" : "Đã khóa"
                });
            }
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải danh sách tài khoản", ex);
        }
    }

    private void onCreateAccount() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        Employee emp = (Employee) cboNhanVien.getSelectedItem();

        if (!ValidationUtil.isValidUsername(user)) {
            UIHelper.showWarning(this, "Tên đăng nhập phải từ 3-50 ký tự (chữ, số, _, ., -).");
            return;
        }
        if (pass.length() < 6) {
            UIHelper.showWarning(this, "Mật khẩu phải có ít nhất 6 ký tự.");
            return;
        }
        if (emp == null) {
            UIHelper.showWarning(this, "Vui lòng chọn nhân viên.");
            return;
        }
        try {
            if (accountDAO.existsByUsername(user)) {
                UIHelper.showWarning(this, "Tên đăng nhập \"" + user + "\" đã tồn tại.");
                return;
            }
            if (accountDAO.existsByEmployee(emp.getMaNv())) {
                UIHelper.showWarning(this, "Nhân viên " + emp.getHoTen() + " đã có tài khoản.");
                return;
            }
            Account acc = new Account();
            acc.setTenDangNhap(user);
            acc.setVaiTro(String.valueOf(cboRole.getSelectedItem()));
            acc.setMaNv(emp.getMaNv());
            acc.setTrangThai(chkAccActive.isSelected());
            accountDAO.insert(acc, pass);
            UIHelper.showInfo(this, "Tạo tài khoản thành công!");
            clearAccountForm();
            loadAccounts();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tạo tài khoản", ex);
        }
    }

    private void onUpdateAccount() {
        if (selectedAccountId == null) {
            UIHelper.showWarning(this, "Vui lòng chọn một tài khoản trong bảng để cập nhật.");
            return;
        }
        Account me = SessionManager.getCurrentAccount();
        if (me != null && me.getMaTk() == selectedAccountId && !chkAccActive.isSelected()) {
            UIHelper.showWarning(this, "Không thể tự khóa tài khoản đang đăng nhập.");
            return;
        }
        try {
            accountDAO.updateRoleAndStatus(selectedAccountId, String.valueOf(cboRole.getSelectedItem()), chkAccActive.isSelected());
            UIHelper.showInfo(this, "Cập nhật tài khoản thành công!");
            clearAccountForm();
            loadAccounts();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Cập nhật tài khoản thất bại", ex);
        }
    }

    private void onResetPassword() {
        if (selectedAccountId == null) {
            UIHelper.showWarning(this, "Vui lòng chọn tài khoản cần đặt lại mật khẩu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Đặt lại mật khẩu tài khoản \"" + txtUsername.getText() + "\" về mặc định 123456?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            accountDAO.resetPassword(selectedAccountId, "123456");
            UIHelper.showInfo(this, "Đã đặt lại mật khẩu về 123456.");
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Đặt lại mật khẩu thất bại", ex);
        }
    }

    private void onDeleteAccount() {
        if (selectedAccountId == null) {
            UIHelper.showWarning(this, "Vui lòng chọn tài khoản cần xóa.");
            return;
        }
        Account me = SessionManager.getCurrentAccount();
        if (me != null && me.getMaTk() == selectedAccountId) {
            UIHelper.showWarning(this, "Không thể xóa tài khoản đang đăng nhập.");
            return;
        }
        if (!UIHelper.confirmDelete(this, "tài khoản \"" + txtUsername.getText() + "\"")) {
            return;
        }
        try {
            accountDAO.delete(selectedAccountId);
            UIHelper.showInfo(this, "Đã xóa tài khoản.");
            clearAccountForm();
            loadAccounts();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể xóa tài khoản", ex);
        }
    }

    private void clearAccountForm() {
        selectedAccountId = null;
        txtUsername.setText("");
        txtUsername.setEditable(true);
        txtPassword.setText("");
        cboRole.setSelectedIndex(0);
        cboNhanVien.setEnabled(true);
        chkAccActive.setSelected(true);
        tblAccounts.clearSelection();
    }
}
