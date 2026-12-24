package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO CRUD va tim kiem cho bang nhan_vien.
 */
public class EmployeeDAO {

    public List<Employee> findAll() throws SQLException {
        return search("");
    }

    public List<Employee> search(String keyword) throws SQLException {
        String sql = """
                SELECT ma_nv, ho_ten, gioi_tinh, ngay_sinh, so_dien_thoai, email, dia_chi, chuc_vu, luong_co_ban, trang_thai
                FROM nhan_vien
                WHERE ma_nv LIKE ? OR ho_ten LIKE ? OR so_dien_thoai LIKE ? OR chuc_vu LIKE ?
                ORDER BY ma_nv ASC
                """;
        List<Employee> list = new ArrayList<>();
        String p = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p);
            ps.setString(2, p);
            ps.setString(3, p);
            ps.setString(4, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean existsById(String maNv) throws SQLException {
        String sql = "SELECT 1 FROM nhan_vien WHERE ma_nv = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNv.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(Employee e) throws SQLException {
        String sql = """
                INSERT INTO nhan_vien (ma_nv, ho_ten, gioi_tinh, ngay_sinh, so_dien_thoai, email, dia_chi, chuc_vu, luong_co_ban, trang_thai)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getMaNv().trim().toUpperCase());
            ps.setString(2, e.getHoTen().trim());
            ps.setString(3, e.getGioiTinh());
            if (e.getNgaySinh() != null) {
                ps.setDate(4, Date.valueOf(e.getNgaySinh()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            ps.setString(5, e.getSoDienThoai().trim());
            ps.setString(6, emptyToNull(e.getEmail()));
            ps.setString(7, emptyToNull(e.getDiaChi()));
            ps.setString(8, e.getChucVu().trim());
            ps.setBigDecimal(9, e.getLuongCoBan());
            ps.setBoolean(10, e.isTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Employee e) throws SQLException {
        String sql = """
                UPDATE nhan_vien
                SET ho_ten = ?, gioi_tinh = ?, ngay_sinh = ?, so_dien_thoai = ?, email = ?,
                    dia_chi = ?, chuc_vu = ?, luong_co_ban = ?, trang_thai = ?
                WHERE ma_nv = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getHoTen().trim());
            ps.setString(2, e.getGioiTinh());
            if (e.getNgaySinh() != null) {
                ps.setDate(3, Date.valueOf(e.getNgaySinh()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setString(4, e.getSoDienThoai().trim());
            ps.setString(5, emptyToNull(e.getEmail()));
            ps.setString(6, emptyToNull(e.getDiaChi()));
            ps.setString(7, e.getChucVu().trim());
            ps.setBigDecimal(8, e.getLuongCoBan());
            ps.setBoolean(9, e.isTrangThai());
            ps.setString(10, e.getMaNv().trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String maNv) throws SQLException {
        String sql = "DELETE FROM nhan_vien WHERE ma_nv = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNv.trim());
            return ps.executeUpdate() > 0;
        }
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setMaNv(rs.getString("ma_nv"));
        e.setHoTen(rs.getString("ho_ten"));
        e.setGioiTinh(rs.getString("gioi_tinh"));
        Date ns = rs.getDate("ngay_sinh");
        e.setNgaySinh(ns == null ? null : ns.toLocalDate());
        e.setSoDienThoai(rs.getString("so_dien_thoai"));
        e.setEmail(rs.getString("email"));
        e.setDiaChi(rs.getString("dia_chi"));
        e.setChucVu(rs.getString("chuc_vu"));
        e.setLuongCoBan(rs.getBigDecimal("luong_co_ban"));
        e.setTrangThai(rs.getBoolean("trang_thai"));
        return e;
    }

    private String emptyToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }
}
