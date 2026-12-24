package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.model.ImportDetail;
import com.minisupermarket.model.ImportReceipt;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO quan ly phieu nhap kho tu nha cung cap.
 * Su dung JDBC Transaction de luu phieu nhap, chi tiet va tu dong cong ton kho + cap nhat gia nhap.
 */
public class ImportDAO {

    public String generateReceiptCode() {
        return "PN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));
    }

    public void createImportReceipt(ImportReceipt receipt) throws SQLException {
        String insertPnSql = """
                INSERT INTO phieu_nhap (ma_pn, ngay_nhap, ma_nv, ma_ncc, tong_tien, ghi_chu)
                VALUES (?, NOW(), ?, ?, ?, ?)
                """;
        String insertDetailSql = """
                INSERT INTO chi_tiet_phieu_nhap (ma_pn, ma_sp, so_luong, don_gia_nhap, thanh_tien)
                VALUES (?, ?, ?, ?, ?)
                """;
        String addStockSql = "UPDATE san_pham SET so_luong_ton = so_luong_ton + ?, gia_nhap = ? WHERE ma_sp = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psPn = conn.prepareStatement(insertPnSql)) {
                psPn.setString(1, receipt.getMaPn());
                psPn.setString(2, receipt.getMaNv());
                psPn.setString(3, receipt.getMaNcc());
                psPn.setBigDecimal(4, receipt.getTongTien());
                psPn.setString(5, receipt.getGhiChu());
                psPn.executeUpdate();
            }

            try (PreparedStatement psDet = conn.prepareStatement(insertDetailSql);
                 PreparedStatement psStock = conn.prepareStatement(addStockSql)) {
                for (ImportDetail d : receipt.getChiTiet()) {
                    psDet.setString(1, receipt.getMaPn());
                    psDet.setString(2, d.getMaSp());
                    psDet.setInt(3, d.getSoLuong());
                    psDet.setBigDecimal(4, d.getDonGiaNhap());
                    psDet.setBigDecimal(5, d.getThanhTien());
                    psDet.addBatch();

                    psStock.setInt(1, d.getSoLuong());
                    psStock.setBigDecimal(2, d.getDonGiaNhap());
                    psStock.setString(3, d.getMaSp());
                    psStock.addBatch();
                }
                psDet.executeBatch();
                psStock.executeBatch();
            }

            conn.commit();
            receipt.setNgayNhap(LocalDateTime.now());
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignore) {}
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

    public List<ImportReceipt> searchReceipts(String keyword) throws SQLException {
        String sql = """
                SELECT pn.ma_pn, pn.ngay_nhap, pn.ma_nv, nv.ho_ten AS ten_nv,
                       pn.ma_ncc, ncc.ten_ncc, pn.tong_tien, pn.ghi_chu
                FROM phieu_nhap pn
                JOIN nhan_vien nv ON pn.ma_nv = nv.ma_nv
                JOIN nha_cung_cap ncc ON pn.ma_ncc = ncc.ma_ncc
                WHERE pn.ma_pn LIKE ? OR ncc.ten_ncc LIKE ? OR nv.ho_ten LIKE ?
                ORDER BY pn.ngay_nhap DESC
                """;
        List<ImportReceipt> list = new ArrayList<>();
        String p = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p);
            ps.setString(2, p);
            ps.setString(3, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ImportReceipt r = new ImportReceipt();
                    r.setMaPn(rs.getString("ma_pn"));
                    Timestamp ts = rs.getTimestamp("ngay_nhap");
                    r.setNgayNhap(ts == null ? null : ts.toLocalDateTime());
                    r.setMaNv(rs.getString("ma_nv"));
                    r.setTenNv(rs.getString("ten_nv"));
                    r.setMaNcc(rs.getString("ma_ncc"));
                    r.setTenNcc(rs.getString("ten_ncc"));
                    r.setTongTien(rs.getBigDecimal("tong_tien"));
                    r.setGhiChu(rs.getString("ghi_chu"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    public List<ImportDetail> findDetailsByReceiptId(String maPn) throws SQLException {
        String sql = """
                SELECT ct.ma_pn, ct.ma_sp, sp.ten_sp, sp.don_vi_tinh, ct.so_luong, ct.don_gia_nhap, ct.thanh_tien
                FROM chi_tiet_phieu_nhap ct
                JOIN san_pham sp ON ct.ma_sp = sp.ma_sp
                WHERE ct.ma_pn = ?
                """;
        List<ImportDetail> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPn);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ImportDetail d = new ImportDetail();
                    d.setMaPn(rs.getString("ma_pn"));
                    d.setMaSp(rs.getString("ma_sp"));
                    d.setTenSp(rs.getString("ten_sp"));
                    d.setDonViTinh(rs.getString("don_vi_tinh"));
                    d.setSoLuong(rs.getInt("so_luong"));
                    d.setDonGiaNhap(rs.getBigDecimal("don_gia_nhap"));
                    d.setThanhTien(rs.getBigDecimal("thanh_tien"));
                    list.add(d);
                }
            }
        }
        return list;
    }
}
