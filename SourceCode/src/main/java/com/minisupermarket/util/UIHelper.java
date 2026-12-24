package com.minisupermarket.util;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.SQLException;

/**
 * Tien ich giao dien: mau sac chu dao, nut chuc nang, icon vector Java2D va hop thoai thong bao.
 */
public class UIHelper {

    public static final Color PRIMARY = new Color(25, 118, 210);
    public static final Color PRIMARY_DARK = new Color(13, 71, 161);
    public static final Color SUCCESS = new Color(46, 125, 50);
    public static final Color WARNING = new Color(230, 81, 0);
    public static final Color DANGER = new Color(198, 40, 40);
    public static final Color SIDEBAR_BG = new Color(24, 34, 52);
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    public static final Color SURFACE_BG = new Color(246, 248, 252);
    public static final Color CARD_BORDER = new Color(220, 226, 235);

    public static Image createAppIcon() {
        int size = 64;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(PRIMARY);
        g.fillRoundRect(4, 4, size - 8, size - 8, 16, 16);

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // Ve bieu tuong gio hang sieu thi
        g.drawLine(14, 20, 21, 20);
        g.drawLine(21, 20, 26, 40);
        g.drawLine(26, 40, 48, 40);
        g.drawLine(48, 40, 52, 24);
        g.drawLine(23, 24, 52, 24);
        g.fillOval(26, 45, 7, 7);
        g.fillOval(42, 45, 7, 7);

        g.dispose();
        return img;
    }

    public static Icon createSymbolIcon(String symbol, Color bgColor) {
        int s = 18;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(bgColor);
        g.fillRoundRect(0, 0, s, s, 6, 6);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fm = g.getFontMetrics();
        int x = (s - fm.stringWidth(symbol)) / 2;
        int y = (s - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(symbol, x, y);
        g.dispose();
        return new ImageIcon(img);
    }

    public static JButton createButton(String text, Color bg, String symbol) {
        JButton btn = new JButton(text);
        if (symbol != null && !symbol.isEmpty()) {
            btn.setIcon(createSymbolIcon(symbol, bg.darker()));
            btn.setIconTextGap(6);
        }
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(btn.getFont().deriveFont(Font.BOLD, 12.5f));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(6, 12, 6, 12));
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(6, 12, 6, 12));
        return btn;
    }

    public static JPanel createTitledCard(String title) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER),
                new EmptyBorder(10, 12, 10, 12)
        ));
        if (title != null && !title.isEmpty()) {
            JLabel lbl = new JLabel(title);
            lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 14f));
            lbl.setForeground(PRIMARY_DARK);
            lbl.setBorder(new EmptyBorder(0, 0, 6, 0));
            panel.add(lbl, BorderLayout.NORTH);
        }
        return panel;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setShowGrid(true);
        table.setGridColor(new Color(235, 238, 244));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getFont().deriveFont(Font.BOLD, 12.5f));
        table.setFillsViewportHeight(true);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void showSqlError(Component parent, String action, Exception ex) {
        String detail = ex.getMessage();
        if (ex instanceof SQLException sqlEx) {
            int code = sqlEx.getErrorCode();
            if (code == 1062) {
                detail = "Dữ liệu bị trùng khóa chính hoặc giá trị duy nhất (Mã/SĐT/Mã vạch đã tồn tại).";
            } else if (code == 1451) {
                detail = "Không thể xóa bản ghi này vì đang được tham chiếu ở bảng khác (hóa đơn/phiếu nhập/sản phẩm).";
            } else if (code == 1452) {
                detail = "Dữ liệu liên kết (khóa ngoại) không hợp lệ hoặc không tồn tại.";
            } else if (code == 0 || "08S01".equals(sqlEx.getSQLState())) {
                detail = "Không thể kết nối tới MySQL. Hãy kiểm tra XAMPP MySQL đã bật và cấu hình DB chính xác chưa.";
            }
        }
        JOptionPane.showMessageDialog(parent, action + ":\n" + detail, "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmDelete(Component parent, String itemDescription) {
        int opt = JOptionPane.showConfirmDialog(
                parent,
                "Bạn có chắc chắn muốn xóa " + itemDescription + "?\nThao tác này không thể hoàn tác.",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        return opt == JOptionPane.YES_OPTION;
    }

    public static ImageIcon loadScaledImage(String path, int maxW, int maxH) {
        if (ValidationUtil.isBlank(path)) return null;
        File file = new File(path);
        if (!file.exists() || !file.isFile()) return null;
        try {
            BufferedImage src = ImageIO.read(file);
            if (src == null) return null;
            double scale = Math.min((double) maxW / src.getWidth(), (double) maxH / src.getHeight());
            int w = Math.max(1, (int) (src.getWidth() * scale));
            int h = Math.max(1, (int) (src.getHeight() * scale));
            Image scaled = src.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            return null;
        }
    }
}
