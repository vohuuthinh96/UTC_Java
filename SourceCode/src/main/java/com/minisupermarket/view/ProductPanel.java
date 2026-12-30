package com.minisupermarket.view;

import com.minisupermarket.dao.CategoryDAO;
import com.minisupermarket.dao.ProductDAO;
import com.minisupermarket.dao.SupplierDAO;
import com.minisupermarket.model.Category;
import com.minisupermarket.model.Product;
import com.minisupermarket.model.Supplier;
import com.minisupermarket.util.ExcelExportUtil;
import com.minisupermarket.util.FormatUtil;
import com.minisupermarket.util.SessionManager;
import com.minisupermarket.util.UIHelper;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Man hinh Quan ly San pham (kem dinh kem anh, tim kiem da dieu kien, xuat Excel) va Quan ly Danh muc.
 * ADMIN duoc them/sua/xoa; THU_NGAN chi xem va tim kiem.
 */
public class ProductPanel extends JPanel {

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final boolean canManageCatalog = SessionManager.isAdmin();

    // --- Tab San pham ---
    private final JTextField txtMaSp = new JTextField(10);
    private final JTextField txtMaVach = new JTextField(11);
    private final JTextField txtTenSp = new JTextField(14);
    private final JComboBox<Category> cboDanhMuc = new JComboBox<>();
    private final JComboBox<Supplier> cboNcc = new JComboBox<>();
    private final JTextField txtDonVi = new JTextField("Cái", 8);
    private final JTextField txtGiaNhap = new JTextField(10);
    private final JTextField txtGiaBan = new JTextField(10);
    private final JTextField txtTonKho = new JTextField("0", 8);
    private final JTextField txtTonToiThieu = new JTextField("10", 8);
    private final JTextField txtHanSuDung = new JTextField(10);
    private final JCheckBox chkDangBan = new JCheckBox("Đang bán", true);
    private final JLabel lblImagePreview = new JLabel("Chưa có ảnh", SwingConstants.CENTER);
    private String selectedImagePath = null;

    // Bo loc tim kiem nhieu dieu kien
    private final JTextField txtSearchKw = new JTextField(12);
    private final JComboBox<Category> cboFilterDm = new JComboBox<>();
    private final JTextField txtMinPrice = new JTextField(6);
    private final JTextField txtMaxPrice = new JTextField(6);
    private final JCheckBox chkLowStock = new JCheckBox("Sắp hết hàng");

    private final DefaultTableModel prodModel;
    private final JTable tblProducts;
    private List<Product> currentProducts = new ArrayList<>();

    // --- Tab Danh muc ---
    private final JTextField txtMaDm = new JTextField(14);
    private final JTextField txtTenDm = new JTextField(22);
    private final JTextField txtMoTaDm = new JTextField(26);
    private final JTextField txtSearchDm = new JTextField(20);
    private final DefaultTableModel catModel;
    private final JTable tblCategories;
    private String suggestedCategoryCode = "";

    public ProductPanel() {
        setLayout(new BorderLayout());
        setBackground(UIHelper.SURFACE_BG);

        prodModel = new DefaultTableModel(
                new String[]{"Mã SP", "Mã vạch", "Tên sản phẩm", "Danh mục", "Nhà cung cấp", "ĐVT",
                        "Giá nhập", "Giá bán", "Tồn kho", "Hạn SD", "Trạng thái"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProducts = new JTable(prodModel);

        catModel = new DefaultTableModel(new String[]{"Mã danh mục", "Tên danh mục", "Mô tả"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCategories = new JTable(catModel);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Quản lý Sản phẩm", buildProductTab());
        tabs.addTab("Quản lý Danh mục", buildCategoryTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildProductTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIHelper.SURFACE_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top: Form + Image Preview
        JPanel formCard = UIHelper.createTitledCard("Thông tin sản phẩm");
        JPanel formContent = new JPanel(new BorderLayout(12, 8));
        formContent.setOpaque(false);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        addField(fields, g, 0, 0, "Mã SP (*):", txtMaSp);
        addField(fields, g, 2, 0, "Mã vạch:", txtMaVach);
        addField(fields, g, 4, 0, "Tên SP (*):", txtTenSp);

        cboDanhMuc.setPrototypeDisplayValue(new Category("DM01", "Đồ uống mẫu", ""));
        cboNcc.setPrototypeDisplayValue(new Supplier("NCC01", "Nhà cung cấp mẫu", "", "", "", ""));
        cboDanhMuc.setPreferredSize(new Dimension(135, 28));
        cboNcc.setPreferredSize(new Dimension(135, 28));
        addField(fields, g, 0, 1, "Danh mục (*):", cboDanhMuc);
        addField(fields, g, 2, 1, "Nhà CC (*):", cboNcc);
        addField(fields, g, 4, 1, "Đơn vị tính (*):", txtDonVi);

        addField(fields, g, 0, 2, "Giá nhập (*):", txtGiaNhap);
        addField(fields, g, 2, 2, "Giá bán (*):", txtGiaBan);
        addField(fields, g, 4, 2, "Tồn kho (*):", txtTonKho);

        txtHanSuDung.setToolTipText("Định dạng yyyy-MM-dd (VD: 2027-06-30)");
        addField(fields, g, 0, 3, "Tồn tối thiểu:", txtTonToiThieu);
        addField(fields, g, 2, 3, "Hạn SD (yyyy-MM-dd):", txtHanSuDung);
        g.gridx = 4; g.gridy = 3; g.gridwidth = 2;
        chkDangBan.setOpaque(false);
        fields.add(chkDangBan, g);
        g.gridwidth = 1;

        formContent.add(fields, BorderLayout.CENTER);

        // Khung chon anh san pham
        JPanel imgPanel = new JPanel(new BorderLayout(4, 4));
        imgPanel.setOpaque(false);
        imgPanel.setPreferredSize(new Dimension(140, 150));
        lblImagePreview.setBorder(BorderFactory.createLineBorder(UIHelper.CARD_BORDER));
        lblImagePreview.setPreferredSize(new Dimension(130, 115));
        imgPanel.add(lblImagePreview, BorderLayout.CENTER);
        if (canManageCatalog) {
            JButton btnPickImg = UIHelper.createSecondaryButton("Chọn ảnh...");
            btnPickImg.addActionListener(e -> onChooseImage());
            imgPanel.add(btnPickImg, BorderLayout.SOUTH);
        }
        formContent.add(imgPanel, BorderLayout.EAST);

        // Nut thao tac CRUD + Xuat Excel
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnBar.setOpaque(false);
        JButton btnReset = UIHelper.createSecondaryButton("Làm mới form");
        JButton btnExcel = UIHelper.createButton("Xuất Excel", new Color(21, 128, 61), "↓");
        btnReset.addActionListener(e -> clearProductForm());
        btnExcel.addActionListener(e -> onExportProductsExcel());

        if (canManageCatalog) {
            JButton btnAdd = UIHelper.createButton("Thêm", UIHelper.SUCCESS, "+");
            JButton btnUpdate = UIHelper.createButton("Cập nhật", UIHelper.PRIMARY, "✎");
            JButton btnDelete = UIHelper.createButton("Xóa", UIHelper.DANGER, "✕");
            btnAdd.addActionListener(e -> onAddProduct());
            btnUpdate.addActionListener(e -> onUpdateProduct());
            btnDelete.addActionListener(e -> onDeleteProduct());
            btnBar.add(btnAdd);
            btnBar.add(btnUpdate);
            btnBar.add(btnDelete);
        }
        btnBar.add(btnReset);
        btnBar.add(Box.createHorizontalStrut(12));
        btnBar.add(btnExcel);

        if (!canManageCatalog) {
            applyProductReadOnly();
        }

        formCard.add(formContent, BorderLayout.CENTER);
        formCard.add(btnBar, BorderLayout.SOUTH);
        panel.add(formCard, BorderLayout.NORTH);

        // Center: Search Bar + Table
        JPanel tableCard = UIHelper.createTitledCard(null);
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Từ khóa:"));
        searchBar.add(txtSearchKw);
        searchBar.add(new JLabel("Danh mục:"));
        cboFilterDm.setPreferredSize(new Dimension(145, 28));
        searchBar.add(cboFilterDm);
        searchBar.add(new JLabel("Giá từ:"));
        searchBar.add(txtMinPrice);
        searchBar.add(new JLabel("đến:"));
        searchBar.add(txtMaxPrice);
        chkLowStock.setOpaque(false);
        searchBar.add(chkLowStock);

        JButton btnSearch = UIHelper.createButton("Tìm kiếm", UIHelper.PRIMARY, "⌕");
        JButton btnAll = UIHelper.createSecondaryButton("Tất cả");
        btnSearch.addActionListener(e -> searchProducts());
        btnAll.addActionListener(e -> {
            txtSearchKw.setText("");
            if (cboFilterDm.getItemCount() > 0) cboFilterDm.setSelectedIndex(0);
            txtMinPrice.setText("");
            txtMaxPrice.setText("");
            chkLowStock.setSelected(false);
            searchProducts();
        });
        txtSearchKw.addActionListener(e -> searchProducts());
        searchBar.add(btnSearch);
        searchBar.add(btnAll);

        tableCard.add(searchBar, BorderLayout.NORTH);

        UIHelper.styleTable(tblProducts);
        FormatUtil.alignCenter(tblProducts, 0, 5, 8, 9, 10);
        FormatUtil.alignRight(tblProducts, 6, 7);

        tblProducts.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblProducts.getSelectedRow() >= 0) {
                int idx = tblProducts.getSelectedRow();
                if (idx < currentProducts.size()) {
                    fillProductForm(currentProducts.get(idx));
                }
            }
        });

        tableCard.add(new JScrollPane(tblProducts), BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCategoryTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIHelper.SURFACE_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formCard = UIHelper.createTitledCard("Thông tin danh mục sản phẩm");
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        txtMaDm.setToolTipText("Mã được tự sinh, bạn có thể sửa nếu muốn dùng mã khác");
        addField(formGrid, g, 0, 0, "Mã danh mục (*):", txtMaDm);
        addField(formGrid, g, 2, 0, "Tên danh mục (*):", txtTenDm);
        addField(formGrid, g, 4, 0, "Mô tả:", txtMoTaDm);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnBar.setOpaque(false);
        JButton btnReset = UIHelper.createSecondaryButton("Làm mới");
        btnReset.addActionListener(e -> {
            clearCategoryForm();
            suggestCategoryCode();
        });

        if (canManageCatalog) {
            JButton btnAdd = UIHelper.createButton("Thêm", UIHelper.SUCCESS, "+");
            JButton btnUpdate = UIHelper.createButton("Cập nhật", UIHelper.PRIMARY, "✎");
            JButton btnDelete = UIHelper.createButton("Xóa", UIHelper.DANGER, "✕");
            btnAdd.addActionListener(e -> onAddCategory());
            btnUpdate.addActionListener(e -> onUpdateCategory());
            btnDelete.addActionListener(e -> onDeleteCategory());
            btnBar.add(btnAdd);
            btnBar.add(btnUpdate);
            btnBar.add(btnDelete);
        }
        btnBar.add(btnReset);

        if (!canManageCatalog) {
            applyCategoryReadOnly();
        }

        formCard.add(formGrid, BorderLayout.CENTER);
        formCard.add(btnBar, BorderLayout.SOUTH);
        panel.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = UIHelper.createTitledCard(null);
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Tìm danh mục:"));
        searchBar.add(txtSearchDm);
        JButton btnSearch = UIHelper.createButton("Tìm kiếm", UIHelper.PRIMARY, "⌕");
        btnSearch.addActionListener(e -> loadCategories(txtSearchDm.getText()));
        txtSearchDm.addActionListener(e -> loadCategories(txtSearchDm.getText()));
        searchBar.add(btnSearch);
        tableCard.add(searchBar, BorderLayout.NORTH);

        UIHelper.styleTable(tblCategories);
        FormatUtil.alignCenter(tblCategories, 0);
        tblCategories.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblCategories.getSelectedRow() >= 0) {
                int r = tblCategories.getSelectedRow();
                txtMaDm.setText(String.valueOf(catModel.getValueAt(r, 0)));
                txtMaDm.setEditable(false);
                txtTenDm.setText(String.valueOf(catModel.getValueAt(r, 1)));
                Object moTa = catModel.getValueAt(r, 2);
                txtMoTaDm.setText(moTa == null ? "" : moTa.toString());
            }
        });
        tableCard.add(new JScrollPane(tblCategories), BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private boolean ensureCanManageCatalog() {
        if (canManageCatalog) {
            return true;
        }
        UIHelper.showWarning(this, "Thu ngân chỉ được xem sản phẩm và danh mục, không được thêm, sửa hoặc xóa.");
        return false;
    }

    private void applyProductReadOnly() {
        txtMaSp.setEditable(false);
        txtMaVach.setEditable(false);
        txtTenSp.setEditable(false);
        txtDonVi.setEditable(false);
        txtGiaNhap.setEditable(false);
        txtGiaBan.setEditable(false);
        txtTonKho.setEditable(false);
        txtTonToiThieu.setEditable(false);
        txtHanSuDung.setEditable(false);
        cboDanhMuc.setEnabled(false);
        cboNcc.setEnabled(false);
        chkDangBan.setEnabled(false);
    }

    private void applyCategoryReadOnly() {
        txtMaDm.setEditable(false);
        txtTenDm.setEditable(false);
        txtMoTaDm.setEditable(false);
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

    public void refreshData() {
        loadCombos();
        if (loadCategories(txtSearchDm.getText())) {
            suggestCategoryCode();
        }
        searchProducts();
    }

    private void loadCombos() {
        try {
            List<Category> cats = categoryDAO.findAll();
            cboDanhMuc.removeAllItems();
            cboFilterDm.removeAllItems();
            cboFilterDm.addItem(new Category("ALL", "Tất cả danh mục", null));
            for (Category c : cats) {
                cboDanhMuc.addItem(c);
                cboFilterDm.addItem(c);
            }

            List<Supplier> sups = supplierDAO.findAll();
            cboNcc.removeAllItems();
            for (Supplier s : sups) {
                cboNcc.addItem(s);
            }
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải danh mục / nhà cung cấp", ex);
        }
    }

    private void searchProducts() {
        try {
            BigDecimal minP = ValidationUtil.isBlank(txtMinPrice.getText())
                    ? null : ValidationUtil.parseNonNegativeDecimal(txtMinPrice.getText(), "Giá từ");
            BigDecimal maxP = ValidationUtil.isBlank(txtMaxPrice.getText())
                    ? null : ValidationUtil.parseNonNegativeDecimal(txtMaxPrice.getText(), "Giá đến");
            if (minP != null && maxP != null && minP.compareTo(maxP) > 0) {
                UIHelper.showWarning(this, "Giá từ không được lớn hơn Giá đến.");
                return;
            }
            Category selectedCat = (Category) cboFilterDm.getSelectedItem();
            String maDm = (selectedCat == null) ? "ALL" : selectedCat.getMaDm();

            currentProducts = productDAO.search(txtSearchKw.getText(), maDm, minP, maxP, chkLowStock.isSelected());
            prodModel.setRowCount(0);
            for (Product p : currentProducts) {
                prodModel.addRow(new Object[]{
                        p.getMaSp(),
                        p.getMaVach() == null ? "" : p.getMaVach(),
                        p.getTenSp(),
                        p.getTenDm(),
                        p.getTenNcc(),
                        p.getDonViTinh(),
                        FormatUtil.formatNumber(p.getGiaNhap()),
                        FormatUtil.formatNumber(p.getGiaBan()),
                        p.getSoLuongTon(),
                        FormatUtil.formatDisplayDate(p.getHanSuDung()),
                        p.isTrangThai() ? "Đang bán" : "Ngừng bán"
                });
            }
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tìm kiếm sản phẩm", ex);
        }
    }

    private void fillProductForm(Product p) {
        txtMaSp.setText(p.getMaSp());
        txtMaSp.setEditable(false);
        txtMaVach.setText(p.getMaVach() == null ? "" : p.getMaVach());
        txtTenSp.setText(p.getTenSp());
        selectComboByCategory(p.getMaDm());
        selectComboBySupplier(p.getMaNcc());
        txtDonVi.setText(p.getDonViTinh());
        txtGiaNhap.setText(FormatUtil.formatPlainNumber(p.getGiaNhap()));
        txtGiaBan.setText(FormatUtil.formatPlainNumber(p.getGiaBan()));
        txtTonKho.setText(String.valueOf(p.getSoLuongTon()));
        txtTonToiThieu.setText(String.valueOf(p.getMucTonToiThieu()));
        txtHanSuDung.setText(FormatUtil.formatIsoDate(p.getHanSuDung()));
        chkDangBan.setSelected(p.isTrangThai());
        selectedImagePath = p.getHinhAnh();
        updateImagePreview(selectedImagePath);
    }

    private void selectComboByCategory(String maDm) {
        for (int i = 0; i < cboDanhMuc.getItemCount(); i++) {
            if (cboDanhMuc.getItemAt(i).getMaDm().equals(maDm)) {
                cboDanhMuc.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectComboBySupplier(String maNcc) {
        for (int i = 0; i < cboNcc.getItemCount(); i++) {
            if (cboNcc.getItemAt(i).getMaNcc().equals(maNcc)) {
                cboNcc.setSelectedIndex(i);
                return;
            }
        }
    }

    private Product buildProductFromForm() {
        String maSp = txtMaSp.getText().trim().toUpperCase();
        String tenSp = txtTenSp.getText().trim();
        String donVi = txtDonVi.getText().trim();
        Category dm = (Category) cboDanhMuc.getSelectedItem();
        Supplier ncc = (Supplier) cboNcc.getSelectedItem();

        if (!ValidationUtil.isValidCode(maSp)) {
            throw new IllegalArgumentException("Mã sản phẩm phải từ 2-20 ký tự (chữ, số, gạch dưới/ngang).");
        }
        if (ValidationUtil.isBlank(tenSp) || !ValidationUtil.isValidLength(tenSp, 2, 150)) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống (2-150 ký tự).");
        }
        if (dm == null) {
            throw new IllegalArgumentException("Vui lòng chọn Danh mục sản phẩm.");
        }
        if (ncc == null) {
            throw new IllegalArgumentException("Vui lòng chọn Nhà cung cấp.");
        }
        if (ValidationUtil.isBlank(donVi)) {
            throw new IllegalArgumentException("Đơn vị tính không được để trống.");
        }

        BigDecimal giaNhap = ValidationUtil.parsePositiveDecimal(txtGiaNhap.getText(), "Giá nhập");
        BigDecimal giaBan = ValidationUtil.parsePositiveDecimal(txtGiaBan.getText(), "Giá bán");
        if (giaBan.compareTo(giaNhap) < 0) {
            throw new IllegalArgumentException("Giá bán không nên thấp hơn Giá nhập.");
        }
        int ton = ValidationUtil.parseNonNegativeInt(txtTonKho.getText(), "Số lượng tồn");
        int tonMin = ValidationUtil.parseNonNegativeInt(txtTonToiThieu.getText(), "Mức tồn tối thiểu");
        LocalDate hsd = ValidationUtil.parseOptionalDate(txtHanSuDung.getText(), "Hạn sử dụng");

        Product p = new Product();
        p.setMaSp(maSp);
        p.setMaVach(txtMaVach.getText().trim());
        p.setTenSp(tenSp);
        p.setMaDm(dm.getMaDm());
        p.setMaNcc(ncc.getMaNcc());
        p.setDonViTinh(donVi);
        p.setGiaNhap(giaNhap);
        p.setGiaBan(giaBan);
        p.setSoLuongTon(ton);
        p.setMucTonToiThieu(tonMin);
        p.setHanSuDung(hsd);
        p.setHinhAnh(selectedImagePath);
        p.setTrangThai(chkDangBan.isSelected());
        return p;
    }

    private void onAddProduct() {
        if (!ensureCanManageCatalog()) {
            return;
        }
        try {
            Product p = buildProductFromForm();
            if (productDAO.existsById(p.getMaSp())) {
                UIHelper.showWarning(this, "Mã sản phẩm " + p.getMaSp() + " đã tồn tại.");
                return;
            }
            productDAO.insert(p);
            UIHelper.showInfo(this, "Thêm sản phẩm thành công!");
            clearProductForm();
            searchProducts();
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Thêm sản phẩm thất bại", ex);
        }
    }

    private void onUpdateProduct() {
        if (!ensureCanManageCatalog()) {
            return;
        }
        if (txtMaSp.isEditable()) {
            UIHelper.showWarning(this, "Vui lòng chọn một sản phẩm trong bảng để cập nhật.");
            return;
        }
        try {
            Product p = buildProductFromForm();
            productDAO.update(p);
            UIHelper.showInfo(this, "Cập nhật sản phẩm thành công!");
            clearProductForm();
            searchProducts();
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarning(this, ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Cập nhật sản phẩm thất bại", ex);
        }
    }

    private void onDeleteProduct() {
        if (!ensureCanManageCatalog()) {
            return;
        }
        int r = tblProducts.getSelectedRow();
        if (r < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn sản phẩm cần xóa.");
            return;
        }
        String ma = String.valueOf(prodModel.getValueAt(r, 0));
        String ten = String.valueOf(prodModel.getValueAt(r, 2));
        if (!UIHelper.confirmDelete(this, "sản phẩm \"" + ten + "\" (" + ma + ")")) {
            return;
        }
        try {
            productDAO.delete(ma);
            UIHelper.showInfo(this, "Đã xóa sản phẩm.");
            clearProductForm();
            searchProducts();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể xóa sản phẩm", ex);
        }
    }

    private void clearProductForm() {
        txtMaSp.setText("");
        txtMaSp.setEditable(canManageCatalog);
        txtMaVach.setText("");
        txtTenSp.setText("");
        txtDonVi.setText("Cái");
        txtGiaNhap.setText("");
        txtGiaBan.setText("");
        txtTonKho.setText("0");
        txtTonToiThieu.setText("10");
        txtHanSuDung.setText("");
        chkDangBan.setSelected(true);
        selectedImagePath = null;
        updateImagePreview(null);
        tblProducts.clearSelection();
        if (!canManageCatalog) {
            applyProductReadOnly();
        }
    }

    private void onChooseImage() {
        if (!ensureCanManageCatalog()) {
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Hình ảnh (PNG, JPG, JPEG)", "png", "jpg", "jpeg"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedImagePath = fc.getSelectedFile().getAbsolutePath();
            updateImagePreview(selectedImagePath);
        }
    }

    private void updateImagePreview(String path) {
        ImageIcon icon = UIHelper.loadScaledImage(path, 124, 110);
        if (icon != null) {
            lblImagePreview.setText("");
            lblImagePreview.setIcon(icon);
        } else {
            lblImagePreview.setIcon(null);
            lblImagePreview.setText("Chưa có ảnh");
        }
    }

    private void onExportProductsExcel() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("DanhSachSanPham.xlsx"));
        fc.setFileFilter(new FileNameExtensionFilter("Excel Workbook (*.xlsx)", "xlsx"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".xlsx")) {
                file = new File(file.getAbsolutePath() + ".xlsx");
            }
            try {
                ExcelExportUtil.exportTableToExcel(tblProducts, "SanPham", "DANH SÁCH SẢN PHẨM SIÊU THỊ MINI", file);
                UIHelper.showInfo(this, "Xuất file Excel thành công:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                UIHelper.showError(this, "Xuất Excel thất bại: " + ex.getMessage());
            }
        }
    }

    // --- CRUD Danh muc ---
    private boolean loadCategories(String keyword) {
        try {
            List<Category> list = categoryDAO.search(keyword);
            catModel.setRowCount(0);
            for (Category c : list) {
                catModel.addRow(new Object[]{c.getMaDm(), c.getTenDm(), c.getMoTa()});
            }
            return true;
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải danh mục", ex);
            return false;
        }
    }

    /**
     * Dien ma tu sinh vao form them moi. Giu nguyen ma neu dang sua danh muc
     * hoac nguoi dung da tu nhap ma khac.
     */
    private void suggestCategoryCode() {
        if (!canManageCatalog) {
            return;
        }
        String current = txtMaDm.getText().trim();
        if (!txtMaDm.isEditable() || !(current.isEmpty() || current.equalsIgnoreCase(suggestedCategoryCode))) {
            return;
        }
        try {
            suggestedCategoryCode = categoryDAO.generateNextCode();
            txtMaDm.setText(suggestedCategoryCode);
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tự sinh mã danh mục", ex);
        }
    }

    private void onAddCategory() {
        if (!ensureCanManageCatalog()) {
            return;
        }
        String ma = txtMaDm.getText().trim().toUpperCase();
        String ten = txtTenDm.getText().trim();
        boolean autoCode = txtMaDm.isEditable() && (ma.isEmpty() || ma.equals(suggestedCategoryCode));
        if (!autoCode && !ValidationUtil.isValidCode(ma)) {
            UIHelper.showWarning(this, "Mã danh mục phải từ 2-20 ký tự (VD: DM07).");
            return;
        }
        if (ValidationUtil.isBlank(ten)) {
            UIHelper.showWarning(this, "Tên danh mục không được để trống.");
            return;
        }
        try {
            if (autoCode) {
                // Sinh lai ngay truoc khi luu de tranh trung voi ma vua duoc tao o noi khac
                ma = categoryDAO.generateNextCode();
            }
            if (categoryDAO.existsById(ma)) {
                UIHelper.showWarning(this, "Mã danh mục " + ma + " đã tồn tại.");
                return;
            }
            categoryDAO.insert(new Category(ma, ten, txtMoTaDm.getText().trim()));
            UIHelper.showInfo(this, "Thêm danh mục " + ma + " thành công!");
            clearCategoryForm();
            refreshData();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Thêm danh mục thất bại", ex);
        }
    }

    private void onUpdateCategory() {
        if (!ensureCanManageCatalog()) {
            return;
        }
        if (txtMaDm.isEditable()) {
            UIHelper.showWarning(this, "Vui lòng chọn danh mục trong bảng để sửa.");
            return;
        }
        String ten = txtTenDm.getText().trim();
        if (ValidationUtil.isBlank(ten)) {
            UIHelper.showWarning(this, "Tên danh mục không được để trống.");
            return;
        }
        try {
            categoryDAO.update(new Category(txtMaDm.getText().trim(), ten, txtMoTaDm.getText().trim()));
            UIHelper.showInfo(this, "Cập nhật danh mục thành công!");
            clearCategoryForm();
            refreshData();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Cập nhật danh mục thất bại", ex);
        }
    }

    private void onDeleteCategory() {
        if (!ensureCanManageCatalog()) {
            return;
        }
        int r = tblCategories.getSelectedRow();
        if (r < 0) {
            UIHelper.showWarning(this, "Vui lòng chọn danh mục cần xóa.");
            return;
        }
        String ma = String.valueOf(catModel.getValueAt(r, 0));
        String ten = String.valueOf(catModel.getValueAt(r, 1));
        if (!UIHelper.confirmDelete(this, "danh mục \"" + ten + "\" (" + ma + ")")) {
            return;
        }
        try {
            categoryDAO.delete(ma);
            UIHelper.showInfo(this, "Đã xóa danh mục.");
            clearCategoryForm();
            refreshData();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể xóa danh mục", ex);
        }
    }

    private void clearCategoryForm() {
        txtMaDm.setText("");
        txtMaDm.setEditable(canManageCatalog);
        txtTenDm.setText("");
        txtMoTaDm.setText("");
        tblCategories.clearSelection();
        if (!canManageCatalog) {
            applyCategoryReadOnly();
        }
    }
}
