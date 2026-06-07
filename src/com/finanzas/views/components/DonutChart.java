package com.finanzas.views.components;

import com.finanzas.utils.UIConfig;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.util.List;

public class DonutChart extends JPanel {

    public static class Slice {
        public String category;
        public double amount;
        public Color color;

        public Slice(String c, double a, Color col) {
            this.category = c;
            this.amount = a;
            this.color = col;
        }
    }

    private List<Slice> slices;
    private double total;

    public DonutChart(List<Slice> slices) {
        this.slices = slices;
        this.total = slices.stream().mapToDouble(s -> s.amount).sum();
        setOpaque(false);
        setPreferredSize(new Dimension(260, 260));
    }

    public void updateSlices(List<Slice> newSlices) {
        this.slices = newSlices;
        this.total = newSlices.stream().mapToDouble(s -> s.amount).sum();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (slices == null || slices.isEmpty() || total == 0) {
            drawEmpty(g);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight()) - 20;
        double x = (getWidth() - size) / 2.0;
        double y = (getHeight() - size) / 2.0;

        double startAngle = 90;
        for (Slice s : slices) {
            double arc = (s.amount / total) * 360.0;
            g2.setColor(s.color);
            g2.fill(new Arc2D.Double(x, y, size, size, startAngle, -arc, Arc2D.PIE));
            startAngle -= arc;
        }

        int holeSize = (int) (size * 0.55);
        double hx = x + (size - holeSize) / 2.0;
        double hy = y + (size - holeSize) / 2.0;
        g2.setColor(UIConfig.COLOR_TARJETA);
        g2.fill(new Ellipse2D.Double(hx, hy, holeSize, holeSize));

        g2.setColor(UIConfig.COLOR_TEXTO_OSCURO);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        String totalStr = "$" + String.format("%,.0f", total);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(totalStr, (int) (hx + (holeSize - fm.stringWidth(totalStr)) / 2.0), (int) (hy + holeSize / 2.0));

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(UIConfig.COLOR_TEXTO_CLARO);
        String lbl = "Total gastos";
        fm = g2.getFontMetrics();
        g2.drawString(lbl, (int) (hx + (holeSize - fm.stringWidth(lbl)) / 2.0), (int) (hy + holeSize / 2.0 + 18));

        g2.dispose();
    }

    private void drawEmpty(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int size = Math.min(getWidth(), getHeight()) - 20;
        double x = (getWidth() - size) / 2.0;
        double y = (getHeight() - size) / 2.0;
        g2.setColor(new Color(220, 220, 220));
        g2.setStroke(new BasicStroke(18f));
        g2.draw(new Ellipse2D.Double(x + 9, y + 9, size - 18, size - 18));
        g2.setColor(UIConfig.COLOR_TEXTO_CLARO);
        g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        String t = "Sin datos";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(t, (getWidth() - fm.stringWidth(t)) / 2, getHeight() / 2);
    }
}