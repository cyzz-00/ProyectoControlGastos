package com.finanzas.views;

import com.finanzas.database.CuentaDB;
import com.finanzas.database.TransaccionDB;
import com.finanzas.utils.UIConfig;
import com.finanzas.utils.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class NewTransactionDialog extends JDialog {

    private AppNavigator navigator;

    public NewTransactionDialog(AppNavigator navigator, int idUsuario) {
        super(SwingUtilities.getWindowAncestor(navigator), "Nueva Transacción", ModalityType.APPLICATION_MODAL);
        this.navigator = navigator;
        setSize(420, 450);
        setLocationRelativeTo(navigator);

        JPanel panel = new JPanel();
        panel.setBackground(UIConfig.COLOR_FONDO);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] tipos = {"Gasto", "Ingreso", "Transferencia"};
        JComboBox<String> cbTipo = new JComboBox<>(tipos);
        cbTipo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JTextField txtMonto = new JTextField();
        txtMonto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        String[] categorias = {"Alimentación", "Transporte", "Servicios", "Otro"};
        JComboBox<String> cbCategoria = new JComboBox<>(categorias);
        cbCategoria.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JTextField txtCategoriaOtro = new JTextField();
        txtCategoriaOtro.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        txtCategoriaOtro.setVisible(false);

        java.util.List<String> cuentas = CuentaDB.obtenerCuentasUsuario(idUsuario);
        JComboBox<String> cbCuentaOrigen = new JComboBox<>(cuentas.toArray(new String[0]));
        cbCuentaOrigen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JComboBox<String> cbCuentaDestino = new JComboBox<>(cuentas.toArray(new String[0]));
        cbCuentaDestino.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        cbCuentaDestino.setVisible(false);

        JSpinner spinnerFecha = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        spinnerFecha.setEditor(new JSpinner.DateEditor(spinnerFecha, "yyyy-MM-dd HH:mm"));
        spinnerFecha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JTextArea txtNota = new JTextArea();
        txtNota.setLineWrap(true);
        txtNota.setWrapStyleWord(true);
        JScrollPane spNota = new JScrollPane(txtNota);
        spNota.setPreferredSize(new Dimension(380, 80));

        JButton btnGuardar = crearBotonEstilizado("Guardar", UIConfig.COLOR_PRIMARIO, Color.WHITE);

        cbCategoria.addActionListener(e -> {
            txtCategoriaOtro.setVisible("Otro".equals(cbCategoria.getSelectedItem()));
            panel.revalidate();
        });

        cbTipo.addActionListener(e -> {
            cbCuentaDestino.setVisible("Transferencia".equals(cbTipo.getSelectedItem()));
            panel.revalidate();
        });

        btnGuardar.addActionListener(e -> procesarGuardado(
                idUsuario,
                (String) cbTipo.getSelectedItem(),
                txtMonto.getText().trim(),
                (String) cbCategoria.getSelectedItem(),
                txtCategoriaOtro.getText().trim(),
                cbCuentaOrigen,
                cbCuentaDestino,
                spinnerFecha,
                txtNota.getText().trim()
        ));

        panel.add(new JLabel("Tipo:"));
        panel.add(cbTipo);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(new JLabel("Monto:"));
        panel.add(txtMonto);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(new JLabel("Categoría:"));
        panel.add(cbCategoria);
        panel.add(txtCategoriaOtro);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(new JLabel("Cuenta origen:"));
        panel.add(cbCuentaOrigen);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(new JLabel("Cuenta destino (si aplica):"));
        panel.add(cbCuentaDestino);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(new JLabel("Fecha:"));
        panel.add(spinnerFecha);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(new JLabel("Nota (opcional):"));
        panel.add(spNota);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));

        JPanel pBot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pBot.setOpaque(false);
        pBot.add(btnGuardar);
        panel.add(pBot);

        add(panel);
    }

    private void procesarGuardado(int idUsuario, String tipo, String montoTxt, String categoriaBase, String categoriaOtro,
                                  JComboBox<String> cbCuentaOrigen, JComboBox<String> cbCuentaDestino,
                                  JSpinner spinnerFecha, String nota) {
        String categoria = "Otro".equals(categoriaBase) ? categoriaOtro : categoriaBase;
        String cuentaOrigen = cbCuentaOrigen.getItemCount() > 0 ? (String) cbCuentaOrigen.getSelectedItem() : null;
        String cuentaDestino = cbCuentaDestino.isVisible() && cbCuentaDestino.getItemCount() > 0 ? (String) cbCuentaDestino.getSelectedItem() : null;

        if (montoTxt.isEmpty()) {
            UIUtils.showError(this, "Ingrese un monto válido");
            return;
        }

        float monto;
        try {
            monto = Float.parseFloat(montoTxt);
        } catch (NumberFormatException ex) {
            UIUtils.showError(this, "Monto inválido");
            return;
        }

        Date d = (Date) spinnerFecha.getValue();
        String fechaStr = new SimpleDateFormat("yyyy-MM-dd").format(d);

        boolean ok = true;
        if ("Gasto".equalsIgnoreCase(tipo)) {
            if (cuentaOrigen != null)
                ok = CuentaDB.modificarSaldoPorNombre(idUsuario, extraerNombreCuenta(cuentaOrigen), -monto);
        } else if ("Ingreso".equalsIgnoreCase(tipo)) {
            if (cuentaOrigen != null)
                ok = CuentaDB.modificarSaldoPorNombre(idUsuario, extraerNombreCuenta(cuentaOrigen), monto);
        } else if ("Transferencia".equalsIgnoreCase(tipo)) {
            if (cuentaOrigen != null && cuentaDestino != null) {
                ok = CuentaDB.modificarSaldoPorNombre(idUsuario, extraerNombreCuenta(cuentaOrigen), -monto);
                boolean ok2 = CuentaDB.modificarSaldoPorNombre(idUsuario, extraerNombreCuenta(cuentaDestino), monto);
                ok = ok && ok2;
            } else {
                UIUtils.showError(this, "Seleccione cuenta origen y destino");
                return;
            }
        }

        if (!ok) {
            UIUtils.showError(this, "Error al actualizar cuentas");
            return;
        }

        boolean registrado = TransaccionDB.agregarTransaccion(idUsuario, tipo, monto, categoria, cuentaOrigen, cuentaDestino, fechaStr, nota);

        if (registrado) {
            UIUtils.showSuccess(this, "Transacción registrada correctamente");
            dispose();
            navigator.reloadPrincipal();
        } else {
            UIUtils.showError(this, "Error al guardar la transacción en la base de datos");
        }
    }

    private String extraerNombreCuenta(String texto) {
        if (texto == null) return null;
        String[] parts = texto.split(" \\|");
        return parts[0].trim();
    }

    private JButton crearBotonEstilizado(String texto, Color bg, Color fg) {
        JButton btn = new JButton(texto) {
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
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}