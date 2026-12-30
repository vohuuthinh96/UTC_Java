package com.minisupermarket.view;

import com.minisupermarket.dao.CustomerDAO;
import com.minisupermarket.model.Customer;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Tab Quan ly Khach hang.
 */
public class CustomerPanel extends JPanel {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final JTextField txtMa = new JTextField(10);
    private final JTextField txtTen = new JTextField(16);
    private final JTextField txtSdt = new JTextField(12);
    private final JTextField txtDiaChi = new JTextField(18);
    private final JTextField txtTim = new JTextField(18);
    private final DefaultTableModel model;
    private final JTable table;

    public CustomerPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));
        form.add(new JLabel("Mã KH (*):"));
        form.add(txtMa);
        form.add(new JLabel("Họ và tên (*):"));
        form.add(txtTen);
        form.add(new JLabel("Số điện thoại (*):"));
        form.add(txtSdt);
        form.add(new JLabel("Địa chỉ:"));
        form.add(txtDiaChi);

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

        model = new DefaultTableModel(new String[]{"Mã KH", "Họ và tên", "Số điện thoại", "Địa chỉ"}, 0) {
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
                txtSdt.setText(model.getValueAt(r, 2).toString());
                Object dc = model.getValueAt(r, 3);
                txtDiaChi.setText(dc == null ? "" : dc.toString());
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
            List<Customer> list = customerDAO.search(tuKhoa);
            model.setRowCount(0);
            for (Customer c : list) {
                model.addRow(new Object[]{c.getMaKh(), c.getHoTen(), c.getSoDienThoai(), c.getDiaChi()});
            }
            if (thongBaoKhiKhongTimThay && list.isEmpty() && !ValidationUtil.isEmpty(tuKhoa)) {
                ValidationUtil.showNotFound(this, "Không tìm thấy dữ liệu phù hợp với từ khóa đã nhập.");
            }
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Lỗi tải khách hàng", ex);
        }
    }

    private Customer layTuForm() {
        String ma = txtMa.getText().trim().toUpperCase();
        String ten = txtTen.getText().trim();
        String sdt = txtSdt.getText().trim();
        if (ValidationUtil.isEmpty(ma) || ValidationUtil.isEmpty(ten) || ValidationUtil.isEmpty(sdt)) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Mã KH, Họ tên và Số điện thoại!");
        }
        if (!ValidationUtil.isValidPhone(sdt)) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (bắt đầu bằng 0, 9-11 chữ số)!");
        }
        ValidationUtil.checkMax(ma, 20, "Mã KH");
        ValidationUtil.checkMax(ten, 100, "Họ tên");
        ValidationUtil.checkMax(txtDiaChi.getText(), 200, "Địa chỉ");
        return new Customer(ma, ten, sdt, txtDiaChi.getText());
    }

    private void them() {
        try {
            Customer c = layTuForm();
            if (customerDAO.exists(c.getMaKh())) {
                JOptionPane.showMessageDialog(this, "Mã khách hàng đã tồn tại!");
                return;
            }
            customerDAO.insert(c);
            JOptionPane.showMessageDialog(this, "Thêm khách hàng thành công!");
            lamMoi();
            loadData();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Thêm khách hàng thất bại", ex);
        }
    }

    private void sua() {
        if (txtMa.isEditable()) {
            JOptionPane.showMessageDialog(this, "Chọn khách hàng trong bảng để sửa!");
            return;
        }
        try {
            Customer c = layTuForm();
            customerDAO.update(c);
            JOptionPane.showMessageDialog(this, "Cập nhật khách hàng thành công!");
            lamMoi();
            loadData();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Cập nhật thất bại", ex);
        }
    }

    private void xoa() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Chọn khách hàng cần xóa!");
            return;
        }
        String ma = model.getValueAt(r, 0).toString();
        if (JOptionPane.showConfirmDialog(this, "Xác nhận xóa khách hàng " + ma + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            customerDAO.delete(ma);
            JOptionPane.showMessageDialog(this, "Đã xóa khách hàng!");
            lamMoi();
            loadData();
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Không thể xóa khách hàng", ex);
        }
    }

    private void lamMoi() {
        txtMa.setText("");
        txtMa.setEditable(true);
        txtTen.setText("");
        txtSdt.setText("");
        txtDiaChi.setText("");
        table.clearSelection();
    }
}
