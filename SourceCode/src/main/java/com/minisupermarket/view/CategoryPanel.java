package com.minisupermarket.view;

import com.minisupermarket.dao.CategoryDAO;
import com.minisupermarket.model.Category;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Tab Quan ly Danh muc san pham.
 */
public class CategoryPanel extends JPanel {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final JTextField txtMa = new JTextField(12);
    private final JTextField txtTen = new JTextField(18);
    private final JTextField txtMoTa = new JTextField(22);
    private final JTextField txtTim = new JTextField(18);
    private final DefaultTableModel model;
    private final JTable table;

    public CategoryPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin danh mục"));
        form.add(new JLabel("Mã DM (*):"));
        form.add(txtMa);
        form.add(new JLabel("Tên danh mục (*):"));
        form.add(txtTen);
        form.add(new JLabel("Mô tả:"));
        form.add(txtMoTa);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");
        JButton btnTim = new JButton("Tìm kiếm");

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> lamMoi());
        btnTim.addActionListener(e -> timKiem());

        buttons.add(btnThem);
        buttons.add(btnSua);
        buttons.add(btnXoa);
        buttons.add(btnLamMoi);
        buttons.add(new JLabel("   Tìm:"));
        buttons.add(txtTim);
        buttons.add(btnTim);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Mã danh mục", "Tên danh mục", "Mô tả"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                txtMa.setText(model.getValueAt(r, 0).toString());
                txtMa.setEditable(false);
                txtTen.setText(model.getValueAt(r, 1).toString());
                Object mt = model.getValueAt(r, 2);
                txtMoTa.setText(mt == null ? "" : mt.toString());
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadData() {
        napBang(false);
    }

    private void timKiem() {
        napBang(true);
    }

    private void napBang(boolean thongBaoKhiKhongTimThay) {
        try {
            String tuKhoa = txtTim.getText();
            List<Category> list = categoryDAO.search(tuKhoa);
            model.setRowCount(0);
            for (Category c : list) {
                model.addRow(new Object[]{c.getMaDm(), c.getTenDm(), c.getMoTa()});
            }
            if (thongBaoKhiKhongTimThay && list.isEmpty() && !ValidationUtil.isEmpty(tuKhoa)) {
                ValidationUtil.showNotFound(this, "Không tìm thấy dữ liệu phù hợp với từ khóa đã nhập.");
            }
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Lỗi tải danh mục", ex);
        }
    }

    private void them() {
        String ma = txtMa.getText().trim().toUpperCase();
        String ten = txtTen.getText().trim();
        if (ValidationUtil.isEmpty(ma) || ValidationUtil.isEmpty(ten)) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã và Tên danh mục!");
            return;
        }
        try {
            ValidationUtil.checkMax(ma, 20, "Mã danh mục");
            ValidationUtil.checkMax(ten, 100, "Tên danh mục");
            ValidationUtil.checkMax(txtMoTa.getText(), 200, "Mô tả");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }
        try {
            if (categoryDAO.exists(ma)) {
                JOptionPane.showMessageDialog(this, "Mã danh mục đã tồn tại!");
                return;
            }
            categoryDAO.insert(new Category(ma, ten, txtMoTa.getText()));
            JOptionPane.showMessageDialog(this, "Thêm danh mục thành công!");
            lamMoi();
            loadData();
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Thêm danh mục thất bại", ex);
        }
    }

    private void sua() {
        if (txtMa.isEditable()) {
            JOptionPane.showMessageDialog(this, "Chọn một danh mục trong bảng để sửa!");
            return;
        }
        if (ValidationUtil.isEmpty(txtTen.getText())) {
            JOptionPane.showMessageDialog(this, "Tên danh mục không được để trống!");
            return;
        }
        try {
            ValidationUtil.checkMax(txtTen.getText(), 100, "Tên danh mục");
            ValidationUtil.checkMax(txtMoTa.getText(), 200, "Mô tả");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }
        try {
            categoryDAO.update(new Category(txtMa.getText(), txtTen.getText(), txtMoTa.getText()));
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
            JOptionPane.showMessageDialog(this, "Chọn danh mục cần xóa!");
            return;
        }
        String ma = model.getValueAt(r, 0).toString();
        if (JOptionPane.showConfirmDialog(this, "Xác nhận xóa danh mục " + ma + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            categoryDAO.delete(ma);
            JOptionPane.showMessageDialog(this, "Đã xóa danh mục!");
            lamMoi();
            loadData();
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Không thể xóa danh mục", ex);
        }
    }

    private void lamMoi() {
        txtMa.setText("");
        txtMa.setEditable(true);
        txtTen.setText("");
        txtMoTa.setText("");
        table.clearSelection();
    }
}
