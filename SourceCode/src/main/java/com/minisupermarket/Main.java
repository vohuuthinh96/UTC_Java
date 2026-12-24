package com.minisupermarket;

import com.minisupermarket.view.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Dung giao dien Java Swing mac dinh cua he dieu hanh (don gian, co dien)
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    // Bo qua neu khong dat duoc LookAndFeel
                }
                new LoginFrame().setVisible(true);
            }
        });
    }
}
