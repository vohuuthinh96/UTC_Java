package com.minisupermarket.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Tien ich kiem tra hop le du lieu dau vao (Validation).
 */
public class ValidationUtil {

    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{2,20}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_.-]{3,50}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{8,10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidCode(String code) {
        return code != null && CODE_PATTERN.matcher(code.trim()).matches();
    }

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidEmail(String email) {
        if (isBlank(email)) {
            return true; // Email la truong tuy chon; neu nhap thi phai dung dinh dang
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidLength(String value, int min, int max) {
        if (value == null) return min == 0;
        int len = value.trim().length();
        return len >= min && len <= max;
    }

    public static BigDecimal parsePositiveDecimal(String text, String fieldName) {
        if (isBlank(text)) {
            throw new IllegalArgumentException(fieldName + " không được để trống.");
        }
        try {
            String normalized = text.trim().replace(",", "").replace(" ", "");
            BigDecimal val = new BigDecimal(normalized);
            if (val.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(fieldName + " phải lớn hơn 0.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " phải là số hợp lệ.");
        }
    }

    public static BigDecimal parseNonNegativeDecimal(String text, String fieldName) {
        if (isBlank(text)) {
            return BigDecimal.ZERO;
        }
        try {
            String normalized = text.trim().replace(",", "").replace(" ", "");
            BigDecimal val = new BigDecimal(normalized);
            if (val.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(fieldName + " không được âm.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " phải là số hợp lệ.");
        }
    }

    public static int parseNonNegativeInt(String text, String fieldName) {
        if (isBlank(text)) {
            throw new IllegalArgumentException(fieldName + " không được để trống.");
        }
        try {
            int val = Integer.parseInt(text.trim());
            if (val < 0) {
                throw new IllegalArgumentException(fieldName + " không được âm.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " phải là số nguyên hợp lệ.");
        }
    }

    public static int parsePositiveInt(String text, String fieldName) {
        int val = parseNonNegativeInt(text, fieldName);
        if (val <= 0) {
            throw new IllegalArgumentException(fieldName + " phải lớn hơn 0.");
        }
        return val;
    }

    public static LocalDate parseOptionalDate(String text, String fieldName) {
        if (isBlank(text)) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " phải đúng định dạng yyyy-MM-dd (ví dụ: 2027-06-30).");
        }
    }
}
