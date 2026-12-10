package com.bhm;

import com.bhm.config.DatabaseManager;
import com.bhm.config.ThemeManager;
import com.bhm.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // macOS UI integration properties
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("apple.awt.application.name", "Quản lý Nhà trọ");
        System.setProperty("sun.java2d.uiScale.enabled", "true");

        // Init theme before any UI
        ThemeManager.initFromSettings();

        // Init database (creates dir, runs schema + seed)
        DatabaseManager.getInstance();

        // Launch UI on EDT
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
