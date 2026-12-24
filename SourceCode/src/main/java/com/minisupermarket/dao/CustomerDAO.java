package com.minisupermarket.dao;

import com.minisupermarket.database.DBConnection;
import com.minisupermarket.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public List<Customer> findAll() throws SQLException {
        return search("");
    }

    public List<Customer> search(String keyword) throws SQLException {
        String sql = "SELECT ma_kh, ho_ten, so_dien_thoai, dia_chi FROM khach_hang "
                + "WHERE ma_kh LIKE ? OR ho_ten LIKE ? OR so_dien_thoai LIKE ? ORDER BY ma_kh";
        List<Customer> list = new ArrayList<>();
        String key = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Customer(
                            rs.getString("ma_kh"),
                            rs.getString("ho_ten"),
                            rs.getString("so_dien_thoai"),
                            rs.getString("dia_chi")
                    ));
                }
            }
        }
        return list;
    }

    public boolean exists(String maKh) throws SQLException {
        String sql = "SELECT 1 FROM khach_hang WHERE ma_kh = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKh.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(Customer c) throws SQLException {
        String sql = "INSERT INTO khach_hang (ma_kh, ho_ten, so_dien_thoai, dia_chi) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getMaKh().trim().toUpperCase());
            ps.setString(2, c.getHoTen().trim());
            ps.setString(3, c.getSoDienThoai().trim());
            ps.setString(4, c.getDiaChi() == null ? "" : c.getDiaChi().trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Customer c) throws SQLException {
        String sql = "UPDATE khach_hang SET ho_ten = ?, so_dien_thoai = ?, dia_chi = ? WHERE ma_kh = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getHoTen().trim());
            ps.setString(2, c.getSoDienThoai().trim());
            ps.setString(3, c.getDiaChi() == null ? "" : c.getDiaChi().trim());
            ps.setString(4, c.getMaKh().trim());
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
}
