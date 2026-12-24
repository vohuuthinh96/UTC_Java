package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.model.Invoice;
import com.minisupermarket.model.InvoiceDetail;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class InvoiceDAO {

    public String generateMaHd() {
        return "HD" + new SimpleDateFormat("yyMMddHHmmss").format(new Date());
    }

    public void createInvoice(Invoice inv, List<InvoiceDetail> details) throws SQLException {
        String checkStock = "SELECT so_luong_ton FROM san_pham WHERE ma_sp = ?";
        String insertHd = "INSERT INTO hoa_don (ma_hd, ngay_lap, nguoi_lap, ma_kh, tong_tien) VALUES (?, NOW(), ?, ?, ?)";
        String insertCt = "INSERT INTO chi_tiet_hoa_don (ma_hd, ma_sp, so_luong, don_gia, thanh_tien) VALUES (?, ?, ?, ?, ?)";
        String updateTon = "UPDATE san_pham SET so_luong_ton = so_luong_ton - ? WHERE ma_sp = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Kiem tra ton kho
            try (PreparedStatement psCheck = conn.prepareStatement(checkStock)) {
                for (InvoiceDetail d : details) {
                    psCheck.setString(1, d.getMaSp());
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (!rs.next() || rs.getInt("so_luong_ton") < d.getSoLuong()) {
                            throw new SQLException("Sản phẩm " + d.getTenSp() + " không đủ tồn kho!");
                        }
                    }
                }
            }

            // Luu hoa don
            try (PreparedStatement psHd = conn.prepareStatement(insertHd)) {
                psHd.setString(1, inv.getMaHd());
                psHd.setString(2, inv.getNguoiLap());
                if (inv.getMaKh() == null || inv.getMaKh().isEmpty()) {
                    psHd.setNull(3, Types.VARCHAR);
                } else {
                    psHd.setString(3, inv.getMaKh());
                }
                psHd.setDouble(4, inv.getTongTien());
                psHd.executeUpdate();
            }

            // Luu chi tiet va tru ton kho
            try (PreparedStatement psCt = conn.prepareStatement(insertCt);
                 PreparedStatement psTon = conn.prepareStatement(updateTon)) {
                for (InvoiceDetail d : details) {
                    psCt.setString(1, inv.getMaHd());
                    psCt.setString(2, d.getMaSp());
                    psCt.setInt(3, d.getSoLuong());
                    psCt.setDouble(4, d.getDonGia());
                    psCt.setDouble(5, d.getThanhTien());
                    psCt.executeUpdate();

                    psTon.setInt(1, d.getSoLuong());
                    psTon.setString(2, d.getMaSp());
                    psTon.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignore) {}
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignore) {}
            }
        }
    }

    public List<Invoice> findAll() throws SQLException {
        String sql = "SELECT hd.ma_hd, hd.ngay_lap, hd.nguoi_lap, tk.ho_ten AS ten_nv, hd.ma_kh, kh.ho_ten AS ten_kh, hd.tong_tien "
                + "FROM hoa_don hd "
                + "JOIN tai_khoan tk ON hd.nguoi_lap = tk.ten_dang_nhap "
                + "LEFT JOIN khach_hang kh ON hd.ma_kh = kh.ma_kh "
                + "ORDER BY hd.ngay_lap DESC";
        List<Invoice> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Invoice inv = new Invoice();
                inv.setMaHd(rs.getString("ma_hd"));
                inv.setNgayLap(rs.getTimestamp("ngay_lap"));
                inv.setNguoiLap(rs.getString("nguoi_lap"));
                inv.setTenNguoiLap(rs.getString("ten_nv"));
                inv.setMaKh(rs.getString("ma_kh"));
                inv.setTenKh(rs.getString("ten_kh"));
                inv.setTongTien(rs.getDouble("tong_tien"));
                list.add(inv);
            }
        }
        return list;
    }

    public List<InvoiceDetail> findDetails(String maHd) throws SQLException {
        String sql = "SELECT ct.ma_hd, ct.ma_sp, sp.ten_sp, ct.so_luong, ct.don_gia, ct.thanh_tien "
                + "FROM chi_tiet_hoa_don ct JOIN san_pham sp ON ct.ma_sp = sp.ma_sp WHERE ct.ma_hd = ?";
        List<InvoiceDetail> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHd);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    InvoiceDetail d = new InvoiceDetail();
                    d.setMaHd(rs.getString("ma_hd"));
                    d.setMaSp(rs.getString("ma_sp"));
                    d.setTenSp(rs.getString("ten_sp"));
                    d.setSoLuong(rs.getInt("so_luong"));
                    d.setDonGia(rs.getDouble("don_gia"));
                    d.setThanhTien(rs.getDouble("thanh_tien"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    public List<Object[]> getRevenueStats(boolean byMonth) throws SQLException {
        String expr = byMonth ? "DATE_FORMAT(ngay_lap, '%Y-%m')" : "DATE_FORMAT(ngay_lap, '%d/%m/%Y')";
        String sql = "SELECT " + expr + " AS ky, COUNT(*) AS so_hd, SUM(tong_tien) AS doanh_thu "
                + "FROM hoa_don GROUP BY " + expr + " ORDER BY MIN(ngay_lap) DESC";
        List<Object[]> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{rs.getString("ky"), rs.getInt("so_hd"), rs.getDouble("doanh_thu")});
            }
        }
        return list;
    }
}
