package com.minisupermarket.view;

import com.minisupermarket.dao.AccountDAO;
import com.minisupermarket.model.Account;
import com.minisupermarket.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;

/**
 * Cua so chinh cua chuong trinh su dung JMenuBar va JTabbedPane co ban.
 */
public class MainFrame extends JFrame {

    private final Account currentAccount;
    private final JTabbedPane tabbedPane = new JTabbedPane();

    private final SalesPanel salesPanel;
    private final ProductPanel productPanel;
    private final CategoryPanel categoryPanel;
    private final CustomerPanel customerPanel;
    private final StatsPanel statsPanel;
    private AccountPanel accountPanel;

    public MainFrame(Account account) {
        this.currentAccount = account;
        setTitle("Quản lý Siêu thị Mini");
        setSize(960, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Tao MenuBar
        JMenuBar menuBar = new JMenuBar();

        JMenu mHeThong = new JMenu("Hệ thống");
        JMenuItem miDoiMk = new JMenuItem("Đổi mật khẩu");
        JMenuItem miDangXuat = new JMenuItem("Đăng xuất");
        JMenuItem miThoat = new JMenuItem("Thoát");

        miDoiMk.addActionListener(e -> doiMatKhau());
        miDangXuat.addActionListener(e -> dangXuat());
        miThoat.addActionListener(e -> System.exit(0));

        mHeThong.add(miDoiMk);
        mHeThong.add(miDangXuat);
        mHeThong.addSeparator();
        mHeThong.add(miThoat);

        JMenu mTroGiup = new JMenu("Trợ giúp");
        JMenuItem miGioiThieu = new JMenuItem("Thông tin nhóm");
        miGioiThieu.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Phần mềm Quản lý Siêu thị Mini\n"
                        + "Học phần: Công nghệ Java\n"
                        + "Lớp: CNTT.C5-T67\n"
                        + "Nhóm thực hiện:\n"
                        + "1. Võ Hữu Thịnh - 26T600573 (Nhóm trưởng)\n"
                        + "2. Nguyễn Trần Nhật Vũ - 26T600582\n"
                        + "3. Dương Thu Trang - 26T600577\n"
                        + "4. Nguyễn Tuấn Anh - 26T600512",
                "Thông tin chương trình", JOptionPane.INFORMATION_MESSAGE));
        mTroGiup.add(miGioiThieu);

        menuBar.add(mHeThong);
        menuBar.add(mTroGiup);
        setJMenuBar(menuBar);

        // Thanh thong tin nguoi dung phia tren
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ SIÊU THỊ MINI");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 15));

        String roleText = account.isAdmin() ? "Quản trị" : "Nhân viên";
        JLabel lblUser = new JLabel("Người dùng: " + account.getHoTen() + " (" + roleText + ")");
        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(lblUser, BorderLayout.EAST);

        // Cac Tab chuc nang
        salesPanel = new SalesPanel(currentAccount);
        productPanel = new ProductPanel();
        categoryPanel = new CategoryPanel();
        customerPanel = new CustomerPanel();
        statsPanel = new StatsPanel();

        tabbedPane.addTab("Bán hàng", salesPanel);
        tabbedPane.addTab("Quản lý Sản phẩm", productPanel);
        tabbedPane.addTab("Quản lý Danh mục", categoryPanel);
        tabbedPane.addTab("Quản lý Khách hàng", customerPanel);
        tabbedPane.addTab("Thống kê doanh thu", statsPanel);

        if (currentAccount.isAdmin()) {
            accountPanel = new AccountPanel(currentAccount);
            tabbedPane.addTab("Quản lý Tài khoản", accountPanel);
        }

        // Tu dong tai lai du lieu khi chuyen tab
        tabbedPane.addChangeListener(e -> reloadCurrentTab());

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        reloadCurrentTab();
    }

    private void reloadCurrentTab() {
        Component selected = tabbedPane.getSelectedComponent();
        if (selected == salesPanel) {
            salesPanel.loadData();
        } else if (selected == productPanel) {
            productPanel.loadData();
        } else if (selected == categoryPanel) {
            categoryPanel.loadData();
        } else if (selected == customerPanel) {
            customerPanel.loadData();
        } else if (selected == statsPanel) {
            statsPanel.loadData();
        } else if (selected == accountPanel && accountPanel != null) {
            accountPanel.loadData();
        }
    }

    private void doiMatKhau() {
        JPasswordField txtOld = new JPasswordField();
        JPasswordField txtNew = new JPasswordField();
        JPasswordField txtConfirm = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(3, 2, 6, 6));
        panel.add(new JLabel("Mật khẩu cũ:"));
        panel.add(txtOld);
        panel.add(new JLabel("Mật khẩu mới:"));
        panel.add(txtNew);
        panel.add(new JLabel("Nhập lại mật khẩu mới:"));
        panel.add(txtConfirm);

        int opt = JOptionPane.showConfirmDialog(this, panel, "Đổi mật khẩu",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opt != JOptionPane.OK_OPTION) return;

        String oldP = new String(txtOld.getPassword());
        String newP = new String(txtNew.getPassword());
        String confP = new String(txtConfirm.getPassword());

        if (ValidationUtil.isEmpty(oldP) || ValidationUtil.isEmpty(newP)) {
            JOptionPane.showMessageDialog(this, "Không được để trống mật khẩu!");
            return;
        }
        if (newP.length() < 6) {
            JOptionPane.showMessageDialog(this, "Mật khẩu mới phải từ 6 ký tự trở lên!");
            return;
        }
        try {
            ValidationUtil.checkMax(newP, 100, "Mật khẩu mới");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }
        if (!newP.equals(confP)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!");
            return;
        }

        try {
            boolean ok = new AccountDAO().changePassword(currentAccount.getTenDangNhap(), oldP, newP);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Mật khẩu cũ không đúng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ValidationUtil.showSqlError(this, "Lỗi đổi mật khẩu", ex);
        }
    }

    private void dangXuat() {
        int opt = JOptionPane.showConfirmDialog(this, "Bạn có muốn đăng xuất không?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
