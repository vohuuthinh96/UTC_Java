package com.minisupermarket.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Lop ket noi co so du lieu MySQL qua JDBC.
 */
public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/quan_ly_sieu_thi_mini"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
