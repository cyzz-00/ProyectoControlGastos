package com.finanzas.views;

import com.finanzas.controllers.AuthController;
import com.finanzas.utils.UIConfig;
import com.finanzas.utils.UIUtils;
import com.finanzas.views.components.PanelRedondeado;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class VistaRegistro extends JPanel {

    private JTextField txtUsuario;
    private JTextField txtGmail;
    private JPasswordField txtContrasena;
    private JCheckBox chkMostrarContrasena;
    private JButton btnRegistrar;
    private JButton btnVolver;
    private AuthController authController;
    private AppNavigator navigator;

    public VistaRegistro(AppNavigator navigator) {
        this.navigator = navigator;
        this.authController = new AuthController();
        setBackground(UIConfig.COLOR_FONDO);
        setLayout(new BorderLayout());
        configurarVentana();
    }

    public void limpiarCampos() {
        txtUsuario.setText("");
        txtGmail.setText("");
        txtContrasena.setText("");
        chkMostrarContrasena.setSelected(false);
        txtContrasena.setEchoChar('●');
    }

    // ==========================================
    // CONSTRUCCIÓN DE INTERFAZ
    // ==========================================

    private void configurarVentana() {
        PanelRedondeado panel = new PanelRedondeado(20);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 36, 30, 36));

        JLabel lblTitulo = new JLabel("Crear Cuenta");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblTitulo);
        panel.add(Box.createRigidArea(new Dimension(0, 24)));

        JLabel lblUsuario = new JLabel("Usuario");
        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblUsuario.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        lblUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUsuario = crearInputGrande();

        JLabel lblGmail = new JLabel("Correo Electrónico");
        lblGmail.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblGmail.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        lblGmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtGmail = crearInputGrande();

        JLabel lblContrasena = new JLabel("Contraseña");
        lblContrasena.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblContrasena.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        lblContrasena.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtContrasena = new JPasswordField();
        aplicarEstiloInput(txtContrasena);
        txtContrasena.setEchoChar('●');

        chkMostrarContrasena = new JCheckBox("Mostrar contraseña");
        chkMostrarContrasena.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        chkMostrarContrasena.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        chkMostrarContrasena.setOpaque(false);
        chkMostrarContrasena.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkMostrarContrasena.addActionListener(e -> {
            txtContrasena.setEchoChar(chkMostrarContrasena.isSelected() ? (char) 0 : '●');
        });

        panel.add(lblUsuario);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(txtUsuario);
        panel.add(Box.createRigidArea(new Dimension(0, 16)));
        panel.add(lblGmail);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(txtGmail);
        panel.add(Box.createRigidArea(new Dimension(0, 16)));
        panel.add(lblContrasena);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(txtContrasena);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(chkMostrarContrasena);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        btnRegistrar = crearBotonEstilizado("Registrarse", UIConfig.COLOR_PRIMARIO, Color.WHITE);
        JPanel cont = new JPanel(new FlowLayout(FlowLayout.CENTER));
        cont.setOpaque(false);
        cont.add(btnRegistrar);
        panel.add(cont);

        JPanel contenedor = new JPanel(new GridBagLayout());
        contenedor.setBackground(UIConfig.COLOR_FONDO);
        contenedor.add(panel);
        add(contenedor, BorderLayout.CENTER);

        btnVolver = crearBotonEstilizado("← Volver", UIConfig.COLOR_TARJETA, UIConfig.COLOR_TEXTO_OSCURO);
        btnVolver.addActionListener(ev -> navigator.navigateTo(AppNavigator.BIENVENIDA));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false);
        bottom.add(btnVolver);
        add(bottom, BorderLayout.SOUTH);

        // ==========================================
        // EVENTOS
        // ==========================================

        btnRegistrar.addActionListener(e -> {
            String usuario = txtUsuario.getText().trim();
            String gmail = txtGmail.getText().trim();
            String contrasena = new String(txtContrasena.getPassword());

            if (usuario.isEmpty() || gmail.isEmpty() || contrasena.isEmpty()) {
                UIUtils.showError(this, "Complete todos los campos");
                return;
            }

            if (contrasena.length() < 6) {
                UIUtils.showError(this, "La contraseña debe tener mínimo 6 caracteres");
                return;
            }

            boolean registrado = authController.registrarUsuario(usuario, gmail, contrasena);

            if (registrado) {
                UIUtils.showSuccess(this, "Usuario registrado exitosamente");
                navigator.navigateTo(AppNavigator.LOGIN);
            } else {
                UIUtils.showError(this, "El usuario o Gmail ya existen");
            }
        });

        txtContrasena.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) btnRegistrar.doClick();
            }
        });
    }

    // ==========================================
    // COMPONENTES ESTILIZADOS
    // ==========================================

    private JTextField crearInputGrande() {
        JTextField txt = new JTextField();
        aplicarEstiloInput(txt);
        return txt;
    }

    private void aplicarEstiloInput(JComponent input) {
        input.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        input.setPreferredSize(new Dimension(340, 44));
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        input.setMinimumSize(new Dimension(300, 44));
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 220), 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        input.setBackground(Color.WHITE);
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
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(180, 44));
        return btn;
    }
}