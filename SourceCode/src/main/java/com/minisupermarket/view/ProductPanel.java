package com.minisupermarket.view;

import com.minisupermarket.dao.CategoryDAO;
import com.minisupermarket.dao.ProductDAO;
import com.minisupermarket.model.Category;
import com.minisupermarket.model.Product;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Tab Quan ly San pham (CRUD + Tim kiem don gian).
 */
public class ProductPanel extends JPanel {

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private final JTextField txtMaSp = new JTextField(12);
    private final JTextField txtTenSp = new JTextField(18);
    private final JComboBox<Category> cboDanhMuc = new JComboBox<>();
    private final JTextField txtDonVi = new JTextField(10);
    private final JTextField txtGiaBan = new JTextField(12);
    private final JTextField txtSoLuong = new JTextField(10);

    private final JTextField txtTimKiem = new JTextField(16);
    private final JComboBox<Category> cboLocDm = new JComboBox<>();

    private final DefaultTableModel model;
    private final JTable table;

    public ProductPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Khu vuc nhap lieu
        JPanel formPanel = new JPanel(new GridLayout(2, 6, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin sản phẩm"));
        formPanel.add(new JLabel("Mã SP (*):"));
        formPanel.add(txtMaSp);
        formPanel.add(new JLabel("Tên sản phẩm (*):"));
        formPanel.add(txtTenSp);
        formPanel.add(new JLabel("Danh mục (*):"));
        formPanel.add(cboDanhMuc);

        formPanel.add(new JLabel("Đơn vị tính (*):"));
        formPanel.add(txtDonVi);
        formPanel.add(new JLabel("Giá bán (*):"));
        formPanel.add(txtGiaBan);
        formPanel.add(new JLabel("Số lượng tồn (*):"));
        formPanel.add(txtSoLuong);

        // Thanh nut chuc nang + tim kiem
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");

        btnThem.addActionListener(e -> themSanPham());
        btnSua.addActionListener(e -> suaSanPham());
        btnXoa.addActionListener(e -> xoaSanPham());
        btnLamMoi.addActionListener(e -> lamMoiForm());

        actionPanel.add(btnThem);
        actionPanel.add(btnSua);
        actionPanel.add(btnXoa);
        actionPanel.add(btnLamMoi);
        actionPanel.add(new JSeparator(SwingConstants.VERTICAL));
        actionPanel.add(new JLabel("Tìm kiếm:"));
        actionPanel.add(txtTimKiem);
        actionPanel.add(cboLocDm);
        JButton btnTim = new JButton("Tìm");
        btnTim.addActionListener(e -> timKiemSanPham());
        actionPanel.add(btnTim);

        JPanel top = new JPanel(new BorderLayout(4, 4));
        top.add(formPanel, BorderLayout.CENTER);
        top.add(actionPanel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // Bang du lieu
        model = new DefaultTableModel(new String[]{"Mã SP", "Tên sản phẩm", "Mã DM", "Danh mục", "ĐVT", "Giá bán", "Tồn kho"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                dienFormTuBang(table.getSelectedRow());
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadData() {
        try {
            List<Category> cats = categoryDAO.findAll();
            cboDanhMuc.removeAllItems();
            cboLocDm.removeAllItems();
            cboLocDm.addItem(new Category("ALL", "Tất cả danh mục", ""));
            for (Category c : cats) {
                cboDanhMuc.addItem(c);
                cboLocDm.addItem(c);
            }
            taiBangSanPham();
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Lỗi tải dữ liệu sản phẩm", ex);
        }
    }

    private void taiBangSanPham() {
        napBangSanPham(false);
    }

    private void timKiemSanPham() {
        napBangSanPham(true);
    }

    private void napBangSanPham(boolean thongBaoKhiKhongTimThay) {
        try {
            Category loc = (Category) cboLocDm.getSelectedItem();
            String maDm = (loc == null) ? "ALL" : loc.getMaDm();
            String tuKhoa = txtTimKiem.getText();
            List<Product> list = productDAO.search(tuKhoa, maDm);
            model.setRowCount(0);
            for (Product p : list) {
                model.addRow(new Object[]{
                        p.getMaSp(), p.getTenSp(), p.getMaDm(), p.getTenDm(),
                        p.getDonViTinh(), ValidationUtil.formatMoney(p.getGiaBan()), p.getSoLuongTon()
                });
            }
            boolean coTuKhoa = !ValidationUtil.isEmpty(tuKhoa);
            boolean coLocDm = maDm != null && !"ALL".equals(maDm);
            if (thongBaoKhiKhongTimThay && list.isEmpty() && (coTuKhoa || coLocDm)) {
                ValidationUtil.showNotFound(this, "Không tìm thấy dữ liệu phù hợp với từ khóa đã nhập.");
            }
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Lỗi tìm kiếm sản phẩm", ex);
        }
    }

    private void dienFormTuBang(int r) {
        txtMaSp.setText(model.getValueAt(r, 0).toString());
        txtMaSp.setEditable(false);
        txtTenSp.setText(model.getValueAt(r, 1).toString());
        String maDm = model.getValueAt(r, 2).toString();
        for (int i = 0; i < cboDanhMuc.getItemCount(); i++) {
            if (cboDanhMuc.getItemAt(i).getMaDm().equals(maDm)) {
                cboDanhMuc.setSelectedIndex(i);
                break;
            }
        }
        txtDonVi.setText(model.getValueAt(r, 4).toString());
        String giaStr = model.getValueAt(r, 5).toString().replace(",", "").replace(" đ", "").trim();
        txtGiaBan.setText(giaStr);
        txtSoLuong.setText(model.getValueAt(r, 6).toString());
    }

    private Product layTuForm() {
        String ma = txtMaSp.getText().trim().toUpperCase();
        String ten = txtTenSp.getText().trim();
        String dvt = txtDonVi.getText().trim();
        Category dm = (Category) cboDanhMuc.getSelectedItem();

        if (ValidationUtil.isEmpty(ma) || ValidationUtil.isEmpty(ten) || ValidationUtil.isEmpty(dvt)) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Mã SP, Tên SP và Đơn vị tính!");
        }
        if (dm == null) {
            throw new IllegalArgumentException("Vui lòng chọn Danh mục!");
        }
        ValidationUtil.checkMax(ma, 20, "Mã SP");
        ValidationUtil.checkMax(ten, 150, "Tên sản phẩm");
        ValidationUtil.checkMax(dvt, 30, "Đơn vị tính");
        double gia;
        int sl;
        try {
            gia = Double.parseDouble(txtGiaBan.getText().trim().replace(",", ""));
            if (gia <= 0) throw new IllegalArgumentException("Giá bán phải lớn hơn 0!");
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Giá bán phải là số hợp lệ!");
        }
        try {
            sl = Integer.parseInt(txtSoLuong.getText().trim());
            if (sl < 0) throw new IllegalArgumentException("Số lượng tồn không được âm!");
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Số lượng tồn phải là số nguyên!");
        }

        return new Product(ma, ten, dm.getMaDm(), dvt, gia, sl);
    }

    private void themSanPham() {
        try {
            Product p = layTuForm();
            if (productDAO.exists(p.getMaSp())) {
                JOptionPane.showMessageDialog(this, "Mã sản phẩm đã tồn tại!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            productDAO.insert(p);
            JOptionPane.showMessageDialog(this, "Thêm sản phẩm thành công!");
            lamMoiForm();
            taiBangSanPham();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Thêm sản phẩm thất bại", ex);
        }
    }

    private void suaSanPham() {
        if (txtMaSp.isEditable()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một sản phẩm trong bảng để sửa!");
            return;
        }
        try {
            Product p = layTuForm();
            productDAO.update(p);
            JOptionPane.showMessageDialog(this, "Cập nhật sản phẩm thành công!");
            lamMoiForm();
            taiBangSanPham();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Sửa sản phẩm thất bại", ex);
        }
    }

    private void xoaSanPham() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa!");
            return;
        }
        String ma = model.getValueAt(r, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa sản phẩm " + ma + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            productDAO.delete(ma);
            JOptionPane.showMessageDialog(this, "Xóa sản phẩm thành công!");
            lamMoiForm();
            taiBangSanPham();
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Không thể xóa sản phẩm", ex);
        }
    }

    private void lamMoiForm() {
        txtMaSp.setText("");
        txtMaSp.setEditable(true);
        txtTenSp.setText("");
        txtDonVi.setText("");
        txtGiaBan.setText("");
        txtSoLuong.setText("");
        table.clearSelection();
    }
}
