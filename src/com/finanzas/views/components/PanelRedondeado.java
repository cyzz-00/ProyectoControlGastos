package com.finanzas.views.components;

import com.finanzas.utils.UIConfig;

import javax.swing.*;
import java.awt.*;

public class PanelRedondeado extends JPanel {

    private int radioBorde = 20;

    public PanelRedondeado(int radio) {
        this.radioBorde = radio;
        setOpaque(false);
        setBackground(UIConfig.COLOR_TARJETA);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radioBorde, radioBorde);
    }
}