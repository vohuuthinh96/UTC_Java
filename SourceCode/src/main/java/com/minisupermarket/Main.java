package com.minisupermarket;

import com.formdev.flatlaf.FlatLightLaf;
import com.minisupermarket.view.LoginFrame;

import javax.swing.*;
import java.awt.*;

/**
 * Diem khoi chay ung dung Quan ly Sieu thi Mini.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                FlatLightLaf.setup();
                UIManager.put("Button.arc", 8);
                UIManager.put("Component.arc", 8);
                UIManager.put("TextComponent.arc", 8);
                UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
            } catch (Exception ex) {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignore) {}
            }
            new LoginFrame().setVisible(true);
        });
    }
}
