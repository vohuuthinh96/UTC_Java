package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.model.Supplier;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO CRUD va tim kiem cho bang nha_cung_cap.
 */
public class SupplierDAO {

    public List<Supplier> findAll() throws SQLException {
        return search("");
    }

    public List<Supplier> search(String keyword) throws SQLException {
        String sql = """
                SELECT ma_ncc, ten_ncc, so_dien_thoai, email, dia_chi, ghi_chu
                FROM nha_cung_cap
                WHERE ma_ncc LIKE ? OR ten_ncc LIKE ? OR so_dien_thoai LIKE ?
                ORDER BY ma_ncc ASC
                """;
        List<Supplier> list = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Supplier(
                            rs.getString("ma_ncc"),
                            rs.getString("ten_ncc"),
                            rs.getString("so_dien_thoai"),
                            rs.getString("email"),
                            rs.getString("dia_chi"),
                            rs.getString("ghi_chu")
                    ));
                }
            }
        }
        return list;
    }

    public boolean existsById(String maNcc) throws SQLException {
        String sql = "SELECT 1 FROM nha_cung_cap WHERE ma_ncc = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNcc.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(Supplier s) throws SQLException {
        String sql = "INSERT INTO nha_cung_cap (ma_ncc, ten_ncc, so_dien_thoai, email, dia_chi, ghi_chu) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getMaNcc().trim().toUpperCase());
            ps.setString(2, s.getTenNcc().trim());
            ps.setString(3, s.getSoDienThoai().trim());
            ps.setString(4, emptyToNull(s.getEmail()));
            ps.setString(5, emptyToNull(s.getDiaChi()));
            ps.setString(6, emptyToNull(s.getGhiChu()));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Supplier s) throws SQLException {
        String sql = "UPDATE nha_cung_cap SET ten_ncc = ?, so_dien_thoai = ?, email = ?, dia_chi = ?, ghi_chu = ? WHERE ma_ncc = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getTenNcc().trim());
            ps.setString(2, s.getSoDienThoai().trim());
            ps.setString(3, emptyToNull(s.getEmail()));
            ps.setString(4, emptyToNull(s.getDiaChi()));
            ps.setString(5, emptyToNull(s.getGhiChu()));
            ps.setString(6, s.getMaNcc().trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String maNcc) throws SQLException {
        String sql = "DELETE FROM nha_cung_cap WHERE ma_ncc = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNcc.trim());
            return ps.executeUpdate() > 0;
        }
    }

    private String emptyToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }
}
