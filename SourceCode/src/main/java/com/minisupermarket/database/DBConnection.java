package com.minisupermarket.database;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Lop quan ly ket noi Co so du lieu MySQL thong qua JDBC.
 * Ho tro doc/luu cau hinh tu file config.properties ben ngoai de de dang trien khai tren nhieu may.
 */
public class DBConnection {

    private static final String EXTERNAL_CONFIG_FILE = "db_config.properties";
    private static final String DEFAULT_RESOURCE_CONFIG = "/config.properties";

    private static String host = "localhost";
    private static String port = "3306";
    private static String dbName = "quan_ly_sieu_thi_mini";
    private static String user = "root";
    private static String password = "";

    static {
        loadConfig();
    }

    public static void loadConfig() {
        Properties props = new Properties();
        File external = new File(EXTERNAL_CONFIG_FILE);
        if (external.exists() && external.isFile()) {
            try (FileInputStream fis = new FileInputStream(external)) {
                props.load(fis);
            } catch (IOException e) {
                System.err.println("Khong the doc file db_config.properties: " + e.getMessage());
            }
        } else {
            try (InputStream is = DBConnection.class.getResourceAsStream(DEFAULT_RESOURCE_CONFIG)) {
                if (is != null) {
                    props.load(is);
                }
            } catch (IOException e) {
                System.err.println("Khong the doc config.properties mac dinh: " + e.getMessage());
            }
        }

        host = props.getProperty("db.host", "localhost").trim();
        port = props.getProperty("db.port", "3306").trim();
        dbName = props.getProperty("db.name", "quan_ly_sieu_thi_mini").trim();
        user = props.getProperty("db.user", "root").trim();
        password = props.getProperty("db.password", "");
    }

    public static void saveConfig(String newHost, String newPort, String newDbName, String newUser, String newPassword)
            throws IOException {
        host = newHost.trim();
        port = newPort.trim();
        dbName = newDbName.trim();
        user = newUser.trim();
        password = newPassword;

        Properties props = new Properties();
        props.setProperty("db.host", host);
        props.setProperty("db.port", port);
        props.setProperty("db.name", dbName);
        props.setProperty("db.user", user);
        props.setProperty("db.password", password);

        try (FileOutputStream fos = new FileOutputStream(EXTERNAL_CONFIG_FILE)) {
            props.store(fos, "MySQL JDBC Configuration - Quan Ly Sieu Thi Mini");
        }
    }

    public static String buildJdbcUrl(String h, String p, String db) {
        return String.format(
                "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8",
                h, p, db
        );
    }

    public static Connection getConnection() throws SQLException {
        String url = buildJdbcUrl(host, port, dbName);
        return DriverManager.getConnection(url, user, password);
    }

    public static void testConnection(String h, String p, String db, String u, String pw) throws SQLException {
        String url = buildJdbcUrl(h.trim(), p.trim(), db.trim());
        try (Connection conn = DriverManager.getConnection(url, u.trim(), pw)) {
            if (!conn.isValid(3)) {
                throw new SQLException("Ket noi khong hop le.");
            }
        }
    }

    public static String getHost() { return host; }
    public static String getPort() { return port; }
    public static String getDbName() { return dbName; }
    public static String getUser() { return user; }
    public static String getPassword() { return password; }
}
