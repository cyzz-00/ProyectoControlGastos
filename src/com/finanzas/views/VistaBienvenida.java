package com.finanzas.views;

import com.finanzas.utils.UIConfig;
import com.finanzas.utils.UIUtils;
import com.finanzas.views.components.PanelRedondeado;

import javax.swing.*;
import java.awt.*;

public class VistaBienvenida extends JPanel {

    private AppNavigator navigator;

    public VistaBienvenida(AppNavigator navigator) {
        this.navigator = navigator;
        setBackground(UIConfig.COLOR_FONDO);
        setLayout(new GridBagLayout());

        PanelRedondeado panelCentral = new PanelRedondeado(24);
        panelCentral.setLayout(new BoxLayout(panelCentral, BoxLayout.Y_AXIS));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        panelCentral.setMaximumSize(new Dimension(420, 480));

        JLabel lblTitulo = new JLabel("Mis Finanzas");
        lblTitulo.setFont(UIConfig.FUENTE_TITULO);
        lblTitulo.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("Controla tu dinero inteligentemente");
        lblSubtitulo.setFont(UIConfig.FUENTE_NORMAL);
        lblSubtitulo.setForeground(UIConfig.COLOR_TEXTO_CLARO);
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnLogin = crearBotonBolsos("Iniciar Sesión", UIConfig.COLOR_PRIMARIO, Color.WHITE);
        JButton btnRegistro = crearBotonBolsos("Registrarse", UIConfig.COLOR_TARJETA, UIConfig.COLOR_TEXTO_OSCURO);

        btnLogin.addActionListener(e -> navigator.navigateTo(AppNavigator.LOGIN));
        btnRegistro.addActionListener(e -> navigator.navigateTo(AppNavigator.REGISTRO));

        UIUtils.bindButtonShortcut(btnLogin);
        UIUtils.bindButtonShortcut(btnRegistro);

        panelCentral.add(lblTitulo);
        panelCentral.add(Box.createRigidArea(new Dimension(0, 8)));
        panelCentral.add(lblSubtitulo);
        panelCentral.add(Box.createRigidArea(new Dimension(0, 40)));
        panelCentral.add(btnLogin);
        panelCentral.add(Box.createRigidArea(new Dimension(0, 16)));
        panelCentral.add(btnRegistro);

        add(panelCentral);
        btnLogin.requestFocusInWindow();
    }

    private JButton crearBotonBolsos(String texto, Color bg, Color fg) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(getBackground().darker());
                else if (getModel().isRollover()) g2.setColor(getBackground().brighter());
                else g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(UIConfig.FUENTE_SUBTITULO);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(320, 48));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}