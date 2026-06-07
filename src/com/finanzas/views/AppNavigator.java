package com.finanzas.views;

import javax.swing.*;
import java.awt.*;

public class AppNavigator extends JFrame {

    private static AppNavigator instance;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private int currentUserId = -1;

    public static final String BIENVENIDA = "BIENVENIDA";
    public static final String LOGIN = "LOGIN";
    public static final String REGISTRO = "REGISTRO";
    public static final String PRINCIPAL = "PRINCIPAL";
    public static final String ADMIN = "ADMIN";

    private AppNavigator() {
        setTitle("Gestor Financiero Pro");
        setSize(1024, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 600));

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(new VistaBienvenida(this), BIENVENIDA);
        mainPanel.add(new VistaLogin(this), LOGIN);
        mainPanel.add(new VistaRegistro(this), REGISTRO);

        setContentPane(mainPanel);
    }

    // ==========================================
    // PATRÓN SINGLETON
    // ==========================================

    public static synchronized AppNavigator getInstance() {
        if (instance == null) instance = new AppNavigator();
        return instance;
    }

    // ==========================================
    // NAVEGACIÓN ENTRE VISTAS
    // ==========================================

    public void navigateTo(String screen) {
        if (LOGIN.equals(screen) || REGISTRO.equals(screen)) {
            for (Component comp : mainPanel.getComponents()) {
                if (screen.equals(LOGIN) && comp instanceof VistaLogin) {
                    ((VistaLogin) comp).limpiarCampos();
                } else if (screen.equals(REGISTRO) && comp instanceof VistaRegistro) {
                    ((VistaRegistro) comp).limpiarCampos();
                }
            }
        }
        cardLayout.show(mainPanel, screen);
    }

    public void navigateToPrincipal(int idUsuario) {
        this.currentUserId = idUsuario;

        Component existente = null;
        for (Component comp : mainPanel.getComponents()) {
            if (comp instanceof VistaPrincipal) { existente = comp; break; }
        }
        if (existente != null) mainPanel.remove(existente);

        VistaPrincipal vp = new VistaPrincipal(this, idUsuario);
        mainPanel.add(vp, PRINCIPAL);
        cardLayout.show(mainPanel, PRINCIPAL);
    }

    public void navigateToAdmin() {
        Component existente = null;
        for (Component comp : mainPanel.getComponents()) {
            if (comp instanceof VistaAdmin) { existente = comp; break; }
        }
        if (existente != null) mainPanel.remove(existente);

        VistaAdmin va = new VistaAdmin(this);
        mainPanel.add(va, ADMIN);
        cardLayout.show(mainPanel, ADMIN);
    }

    // ==========================================
    // RECARGA DE VISTA PRINCIPAL
    // ==========================================

    public void reloadPrincipal() {
        for (Component comp : mainPanel.getComponents()) {
            if (comp instanceof VistaPrincipal) {
                ((VistaPrincipal) comp).refreshAll();
                break;
            }
        }
    }

    public int getCurrentUserId() { return currentUserId; }
}