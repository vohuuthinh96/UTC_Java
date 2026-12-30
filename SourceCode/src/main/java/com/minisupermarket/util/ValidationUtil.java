package com.minisupermarket.util;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.sql.SQLException;
import java.text.DecimalFormat;

/**
 * Lop tien ich kiem tra du lieu va dinh dang hien thi don gian.
 */
public class ValidationUtil {

    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0");

    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.trim().matches("^0\\d{8,10}$");
    }

    public static void checkMax(String value, int max, String field) {
        if (value != null && value.trim().length() > max) {
            throw new IllegalArgumentException(field + " tối đa " + max + " ký tự!");
        }
    }

    public static String formatMoney(double amount) {
        return MONEY_FMT.format(amount) + " đ";
    }

    /**
     * Thong bao khi tim kiem khong co ket qua (muc 3.5.7).
     */
    public static void showNotFound(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showSqlError(Component parent, String action, Exception e) {
        String msg = e.getMessage();
        if (e instanceof SQLException) {
            int code = ((SQLException) e).getErrorCode();
            if (code == 1062) {
                msg = "Mã hoặc dữ liệu duy nhất đã tồn tại trong CSDL!";
            } else if (code == 1451) {
                msg = "Không thể xóa vì dữ liệu đang được sử dụng ở bảng khác!";
            } else if (code == 0) {
                msg = "Không kết nối được tới MySQL. Hãy kiểm tra XAMPP đã bật MySQL chưa!";
            }
        }
        JOptionPane.showMessageDialog(parent, action + ":\n" + msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
