package com.minisupermarket.view;

import com.minisupermarket.dao.CustomerDAO;
import com.minisupermarket.model.Customer;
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
 * Man hinh Quan ly Khach hang thanh vien & Diem tich luy.
 * ADMIN duoc xoa khach hang va sua diem; THU_NGAN duoc them/sua thong tin lien he.
 */
public class CustomerPanel extends JPanel {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final boolean canManagePointsAndDelete = SessionManager.isAdmin();

    private final JTextField txtMaKh = new JTextField(14);
    private final JTextField txtHoTen = new JTextField(20);
    private final JTextField txtSdt = new JTextField(14);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtDiaChi = new JTextField(20);
    private final JTextField txtDiem = new JTextField("0", 10);
    private final JTextField txtSearch = new JTextField(24);

    private final DefaultTableModel tableModel;
    private final JTable table;

    public CustomerPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIHelper.SURFACE_BG);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formCard = UIHelper.createTitledCard("Thông tin khách hàng thành viên");
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        addField(formGrid, g, 0, 0, "Mã KH (*):", txtMaKh);
        addField(formGrid, g, 2, 0, "Họ tên (*):", txtHoTen);
        addField(formGrid, g, 4, 0, "Số điện thoại (*):", txtSdt);

        addField(formGrid, g, 0, 1, "Email:", txtEmail);
        addField(formGrid, g, 2, 1, "Địa chỉ:", txtDiaChi);
        addField(formGrid, g, 4, 1, "Điểm tích lũy:", txtDiem);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnBar.setOpaque(false);
        JButton btnAdd = UIHelper.createButton("Thêm", UIHelper.SUCCESS, "+");
        JButton btnUpdate = UIHelper.createButton("Cập nhật", UIHelper.PRIMARY, "✎");
        JButton btnReset = UIHelper.createSecondaryButton("Làm mới form");

        btnAdd.addActionListener(e -> onAdd());
        btnUpdate.addActionListener(e -> onUpdate());
        btnReset.addActionListener(e -> clearForm());

        btnBar.add(btnAdd);
        btnBar.add(btnUpdate);
        if (canManagePointsAndDelete) {
            JButton btnDelete = UIHelper.createButton("Xóa", UIHelper.DANGER, "✕");
            btnDelete.addActionListener(e -> onDelete());
            btnBar.add(btnDelete);
        }
        btnBar.add(btnReset);

        if (!canManagePointsAndDelete) {
            txtDiem.setEditable(false);
            txtDiem.setText("0");
        }

        formCard.add(formGrid, BorderLayout.CENTER);
        formCard.add(btnBar, BorderLayout.SOUTH);
        add(formCard, BorderLayout.NORTH);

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
                new String[]{"Mã KH", "Họ và tên", "Số điện thoại", "Email", "Địa chỉ", "Điểm tích lũy", "Hạng", "Ngày tham gia"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIHelper.styleTable(table);
        FormatUtil.alignCenter(table, 0, 2, 5, 6, 7);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                txtMaKh.setText(strVal(r, 0));
                txtMaKh.setEditable(false);
                txtHoTen.setText(strVal(r, 1));
                txtSdt.setText(strVal(r, 2));
                txtEmail.setText(strVal(r, 3));
                txtDiaChi.setText(strVal(r, 4));
                txtDiem.setText(strVal(r, 5));
            }
        });

        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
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

    private String strVal(int r, int c) {
        Object v = tableModel.getValueAt(r, c);
        return v == null ? "" : v.toString();
    }

    public void refreshData() {
        loadTable(txtSearch.getText());
    }

    private void loadTable(String keyword) {
        try {
            List<Customer> list = customerDAO.search(keyword);
            tableModel.setRowCount(0);
            for (Customer c : list) {
                tableModel.addRow(new Object[]{
                        c.getMaKh(), c.getHoTen(), c.getSoDienThoai(),
                        c.getEmail(), c.getDiaChi(), c.getDiemTichLuy(),
                        c.getHangThanhVien(), FormatUtil.formatDisplayDate(c.getNgayThamGia())
                });
            }
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải danh sách khách hàng", ex);
        }
    }

    private Customer buildFromForm() {
        String ma = txtMaKh.getText().trim().toUpperCase();
        String hoTen = txtHoTen.getText().trim();
        String sdt = txtSdt.getText().trim();
        String email = txtEmail.getText().trim();

        if (!ValidationUtil.isValidCode(ma)) {
            throw new IllegalArgumentException("Mã khách hàng phải từ 2-20 ký tự (ví dụ: KH006).");
        }
        if (ValidationUtil.isBlank(hoTen) || !ValidationUtil.isValidLength(hoTen, 2, 100)) {
            throw new IllegalArgumentException("Họ tên khách hàng không được để trống (2-100 ký tự).");
        }
        if (!ValidationUtil.isValidPhone(sdt)) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (bắt đầu bằng 0, 9-11 chữ số).");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Email không đúng định dạng.");
        }
        int diem = canManagePointsAndDelete
                ? ValidationUtil.parseNonNegativeInt(txtDiem.getText(), "Điểm tích lũy")
                : 0;

        Customer c = new Customer();
        c.setMaKh(ma);
        c.setHoTen(hoTen);
        c.setSoDienThoai(sdt);
        c.setEmail(email);
        c.setDiaChi(txtDiaChi.getText().trim());
        c.setDiemTichLuy(diem);
        return c;
    }

    private void onAdd() {
        try {
            Customer c = buildFromForm();
            if (!canManagePointsAndDelete) {
                c.setDiemTichLuy(0);
            }
            if (customerDAO.existsById(c.getMaKh())) {
                UIHelper.showWarning(this, "Mã khách hàng " + c.getMaKh() + " đã tồn tại.");
                return;
            }
            customerDAO.insert(c);
            UIHelper.showInfo(this, "Thêm khách hàng thành công!");
            clearForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Thêm khách hàng thất bại", ex);
        }
    }

    private void onUpdate() {
        if (txtMaKh.isEditable()) {
            UIHelper.showWarning(this, "Vui lòng chọn một khách hàng trong bảng để cập nhật.");
            return;
        }
        try {
            Customer c = buildFromForm();
            if (canManagePointsAndDelete) {
                customerDAO.update(c);
            } else {
                Customer existing = customerDAO.findById(c.getMaKh());
                if (existing == null) {
                    UIHelper.showWarning(this, "Không tìm thấy khách hàng " + c.getMaKh() + ".");
                    return;
                }
                customerDAO.updateContactInfo(c);
            }
            UIHelper.showInfo(this, "Cập nhật khách hàng thành công!");
            clearForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Cập nhật khách hàng thất bại", ex);
        }
    }

    private void onDelete() {
        if (!canManagePointsAndDelete) {
            UIHelper.showWarning(this, "Thu ngân không được xóa khách hàng.");
            return;
        }
        int row = table.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn khách hàng cần xóa.");
            return;
        }
        String ma = strVal(row, 0);
        String ten = strVal(row, 1);
        if (!UIHelper.confirmDelete(this, "khách hàng \"" + ten + "\" (" + ma + ")")) {
            return;
        }
        try {
            customerDAO.delete(ma);
            UIHelper.showInfo(this, "Đã xóa khách hàng.");
            clearForm();
            refreshData();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể xóa khách hàng", ex);
        }
    }

    private void clearForm() {
        txtMaKh.setText("");
        txtMaKh.setEditable(true);
        txtHoTen.setText("");
        txtSdt.setText("");
        txtEmail.setText("");
        txtDiaChi.setText("");
        txtDiem.setText("0");
        txtDiem.setEditable(canManagePointsAndDelete);
        table.clearSelection();
    }
}
