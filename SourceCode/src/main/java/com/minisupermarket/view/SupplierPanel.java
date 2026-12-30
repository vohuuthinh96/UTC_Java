package com.minisupermarket.view;

import com.minisupermarket.dao.SupplierDAO;
import com.minisupermarket.model.Supplier;
import com.minisupermarket.util.FormatUtil;
import com.minisupermarket.util.SessionManager;
import com.minisupermarket.util.UIHelper;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Man hinh Quan ly Nha cung cap (Them, Sua, Xoa, Tim kiem, Lam moi).
 * ADMIN duoc them/sua/xoa; THU_NGAN chi xem va tim kiem.
 */
public class SupplierPanel extends JPanel {

    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final boolean canManageCatalog = SessionManager.isAdmin();

    private final JTextField txtMaNcc = new JTextField(15);
    private final JTextField txtTenNcc = new JTextField(22);
    private final JTextField txtSdt = new JTextField(15);
    private final JTextField txtEmail = new JTextField(20);
    private final JTextField txtDiaChi = new JTextField(22);
    private final JTextField txtGhiChu = new JTextField(22);
    private final JTextField txtSearch = new JTextField(24);

    private final DefaultTableModel tableModel;
    private final JTable table;

    public SupplierPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIHelper.SURFACE_BG);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // Form nhap lieu
        JPanel formCard = UIHelper.createTitledCard("Thông tin nhà cung cấp");
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        addField(formGrid, g, 0, 0, "Mã NCC (*):", txtMaNcc);
        addField(formGrid, g, 2, 0, "Tên nhà cung cấp (*):", txtTenNcc);
        addField(formGrid, g, 4, 0, "Số điện thoại (*):", txtSdt);

        addField(formGrid, g, 0, 1, "Email:", txtEmail);
        addField(formGrid, g, 2, 1, "Địa chỉ:", txtDiaChi);
        addField(formGrid, g, 4, 1, "Ghi chú:", txtGhiChu);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnBar.setOpaque(false);
        JButton btnReset = UIHelper.createSecondaryButton("Làm mới form");
        btnReset.addActionListener(e -> clearForm());

        if (canManageCatalog) {
            JButton btnAdd = UIHelper.createButton("Thêm", UIHelper.SUCCESS, "+");
            JButton btnUpdate = UIHelper.createButton("Cập nhật", UIHelper.PRIMARY, "✎");
            JButton btnDelete = UIHelper.createButton("Xóa", UIHelper.DANGER, "✕");
            btnAdd.addActionListener(e -> onAdd());
            btnUpdate.addActionListener(e -> onUpdate());
            btnDelete.addActionListener(e -> onDelete());
            btnBar.add(btnAdd);
            btnBar.add(btnUpdate);
            btnBar.add(btnDelete);
        }
        btnBar.add(btnReset);

        if (!canManageCatalog) {
            applyReadOnly();
        }

        formCard.add(formGrid, BorderLayout.CENTER);
        formCard.add(btnBar, BorderLayout.SOUTH);
        add(formCard, BorderLayout.NORTH);

        // Bang du lieu + Tim kiem
        JPanel tableCard = UIHelper.createTitledCard(null);
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Tìm kiếm (Mã / Tên / SĐT):"));
        searchBar.add(txtSearch);
        JButton btnSearch = UIHelper.createButton("Tìm kiếm", UIHelper.PRIMARY, "⌕");
        JButton btnShowAll = UIHelper.createSecondaryButton("Tất cả");
        btnSearch.addActionListener(e -> loadTable(txtSearch.getText()));
        btnShowAll.addActionListener(e -> { txtSearch.setText(""); loadTable(""); });
        txtSearch.addActionListener(e -> loadTable(txtSearch.getText()));
        searchBar.add(btnSearch);
        searchBar.add(btnShowAll);
        tableCard.add(searchBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Mã NCC", "Tên nhà cung cấp", "Số điện thoại", "Email", "Địa chỉ", "Ghi chú"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIHelper.styleTable(table);
        FormatUtil.alignCenter(table, 0, 2);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                txtMaNcc.setText(strVal(r, 0));
                txtMaNcc.setEditable(false);
                txtTenNcc.setText(strVal(r, 1));
                txtSdt.setText(strVal(r, 2));
                txtEmail.setText(strVal(r, 3));
                txtDiaChi.setText(strVal(r, 4));
                txtGhiChu.setText(strVal(r, 5));
            }
        });

        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
    }

    private boolean ensureCanManageCatalog() {
        if (canManageCatalog) {
            return true;
        }
        UIHelper.showWarning(this, "Thu ngân chỉ được xem nhà cung cấp, không được thêm, sửa hoặc xóa.");
        return false;
    }

    private void applyReadOnly() {
        txtMaNcc.setEditable(false);
        txtTenNcc.setEditable(false);
        txtSdt.setEditable(false);
        txtEmail.setEditable(false);
        txtDiaChi.setEditable(false);
        txtGhiChu.setEditable(false);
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

    private String strVal(int row, int col) {
        Object v = tableModel.getValueAt(row, col);
        return v == null ? "" : v.toString();
    }

    public void refreshData() {
        loadTable(txtSearch.getText());
    }

    private void loadTable(String keyword) {
        try {
            List<Supplier> list = supplierDAO.search(keyword);
            tableModel.setRowCount(0);
            for (Supplier s : list) {
                tableModel.addRow(new Object[]{
                        s.getMaNcc(), s.getTenNcc(), s.getSoDienThoai(),
                        s.getEmail(), s.getDiaChi(), s.getGhiChu()
                });
            }
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải danh sách nhà cung cấp", ex);
        }
    }

    private Supplier buildFromForm() {
        String ma = txtMaNcc.getText().trim().toUpperCase();
        String ten = txtTenNcc.getText().trim();
        String sdt = txtSdt.getText().trim();
        String email = txtEmail.getText().trim();

        if (!ValidationUtil.isValidCode(ma)) {
            throw new IllegalArgumentException("Mã NCC phải từ 2-20 ký tự (chữ, số, gạch ngang/dưới).");
        }
        if (ValidationUtil.isBlank(ten) || !ValidationUtil.isValidLength(ten, 2, 150)) {
            throw new IllegalArgumentException("Tên nhà cung cấp không được để trống (2-150 ký tự).");
        }
        if (!ValidationUtil.isValidPhone(sdt)) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (bắt đầu bằng 0, 9-11 chữ số).");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Địa chỉ Email không đúng định dạng.");
        }
        return new Supplier(ma, ten, sdt, email, txtDiaChi.getText().trim(), txtGhiChu.getText().trim());
    }

    private void onAdd() {
        if (!ensureCanManageCatalog()) {
            return;
        }
        try {
            Supplier s = buildFromForm();
            if (supplierDAO.existsById(s.getMaNcc())) {
                UIHelper.showWarning(this, "Mã nhà cung cấp " + s.getMaNcc() + " đã tồn tại.");
                return;
            }
            supplierDAO.insert(s);
            UIHelper.showInfo(this, "Thêm nhà cung cấp thành công!");
            clearForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Thêm nhà cung cấp thất bại", ex);
        }
    }

    private void onUpdate() {
        if (!ensureCanManageCatalog()) {
            return;
        }
        if (txtMaNcc.isEditable()) {
            UIHelper.showWarning(this, "Vui lòng chọn một nhà cung cấp trong bảng để cập nhật.");
            return;
        }
        try {
            Supplier s = buildFromForm();
            supplierDAO.update(s);
            UIHelper.showInfo(this, "Cập nhật nhà cung cấp thành công!");
            clearForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Cập nhật nhà cung cấp thất bại", ex);
        }
    }

    private void onDelete() {
        if (!ensureCanManageCatalog()) {
            return;
        }
        int row = table.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn nhà cung cấp cần xóa.");
            return;
        }
        String ma = strVal(row, 0);
        String ten = strVal(row, 1);
        if (!UIHelper.confirmDelete(this, "nhà cung cấp \"" + ten + "\" (" + ma + ")")) {
            return;
        }
        try {
            supplierDAO.delete(ma);
            UIHelper.showInfo(this, "Đã xóa nhà cung cấp.");
            clearForm();
            refreshData();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể xóa nhà cung cấp", ex);
        }
    }

    private void clearForm() {
        txtMaNcc.setText("");
        txtMaNcc.setEditable(canManageCatalog);
        txtTenNcc.setText("");
        txtSdt.setText("");
        txtEmail.setText("");
        txtDiaChi.setText("");
        txtGhiChu.setText("");
        table.clearSelection();
        if (!canManageCatalog) {
            applyReadOnly();
        }
    }
}
