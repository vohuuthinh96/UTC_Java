package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.model.Product;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO CRUD, tim kiem nhieu dieu kien va canh bao ton kho/han su dung cho bang san_pham.
 */
public class ProductDAO {

    private static final String BASE_SELECT = """
            SELECT sp.ma_sp, sp.ma_vach, sp.ten_sp, sp.ma_dm, dm.ten_dm,
                   sp.ma_ncc, ncc.ten_ncc, sp.don_vi_tinh, sp.gia_nhap, sp.gia_ban,
                   sp.so_luong_ton, sp.muc_ton_toi_thieu, sp.han_su_dung, sp.hinh_anh, sp.trang_thai
            FROM san_pham sp
            JOIN danh_muc dm ON sp.ma_dm = dm.ma_dm
            JOIN nha_cung_cap ncc ON sp.ma_ncc = ncc.ma_ncc
            """;

    public List<Product> findAll() throws SQLException {
        return search(null, null, null, null, false);
    }

    public List<Product> findActiveForSale(String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        sql.append(" WHERE sp.trang_thai = 1 AND sp.so_luong_ton > 0");
        boolean hasKw = keyword != null && !keyword.trim().isEmpty();
        if (hasKw) {
            sql.append(" AND (sp.ma_sp LIKE ? OR sp.ma_vach LIKE ? OR sp.ten_sp LIKE ?)");
        }
        sql.append(" ORDER BY sp.ten_sp ASC");

        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (hasKw) {
                String p = "%" + keyword.trim() + "%";
                ps.setString(1, p);
                ps.setString(2, p);
                ps.setString(3, p);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Tim kiem ket hop nhieu dieu kien: tu khoa (ma/ten/ma vach), danh muc, khoang gia ban, chi sap het hang.
     */
    public List<Product> search(String keyword, String maDm, BigDecimal minPrice, BigDecimal maxPrice, boolean lowStockOnly)
            throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (sp.ma_sp LIKE ? OR sp.ten_sp LIKE ? OR sp.ma_vach LIKE ?)");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (maDm != null && !maDm.trim().isEmpty() && !"ALL".equals(maDm)) {
            sql.append(" AND sp.ma_dm = ?");
            params.add(maDm.trim());
        }
        if (minPrice != null) {
            sql.append(" AND sp.gia_ban >= ?");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append(" AND sp.gia_ban <= ?");
            params.add(maxPrice);
        }
        if (lowStockOnly) {
            sql.append(" AND sp.so_luong_ton <= sp.muc_ton_toi_thieu");
        }
        sql.append(" ORDER BY sp.ma_sp ASC");

        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Product> findAlertProducts(int daysBeforeExpire) throws SQLException {
        String sql = BASE_SELECT + """
                WHERE sp.trang_thai = 1
                  AND (sp.so_luong_ton <= sp.muc_ton_toi_thieu
                       OR (sp.han_su_dung IS NOT NULL AND sp.han_su_dung <= DATE_ADD(CURRENT_DATE, INTERVAL ? DAY)))
                ORDER BY sp.so_luong_ton ASC, sp.han_su_dung ASC
                """;
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, daysBeforeExpire);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean existsById(String maSp) throws SQLException {
        String sql = "SELECT 1 FROM san_pham WHERE ma_sp = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSp.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(Product p) throws SQLException {
        String sql = """
                INSERT INTO san_pham (ma_sp, ma_vach, ten_sp, ma_dm, ma_ncc, don_vi_tinh,
                                      gia_nhap, gia_ban, so_luong_ton, muc_ton_toi_thieu,
                                      han_su_dung, hinh_anh, trang_thai)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getMaSp().trim().toUpperCase());
            ps.setString(2, emptyToNull(p.getMaVach()));
            ps.setString(3, p.getTenSp().trim());
            ps.setString(4, p.getMaDm());
            ps.setString(5, p.getMaNcc());
            ps.setString(6, p.getDonViTinh().trim());
            ps.setBigDecimal(7, p.getGiaNhap());
            ps.setBigDecimal(8, p.getGiaBan());
            ps.setInt(9, p.getSoLuongTon());
            ps.setInt(10, p.getMucTonToiThieu());
            if (p.getHanSuDung() != null) {
                ps.setDate(11, Date.valueOf(p.getHanSuDung()));
            } else {
                ps.setNull(11, Types.DATE);
            }
            ps.setString(12, emptyToNull(p.getHinhAnh()));
            ps.setBoolean(13, p.isTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Product p) throws SQLException {
        String sql = """
                UPDATE san_pham
                SET ma_vach = ?, ten_sp = ?, ma_dm = ?, ma_ncc = ?, don_vi_tinh = ?,
                    gia_nhap = ?, gia_ban = ?, so_luong_ton = ?, muc_ton_toi_thieu = ?,
                    han_su_dung = ?, hinh_anh = ?, trang_thai = ?
                WHERE ma_sp = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emptyToNull(p.getMaVach()));
            ps.setString(2, p.getTenSp().trim());
            ps.setString(3, p.getMaDm());
            ps.setString(4, p.getMaNcc());
            ps.setString(5, p.getDonViTinh().trim());
            ps.setBigDecimal(6, p.getGiaNhap());
            ps.setBigDecimal(7, p.getGiaBan());
            ps.setInt(8, p.getSoLuongTon());
            ps.setInt(9, p.getMucTonToiThieu());
            if (p.getHanSuDung() != null) {
                ps.setDate(10, Date.valueOf(p.getHanSuDung()));
            } else {
                ps.setNull(10, Types.DATE);
            }
            ps.setString(11, emptyToNull(p.getHinhAnh()));
            ps.setBoolean(12, p.isTrangThai());
            ps.setString(13, p.getMaSp().trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String maSp) throws SQLException {
        String sql = "DELETE FROM san_pham WHERE ma_sp = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSp.trim());
            return ps.executeUpdate() > 0;
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setMaSp(rs.getString("ma_sp"));
        p.setMaVach(rs.getString("ma_vach"));
        p.setTenSp(rs.getString("ten_sp"));
        p.setMaDm(rs.getString("ma_dm"));
        p.setTenDm(rs.getString("ten_dm"));
        p.setMaNcc(rs.getString("ma_ncc"));
        p.setTenNcc(rs.getString("ten_ncc"));
        p.setDonViTinh(rs.getString("don_vi_tinh"));
        p.setGiaNhap(rs.getBigDecimal("gia_nhap"));
        p.setGiaBan(rs.getBigDecimal("gia_ban"));
        p.setSoLuongTon(rs.getInt("so_luong_ton"));
        p.setMucTonToiThieu(rs.getInt("muc_ton_toi_thieu"));
        Date hsd = rs.getDate("han_su_dung");
        p.setHanSuDung(hsd == null ? null : hsd.toLocalDate());
        p.setHinhAnh(rs.getString("hinh_anh"));
        p.setTrangThai(rs.getBoolean("trang_thai"));
        return p;
    }

    private String emptyToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }
}
