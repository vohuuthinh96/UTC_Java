package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO phuc vu Dashboard tong quan va Thong ke doanh thu / Top san pham ban chay.
 */
public class StatisticsDAO {

    public record DashboardSummary(
            BigDecimal todayRevenue,
            int todayInvoices,
            int totalProducts,
            int lowStockCount,
            int expiringSoonCount,
            int totalCustomers
    ) {}

    public record RevenueRow(String period, int invoiceCount, BigDecimal revenue) {}

    public record TopProductRow(String maSp, String tenSp, String tenDm, int totalSold, BigDecimal totalRevenue) {}

    public DashboardSummary getDashboardSummary() throws SQLException {
        BigDecimal todayRev = BigDecimal.ZERO;
        int todayInv = 0;
        int totalProd = 0;
        int lowStock = 0;
        int expiring = 0;
        int totalCust = 0;

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(SUM(thanh_toan), 0), COUNT(*) FROM hoa_don WHERE DATE(ngay_lap) = CURRENT_DATE");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    todayRev = rs.getBigDecimal(1);
                    todayInv = rs.getInt(2);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    """
                    SELECT COUNT(*),
                           SUM(CASE WHEN so_luong_ton <= muc_ton_toi_thieu THEN 1 ELSE 0 END),
                           SUM(CASE WHEN han_su_dung IS NOT NULL AND han_su_dung <= DATE_ADD(CURRENT_DATE, INTERVAL 30 DAY) THEN 1 ELSE 0 END)
                    FROM san_pham WHERE trang_thai = 1
                    """);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalProd = rs.getInt(1);
                    lowStock = rs.getInt(2);
                    expiring = rs.getInt(3);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM khach_hang");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalCust = rs.getInt(1);
                }
            }
        }
        return new DashboardSummary(todayRev, todayInv, totalProd, lowStock, expiring, totalCust);
    }

    /**
     * Thong ke doanh thu theo ngay / thang / nam.
     *
     * @param mode "DAY", "MONTH", hoac "YEAR"
     */
    public List<RevenueRow> getRevenueByPeriod(String mode) throws SQLException {
        String groupExpr;
        String limitClause;
        switch (mode) {
            case "MONTH" -> {
                groupExpr = "DATE_FORMAT(ngay_lap, '%Y-%m')";
                limitClause = "LIMIT 12";
            }
            case "YEAR" -> {
                groupExpr = "DATE_FORMAT(ngay_lap, '%Y')";
                limitClause = "LIMIT 5";
            }
            default -> {
                groupExpr = "DATE_FORMAT(ngay_lap, '%d/%m/%Y')";
                limitClause = "LIMIT 14";
            }
        }

        String sql = "SELECT " + groupExpr + " AS ky, COUNT(*) AS so_hd, COALESCE(SUM(thanh_toan), 0) AS doanh_thu, "
                + "MIN(ngay_lap) AS min_date "
                + "FROM hoa_don GROUP BY " + groupExpr + " ORDER BY min_date ASC " + limitClause;

        List<RevenueRow> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new RevenueRow(
                        rs.getString("ky"),
                        rs.getInt("so_hd"),
                        rs.getBigDecimal("doanh_thu")
                ));
            }
        }
        return list;
    }

    public List<TopProductRow> getTopSellingProducts(int limit) throws SQLException {
        String sql = """
                SELECT sp.ma_sp, sp.ten_sp, dm.ten_dm,
                       SUM(ct.so_luong) AS tong_sl,
                       SUM(ct.thanh_tien) AS tong_dt
                FROM chi_tiet_hoa_don ct
                JOIN san_pham sp ON ct.ma_sp = sp.ma_sp
                JOIN danh_muc dm ON sp.ma_dm = dm.ma_dm
                GROUP BY sp.ma_sp, sp.ten_sp, dm.ten_dm
                ORDER BY tong_dt DESC
                LIMIT ?
                """;
        List<TopProductRow> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TopProductRow(
                            rs.getString("ma_sp"),
                            rs.getString("ten_sp"),
                            rs.getString("ten_dm"),
                            rs.getInt("tong_sl"),
                            rs.getBigDecimal("tong_dt")
                    ));
                }
            }
        }
        return list;
    }

    public Map<String, BigDecimal> getRevenueByCategory() throws SQLException {
        String sql = """
                SELECT dm.ten_dm, COALESCE(SUM(ct.thanh_tien), 0) AS tong_dt
                FROM chi_tiet_hoa_don ct
                JOIN san_pham sp ON ct.ma_sp = sp.ma_sp
                JOIN danh_muc dm ON sp.ma_dm = dm.ma_dm
                GROUP BY dm.ten_dm
                ORDER BY tong_dt DESC
                """;
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("ten_dm"), rs.getBigDecimal("tong_dt"));
            }
        }
        return map;
    }
}
