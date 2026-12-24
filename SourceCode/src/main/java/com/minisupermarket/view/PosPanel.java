package com.minisupermarket.view;

import com.minisupermarket.dao.CustomerDAO;
import com.minisupermarket.dao.InvoiceDAO;
import com.minisupermarket.dao.ProductDAO;
import com.minisupermarket.model.Account;
import com.minisupermarket.model.Customer;
import com.minisupermarket.model.Invoice;
import com.minisupermarket.model.InvoiceDetail;
import com.minisupermarket.model.Product;
import com.minisupermarket.util.FormatUtil;
import com.minisupermarket.util.PdfExportUtil;
import com.minisupermarket.util.SessionManager;
import com.minisupermarket.util.UIHelper;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Man hinh Ban hang POS (Gio hang, tich/doi diem khach hang, thanh toan Transaction, xuat hoa don PDF)
 * va Lich su hoa don.
 */
public class PosPanel extends JPanel {

    private final ProductDAO productDAO = new ProductDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();

    // --- Tab Ban hang POS ---
    private final JTextField txtSearchProd = new JTextField(18);
    private final JSpinner spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final DefaultTableModel prodModel;
    private final JTable tblProducts;
    private List<Product> availableProducts = new ArrayList<>();

    private final DefaultTableModel cartModel;
    private final JTable tblCart;
    private final List<InvoiceDetail> cartItems = new ArrayList<>();

    private final JTextField txtCustomerPhone = new JTextField(13);
    private final JLabel lblCustomerInfo = new JLabel("Khách vãng lai");
    private final JCheckBox chkUsePoints = new JCheckBox("Dùng điểm giảm giá (1 điểm = 100đ)");
    private Customer selectedCustomer = null;

    private final JComboBox<String> cboPaymentMethod = new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản", "QR Code", "Thẻ"});
    private final JLabel lblSubTotal = new JLabel("0 đ");
    private final JLabel lblDiscount = new JLabel("0 đ");
    private final JLabel lblGrandTotal = new JLabel("0 đ");
    private final JTextField txtCashGiven = new JTextField(14);
    private final JLabel lblChange = new JLabel("0 đ");
    private final JTextField txtNote = new JTextField(18);

    // --- Tab Lich su hoa don ---
    private final JTextField txtSearchInv = new JTextField(22);
    private final DefaultTableModel invModel;
    private final JTable tblInvoices;
    private final DefaultTableModel invDetailModel;
    private final JTable tblInvDetails;
    private List<Invoice> invoiceList = new ArrayList<>();

    public PosPanel() {
        setLayout(new BorderLayout());
        setBackground(UIHelper.SURFACE_BG);

        prodModel = new DefaultTableModel(new String[]{"Mã SP", "Tên sản phẩm", "ĐVT", "Giá bán", "Tồn kho"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProducts = new JTable(prodModel);

        cartModel = new DefaultTableModel(new String[]{"Mã SP", "Tên sản phẩm", "ĐVT", "SL", "Đơn giá", "Thành tiền"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCart = new JTable(cartModel);

        invModel = new DefaultTableModel(
                new String[]{"Mã HĐ", "Ngày lập", "Thu ngân", "Khách hàng", "Tổng hàng", "Giảm giá", "Thanh toán", "PTTT"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblInvoices = new JTable(invModel);

        invDetailModel = new DefaultTableModel(
                new String[]{"Mã SP", "Tên sản phẩm", "ĐVT", "Số lượng", "Đơn giá", "Thành tiền"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblInvDetails = new JTable(invDetailModel);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Bán hàng (POS)", buildPosTab());
        tabs.addTab("Lịch sử Hóa đơn", buildHistoryTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildPosTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIHelper.SURFACE_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Left: Danh sach san pham con hang
        JPanel leftCard = UIHelper.createTitledCard("Chọn sản phẩm bán");
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Tìm (Mã / Vạch / Tên):"));
        searchBar.add(txtSearchProd);
        JButton btnFind = UIHelper.createButton("Tìm", UIHelper.PRIMARY, "⌕");
        btnFind.addActionListener(e -> loadProductsForSale());
        txtSearchProd.addActionListener(e -> loadProductsForSale());
        searchBar.add(btnFind);

        JPanel addBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        addBar.setOpaque(false);
        addBar.add(new JLabel("Số lượng:"));
        spnQty.setPreferredSize(new Dimension(65, 28));
        addBar.add(spnQty);
        JButton btnAddToCart = UIHelper.createButton("Thêm vào giỏ", UIHelper.SUCCESS, "+");
        btnAddToCart.addActionListener(e -> onAddToCart());
        addBar.add(btnAddToCart);

        JPanel leftContent = new JPanel(new BorderLayout(6, 6));
        leftContent.setOpaque(false);
        leftContent.add(searchBar, BorderLayout.NORTH);

        UIHelper.styleTable(tblProducts);
        FormatUtil.alignCenter(tblProducts, 0, 2, 4);
        FormatUtil.alignRight(tblProducts, 3);
        tblProducts.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) onAddToCart();
            }
        });
        leftContent.add(new JScrollPane(tblProducts), BorderLayout.CENTER);
        leftContent.add(addBar, BorderLayout.SOUTH);
        leftCard.add(leftContent, BorderLayout.CENTER);

        // Right: Gio hang & Thanh toan
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setOpaque(false);

        JPanel cartCard = UIHelper.createTitledCard("Giỏ hàng hiện tại");
        UIHelper.styleTable(tblCart);
        FormatUtil.alignCenter(tblCart, 0, 2, 3);
        FormatUtil.alignRight(tblCart, 4, 5);
        cartCard.add(new JScrollPane(tblCart), BorderLayout.CENTER);

        JPanel cartBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        cartBtns.setOpaque(false);
        JButton btnRemoveItem = UIHelper.createButton("Xóa dòng", UIHelper.DANGER, "✕");
        JButton btnClearCart = UIHelper.createSecondaryButton("Xóa giỏ");
        btnRemoveItem.addActionListener(e -> onRemoveCartItem());
        btnClearCart.addActionListener(e -> clearCart());
        cartBtns.add(btnRemoveItem);
        cartBtns.add(btnClearCart);
        cartCard.add(cartBtns, BorderLayout.SOUTH);

        JPanel payCard = UIHelper.createTitledCard("Thông tin thanh toán");
        JPanel payGrid = new JPanel(new GridBagLayout());
        payGrid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        // Khach hang
        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        payGrid.add(new JLabel("SĐT khách hàng:"), g);
        JPanel custBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        custBox.setOpaque(false);
        custBox.add(txtCustomerPhone);
        JButton btnFindCust = UIHelper.createSecondaryButton("Tra cứu");
        JButton btnClearCust = UIHelper.createSecondaryButton("Bỏ");
        btnFindCust.addActionListener(e -> onLookupCustomer());
        btnClearCust.addActionListener(e -> clearCustomer());
        txtCustomerPhone.addActionListener(e -> onLookupCustomer());
        custBox.add(btnFindCust);
        custBox.add(btnClearCust);
        g.gridx = 1; g.weightx = 1;
        payGrid.add(custBox, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        payGrid.add(new JLabel("Thành viên:"), g);
        lblCustomerInfo.setForeground(UIHelper.PRIMARY_DARK);
        lblCustomerInfo.setFont(lblCustomerInfo.getFont().deriveFont(Font.BOLD));
        g.gridx = 1; g.weightx = 1;
        payGrid.add(lblCustomerInfo, g);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 2;
        chkUsePoints.setOpaque(false);
        chkUsePoints.setEnabled(false);
        chkUsePoints.addActionListener(e -> recalculateTotals());
        payGrid.add(chkUsePoints, g);
        g.gridwidth = 1;

        addPayRow(payGrid, g, 3, "Tổng tiền hàng:", lblSubTotal);
        addPayRow(payGrid, g, 4, "Giảm giá (đổi điểm):", lblDiscount);

        lblGrandTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblGrandTotal.setForeground(UIHelper.DANGER);
        addPayRow(payGrid, g, 5, "CẦN THANH TOÁN:", lblGrandTotal);

        addPayRow(payGrid, g, 6, "Phương thức TT:", cboPaymentMethod);
        addPayRow(payGrid, g, 7, "Tiền khách đưa:", txtCashGiven);

        lblChange.setFont(lblChange.getFont().deriveFont(Font.BOLD, 14f));
        lblChange.setForeground(UIHelper.SUCCESS);
        addPayRow(payGrid, g, 8, "Tiền thừa trả khách:", lblChange);
        addPayRow(payGrid, g, 9, "Ghi chú:", txtNote);

        txtCashGiven.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateChangeLabel(); }
            @Override public void removeUpdate(DocumentEvent e) { updateChangeLabel(); }
            @Override public void changedUpdate(DocumentEvent e) { updateChangeLabel(); }
        });

        JButton btnCheckout = UIHelper.createButton("THANH TOÁN & LƯU HÓA ĐƠN", UIHelper.SUCCESS, "✓");
        btnCheckout.setPreferredSize(new Dimension(260, 40));
        btnCheckout.addActionListener(e -> onCheckout());

        payCard.add(payGrid, BorderLayout.CENTER);
        payCard.add(btnCheckout, BorderLayout.SOUTH);

        rightPanel.add(cartCard, BorderLayout.CENTER);
        rightPanel.add(payCard, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftCard, rightPanel);
        split.setResizeWeight(0.48);
        split.setBorder(null);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIHelper.SURFACE_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topCard = UIHelper.createTitledCard(null);
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Tìm hóa đơn (Mã HĐ / Thu ngân / Khách hàng):"));
        searchBar.add(txtSearchInv);
        JButton btnSearch = UIHelper.createButton("Tìm kiếm", UIHelper.PRIMARY, "⌕");
        JButton btnPdf = UIHelper.createButton("Xuất hóa đơn PDF", UIHelper.DANGER, "P");
        btnSearch.addActionListener(e -> loadInvoiceHistory());
        txtSearchInv.addActionListener(e -> loadInvoiceHistory());
        btnPdf.addActionListener(e -> onExportSelectedInvoicePdf());
        searchBar.add(btnSearch);
        searchBar.add(btnPdf);
        topCard.add(searchBar, BorderLayout.NORTH);

        UIHelper.styleTable(tblInvoices);
        FormatUtil.alignCenter(tblInvoices, 0, 1, 7);
        FormatUtil.alignRight(tblInvoices, 4, 5, 6);
        tblInvoices.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblInvoices.getSelectedRow() >= 0) {
                loadSelectedInvoiceDetails();
            }
        });
        topCard.add(new JScrollPane(tblInvoices), BorderLayout.CENTER);

        JPanel detailCard = UIHelper.createTitledCard("Chi tiết hóa đơn đã chọn");
        UIHelper.styleTable(tblInvDetails);
        FormatUtil.alignCenter(tblInvDetails, 0, 2, 3);
        FormatUtil.alignRight(tblInvDetails, 4, 5);
        detailCard.add(new JScrollPane(tblInvDetails), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topCard, detailCard);
        split.setResizeWeight(0.58);
        split.setBorder(null);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void addPayRow(JPanel panel, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        panel.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        panel.add(comp, g);
    }

    public void refreshData() {
        loadProductsForSale();
        loadInvoiceHistory();
    }

    private void loadProductsForSale() {
        try {
            availableProducts = productDAO.findActiveForSale(txtSearchProd.getText());
            prodModel.setRowCount(0);
            for (Product p : availableProducts) {
                prodModel.addRow(new Object[]{
                        p.getMaSp(), p.getTenSp(), p.getDonViTinh(),
                        FormatUtil.formatNumber(p.getGiaBan()), p.getSoLuongTon()
                });
            }
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải sản phẩm bán hàng", ex);
        }
    }

    private void onAddToCart() {
        int row = tblProducts.getSelectedRow();
        if (row < 0 || row >= availableProducts.size()) {
            UIHelper.showWarning(this, "Vui lòng chọn một sản phẩm để thêm vào giỏ.");
            return;
        }
        Product p = availableProducts.get(row);
        int qty = (Integer) spnQty.getValue();

        InvoiceDetail existing = null;
        for (InvoiceDetail d : cartItems) {
            if (d.getMaSp().equals(p.getMaSp())) {
                existing = d;
                break;
            }
        }
        int newQty = qty + (existing == null ? 0 : existing.getSoLuong());
        if (newQty > p.getSoLuongTon()) {
            UIHelper.showWarning(this, "Số lượng vượt quá tồn kho hiện có (" + p.getSoLuongTon() + " " + p.getDonViTinh() + ").");
            return;
        }
        if (existing != null) {
            existing.setSoLuong(newQty);
        } else {
            cartItems.add(new InvoiceDetail(p.getMaSp(), p.getTenSp(), p.getDonViTinh(), qty, p.getGiaBan()));
        }
        spnQty.setValue(1);
        refreshCartTable();
    }

    private void onRemoveCartItem() {
        int r = tblCart.getSelectedRow();
        if (r >= 0 && r < cartItems.size()) {
            cartItems.remove(r);
            refreshCartTable();
        }
    }

    private void clearCart() {
        cartItems.clear();
        clearCustomer();
        txtCashGiven.setText("");
        txtNote.setText("");
        refreshCartTable();
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        for (InvoiceDetail d : cartItems) {
            cartModel.addRow(new Object[]{
                    d.getMaSp(), d.getTenSp(), d.getDonViTinh(),
                    d.getSoLuong(), FormatUtil.formatNumber(d.getDonGia()),
                    FormatUtil.formatNumber(d.getThanhTien())
            });
        }
        recalculateTotals();
    }

    private void onLookupCustomer() {
        String phone = txtCustomerPhone.getText().trim();
        if (ValidationUtil.isBlank(phone)) {
            UIHelper.showWarning(this, "Nhập số điện thoại khách hàng để tra cứu.");
            return;
        }
        try {
            Customer c = customerDAO.findByPhone(phone);
            if (c == null) {
                UIHelper.showInfo(this, "Không tìm thấy khách hàng thành viên với SĐT: " + phone);
                clearCustomer();
                return;
            }
            selectedCustomer = c;
            lblCustomerInfo.setText(c.getHoTen() + " — " + c.getDiemTichLuy() + " điểm (" + c.getHangThanhVien() + ")");
            chkUsePoints.setEnabled(c.getDiemTichLuy() > 0);
            chkUsePoints.setSelected(false);
            recalculateTotals();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Lỗi tra cứu khách hàng", ex);
        }
    }

    private void clearCustomer() {
        selectedCustomer = null;
        txtCustomerPhone.setText("");
        lblCustomerInfo.setText("Khách vãng lai");
        chkUsePoints.setSelected(false);
        chkUsePoints.setEnabled(false);
        recalculateTotals();
    }

    private BigDecimal computeSubTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (InvoiceDetail d : cartItems) {
            total = total.add(d.getThanhTien());
        }
        return total;
    }

    private int computePointsUsed(BigDecimal subTotal) {
        if (selectedCustomer == null || !chkUsePoints.isSelected() || selectedCustomer.getDiemTichLuy() <= 0) {
            return 0;
        }
        int maxPointsByTotal = subTotal.divide(BigDecimal.valueOf(100)).intValue();
        return Math.min(selectedCustomer.getDiemTichLuy(), maxPointsByTotal);
    }

    private void recalculateTotals() {
        BigDecimal subTotal = computeSubTotal();
        int ptsUsed = computePointsUsed(subTotal);
        BigDecimal discount = BigDecimal.valueOf(ptsUsed * 100L);
        BigDecimal grand = subTotal.subtract(discount).max(BigDecimal.ZERO);

        lblSubTotal.setText(FormatUtil.formatCurrency(subTotal));
        lblDiscount.setText("-" + FormatUtil.formatCurrency(discount));
        lblGrandTotal.setText(FormatUtil.formatCurrency(grand));
        updateChangeLabel();
    }

    private void updateChangeLabel() {
        BigDecimal subTotal = computeSubTotal();
        BigDecimal discount = BigDecimal.valueOf(computePointsUsed(subTotal) * 100L);
        BigDecimal grand = subTotal.subtract(discount).max(BigDecimal.ZERO);

        if (ValidationUtil.isBlank(txtCashGiven.getText())) {
            lblChange.setText("0 đ");
            return;
        }
        try {
            BigDecimal given = ValidationUtil.parseNonNegativeDecimal(txtCashGiven.getText(), "Tiền khách đưa");
            BigDecimal change = given.subtract(grand);
            lblChange.setText(change.compareTo(BigDecimal.ZERO) >= 0
                    ? FormatUtil.formatCurrency(change)
                    : "Thiếu " + FormatUtil.formatCurrency(change.abs()));
        } catch (IllegalArgumentException ex) {
            lblChange.setText("Số không hợp lệ");
        }
    }

    private void onCheckout() {
        if (cartItems.isEmpty()) {
            UIHelper.showWarning(this, "Giỏ hàng đang trống. Vui lòng thêm sản phẩm trước khi thanh toán.");
            return;
        }
        BigDecimal subTotal = computeSubTotal();
        int pointsUsed = computePointsUsed(subTotal);
        BigDecimal discount = BigDecimal.valueOf(pointsUsed * 100L);
        BigDecimal grandTotal = subTotal.subtract(discount).max(BigDecimal.ZERO);

        String method = String.valueOf(cboPaymentMethod.getSelectedItem());
        BigDecimal cashGiven;
        if ("Tiền mặt".equals(method)) {
            if (ValidationUtil.isBlank(txtCashGiven.getText())) {
                cashGiven = grandTotal;
            } else {
                try {
                    cashGiven = ValidationUtil.parseNonNegativeDecimal(txtCashGiven.getText(), "Tiền khách đưa");
                } catch (IllegalArgumentException ex) {
                    UIHelper.showWarning(this, ex.getMessage());
                    return;
                }
            }
            if (cashGiven.compareTo(grandTotal) < 0) {
                UIHelper.showWarning(this, "Tiền khách đưa chưa đủ thanh toán hóa đơn.");
                return;
            }
        } else {
            cashGiven = grandTotal;
        }
        BigDecimal change = cashGiven.subtract(grandTotal);

        Account current = SessionManager.getCurrentAccount();
        Invoice inv = new Invoice();
        inv.setMaHd(invoiceDAO.generateInvoiceCode());
        inv.setMaNv(current.getMaNv());
        inv.setTenNv(current.getHoTenNv());
        if (selectedCustomer != null) {
            inv.setMaKh(selectedCustomer.getMaKh());
            inv.setTenKh(selectedCustomer.getHoTen());
        }
        inv.setTongTienHang(subTotal);
        inv.setGiamGia(discount);
        inv.setThanhToan(grandTotal);
        inv.setTienKhachDua(cashGiven);
        inv.setTienThua(change);
        inv.setPhuongThucTt(method);
        inv.setGhiChu(txtNote.getText().trim());
        inv.setChiTiet(new ArrayList<>(cartItems));

        int pointsEarned = (selectedCustomer != null) ? grandTotal.divide(BigDecimal.valueOf(10000)).intValue() : 0;

        try {
            invoiceDAO.createInvoice(inv, pointsUsed, pointsEarned);
            int opt = JOptionPane.showConfirmDialog(
                    this,
                    "Thanh toán thành công!\nMã hóa đơn: " + inv.getMaHd()
                            + "\nTổng thanh toán: " + FormatUtil.formatCurrency(grandTotal)
                            + (pointsEarned > 0 ? "\nĐiểm tích lũy cộng thêm: +" + pointsEarned + " điểm" : "")
                            + "\n\nBạn có muốn xuất hóa đơn ra file PDF ngay không?",
                    "Hoàn tất thanh toán",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
            );
            if (opt == JOptionPane.YES_OPTION) {
                exportInvoicePdfDialog(inv);
            }
            clearCart();
            refreshData();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Thanh toán thất bại", ex);
        }
    }

    private void loadInvoiceHistory() {
        try {
            invoiceList = invoiceDAO.searchInvoices(txtSearchInv.getText());
            invModel.setRowCount(0);
            for (Invoice inv : invoiceList) {
                invModel.addRow(new Object[]{
                        inv.getMaHd(),
                        FormatUtil.formatDisplayDateTime(inv.getNgayLap()),
                        inv.getTenNv(),
                        inv.getTenKh() == null ? "Khách vãng lai" : inv.getTenKh(),
                        FormatUtil.formatNumber(inv.getTongTienHang()),
                        FormatUtil.formatNumber(inv.getGiamGia()),
                        FormatUtil.formatNumber(inv.getThanhToan()),
                        inv.getPhuongThucTt()
                });
            }
            invDetailModel.setRowCount(0);
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải lịch sử hóa đơn", ex);
        }
    }

    private void loadSelectedInvoiceDetails() {
        int r = tblInvoices.getSelectedRow();
        if (r < 0 || r >= invoiceList.size()) return;
        Invoice inv = invoiceList.get(r);
        try {
            List<InvoiceDetail> details = invoiceDAO.findDetailsByInvoiceId(inv.getMaHd());
            inv.setChiTiet(details);
            invDetailModel.setRowCount(0);
            for (InvoiceDetail d : details) {
                invDetailModel.addRow(new Object[]{
                        d.getMaSp(), d.getTenSp(), d.getDonViTinh(),
                        d.getSoLuong(), FormatUtil.formatNumber(d.getDonGia()),
                        FormatUtil.formatNumber(d.getThanhTien())
                });
            }
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải chi tiết hóa đơn", ex);
        }
    }

    private void onExportSelectedInvoicePdf() {
        int r = tblInvoices.getSelectedRow();
        if (r < 0 || r >= invoiceList.size()) {
            UIHelper.showWarning(this, "Vui lòng chọn một hóa đơn trong danh sách để xuất PDF.");
            return;
        }
        Invoice inv = invoiceList.get(r);
        try {
            inv.setChiTiet(invoiceDAO.findDetailsByInvoiceId(inv.getMaHd()));
            exportInvoicePdfDialog(inv);
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể lấy chi tiết hóa đơn", ex);
        }
    }

    private void exportInvoicePdfDialog(Invoice inv) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(inv.getMaHd() + ".pdf"));
        fc.setFileFilter(new FileNameExtensionFilter("PDF Document (*.pdf)", "pdf"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            if (!f.getName().toLowerCase().endsWith(".pdf")) {
                f = new File(f.getAbsolutePath() + ".pdf");
            }
            try {
                PdfExportUtil.exportInvoice(inv, f);
                UIHelper.showInfo(this, "Xuất hóa đơn PDF thành công:\n" + f.getAbsolutePath());
            } catch (Exception ex) {
                UIHelper.showError(this, "Xuất PDF thất bại: " + ex.getMessage());
            }
        }
    }
}
