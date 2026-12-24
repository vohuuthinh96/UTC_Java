package com.minisupermarket.view;

import com.minisupermarket.dao.InvoiceDAO;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Tab Thong ke doanh thu dang bang don gian theo Ngay / Thang.
 */
public class StatsPanel extends JPanel {

    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final JComboBox<String> cboLoai = new JComboBox<>(new String[]{"Thống kê theo ngày", "Thống kê theo tháng"});
    private final JLabel lblTong = new JLabel("Tổng doanh thu: 0 đ");
    private final DefaultTableModel model;

    public StatsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        top.setBorder(BorderFactory.createTitledBorder("Tùy chọn thống kê"));
        top.add(new JLabel("Chế độ:"));
        top.add(cboLoai);
        JButton btnXem = new JButton("Xem thống kê");
        btnXem.addActionListener(e -> loadData());
        cboLoai.addActionListener(e -> loadData());
        top.add(btnXem);

        lblTong.setFont(new Font("Arial", Font.BOLD, 14));
        top.add(new JLabel("     "));
        top.add(lblTong);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Thời gian", "Số hóa đơn", "Doanh thu"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void loadData() {
        try {
            boolean byMonth = cboLoai.getSelectedIndex() == 1;
            List<Object[]> rows = invoiceDAO.getRevenueStats(byMonth);
            model.setRowCount(0);
            double sum = 0;
            for (Object[] r : rows) {
                double dt = (Double) r[2];
                sum += dt;
                model.addRow(new Object[]{r[0], r[1], ValidationUtil.formatMoney(dt)});
            }
            lblTong.setText("Tổng doanh thu: " + ValidationUtil.formatMoney(sum));
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Lỗi thống kê doanh thu", ex);
        }
    }
}
