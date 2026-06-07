package com.finanzas.views;

import com.finanzas.database.CuentaDB;
import com.finanzas.database.TransaccionDB;
import com.finanzas.models.Transaccion;
import com.finanzas.utils.UIConfig;
import com.finanzas.utils.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class EditTransactionDialog extends JDialog {

    private AppNavigator navigator;
    private Transaccion transaccion;

    public EditTransactionDialog(AppNavigator navigator, Transaccion t) {
        super(SwingUtilities.getWindowAncestor(navigator), "Editar Transacción", ModalityType.APPLICATION_MODAL);
        this.navigator = navigator;
        this.transaccion = t;

        setSize(450, 500);
        setLocationRelativeTo(navigator);

        JPanel panel = new JPanel();
        panel.setBackground(UIConfig.COLOR_FONDO);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTipo = new JLabel("Tipo:");
        lblTipo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        String[] tipos = {"Gasto", "Ingreso", "Transferencia"};
        JComboBox<String> cbTipo = new JComboBox<>(tipos);
        cbTipo.setSelectedItem(t.getTipo());
        cbTipo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel lblMonto = new JLabel("Monto:");
        lblMonto.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JTextField txtMonto = new JTextField(String.valueOf(t.getMonto()));
        txtMonto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel lblCategoria = new JLabel("Categoría:");
        lblCategoria.setFont(new Font("Segoe UI", Font.BOLD, 13));
        String[] categorias = {"Alimentación", "Transporte", "Servicios", "Otro"};
        JComboBox<String> cbCategoria = new JComboBox<>(categorias);
        if (t.getCategoria() != null && !t.getCategoria().isEmpty()) {
            cbCategoria.setSelectedItem(t.getCategoria());
        }
        cbCategoria.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JTextField txtCategoriaOtro = new JTextField();
        txtCategoriaOtro.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtCategoriaOtro.setVisible(false);

        java.util.List<String> cuentas = CuentaDB.obtenerCuentasUsuario(t.getIdUsuario());

        JLabel lblCuentaOrigen = new JLabel("Cuenta origen:");
        lblCuentaOrigen.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JComboBox<String> cbCuentaOrigen = new JComboBox<>(cuentas.toArray(new String[0]));
        if (t.getCuentaOrigen() != null) {
            for (int i = 0; i < cbCuentaOrigen.getItemCount(); i++) {
                if (cbCuentaOrigen.getItemAt(i).startsWith(t.getCuentaOrigen())) {
                    cbCuentaOrigen.setSelectedIndex(i);
                    break;
                }
            }
        }
        cbCuentaOrigen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel lblCuentaDestino = new JLabel("Cuenta destino:");
        lblCuentaDestino.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JComboBox<String> cbCuentaDestino = new JComboBox<>(cuentas.toArray(new String[0]));
        if (t.getCuentaDestino() != null) {
            for (int i = 0; i < cbCuentaDestino.getItemCount(); i++) {
                if (cbCuentaDestino.getItemAt(i).startsWith(t.getCuentaDestino())) {
                    cbCuentaDestino.setSelectedIndex(i);
                    break;
                }
            }
        }
        cbCuentaDestino.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cbCuentaDestino.setVisible("Transferencia".equals(t.getTipo()));

        JLabel lblFecha = new JLabel("Fecha:");
        lblFecha.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JSpinner spinnerFecha = new JSpinner(new SpinnerDateModel());
        try {
            Date fechaActual = new SimpleDateFormat("yyyy-MM-dd HH:mm").parse(t.getFecha());
            spinnerFecha.setValue(fechaActual);
        } catch (Exception e) {
            spinnerFecha.setValue(new Date());
        }
        spinnerFecha.setEditor(new JSpinner.DateEditor(spinnerFecha, "yyyy-MM-dd HH:mm"));
        spinnerFecha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel lblNota = new JLabel("Nota (opcional):");
        lblNota.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JTextArea txtNota = new JTextArea(t.getNota() != null ? t.getNota() : "");
        txtNota.setLineWrap(true);
        txtNota.setWrapStyleWord(true);
        JScrollPane spNota = new JScrollPane(txtNota);
        spNota.setPreferredSize(new Dimension(400, 80));

        JButton btnGuardar = crearBotonEstilizado("Guardar Cambios", UIConfig.COLOR_PRIMARIO, Color.WHITE);
        JButton btnCancelar = crearBotonEstilizado("Cancelar", UIConfig.COLOR_TARJETA, UIConfig.COLOR_TEXTO_OSCURO);

        cbCategoria.addActionListener(e -> {
            txtCategoriaOtro.setVisible("Otro".equals(cbCategoria.getSelectedItem()));
            panel.revalidate();
        });

        cbTipo.addActionListener(e -> {
            cbCuentaDestino.setVisible("Transferencia".equals(cbTipo.getSelectedItem()));
            panel.revalidate();
        });

        btnCancelar.addActionListener(e -> dispose());

        btnGuardar.addActionListener(e -> procesarActualizacion(
                (String) cbTipo.getSelectedItem(),
                txtMonto.getText().trim(),
                (String) cbCategoria.getSelectedItem(),
                txtCategoriaOtro.getText().trim(),
                cbCuentaOrigen,
                cbCuentaDestino,
                spinnerFecha,
                txtNota.getText().trim()
        ));

        panel.add(lblTipo);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(cbTipo);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));
        panel.add(lblMonto);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(txtMonto);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));
        panel.add(lblCategoria);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(cbCategoria);
        panel.add(txtCategoriaOtro);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));
        panel.add(lblCuentaOrigen);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(cbCuentaOrigen);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));
        panel.add(lblCuentaDestino);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(cbCuentaDestino);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));
        panel.add(lblFecha);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(spinnerFecha);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));
        panel.add(lblNota);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(spNota);
        panel.add(Box.createRigidArea(new Dimension(0, 16)));

        JPanel pBot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pBot.setOpaque(false);
        pBot.add(btnCancelar);
        pBot.add(btnGuardar);
        panel.add(pBot);

        add(panel);
    }

    private void procesarActualizacion(String tipo, String montoTxt, String categoriaBase, String categoriaOtro,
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

        boolean ok = TransaccionDB.actualizarTransaccion(
                transaccion.getIdUsuario(),
                transaccion.getId(),
                transaccion.getTipo(),
                tipo,
                monto,
                categoria,
                cuentaOrigen,
                cuentaDestino,
                fechaStr,
                nota
        );

        if (ok) {
            UIUtils.showSuccess(this, "Transacción actualizada correctamente");
            dispose();
            navigator.reloadPrincipal();
        } else {
            UIUtils.showError(this, "Error al actualizar la transacción");
        }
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
        btn.setPreferredSize(new Dimension(150, 40));
        return btn;
    }
}