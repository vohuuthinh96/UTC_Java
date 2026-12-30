package com.minisupermarket.view;

import com.minisupermarket.model.Account;
import com.minisupermarket.util.SessionManager;
import com.minisupermarket.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cua so chinh (Main Form) cua ung dung Quan ly Sieu thi Mini.
 * Bao gom JMenuBar voi phim tat, Sidebar dieu huong phan quyen va CardLayout quan ly cac module.
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final PosPanel posPanel = new PosPanel();
    private final ProductPanel productPanel = new ProductPanel();
    private final ImportPanel importPanel = new ImportPanel();
    private final SupplierPanel supplierPanel = new SupplierPanel();
    private final CustomerPanel customerPanel = new CustomerPanel();
    private final EmployeeAccountPanel employeeAccountPanel = new EmployeeAccountPanel();
    private final StatisticsPanel statisticsPanel = new StatisticsPanel();

    private final JLabel lblHeaderTitle = new JLabel("Tổng quan hệ thống");
    private final JLabel lblClock = new JLabel();
    private String currentCard = "DASHBOARD";

    public MainFrame() {
        setTitle("Hệ thống Quản lý Siêu thị Mini - UTC Mart");
        setIconImage(UIHelper.createAppIcon());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1040, 650));
        setLocationRelativeTo(null);

        initMenuBar();
        initLayout();
        startClock();
        switchCard("DASHBOARD", "Tổng quan hệ thống");
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu mSystem = new JMenu("Hệ thống");
        JMenuItem miChangePass = new JMenuItem("Đổi mật khẩu");
        miChangePass.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK));
        miChangePass.addActionListener(e -> new ChangePasswordDialog(this).setVisible(true));

        JMenuItem miDbConfig = new JMenuItem("Cấu hình kết nối MySQL");
        miDbConfig.addActionListener(e -> new DbConfigDialog(this).setVisible(true));

        JMenuItem miLogout = new JMenuItem("Đăng xuất");
        miLogout.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK));
        miLogout.addActionListener(e -> onLogout());

        JMenuItem miExit = new JMenuItem("Thoát");
        miExit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        miExit.addActionListener(e -> onExit());

        mSystem.add(miChangePass);
        mSystem.add(miDbConfig);
        mSystem.addSeparator();
        mSystem.add(miLogout);
        mSystem.add(miExit);

        JMenu mFunc = new JMenu("Chức năng");
        addMenuShortcut(mFunc, "Tổng quan (Dashboard)", KeyEvent.VK_1, "DASHBOARD", "Tổng quan hệ thống");
        addMenuShortcut(mFunc, "Bán hàng (POS)", KeyEvent.VK_2, "POS", "Bán hàng & Lịch sử hóa đơn");
        addMenuShortcut(mFunc, "Sản phẩm & Danh mục", KeyEvent.VK_3, "PRODUCT", "Quản lý Sản phẩm & Danh mục");
        addMenuShortcut(mFunc, "Nhập kho", KeyEvent.VK_4, "IMPORT", "Quản lý Nhập kho");
        addMenuShortcut(mFunc, "Nhà cung cấp", KeyEvent.VK_5, "SUPPLIER", "Quản lý Nhà cung cấp");
        addMenuShortcut(mFunc, "Khách hàng", KeyEvent.VK_6, "CUSTOMER", "Quản lý Khách hàng thành viên");
        addMenuShortcut(mFunc, "Thống kê & Biểu đồ", KeyEvent.VK_7, "STATS", "Thống kê Doanh thu & Biểu đồ");
        if (SessionManager.isAdmin()) {
            addMenuShortcut(mFunc, "Nhân viên & Tài khoản", KeyEvent.VK_8, "EMPLOYEE", "Quản lý Nhân viên & Phân quyền");
        }
        mFunc.addSeparator();
        JMenuItem miRefresh = new JMenuItem("Làm mới màn hình hiện tại");
        miRefresh.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));
        miRefresh.addActionListener(e -> refreshCurrentCard());
        mFunc.add(miRefresh);

        JMenu mHelp = new JMenu("Trợ giúp");
        JMenuItem miAbout = new JMenuItem("Thông tin nhóm & phần mềm");
        miAbout.addActionListener(e -> UIHelper.showInfo(this,
                """
                HỆ THỐNG QUẢN LÝ SIÊU THỊ MINI (UTC MART)
                Học phần: Công nghệ Java (Java Swing + JDBC + MySQL)

                Nhóm thực hiện (4 thành viên):
                1. Võ Hữu Thịnh - 26T600573 (Nhóm trưởng)
                2. Nguyễn Trần Nhật Vũ - 26T600582
                3. Dương Thu Trang - 26T600577
                4. Nguyễn Tuấn Anh - 26T600512

                Phím tắt nhanh: Ctrl+1..8 chuyển màn hình | F5 làm mới | Ctrl+P đổi mật khẩu
                """));
        mHelp.add(miAbout);

        menuBar.add(mSystem);
        menuBar.add(mFunc);
        menuBar.add(mHelp);
        setJMenuBar(menuBar);
    }

    private void addMenuShortcut(JMenu menu, String label, int keyCode, String card, String title) {
        JMenuItem item = new JMenuItem(label);
        item.setAccelerator(KeyStroke.getKeyStroke(keyCode, InputEvent.CTRL_DOWN_MASK));
        item.addActionListener(e -> switchCard(card, title));
        menu.add(item);
    }

    private void initLayout() {
        JPanel root = new JPanel(new BorderLayout());

        // --- Sidebar ---
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UIHelper.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(230, 0));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 14));
        brand.setOpaque(false);
        JLabel lblBrand = new JLabel("UTC MINI MART");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setIcon(UIHelper.createSymbolIcon("M", UIHelper.PRIMARY));
        lblBrand.setIconTextGap(10);
        brand.add(lblBrand);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBorder(new EmptyBorder(6, 10, 6, 10));

        addNavButton(navList, "DASHBOARD", "Tổng quan", "Tổng quan hệ thống");
        addNavButton(navList, "POS", "Bán hàng (POS)", "Bán hàng & Lịch sử hóa đơn");
        addNavButton(navList, "PRODUCT", "Sản phẩm & Danh mục", "Quản lý Sản phẩm & Danh mục");
        addNavButton(navList, "IMPORT", "Nhập kho", "Quản lý Nhập kho");
        addNavButton(navList, "SUPPLIER", "Nhà cung cấp", "Quản lý Nhà cung cấp");
        addNavButton(navList, "CUSTOMER", "Khách hàng", "Quản lý Khách hàng thành viên");
        addNavButton(navList, "STATS", "Thống kê & Biểu đồ", "Thống kê Doanh thu & Biểu đồ");
        if (SessionManager.isAdmin()) {
            addNavButton(navList, "EMPLOYEE", "Nhân viên & Tài khoản", "Quản lý Nhân viên & Phân quyền");
        }
        sidebar.add(navList, BorderLayout.CENTER);

        // User info card at bottom of sidebar
        Account acc = SessionManager.getCurrentAccount();
        JPanel userBox = new JPanel(new BorderLayout(4, 6));
        userBox.setBackground(new Color(17, 24, 39));
        userBox.setBorder(new EmptyBorder(12, 12, 12, 12));

        String roleLabel = acc != null && acc.isAdmin() ? "Quản trị viên (ADMIN)" : "Thu ngân (STAFF)";
        JLabel lblUser = new JLabel("<html><b style='color:white;'>"
                + (acc != null ? acc.getHoTenNv() : "") + "</b><br>"
                + "<span style='color:#94A3B8;font-size:11px;'>" + roleLabel + "</span></html>");
        JButton btnLogout = UIHelper.createButton("Đăng xuất", UIHelper.DANGER, "⎋");
        btnLogout.addActionListener(e -> onLogout());

        userBox.add(lblUser, BorderLayout.CENTER);
        userBox.add(btnLogout, BorderLayout.SOUTH);
        sidebar.add(userBox, BorderLayout.SOUTH);

        // --- Right Area: Top Bar + CardLayout ---
        JPanel rightArea = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIHelper.CARD_BORDER),
                new EmptyBorder(10, 16, 10, 16)
        ));
        lblHeaderTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblHeaderTitle.setForeground(UIHelper.PRIMARY_DARK);

        lblClock.setForeground(new Color(90, 100, 115));
        lblClock.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        topBar.add(lblHeaderTitle, BorderLayout.WEST);
        topBar.add(lblClock, BorderLayout.EAST);

        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(posPanel, "POS");
        contentPanel.add(productPanel, "PRODUCT");
        contentPanel.add(importPanel, "IMPORT");
        contentPanel.add(supplierPanel, "SUPPLIER");
        contentPanel.add(customerPanel, "CUSTOMER");
        contentPanel.add(statisticsPanel, "STATS");
        contentPanel.add(employeeAccountPanel, "EMPLOYEE");

        rightArea.add(topBar, BorderLayout.NORTH);
        rightArea.add(contentPanel, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(rightArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void addNavButton(JPanel container, String key, String label, String headerTitle) {
        JButton btn = new JButton(label);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setForeground(new Color(226, 232, 240));
        btn.setBackground(UIHelper.SIDEBAR_BG);
        btn.setBorder(new EmptyBorder(8, 14, 8, 12));
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> switchCard(key, headerTitle));

        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
    }

    private void switchCard(String cardKey, String headerTitle) {
        if ("EMPLOYEE".equals(cardKey) && !SessionManager.isAdmin()) {
            UIHelper.showWarning(this, "Chức năng này chỉ dành cho Quản trị viên (ADMIN).");
            return;
        }
        currentCard = cardKey;
        lblHeaderTitle.setText(headerTitle);
        cardLayout.show(contentPanel, cardKey);

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(cardKey);
            entry.getValue().setBackground(active ? UIHelper.SIDEBAR_ACTIVE : UIHelper.SIDEBAR_BG);
            entry.getValue().setForeground(active ? Color.WHITE : new Color(203, 213, 225));
            entry.getValue().setFont(entry.getValue().getFont().deriveFont(active ? Font.BOLD : Font.PLAIN));
        }
        refreshCurrentCard();
    }

    private void refreshCurrentCard() {
        switch (currentCard) {
            case "DASHBOARD" -> dashboardPanel.refreshData();
            case "POS" -> posPanel.refreshData();
            case "PRODUCT" -> productPanel.refreshData();
            case "IMPORT" -> importPanel.refreshData();
            case "SUPPLIER" -> supplierPanel.refreshData();
            case "CUSTOMER" -> customerPanel.refreshData();
            case "STATS" -> statisticsPanel.refreshData();
            case "EMPLOYEE" -> employeeAccountPanel.refreshData();
        }
    }

    private void startClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        Timer timer = new Timer(1000, e -> lblClock.setText(LocalDateTime.now().format(fmt)));
        lblClock.setText(LocalDateTime.now().format(fmt));
        timer.start();
    }

    private void onLogout() {
        int opt = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn đăng xuất khỏi hệ thống?",
                "Xác nhận đăng xuất", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            SessionManager.clear();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    private void onExit() {
        int opt = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn thoát chương trình?",
                "Xác nhận thoát", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
