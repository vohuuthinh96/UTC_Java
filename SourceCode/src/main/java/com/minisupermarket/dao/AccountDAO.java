package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.model.Account;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public Account login(String username, String password) throws SQLException {
        String sql = "SELECT ten_dang_nhap, mat_khau, ho_ten, vai_tro FROM tai_khoan WHERE ten_dang_nhap = ? AND mat_khau = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                            rs.getString("ten_dang_nhap"),
                            rs.getString("mat_khau"),
                            rs.getString("ho_ten"),
                            rs.getString("vai_tro")
                    );
                }
            }
        }
        return null;
    }

    public List<Account> findAll() throws SQLException {
        String sql = "SELECT ten_dang_nhap, mat_khau, ho_ten, vai_tro FROM tai_khoan ORDER BY ten_dang_nhap";
        List<Account> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Account(
                        rs.getString("ten_dang_nhap"),
                        rs.getString("mat_khau"),
                        rs.getString("ho_ten"),
                        rs.getString("vai_tro")
                ));
            }
        }
        return list;
    }

    public boolean exists(String username) throws SQLException {
        String sql = "SELECT 1 FROM tai_khoan WHERE ten_dang_nhap = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(Account acc) throws SQLException {
        String sql = "INSERT INTO tai_khoan (ten_dang_nhap, mat_khau, ho_ten, vai_tro) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, acc.getTenDangNhap().trim());
            ps.setString(2, acc.getMatKhau());
            ps.setString(3, acc.getHoTen().trim());
            ps.setString(4, acc.getVaiTro());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Account acc) throws SQLException {
        String sql = "UPDATE tai_khoan SET mat_khau = ?, ho_ten = ?, vai_tro = ? WHERE ten_dang_nhap = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, acc.getMatKhau());
            ps.setString(2, acc.getHoTen().trim());
            ps.setString(3, acc.getVaiTro());
            ps.setString(4, acc.getTenDangNhap().trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean changePassword(String username, String oldPass, String newPass) throws SQLException {
        String sql = "UPDATE tai_khoan SET mat_khau = ? WHERE ten_dang_nhap = ? AND mat_khau = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPass);
            ps.setString(2, username);
            ps.setString(3, oldPass);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String username) throws SQLException {
        String sql = "DELETE FROM tai_khoan WHERE ten_dang_nhap = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            return ps.executeUpdate() > 0;
        }
    }
}
