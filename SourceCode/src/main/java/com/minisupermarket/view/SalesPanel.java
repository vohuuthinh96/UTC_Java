package com.minisupermarket.view;

import com.minisupermarket.dao.CustomerDAO;
import com.minisupermarket.dao.InvoiceDAO;
import com.minisupermarket.dao.ProductDAO;
import com.minisupermarket.model.*;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Tab Ban hang va Lich su hoa don don gian.
 */
public class SalesPanel extends JPanel {

    private final Account currentAccount;
    private final ProductDAO productDAO = new ProductDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();

    private final JTextField txtTimSp = new JTextField(14);
    private final JTextField txtSoLuong = new JTextField("1", 5);
    private final JComboBox<Customer> cboKhachHang = new JComboBox<>();
    private final JLabel lblTongTien = new JLabel("Tổng tiền: 0 đ");

    private final DefaultTableModel spModel;
    private final JTable tblSp;
    private List<Product> dsSp = new ArrayList<>();

    private final DefaultTableModel gioModel;
    private final JTable tblGio;
    private final List<InvoiceDetail> gioHang = new ArrayList<>();

    private final DefaultTableModel hdModel;
    private final JTable tblHd;

    public SalesPanel(Account account) {
        this.currentAccount = account;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Phan tren: Trai = Danh sach SP, Phai = Gio hang
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Chọn sản phẩm"));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        searchBar.add(new JLabel("Tìm SP:"));
        searchBar.add(txtTimSp);
        JButton btnTim = new JButton("Tìm");
        btnTim.addActionListener(e -> timKiemSanPham());
        searchBar.add(btnTim);
        leftPanel.add(searchBar, BorderLayout.NORTH);

        spModel = new DefaultTableModel(new String[]{"Mã SP", "Tên sản phẩm", "Giá bán", "Tồn"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSp = new JTable(spModel);
        tblSp.setRowHeight(22);
        leftPanel.add(new JScrollPane(tblSp), BorderLayout.CENTER);

        JPanel addBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        addBar.add(new JLabel("Số lượng:"));
        addBar.add(txtSoLuong);
        JButton btnThemGio = new JButton("Thêm vào giỏ");
        btnThemGio.addActionListener(e -> themVaoGio());
        addBar.add(btnThemGio);
        leftPanel.add(addBar, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Giỏ hàng & Thanh toán"));

        JPanel khBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        khBar.add(new JLabel("Khách hàng:"));
        khBar.add(cboKhachHang);
        rightPanel.add(khBar, BorderLayout.NORTH);

        gioModel = new DefaultTableModel(new String[]{"Mã SP", "Tên sản phẩm", "SL", "Đơn giá", "Thành tiền"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblGio = new JTable(gioModel);
        tblGio.setRowHeight(22);
        rightPanel.add(new JScrollPane(tblGio), BorderLayout.CENTER);

        JPanel payBar = new JPanel(new BorderLayout(6, 4));
        lblTongTien.setFont(new Font("Arial", Font.BOLD, 14));
        payBar.add(lblTongTien, BorderLayout.WEST);

        JPanel payBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnXoaDong = new JButton("Xóa món");
        JButton btnThanhToan = new JButton("Thanh toán");
        btnXoaDong.addActionListener(e -> xoaMonTrongGio());
        btnThanhToan.addActionListener(e -> thanhToan());
        payBtns.add(btnXoaDong);
        payBtns.add(btnThanhToan);
        payBar.add(payBtns, BorderLayout.EAST);
        rightPanel.add(payBar, BorderLayout.SOUTH);

        JSplitPane topSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        topSplit.setResizeWeight(0.48);

        // Phan duoi: Lich su hoa don
        JPanel bottomPanel = new JPanel(new BorderLayout(4, 4));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Danh sách hóa đơn đã lập (nhấn đúp để xem chi tiết)"));
        hdModel = new DefaultTableModel(new String[]{"Mã HĐ", "Ngày lập", "Người lập", "Khách hàng", "Tổng tiền"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHd = new JTable(hdModel);
        tblHd.setRowHeight(22);
        tblHd.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tblHd.getSelectedRow() >= 0) {
                    xemChiTietHoaDon(hdModel.getValueAt(tblHd.getSelectedRow(), 0).toString());
                }
            }
        });
        bottomPanel.add(new JScrollPane(tblHd), BorderLayout.CENTER);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topSplit, bottomPanel);
        mainSplit.setResizeWeight(0.62);
        add(mainSplit, BorderLayout.CENTER);
    }

    public void loadData() {
        taiSanPham();
        taiKhachHang();
        taiHoaDon();
    }

    private void taiSanPham() {
        napSanPham(false);
    }

    private void timKiemSanPham() {
        napSanPham(true);
    }

    private void napSanPham(boolean thongBaoKhiKhongTimThay) {
        try {
            String tuKhoa = txtTimSp.getText();
            dsSp = productDAO.search(tuKhoa, "ALL");
            spModel.setRowCount(0);
            for (Product p : dsSp) {
                spModel.addRow(new Object[]{
                        p.getMaSp(), p.getTenSp(), ValidationUtil.formatMoney(p.getGiaBan()), p.getSoLuongTon()
                });
            }
            if (thongBaoKhiKhongTimThay && dsSp.isEmpty() && !ValidationUtil.isEmpty(tuKhoa)) {
                ValidationUtil.showNotFound(this, "Không tìm thấy dữ liệu phù hợp với từ khóa đã nhập.");
            }
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Lỗi tải sản phẩm", ex);
        }
    }

    private void taiKhachHang() {
        try {
            cboKhachHang.removeAllItems();
            cboKhachHang.addItem(new Customer("", "Khách vãng lai", "", ""));
            for (Customer c : customerDAO.findAll()) {
                cboKhachHang.addItem(c);
            }
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Lỗi tải khách hàng", ex);
        }
    }

    private void taiHoaDon() {
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            hdModel.setRowCount(0);
            for (Invoice hd : invoiceDAO.findAll()) {
                hdModel.addRow(new Object[]{
                        hd.getMaHd(),
                        hd.getNgayLap() == null ? "" : fmt.format(hd.getNgayLap()),
                        hd.getTenNguoiLap(),
                        hd.getTenKh() == null ? "Khách vãng lai" : hd.getTenKh(),
                        ValidationUtil.formatMoney(hd.getTongTien())
                });
            }
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Lỗi tải lịch sử hóa đơn", ex);
        }
    }

    private void themVaoGio() {
        int r = tblSp.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm bên trái!");
            return;
        }
        int sl;
        try {
            sl = Integer.parseInt(txtSoLuong.getText().trim());
            if (sl <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên lớn hơn 0!");
            return;
        }

        Product p = dsSp.get(r);
        for (InvoiceDetail d : gioHang) {
            if (d.getMaSp().equals(p.getMaSp())) {
                if (d.getSoLuong() + sl > p.getSoLuongTon()) {
                    JOptionPane.showMessageDialog(this, "Số lượng vượt quá tồn kho (" + p.getSoLuongTon() + ")!");
                    return;
                }
                d.setSoLuong(d.getSoLuong() + sl);
                capNhatGioHang();
                return;
            }
        }
        if (sl > p.getSoLuongTon()) {
            JOptionPane.showMessageDialog(this, "Số lượng vượt quá tồn kho (" + p.getSoLuongTon() + ")!");
            return;
        }
        gioHang.add(new InvoiceDetail(p.getMaSp(), p.getTenSp(), sl, p.getGiaBan()));
        capNhatGioHang();
    }

    private void xoaMonTrongGio() {
        int r = tblGio.getSelectedRow();
        if (r >= 0) {
            gioHang.remove(r);
            capNhatGioHang();
        }
    }

    private void capNhatGioHang() {
        gioModel.setRowCount(0);
        double tong = 0;
        for (InvoiceDetail d : gioHang) {
            tong += d.getThanhTien();
            gioModel.addRow(new Object[]{
                    d.getMaSp(), d.getTenSp(), d.getSoLuong(),
                    ValidationUtil.formatMoney(d.getDonGia()),
                    ValidationUtil.formatMoney(d.getThanhTien())
            });
        }
        lblTongTien.setText("Tổng tiền: " + ValidationUtil.formatMoney(tong));
    }

    private void thanhToan() {
        if (gioHang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng đang trống!");
            return;
        }
        double tong = 0;
        for (InvoiceDetail d : gioHang) tong += d.getThanhTien();

        Invoice inv = new Invoice();
        inv.setMaHd(invoiceDAO.generateMaHd());
        inv.setNguoiLap(currentAccount.getTenDangNhap());
        Customer kh = (Customer) cboKhachHang.getSelectedItem();
        if (kh != null && !ValidationUtil.isEmpty(kh.getMaKh())) {
            inv.setMaKh(kh.getMaKh());
        }
        inv.setTongTien(tong);

        try {
            invoiceDAO.createInvoice(inv, gioHang);
            JOptionPane.showMessageDialog(this,
                    "Thanh toán thành công!\nMã hóa đơn: " + inv.getMaHd()
                            + "\nTổng tiền: " + ValidationUtil.formatMoney(tong));
            gioHang.clear();
            capNhatGioHang();
            taiSanPham();
            taiHoaDon();
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Thanh toán thất bại", ex);
        }
    }

    private void xemChiTietHoaDon(String maHd) {
        try {
            List<InvoiceDetail> list = invoiceDAO.findDetails(maHd);
            StringBuilder sb = new StringBuilder("CHI TIẾT HÓA ĐƠN: " + maHd + "\n");
            sb.append("--------------------------------------------------\n");
            double sum = 0;
            for (InvoiceDetail d : list) {
                sum += d.getThanhTien();
                sb.append(String.format("%s - %s | SL: %d x %s = %s\n",
                        d.getMaSp(), d.getTenSp(), d.getSoLuong(),
                        ValidationUtil.formatMoney(d.getDonGia()),
                        ValidationUtil.formatMoney(d.getThanhTien())));
            }
            sb.append("--------------------------------------------------\n");
            sb.append("TỔNG CỘNG: ").append(ValidationUtil.formatMoney(sum));
            JTextArea area = new JTextArea(sb.toString(), 12, 46);
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Chi tiết hóa đơn", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Không thể xem chi tiết hóa đơn", ex);
        }
    }
}
