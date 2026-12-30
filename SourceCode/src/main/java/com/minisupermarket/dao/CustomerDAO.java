package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO CRUD va tra cuu khach hang thanh vien theo so dien thoai.
 */
public class CustomerDAO {

    public List<Customer> findAll() throws SQLException {
        return search("");
    }

    public List<Customer> search(String keyword) throws SQLException {
        String sql = """
                SELECT ma_kh, ho_ten, so_dien_thoai, email, dia_chi, diem_tich_luy, ngay_tham_gia
                FROM khach_hang
                WHERE ma_kh LIKE ? OR ho_ten LIKE ? OR so_dien_thoai LIKE ?
                ORDER BY ma_kh ASC
                """;
        List<Customer> list = new ArrayList<>();
        String p = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p);
            ps.setString(2, p);
            ps.setString(3, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Customer findByPhone(String phone) throws SQLException {
        String sql = "SELECT ma_kh, ho_ten, so_dien_thoai, email, dia_chi, diem_tich_luy, ngay_tham_gia FROM khach_hang WHERE so_dien_thoai = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsById(String maKh) throws SQLException {
        return findById(maKh) != null;
    }

    public Customer findById(String maKh) throws SQLException {
        String sql = "SELECT ma_kh, ho_ten, so_dien_thoai, email, dia_chi, diem_tich_luy, ngay_tham_gia FROM khach_hang WHERE ma_kh = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKh.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean insert(Customer c) throws SQLException {
        String sql = "INSERT INTO khach_hang (ma_kh, ho_ten, so_dien_thoai, email, dia_chi, diem_tich_luy) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getMaKh().trim().toUpperCase());
            ps.setString(2, c.getHoTen().trim());
            ps.setString(3, c.getSoDienThoai().trim());
            ps.setString(4, emptyToNull(c.getEmail()));
            ps.setString(5, emptyToNull(c.getDiaChi()));
            ps.setInt(6, c.getDiemTichLuy());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Customer c) throws SQLException {
        String sql = "UPDATE khach_hang SET ho_ten = ?, so_dien_thoai = ?, email = ?, dia_chi = ?, diem_tich_luy = ? WHERE ma_kh = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getHoTen().trim());
            ps.setString(2, c.getSoDienThoai().trim());
            ps.setString(3, emptyToNull(c.getEmail()));
            ps.setString(4, emptyToNull(c.getDiaChi()));
            ps.setInt(5, c.getDiemTichLuy());
            ps.setString(6, c.getMaKh().trim());
            return ps.executeUpdate() > 0;
        }
    }

    /** Cap nhat thong tin lien he, giu nguyen diem tich luy hien tai. */
    public boolean updateContactInfo(Customer c) throws SQLException {
        String sql = "UPDATE khach_hang SET ho_ten = ?, so_dien_thoai = ?, email = ?, dia_chi = ? WHERE ma_kh = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getHoTen().trim());
            ps.setString(2, c.getSoDienThoai().trim());
            ps.setString(3, emptyToNull(c.getEmail()));
            ps.setString(4, emptyToNull(c.getDiaChi()));
            ps.setString(5, c.getMaKh().trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String maKh) throws SQLException {
        String sql = "DELETE FROM khach_hang WHERE ma_kh = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKh.trim());
            return ps.executeUpdate() > 0;
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setMaKh(rs.getString("ma_kh"));
        c.setHoTen(rs.getString("ho_ten"));
        c.setSoDienThoai(rs.getString("so_dien_thoai"));
        c.setEmail(rs.getString("email"));
        c.setDiaChi(rs.getString("dia_chi"));
        c.setDiemTichLuy(rs.getInt("diem_tich_luy"));
        Date d = rs.getDate("ngay_tham_gia");
        c.setNgayThamGia(d == null ? null : d.toLocalDate());
        return c;
    }

    private String emptyToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }
}
