package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.model.Account;
import com.minisupermarket.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO quan ly tai khoan dang nhap, phan quyen va doi mat khau.
 */
public class AccountDAO {

    public Account authenticate(String username, String plainPassword) throws SQLException {
        String sql = """
                SELECT tk.ma_tk, tk.ten_dang_nhap, tk.mat_khau_hash, tk.vai_tro, tk.ma_nv, tk.trang_thai,
                       nv.ho_ten, nv.chuc_vu
                FROM tai_khoan tk
                JOIN nhan_vien nv ON tk.ma_nv = nv.ma_nv
                WHERE tk.ten_dang_nhap = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("mat_khau_hash");
                    if (!PasswordUtil.verify(plainPassword, storedHash)) {
                        return null;
                    }
                    Account acc = mapRow(rs);
                    if (!acc.isTrangThai()) {
                        throw new SQLException("Tài khoản đã bị khóa. Vui lòng liên hệ Quản trị viên.");
                    }
                    return acc;
                }
            }
        }
        return null;
    }

    public List<Account> findAll() throws SQLException {
        String sql = """
                SELECT tk.ma_tk, tk.ten_dang_nhap, tk.mat_khau_hash, tk.vai_tro, tk.ma_nv, tk.trang_thai,
                       nv.ho_ten, nv.chuc_vu
                FROM tai_khoan tk
                JOIN nhan_vien nv ON tk.ma_nv = nv.ma_nv
                ORDER BY tk.ma_tk ASC
                """;
        List<Account> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM tai_khoan WHERE ten_dang_nhap = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsByEmployee(String maNv) throws SQLException {
        String sql = "SELECT 1 FROM tai_khoan WHERE ma_nv = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNv.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(Account acc, String plainPassword) throws SQLException {
        String sql = "INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_hash, vai_tro, ma_nv, trang_thai) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, acc.getTenDangNhap().trim());
            ps.setString(2, PasswordUtil.hash(plainPassword));
            ps.setString(3, acc.getVaiTro());
            ps.setString(4, acc.getMaNv());
            ps.setBoolean(5, acc.isTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateRoleAndStatus(int maTk, String vaiTro, boolean trangThai) throws SQLException {
        String sql = "UPDATE tai_khoan SET vai_tro = ?, trang_thai = ? WHERE ma_tk = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vaiTro);
            ps.setBoolean(2, trangThai);
            ps.setInt(3, maTk);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean resetPassword(int maTk, String newPlainPassword) throws SQLException {
        String sql = "UPDATE tai_khoan SET mat_khau_hash = ? WHERE ma_tk = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(newPlainPassword));
            ps.setInt(2, maTk);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean changePassword(int maTk, String oldPlainPassword, String newPlainPassword) throws SQLException {
        String checkSql = "SELECT mat_khau_hash FROM tai_khoan WHERE ma_tk = ?";
        String updateSql = "UPDATE tai_khoan SET mat_khau_hash = ? WHERE ma_tk = ?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setInt(1, maTk);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !PasswordUtil.verify(oldPlainPassword, rs.getString("mat_khau_hash"))) {
                        return false;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, PasswordUtil.hash(newPlainPassword));
                ps.setInt(2, maTk);
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean delete(int maTk) throws SQLException {
        String sql = "DELETE FROM tai_khoan WHERE ma_tk = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTk);
            return ps.executeUpdate() > 0;
        }
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        Account acc = new Account();
        acc.setMaTk(rs.getInt("ma_tk"));
        acc.setTenDangNhap(rs.getString("ten_dang_nhap"));
        acc.setMatKhauHash(rs.getString("mat_khau_hash"));
        acc.setVaiTro(rs.getString("vai_tro"));
        acc.setMaNv(rs.getString("ma_nv"));
        acc.setHoTenNv(rs.getString("ho_ten"));
        acc.setChucVuNv(rs.getString("chuc_vu"));
        acc.setTrangThai(rs.getBoolean("trang_thai"));
        return acc;
    }
}
