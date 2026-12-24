package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.model.Invoice;
import com.minisupermarket.model.InvoiceDetail;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO quan ly hoa don ban hang POS.
 * Su dung JDBC Transaction de dam bao luu hoa don, tru ton kho va cap nhat diem tich luy dong bo.
 */
public class InvoiceDAO {

    public String generateInvoiceCode() {
        return "HD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));
    }

    /**
     * Tao hoa don kem chi tiet trong 1 Transaction duy nhat.
     *
     * @param invoice       Thong tin hoa don va danh sach chi tiet
     * @param pointsUsed    So diem khach hang da doi giam gia
     * @param pointsEarned  So diem khach hang tich them sau don hang
     */
    public void createInvoice(Invoice invoice, int pointsUsed, int pointsEarned) throws SQLException {
        String checkStockSql = "SELECT ten_sp, so_luong_ton FROM san_pham WHERE ma_sp = ? FOR UPDATE";
        String insertHdSql = """
                INSERT INTO hoa_don (ma_hd, ngay_lap, ma_nv, ma_kh, tong_tien_hang, giam_gia,
                                     thanh_toan, tien_khach_dua, tien_thua, phuong_thuc_tt, ghi_chu)
                VALUES (?, NOW(), ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String insertDetailSql = """
                INSERT INTO chi_tiet_hoa_don (ma_hd, ma_sp, so_luong, don_gia, thanh_tien)
                VALUES (?, ?, ?, ?, ?)
                """;
        String deductStockSql = "UPDATE san_pham SET so_luong_ton = so_luong_ton - ? WHERE ma_sp = ?";
        String updatePointsSql = "UPDATE khach_hang SET diem_tich_luy = GREATEST(0, diem_tich_luy - ? + ?) WHERE ma_kh = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Kiem tra ton kho thuc te truoc khi luu
            try (PreparedStatement psCheck = conn.prepareStatement(checkStockSql)) {
                for (InvoiceDetail d : invoice.getChiTiet()) {
                    psCheck.setString(1, d.getMaSp());
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Sản phẩm " + d.getMaSp() + " không tồn tại.");
                        }
                        int ton = rs.getInt("so_luong_ton");
                        if (ton < d.getSoLuong()) {
                            throw new SQLException("Sản phẩm \"" + rs.getString("ten_sp")
                                    + "\" chỉ còn " + ton + " trong kho, không đủ bán " + d.getSoLuong() + ".");
                        }
                    }
                }
            }

            // 2. Luu hoa don chinh
            try (PreparedStatement psHd = conn.prepareStatement(insertHdSql)) {
                psHd.setString(1, invoice.getMaHd());
                psHd.setString(2, invoice.getMaNv());
                if (invoice.getMaKh() != null && !invoice.getMaKh().isEmpty()) {
                    psHd.setString(3, invoice.getMaKh());
                } else {
                    psHd.setNull(3, Types.VARCHAR);
                }
                psHd.setBigDecimal(4, invoice.getTongTienHang());
                psHd.setBigDecimal(5, invoice.getGiamGia());
                psHd.setBigDecimal(6, invoice.getThanhToan());
                psHd.setBigDecimal(7, invoice.getTienKhachDua());
                psHd.setBigDecimal(8, invoice.getTienThua());
                psHd.setString(9, invoice.getPhuongThucTt());
                psHd.setString(10, invoice.getGhiChu());
                psHd.executeUpdate();
            }

            // 3. Luu chi tiet hoa don va tru ton kho
            try (PreparedStatement psDet = conn.prepareStatement(insertDetailSql);
                 PreparedStatement psStock = conn.prepareStatement(deductStockSql)) {
                for (InvoiceDetail d : invoice.getChiTiet()) {
                    psDet.setString(1, invoice.getMaHd());
                    psDet.setString(2, d.getMaSp());
                    psDet.setInt(3, d.getSoLuong());
                    psDet.setBigDecimal(4, d.getDonGia());
                    psDet.setBigDecimal(5, d.getThanhTien());
                    psDet.addBatch();

                    psStock.setInt(1, d.getSoLuong());
                    psStock.setString(2, d.getMaSp());
                    psStock.addBatch();
                }
                psDet.executeBatch();
                psStock.executeBatch();
            }

            // 4. Cap nhat diem tich luy neu co khach hang thanh vien
            if (invoice.getMaKh() != null && !invoice.getMaKh().isEmpty()) {
                try (PreparedStatement psPts = conn.prepareStatement(updatePointsSql)) {
                    psPts.setInt(1, pointsUsed);
                    psPts.setInt(2, pointsEarned);
                    psPts.setString(3, invoice.getMaKh());
                    psPts.executeUpdate();
                }
            }

            conn.commit();
            invoice.setNgayLap(LocalDateTime.now());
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

    public List<Invoice> searchInvoices(String keyword) throws SQLException {
        String sql = """
                SELECT hd.ma_hd, hd.ngay_lap, hd.ma_nv, nv.ho_ten AS ten_nv,
                       hd.ma_kh, kh.ho_ten AS ten_kh,
                       hd.tong_tien_hang, hd.giam_gia, hd.thanh_toan,
                       hd.tien_khach_dua, hd.tien_thua, hd.phuong_thuc_tt, hd.ghi_chu
                FROM hoa_don hd
                JOIN nhan_vien nv ON hd.ma_nv = nv.ma_nv
                LEFT JOIN khach_hang kh ON hd.ma_kh = kh.ma_kh
                WHERE hd.ma_hd LIKE ? OR nv.ho_ten LIKE ? OR COALESCE(kh.ho_ten, 'Khách vãng lai') LIKE ?
                ORDER BY hd.ngay_lap DESC
                """;
        List<Invoice> list = new ArrayList<>();
        String p = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p);
            ps.setString(2, p);
            ps.setString(3, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Invoice inv = new Invoice();
                    inv.setMaHd(rs.getString("ma_hd"));
                    Timestamp ts = rs.getTimestamp("ngay_lap");
                    inv.setNgayLap(ts == null ? null : ts.toLocalDateTime());
                    inv.setMaNv(rs.getString("ma_nv"));
                    inv.setTenNv(rs.getString("ten_nv"));
                    inv.setMaKh(rs.getString("ma_kh"));
                    inv.setTenKh(rs.getString("ten_kh"));
                    inv.setTongTienHang(rs.getBigDecimal("tong_tien_hang"));
                    inv.setGiamGia(rs.getBigDecimal("giam_gia"));
                    inv.setThanhToan(rs.getBigDecimal("thanh_toan"));
                    inv.setTienKhachDua(rs.getBigDecimal("tien_khach_dua"));
                    inv.setTienThua(rs.getBigDecimal("tien_thua"));
                    inv.setPhuongThucTt(rs.getString("phuong_thuc_tt"));
                    inv.setGhiChu(rs.getString("ghi_chu"));
                    list.add(inv);
                }
            }
        }
        return list;
    }

    public List<InvoiceDetail> findDetailsByInvoiceId(String maHd) throws SQLException {
        String sql = """
                SELECT ct.ma_hd, ct.ma_sp, sp.ten_sp, sp.don_vi_tinh, ct.so_luong, ct.don_gia, ct.thanh_tien
                FROM chi_tiet_hoa_don ct
                JOIN san_pham sp ON ct.ma_sp = sp.ma_sp
                WHERE ct.ma_hd = ?
                """;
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
                    d.setDonViTinh(rs.getString("don_vi_tinh"));
                    d.setSoLuong(rs.getInt("so_luong"));
                    d.setDonGia(rs.getBigDecimal("don_gia"));
                    d.setThanhTien(rs.getBigDecimal("thanh_tien"));
                    list.add(d);
                }
            }
        }
        return list;
    }
}
