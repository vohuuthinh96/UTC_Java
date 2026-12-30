package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * DAO CRUD va tim kiem cho bang danh_muc.
 */
public class CategoryDAO {

    private static final String CODE_PREFIX = "DM";
    // Gioi han 9 chu so de phan so cua ma luon nam trong kieu int
    private static final Pattern CODE_PATTERN = Pattern.compile("^DM(\\d{1,9})$", Pattern.CASE_INSENSITIVE);

    public List<Category> findAll() throws SQLException {
        String sql = "SELECT ma_dm, ten_dm, mo_ta FROM danh_muc ORDER BY ma_dm ASC";
        List<Category> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(rs.getString("ma_dm"), rs.getString("ten_dm"), rs.getString("mo_ta")));
            }
        }
        return list;
    }

    public List<Category> search(String keyword) throws SQLException {
        String sql = "SELECT ma_dm, ten_dm, mo_ta FROM danh_muc WHERE ma_dm LIKE ? OR ten_dm LIKE ? ORDER BY ma_dm ASC";
        List<Category> list = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Category(rs.getString("ma_dm"), rs.getString("ten_dm"), rs.getString("mo_ta")));
                }
            }
        }
        return list;
    }

    /**
     * Sinh ma danh muc ke tiep dang DM01, DM02... bang cach lay so lon nhat hien co + 1.
     * Cac ma nhap tay khong theo dinh dang "DM + so" se duoc bo qua.
     */
    public String generateNextCode() throws SQLException {
        String sql = "SELECT ma_dm FROM danh_muc WHERE ma_dm LIKE ?";
        int maxNumber = 0;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, CODE_PREFIX + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Matcher matcher = CODE_PATTERN.matcher(rs.getString("ma_dm").trim());
                    if (matcher.matches()) {
                        maxNumber = Math.max(maxNumber, Integer.parseInt(matcher.group(1)));
                    }
                }
            }
        }
        return String.format("%s%02d", CODE_PREFIX, maxNumber + 1);
    }

    public boolean existsById(String maDm) throws SQLException {
        String sql = "SELECT 1 FROM danh_muc WHERE ma_dm = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDm.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(Category c) throws SQLException {
        String sql = "INSERT INTO danh_muc (ma_dm, ten_dm, mo_ta) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getMaDm().trim().toUpperCase());
            ps.setString(2, c.getTenDm().trim());
            ps.setString(3, c.getMoTa() == null ? null : c.getMoTa().trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Category c) throws SQLException {
        String sql = "UPDATE danh_muc SET ten_dm = ?, mo_ta = ? WHERE ma_dm = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getTenDm().trim());
            ps.setString(2, c.getMoTa() == null ? null : c.getMoTa().trim());
            ps.setString(3, c.getMaDm().trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String maDm) throws SQLException {
        String sql = "DELETE FROM danh_muc WHERE ma_dm = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDm.trim());
            return ps.executeUpdate() > 0;
        }
    }
}
