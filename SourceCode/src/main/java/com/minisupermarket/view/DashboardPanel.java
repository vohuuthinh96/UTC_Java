package com.minisupermarket.view;

import com.minisupermarket.dao.ProductDAO;
import com.minisupermarket.dao.StatisticsDAO;
import com.minisupermarket.model.Product;
import com.minisupermarket.util.FormatUtil;
import com.minisupermarket.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Man hinh Tong quan (Dashboard): hien thi KPI trong ngay va bang canh bao hang sap het / sap het han.
 */
public class DashboardPanel extends JPanel {

    private final StatisticsDAO statsDAO = new StatisticsDAO();
    private final ProductDAO productDAO = new ProductDAO();

    private final JLabel lblTodayRev = new JLabel("0 đ");
    private final JLabel lblTodayInv = new JLabel("0");
    private final JLabel lblTotalProd = new JLabel("0");
    private final JLabel lblLowStock = new JLabel("0");
    private final JLabel lblExpiring = new JLabel("0");
    private final JLabel lblCustomers = new JLabel("0");

    private final DefaultTableModel alertModel;
    private final JTable tblAlerts;

    public DashboardPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIHelper.SURFACE_BG);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        // Top KPI Cards
        JPanel kpiGrid = new JPanel(new GridLayout(2, 3, 12, 12));
        kpiGrid.setOpaque(false);
        kpiGrid.add(createKpiCard("Doanh thu hôm nay", lblTodayRev, new Color(25, 118, 210)));
        kpiGrid.add(createKpiCard("Hóa đơn hôm nay", lblTodayInv, new Color(46, 125, 50)));
        kpiGrid.add(createKpiCard("Sản phẩm đang bán", lblTotalProd, new Color(0, 131, 143)));
        kpiGrid.add(createKpiCard("Sắp hết hàng (<= mức tối thiểu)", lblLowStock, new Color(198, 40, 40)));
        kpiGrid.add(createKpiCard("Sắp hết hạn (<= 30 ngày)", lblExpiring, new Color(230, 81, 0)));
        kpiGrid.add(createKpiCard("Khách hàng thành viên", lblCustomers, new Color(106, 27, 154)));
        add(kpiGrid, BorderLayout.NORTH);

        // Bottom: Alert Table
        JPanel alertCard = UIHelper.createTitledCard("Cảnh báo kho hàng (Sắp hết hàng & Sắp hết hạn sử dụng trong 30 ngày)");
        JButton btnRefresh = UIHelper.createButton("Làm mới (F5)", UIHelper.PRIMARY, "↻");
        btnRefresh.addActionListener(e -> refreshData());
        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topRight.setOpaque(false);
        topRight.add(btnRefresh);

        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setOpaque(false);
        JLabel lblAlertTitle = new JLabel("Cảnh báo kho hàng (Sắp hết hàng & Sắp hết hạn <= 30 ngày)");
        lblAlertTitle.setFont(lblAlertTitle.getFont().deriveFont(Font.BOLD, 14f));
        lblAlertTitle.setForeground(UIHelper.PRIMARY_DARK);
        headerBar.add(lblAlertTitle, BorderLayout.WEST);
        headerBar.add(topRight, BorderLayout.EAST);
        alertCard.removeAll();
        alertCard.add(headerBar, BorderLayout.NORTH);

        alertModel = new DefaultTableModel(
                new String[]{"Mã SP", "Tên sản phẩm", "Danh mục", "Tồn kho", "Mức tối thiểu", "Hạn sử dụng", "Cảnh báo"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblAlerts = new JTable(alertModel);
        UIHelper.styleTable(tblAlerts);
        FormatUtil.alignCenter(tblAlerts, 0, 3, 4, 5);

        // To mau canh bao
        tblAlerts.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String text = value == null ? "" : value.toString();
                    if (text.contains("Hết hạn") || text.contains("Sắp hết hàng")) {
                        c.setForeground(UIHelper.DANGER);
                    } else {
                        c.setForeground(UIHelper.WARNING);
                    }
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
                return c;
            }
        });

        alertCard.add(new JScrollPane(tblAlerts), BorderLayout.CENTER);
        add(alertCard, BorderLayout.CENTER);
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIHelper.CARD_BORDER),
                        new EmptyBorder(14, 16, 14, 16)
                )
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(new Color(90, 100, 115));
        lblTitle.setFont(lblTitle.getFont().deriveFont(Font.PLAIN, 13f));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(accent);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        try {
            StatisticsDAO.DashboardSummary summary = statsDAO.getDashboardSummary();
            lblTodayRev.setText(FormatUtil.formatCurrency(summary.todayRevenue()));
            lblTodayInv.setText(String.valueOf(summary.todayInvoices()));
            lblTotalProd.setText(String.valueOf(summary.totalProducts()));
            lblLowStock.setText(String.valueOf(summary.lowStockCount()));
            lblExpiring.setText(String.valueOf(summary.expiringSoonCount()));
            lblCustomers.setText(String.valueOf(summary.totalCustomers()));

            alertModel.setRowCount(0);
            List<Product> alerts = productDAO.findAlertProducts(30);
            LocalDate today = LocalDate.now();
            for (Product p : alerts) {
                StringBuilder reason = new StringBuilder();
                if (p.getSoLuongTon() <= p.getMucTonToiThieu()) {
                    reason.append("Sắp hết hàng");
                }
                if (p.getHanSuDung() != null && !p.getHanSuDung().isAfter(today.plusDays(30))) {
                    if (reason.length() > 0) reason.append(" + ");
                    reason.append(p.getHanSuDung().isBefore(today) ? "Đã hết hạn!" : "Sắp hết hạn");
                }
                alertModel.addRow(new Object[]{
                        p.getMaSp(), p.getTenSp(), p.getTenDm(),
                        p.getSoLuongTon(), p.getMucTonToiThieu(),
                        FormatUtil.formatDisplayDate(p.getHanSuDung()),
                        reason.toString()
                });
            }
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải dữ liệu tổng quan", ex);
        }
    }
}
