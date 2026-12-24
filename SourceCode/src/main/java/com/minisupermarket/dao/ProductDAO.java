package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public List<Product> findAll() throws SQLException {
        return search("", "ALL");
    }

    public List<Product> search(String keyword, String maDm) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT sp.ma_sp, sp.ten_sp, sp.ma_dm, dm.ten_dm, sp.don_vi_tinh, sp.gia_ban, sp.so_luong_ton "
                        + "FROM san_pham sp JOIN danh_muc dm ON sp.ma_dm = dm.ma_dm WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (sp.ma_sp LIKE ? OR sp.ten_sp LIKE ?) ");
            String key = "%" + keyword.trim() + "%";
            params.add(key);
            params.add(key);
        }
        if (maDm != null && !maDm.isEmpty() && !"ALL".equals(maDm)) {
            sql.append("AND sp.ma_dm = ? ");
            params.add(maDm);
        }
        sql.append("ORDER BY sp.ma_sp");

        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product p = new Product();
                    p.setMaSp(rs.getString("ma_sp"));
                    p.setTenSp(rs.getString("ten_sp"));
                    p.setMaDm(rs.getString("ma_dm"));
                    p.setTenDm(rs.getString("ten_dm"));
                    p.setDonViTinh(rs.getString("don_vi_tinh"));
                    p.setGiaBan(rs.getDouble("gia_ban"));
                    p.setSoLuongTon(rs.getInt("so_luong_ton"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    public boolean exists(String maSp) throws SQLException {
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
        String sql = "INSERT INTO san_pham (ma_sp, ten_sp, ma_dm, don_vi_tinh, gia_ban, so_luong_ton) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getMaSp().trim().toUpperCase());
            ps.setString(2, p.getTenSp().trim());
            ps.setString(3, p.getMaDm());
            ps.setString(4, p.getDonViTinh().trim());
            ps.setDouble(5, p.getGiaBan());
            ps.setInt(6, p.getSoLuongTon());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Product p) throws SQLException {
        String sql = "UPDATE san_pham SET ten_sp = ?, ma_dm = ?, don_vi_tinh = ?, gia_ban = ?, so_luong_ton = ? WHERE ma_sp = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getTenSp().trim());
            ps.setString(2, p.getMaDm());
            ps.setString(3, p.getDonViTinh().trim());
            ps.setDouble(4, p.getGiaBan());
            ps.setInt(5, p.getSoLuongTon());
            ps.setString(6, p.getMaSp().trim());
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
}
