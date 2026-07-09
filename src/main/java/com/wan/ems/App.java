package com.wan.ems;

import com.wan.ems.ui.LoginFrame;

import javax.swing.*;
import java.awt.*;

public final class App {
    private App() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            setLookAndFeel();
            new LoginFrame().setVisible(true);
        });
    }

    private static void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("Button.font", new Font("Microsoft YaHei", Font.PLAIN, 14));
        UIManager.put("Label.font", new Font("Microsoft YaHei", Font.PLAIN, 14));
        UIManager.put("Table.font", new Font("Microsoft YaHei", Font.PLAIN, 13));
        UIManager.put("TableHeader.font", new Font("Microsoft YaHei", Font.BOLD, 13));
        UIManager.put("TabbedPane.font", new Font("Microsoft YaHei", Font.PLAIN, 14));
        UIManager.put("TextField.font", new Font("Microsoft YaHei", Font.PLAIN, 14));
        UIManager.put("ComboBox.font", new Font("Microsoft YaHei", Font.PLAIN, 14));
    }
}
