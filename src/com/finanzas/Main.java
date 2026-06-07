package com.finanzas;

import com.finanzas.views.AppNavigator;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            AppNavigator.getInstance().setVisible(true);
        });
    }
}