package com.finanzas.utils;

import com.finanzas.views.components.PanelRedondeado;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class UIUtils {

    // ==========================================
    // DIÁLOGOS INFORMATIVOS
    // ==========================================

    public static void showInfo(Component parent, String title, String message, Color accent) {
        createModal(parent, title, message, accent, new String[]{"Aceptar"}, 0);
    }

    public static void showError(Component parent, String message) {
        createModal(parent, "Error", message, UIConfig.COLOR_GASTO, new String[]{"Entendido"}, 0);
    }

    public static void showSuccess(Component parent, String message) {
        createModal(parent, "Éxito", message, UIConfig.COLOR_INGRESO, new String[]{"Perfecto"}, 0);
    }

    public static int showConfirm(Component parent, String title, String message) {
        return createModal(parent, title, message, UIConfig.COLOR_PRIMARIO, new String[]{"Sí", "No"}, 0);
    }

    // ==========================================
    // DIÁLOGO - NUEVA CUENTA
    // ==========================================

    public static Object[] showAccountDialog(Component parent, String title) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);

        PanelRedondeado panel = new PanelRedondeado(16);
        panel.setLayout(new BorderLayout(14, 14));
        panel.setBackground(UIConfig.COLOR_TARJETA);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 0, 0, 30), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(UIConfig.COLOR_PRIMARIO);
        accentBar.setPreferredSize(new Dimension(0, 4));

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);

        JLabel lblNombre = new JLabel("Nombre de la cuenta:");
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblNombre.setForeground(UIConfig.COLOR_TEXTO_OSCURO);

        JTextField txtNombre = new JTextField();
        txtNombre.setFont(UIConfig.FUENTE_NORMAL);
        txtNombre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtNombre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        contenido.add(lblNombre);
        contenido.add(Box.createRigidArea(new Dimension(0, 6)));
        contenido.add(txtNombre);
        contenido.add(Box.createRigidArea(new Dimension(0, 14)));

        JLabel lblSaldo = new JLabel("Saldo inicial:");
        lblSaldo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSaldo.setForeground(UIConfig.COLOR_TEXTO_OSCURO);

        JTextField txtSaldo = new JTextField("0.00");
        txtSaldo.setFont(UIConfig.FUENTE_NORMAL);
        txtSaldo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtSaldo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        contenido.add(lblSaldo);
        contenido.add(Box.createRigidArea(new Dimension(0, 6)));
        contenido.add(txtSaldo);

        final Object[] resultado = {null};
        JButton btnOk = createStyledButton("Guardar", UIConfig.COLOR_PRIMARIO, Color.WHITE);
        JButton btnCancel = createStyledButton("Cancelar", UIConfig.COLOR_TARJETA, UIConfig.COLOR_TEXTO_OSCURO);

        btnOk.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            if (nombre.isEmpty()) {
                txtNombre.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIConfig.COLOR_GASTO, 2),
                        BorderFactory.createEmptyBorder(5, 9, 5, 9)));
                return;
            }
            float saldo = 0f;
            try {
                saldo = Float.parseFloat(txtSaldo.getText().trim());
            } catch (NumberFormatException ex) {
                txtSaldo.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIConfig.COLOR_GASTO, 2),
                        BorderFactory.createEmptyBorder(5, 9, 5, 9)));
                return;
            }
            resultado[0] = new Object[]{nombre, saldo};
            dialog.dispose();
        });

        btnCancel.addActionListener(e -> dialog.dispose());
        txtNombre.addActionListener(e -> btnOk.doClick());
        txtSaldo.addActionListener(e -> btnOk.doClick());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnCancel);
        botones.add(btnOk);

        panel.add(accentBar, BorderLayout.NORTH);
        panel.add(contenido, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setSize(380, dialog.getHeight());
        dialog.setLocationRelativeTo(parent);
        dialog.getRootPane().setDefaultButton(btnOk);
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.setVisible(true);
        txtNombre.requestFocusInWindow();
        return resultado[0] != null ? (Object[]) resultado[0] : null;
    }

    // ==========================================
    // DIÁLOGO - EDITAR MONTO DE CUENTA
    // ==========================================

    public static Object[] showEditAmountDialog(Component parent, String title, double saldoActual) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);

        PanelRedondeado panel = new PanelRedondeado(16);
        panel.setLayout(new BorderLayout(14, 14));
        panel.setBackground(UIConfig.COLOR_TARJETA);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 0, 0, 30), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(UIConfig.COLOR_PRIMARIO);
        accentBar.setPreferredSize(new Dimension(0, 4));

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);

        JLabel lblSaldoActual = new JLabel("Saldo actual: $" + String.format("%,.2f", saldoActual));
        lblSaldoActual.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSaldoActual.setForeground(UIConfig.COLOR_PRIMARIO);

        JLabel lblMonto = new JLabel("Monto a sumar o restar:");
        lblMonto.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMonto.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        lblMonto.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JTextField txtMonto = new JTextField("0.00");
        txtMonto.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtMonto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtMonto.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JLabel lblAyuda = new JLabel("<html><i>Usa números positivos para sumar y negativos para restar (ej: -50)</i></html>");
        lblAyuda.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblAyuda.setForeground(UIConfig.COLOR_TEXTO_CLARO);
        lblAyuda.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        contenido.add(lblSaldoActual);
        contenido.add(lblMonto);
        contenido.add(Box.createRigidArea(new Dimension(0, 6)));
        contenido.add(txtMonto);
        contenido.add(lblAyuda);

        final Object[] resultado = {null};
        JButton btnOk = createStyledButton("Aplicar", UIConfig.COLOR_PRIMARIO, Color.WHITE);
        JButton btnCancel = createStyledButton("Cancelar", UIConfig.COLOR_TARJETA, UIConfig.COLOR_TEXTO_OSCURO);

        btnOk.addActionListener(e -> {
            float delta = 0f;
            try {
                delta = Float.parseFloat(txtMonto.getText().trim());
            } catch (NumberFormatException ex) {
                txtMonto.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIConfig.COLOR_GASTO, 2),
                        BorderFactory.createEmptyBorder(7, 11, 7, 11)));
                return;
            }
            resultado[0] = new Object[]{delta};
            dialog.dispose();
        });

        btnCancel.addActionListener(e -> dialog.dispose());
        txtMonto.addActionListener(e -> btnOk.doClick());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnCancel);
        botones.add(btnOk);

        panel.add(accentBar, BorderLayout.NORTH);
        panel.add(contenido, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setSize(380, dialog.getHeight());
        dialog.setLocationRelativeTo(parent);
        dialog.getRootPane().setDefaultButton(btnOk);
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.setVisible(true);
        txtMonto.requestFocusInWindow();
        txtMonto.selectAll();
        return resultado[0] != null ? (Object[]) resultado[0] : null;
    }

    // ==========================================
    // DIÁLOGO - ENTRADA SIMPLE
    // ==========================================

    public static String showInput(Component parent, String title, String prompt) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);

        PanelRedondeado panel = new PanelRedondeado(16);
        panel.setLayout(new BorderLayout(12, 12));
        panel.setBackground(UIConfig.COLOR_TARJETA);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lbl = new JLabel(prompt);
        lbl.setFont(UIConfig.FUENTE_NORMAL);
        lbl.setForeground(UIConfig.COLOR_TEXTO_OSCURO);

        JTextField input = new JTextField();
        input.setFont(UIConfig.FUENTE_NORMAL);
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        final String[] result = {null};
        JButton btnOk = createStyledButton("Aceptar", UIConfig.COLOR_PRIMARIO, Color.WHITE);
        JButton btnCancel = createStyledButton("Cancelar", UIConfig.COLOR_TARJETA, UIConfig.COLOR_TEXTO_OSCURO);

        btnOk.addActionListener(e -> {
            result[0] = input.getText();
            dialog.dispose();
        });
        btnCancel.addActionListener(e -> dialog.dispose());
        input.addActionListener(e -> btnOk.doClick());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnCancel);
        botones.add(btnOk);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(lbl, BorderLayout.NORTH);
        top.add(input, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return result[0];
    }

    // ==========================================
    // ATAJOS DE TECLADO
    // ==========================================

    public static void bindButtonShortcut(JButton button) {
        InputMap im = button.getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap am = button.getActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "enter");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "space");
        Action a = new AbstractAction() {
            public void actionPerformed(ActionEvent e) { button.doClick(); }
        };
        am.put("enter", a);
        am.put("space", a);
    }

    // ==========================================
    // MÉTODOS INTERNOS
    // ==========================================

    private static int createModal(Component parent, String title, String message, Color accent, String[] options, int defaultIdx) {
        JDialog dialog = new JDialog(
                parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent),
                title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);

        PanelRedondeado panel = new PanelRedondeado(16);
        panel.setLayout(new BorderLayout(14, 14));
        panel.setBackground(UIConfig.COLOR_TARJETA);

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(0, 4));

        JLabel lbl = new JLabel("<html><div style='width:320px'>" + message + "</div></html>");
        lbl.setFont(UIConfig.FUENTE_NORMAL);
        lbl.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        final int[] resultado = {-1};

        for (int i = 0; i < options.length; i++) {
            final int idx = i;
            Color bg = (i == defaultIdx) ? accent : UIConfig.COLOR_TARJETA;
            Color fg = (i == defaultIdx) ? Color.WHITE : UIConfig.COLOR_TEXTO_OSCURO;
            JButton btn = createStyledButton(options[i], bg, fg);
            btn.addActionListener(e -> {
                resultado[0] = idx;
                dialog.dispose();
            });
            botones.add(btn);
        }

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setOpaque(false);
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        contenido.add(lbl, BorderLayout.CENTER);

        panel.add(accentBar, BorderLayout.NORTH);
        panel.add(contenido, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 0, 0, 30), 1),
                BorderFactory.createEmptyBorder(0, 0, 18, 0)));

        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.getRootPane().setDefaultButton((JButton) botones.getComponent(defaultIdx));
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.setVisible(true);
        return resultado[0];
    }

    private static JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(getBackground().darker());
                else if (getModel().isRollover()) g2.setColor(getBackground().brighter());
                else g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(UIConfig.FUENTE_NORMAL);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 36));
        return btn;
    }
}