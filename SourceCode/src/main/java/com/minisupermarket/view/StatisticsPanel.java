package com.minisupermarket.view;

import com.minisupermarket.dao.StatisticsDAO;
import com.minisupermarket.util.ExcelExportUtil;
import com.minisupermarket.util.FormatUtil;
import com.minisupermarket.util.UIHelper;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Man hinh Thong ke doanh thu theo Ngay / Thang / Nam, Bieu do JFreeChart, Top san pham & Xuat Excel.
 */
public class StatisticsPanel extends JPanel {

    private final StatisticsDAO statsDAO = new StatisticsDAO();

    private final JComboBox<String> cboMode = new JComboBox<>(new String[]{"Theo ngày (14 ngày gần nhất)", "Theo tháng (12 tháng)", "Theo năm"});
    private final JLabel lblTotalRevenue = new JLabel("0 đ");
    private final JPanel chartContainer = new JPanel(new GridLayout(1, 2, 10, 10));

    private final DefaultTableModel revModel;
    private final JTable tblRevenue;
    private final DefaultTableModel topModel;
    private final JTable tblTopProducts;

    public StatisticsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIHelper.SURFACE_BG);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top toolbar
        JPanel toolbar = UIHelper.createTitledCard(null);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        controls.setOpaque(false);
        controls.add(new JLabel("Kỳ thống kê:"));
        controls.add(cboMode);

        JButton btnLoad = UIHelper.createButton("Xem thống kê", UIHelper.PRIMARY, "↻");
        JButton btnExport = UIHelper.createButton("Xuất Excel doanh thu", new Color(21, 128, 61), "↓");
        btnLoad.addActionListener(e -> refreshData());
        cboMode.addActionListener(e -> refreshData());
        btnExport.addActionListener(e -> onExportExcel());

        controls.add(btnLoad);
        controls.add(btnExport);
        controls.add(Box.createHorizontalStrut(20));
        controls.add(new JLabel("Tổng doanh thu kỳ:"));
        lblTotalRevenue.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalRevenue.setForeground(UIHelper.DANGER);
        controls.add(lblTotalRevenue);

        toolbar.add(controls, BorderLayout.CENTER);
        add(toolbar, BorderLayout.NORTH);

        // Center split: Top = Charts, Bottom = Tables
        chartContainer.setOpaque(false);
        chartContainer.setPreferredSize(new Dimension(900, 310));

        revModel = new DefaultTableModel(new String[]{"Kỳ thời gian", "Số hóa đơn", "Doanh thu (VNĐ)"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblRevenue = new JTable(revModel);
        UIHelper.styleTable(tblRevenue);
        FormatUtil.alignCenter(tblRevenue, 0, 1);
        FormatUtil.alignRight(tblRevenue, 2);

        topModel = new DefaultTableModel(new String[]{"Mã SP", "Tên sản phẩm", "Danh mục", "Đã bán", "Doanh thu (VNĐ)"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTopProducts = new JTable(topModel);
        UIHelper.styleTable(tblTopProducts);
        FormatUtil.alignCenter(tblTopProducts, 0, 3);
        FormatUtil.alignRight(tblTopProducts, 4);

        JPanel revCard = UIHelper.createTitledCard("Bảng doanh thu theo kỳ");
        revCard.add(new JScrollPane(tblRevenue), BorderLayout.CENTER);

        JPanel topCard = UIHelper.createTitledCard("Top 10 sản phẩm bán chạy nhất");
        topCard.add(new JScrollPane(tblTopProducts), BorderLayout.CENTER);

        JPanel tablesGrid = new JPanel(new GridLayout(1, 2, 10, 10));
        tablesGrid.setOpaque(false);
        tablesGrid.add(revCard);
        tablesGrid.add(topCard);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, chartContainer, tablesGrid);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    private String getSelectedMode() {
        return switch (cboMode.getSelectedIndex()) {
            case 1 -> "MONTH";
            case 2 -> "YEAR";
            default -> "DAY";
        };
    }

    public void refreshData() {
        try {
            String mode = getSelectedMode();
            List<StatisticsDAO.RevenueRow> rows = statsDAO.getRevenueByPeriod(mode);
            Map<String, BigDecimal> byCategory = statsDAO.getRevenueByCategory();
            List<StatisticsDAO.TopProductRow> topProducts = statsDAO.getTopSellingProducts(10);

            revModel.setRowCount(0);
            DefaultCategoryDataset barData = new DefaultCategoryDataset();
            BigDecimal sum = BigDecimal.ZERO;
            for (StatisticsDAO.RevenueRow r : rows) {
                sum = sum.add(r.revenue());
                revModel.addRow(new Object[]{r.period(), r.invoiceCount(), FormatUtil.formatNumber(r.revenue())});
                barData.addValue(r.revenue().doubleValue(), "Doanh thu", r.period());
            }
            lblTotalRevenue.setText(FormatUtil.formatCurrency(sum));

            topModel.setRowCount(0);
            for (StatisticsDAO.TopProductRow t : topProducts) {
                topModel.addRow(new Object[]{
                        t.maSp(), t.tenSp(), t.tenDm(), t.totalSold(), FormatUtil.formatNumber(t.totalRevenue())
                });
            }

            // Bieu do cot doanh thu
            JFreeChart barChart = ChartFactory.createBarChart(
                    "Biểu đồ Doanh thu", "Kỳ", "VNĐ", barData,
                    PlotOrientation.VERTICAL, false, true, false
            );
            barChart.setBackgroundPaint(Color.WHITE);
            CategoryPlot plot = barChart.getCategoryPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setRangeGridlinePaint(new Color(220, 226, 235));
            if (plot.getRenderer() instanceof BarRenderer br) {
                br.setSeriesPaint(0, UIHelper.PRIMARY);
            }

            // Bieu do tron theo danh muc
            DefaultPieDataset<String> pieData = new DefaultPieDataset<>();
            for (Map.Entry<String, BigDecimal> entry : byCategory.entrySet()) {
                pieData.setValue(entry.getKey(), entry.getValue().doubleValue());
            }
            JFreeChart pieChart = ChartFactory.createPieChart(
                    "Tỷ trọng Doanh thu theo Danh mục", pieData, true, true, false
            );
            pieChart.setBackgroundPaint(Color.WHITE);

            chartContainer.removeAll();
            JPanel barCard = UIHelper.createTitledCard(null);
            barCard.add(new ChartPanel(barChart), BorderLayout.CENTER);
            JPanel pieCard = UIHelper.createTitledCard(null);
            pieCard.add(new ChartPanel(pieChart), BorderLayout.CENTER);
            chartContainer.add(barCard);
            chartContainer.add(pieCard);
            chartContainer.revalidate();
            chartContainer.repaint();
        } catch (Exception ex) {
            UIHelper.showSqlError(this, "Không thể tải dữ liệu thống kê", ex);
        }
    }

    private void onExportExcel() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("ThongKeDoanhThu.xlsx"));
        fc.setFileFilter(new FileNameExtensionFilter("Excel Workbook (*.xlsx)", "xlsx"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            if (!f.getName().toLowerCase().endsWith(".xlsx")) {
                f = new File(f.getAbsolutePath() + ".xlsx");
            }
            try {
                ExcelExportUtil.exportTableToExcel(tblRevenue, "DoanhThu", "BÁO CÁO THỐNG KÊ DOANH THU SIÊU THỊ MINI", f);
                UIHelper.showInfo(this, "Xuất báo cáo Excel thành công:\n" + f.getAbsolutePath());
            } catch (Exception ex) {
                UIHelper.showError(this, "Xuất Excel thất bại: " + ex.getMessage());
            }
        }
    }
}
