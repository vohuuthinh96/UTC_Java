package com.minisupermarket.util;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Tien ich dinh dang tien te VND, ngay gio va can chinh cot JTable.
 */
public class FormatUtil {

    private static final DecimalFormat MONEY_FORMAT;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DISPLAY_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DISPLAY_DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(',');
        MONEY_FORMAT = new DecimalFormat("#,##0", symbols);
    }

    public static String formatCurrency(BigDecimal amount) {
        if (amount == null) return "0 đ";
        return MONEY_FORMAT.format(amount) + " đ";
    }

    public static String formatNumber(BigDecimal amount) {
        if (amount == null) return "0";
        return MONEY_FORMAT.format(amount);
    }

    public static String formatPlainNumber(BigDecimal amount) {
        if (amount == null) return "0";
        return amount.stripTrailingZeros().toPlainString();
    }

    public static String formatIsoDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_FMT);
    }

    public static String formatDisplayDate(LocalDate date) {
        return date == null ? "" : date.format(DISPLAY_DATE_FMT);
    }

    public static String formatDisplayDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DISPLAY_DATETIME_FMT);
    }

    public static void alignColumn(JTable table, int colIndex, int alignment) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(alignment);
        table.getColumnModel().getColumn(colIndex).setCellRenderer(renderer);
    }

    public static void alignCenter(JTable table, int... cols) {
        for (int c : cols) {
            alignColumn(table, c, SwingConstants.CENTER);
        }
    }

    public static void alignRight(JTable table, int... cols) {
        for (int c : cols) {
            alignColumn(table, c, SwingConstants.RIGHT);
        }
    }
}
