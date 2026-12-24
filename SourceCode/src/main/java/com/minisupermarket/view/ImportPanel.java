package com.minisupermarket.view;

import com.minisupermarket.dao.ImportDAO;
import com.minisupermarket.dao.ProductDAO;
import com.minisupermarket.dao.SupplierDAO;
import com.minisupermarket.model.*;
import com.minisupermarket.util.FormatUtil;
import com.minisupermarket.util.SessionManager;
import com.minisupermarket.util.UIHelper;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Man hinh Quan ly Nhap kho tu Nha cung cap va Lich su phieu nhap.
 */
public class ImportPanel extends JPanel {

    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final ImportDAO importDAO = new ImportDAO();

    // --- Tab Tao phieu nhap ---
    private final JComboBox<Supplier> cboSupplier = new JComboBox<>();
    private final JComboBox<Product> cboProduct = new JComboBox<>();
    private final JSpinner spnQty = new JSpinner(new SpinnerNumberModel(10, 1, 10000, 1));
    private final JTextField txtImportPrice = new JTextField(12);
    private final JTextField txtNote = new JTextField(22);
    private final JLabel lblTotal = new JLabel("0 đ");

    private final DefaultTableModel cartModel;
    private final JTable tblCart;
    private final List<ImportDetail> importItems = new ArrayList<>();

    // --- Tab Lich su phieu nhap ---
    private final JTextField txtSearchPn = new JTextField(22);
    private final DefaultTableModel pnModel;
    private final JTable tblReceipts;
    private final DefaultTableModel pnDetailModel;
    private final JTable tblReceiptDetails;
    private List<ImportReceipt> receiptList = new ArrayList<>();

    public ImportPanel() {
        setLayout(new BorderLayout());
        setBackground(UIHelper.SURFACE_BG);

        cartModel = new DefaultTableModel(new String[]{"Mã SP", "Tên sản phẩm", "ĐVT", "SL nhập", "Đơn giá nhập", "Thành tiền"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCart = new JTable(cartModel);

        pnModel = new DefaultTableModel(new String[]{"Mã PN", "Ngày nhập", "Nhân viên", "Nhà cung cấp", "Tổng tiền", "Ghi chú"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblReceipts = new JTable(pnModel);

        pnDetailModel = new DefaultTableModel(new String[]{"Mã SP", "Tên sản phẩm", "ĐVT", "SL nhập", "Đơn giá nhập", "Thành tiền"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblReceiptDetails = new JTable(pnDetailModel);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Tạo Phiếu nhập kho", buildCreateTab());
        tabs.addTab("Lịch sử Phiếu nhập", buildHistoryTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildCreateTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIHelper.SURFACE_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formCard = UIHelper.createTitledCard("Nhập thông tin hàng nhập kho");
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        grid.add(new JLabel("Nhà cung cấp (*):"), g);
        g.gridx = 1; g.weightx = 1;
        grid.add(cboSupplier, g);

        g.gridx = 2; g.weightx = 0;
        grid.add(new JLabel("Ghi chú phiếu nhập:"), g);
        g.gridx = 3; g.weightx = 1;
        grid.add(txtNote, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        grid.add(new JLabel("Sản phẩm (*):"), g);
        g.gridx = 1; g.weightx = 1;
        cboProduct.addActionListener(e -> {
            Product p = (Product) cboProduct.getSelectedItem();
            if (p != null && p.getGiaNhap() != null) {
                txtImportPrice.setText(FormatUtil.formatPlainNumber(p.getGiaNhap()));
            }
        });
        grid.add(cboProduct, g);

        JPanel qtyPrice = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        qtyPrice.setOpaque(false);
        qtyPrice.add(new JLabel("SL nhập:"));
        spnQty.setPreferredSize(new Dimension(75, 28));
        qtyPrice.add(spnQty);
        qtyPrice.add(new JLabel("Đơn giá nhập:"));
        qtyPrice.add(txtImportPrice);
        JButton btnAddLine = UIHelper.createButton("Thêm dòng", UIHelper.PRIMARY, "+");
        btnAddLine.addActionListener(e -> onAddLine());
        qtyPrice.add(btnAddLine);

        g.gridx = 2; g.gridwidth = 2; g.weightx = 1;
        grid.add(qtyPrice, g);
        g.gridwidth = 1;

        formCard.add(grid, BorderLayout.CENTER);
        panel.add(formCard, BorderLayout.NORTH);

        // Center: Bang hang cho nhap
        JPanel cartCard = UIHelper.createTitledCard("Danh sách hàng trong phiếu nhập");
        UIHelper.styleTable(tblCart);
        FormatUtil.alignCenter(tblCart, 0, 2, 3);
        FormatUtil.alignRight(tblCart, 4, 5);
        cartCard.add(new JScrollPane(tblCart), BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new BorderLayout(10, 6));
        bottomBar.setOpaque(false);
        JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        leftBtns.setOpaque(false);
        JButton btnRemove = UIHelper.createButton("Xóa dòng", UIHelper.DANGER, "✕");
        JButton btnClear = UIHelper.createSecondaryButton("Xóa danh sách");
        btnRemove.addActionListener(e -> onRemoveLine());
        btnClear.addActionListener(e -> { importItems.clear(); refreshCartTable(); });
        leftBtns.add(btnRemove);
        leftBtns.add(btnClear);

        JPanel rightSummary = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        rightSummary.setOpaque(false);
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotal.setForeground(UIHelper.PRIMARY_DARK);
        JButton btnSave = UIHelper.createButton("LƯU PHIẾU NHẬP & CỘNG TỒN KHO", UIHelper.SUCCESS, "✓");
        btnSave.setPreferredSize(new Dimension(270, 38));
        btnSave.addActionListener(e -> onSaveImportReceipt());
        rightSummary.add(new JLabel("Tổng tiền nhập:"));
        rightSummary.add(lblTotal);
        rightSummary.add(btnSave);

        bottomBar.add(leftBtns, BorderLayout.WEST);
        bottomBar.add(rightSummary, BorderLayout.EAST);
        cartCard.add(bottomBar, BorderLayout.SOUTH);

        panel.add(cartCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIHelper.SURFACE_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topCard = UIHelper.createTitledCard(null);
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Tìm phiếu nhập (Mã PN / NCC / Nhân viên):"));
        searchBar.add(txtSearchPn);
        JButton btnSearch = UIHelper.createButton("Tìm kiếm", UIHelper.PRIMARY, "⌕");
        btnSearch.addActionListener(e -> loadHistory());
        txtSearchPn.addActionListener(e -> loadHistory());
        searchBar.add(btnSearch);
        topCard.add(searchBar, BorderLayout.NORTH);

        UIHelper.styleTable(tblReceipts);
        FormatUtil.alignCenter(tblReceipts, 0, 1);
        FormatUtil.alignRight(tblReceipts, 4);
        tblReceipts.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblReceipts.getSelectedRow() >= 0) {
                loadReceiptDetails();
            }
        });
        topCard.add(new JScrollPane(tblReceipts), BorderLayout.CENTER);

        JPanel detailCard = UIHelper.createTitledCard("Chi tiết phiếu nhập đã chọn");
        UIHelper.styleTable(tblReceiptDetails);
        FormatUtil.alignCenter(tblReceiptDetails, 0, 2, 3);
        FormatUtil.alignRight(tblReceiptDetails, 4, 5);
        detailCard.add(new JScrollPane(tblReceiptDetails), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topCard, detailCard);
        split.setResizeWeight(0.56);
        split.setBorder(null);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    public void refreshData() {
        try {
            List<Supplier> sups = supplierDAO.findAll();
            cboSupplier.removeAllItems();
            for (Supplier s : sups) cboSupplier.addItem(s);

            List<Product> prods = productDAO.findAll();
            cboProduct.removeAllItems();
            for (Product p : prods) cboProduct.addItem(p);
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải danh sách NCC / Sản phẩm", ex);
        }
        loadHistory();
    }

    private void onAddLine() {
        Product p = (Product) cboProduct.getSelectedItem();
        if (p == null) {
            UIHelper.showWarning(this, "Vui lòng chọn sản phẩm cần nhập.");
            return;
        }
        int qty = (Integer) spnQty.getValue();
        BigDecimal price;
        try {
            price = ValidationUtil.parsePositiveDecimal(txtImportPrice.getText(), "Đơn giá nhập");
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarning(this, ex.getMessage());
            return;
        }

        for (ImportDetail d : importItems) {
            if (d.getMaSp().equals(p.getMaSp())) {
                d.setSoLuong(d.getSoLuong() + qty);
                d.setDonGiaNhap(price);
                refreshCartTable();
                return;
            }
        }
        importItems.add(new ImportDetail(p.getMaSp(), p.getTenSp(), p.getDonViTinh(), qty, price));
        refreshCartTable();
    }

    private void onRemoveLine() {
        int r = tblCart.getSelectedRow();
        if (r >= 0 && r < importItems.size()) {
            importItems.remove(r);
            refreshCartTable();
        }
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        BigDecimal sum = BigDecimal.ZERO;
        for (ImportDetail d : importItems) {
            sum = sum.add(d.getThanhTien());
            cartModel.addRow(new Object[]{
                    d.getMaSp(), d.getTenSp(), d.getDonViTinh(),
                    d.getSoLuong(), FormatUtil.formatNumber(d.getDonGiaNhap()),
                    FormatUtil.formatNumber(d.getThanhTien())
            });
        }
        lblTotal.setText(FormatUtil.formatCurrency(sum));
    }

    private void onSaveImportReceipt() {
        Supplier sup = (Supplier) cboSupplier.getSelectedItem();
        if (sup == null) {
            UIHelper.showWarning(this, "Vui lòng chọn nhà cung cấp.");
            return;
        }
        if (importItems.isEmpty()) {
            UIHelper.showWarning(this, "Danh sách hàng nhập đang trống.");
            return;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (ImportDetail d : importItems) total = total.add(d.getThanhTien());

        Account current = SessionManager.getCurrentAccount();
        ImportReceipt receipt = new ImportReceipt();
        receipt.setMaPn(importDAO.generateReceiptCode());
        receipt.setMaNv(current.getMaNv());
        receipt.setMaNcc(sup.getMaNcc());
        receipt.setTongTien(total);
        receipt.setGhiChu(txtNote.getText().trim());
        receipt.setChiTiet(new ArrayList<>(importItems));

        try {
            importDAO.createImportReceipt(receipt);
            UIHelper.showInfo(this, "Lưu phiếu nhập " + receipt.getMaPn() + " thành công!\nSố lượng tồn kho đã được tự động cộng thêm.");
            importItems.clear();
            txtNote.setText("");
            refreshCartTable();
            refreshData();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể lưu phiếu nhập", ex);
        }
    }

    private void loadHistory() {
        try {
            receiptList = importDAO.searchReceipts(txtSearchPn.getText());
            pnModel.setRowCount(0);
            for (ImportReceipt r : receiptList) {
                pnModel.addRow(new Object[]{
                        r.getMaPn(),
                        FormatUtil.formatDisplayDateTime(r.getNgayNhap()),
                        r.getTenNv(),
                        r.getTenNcc(),
                        FormatUtil.formatNumber(r.getTongTien()),
                        r.getGhiChu()
                });
            }
            pnDetailModel.setRowCount(0);
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải lịch sử phiếu nhập", ex);
        }
    }

    private void loadReceiptDetails() {
        int r = tblReceipts.getSelectedRow();
        if (r < 0 || r >= receiptList.size()) return;
        ImportReceipt rec = receiptList.get(r);
        try {
            List<ImportDetail> list = importDAO.findDetailsByReceiptId(rec.getMaPn());
            pnDetailModel.setRowCount(0);
            for (ImportDetail d : list) {
                pnDetailModel.addRow(new Object[]{
                        d.getMaSp(), d.getTenSp(), d.getDonViTinh(),
                        d.getSoLuong(), FormatUtil.formatNumber(d.getDonGiaNhap()),
                        FormatUtil.formatNumber(d.getThanhTien())
                });
            }
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải chi tiết phiếu nhập", ex);
        }
    }
}
