package com.finanzas.views;

import com.finanzas.controllers.AuthController;
import com.finanzas.utils.UIConfig;
import com.finanzas.utils.UIUtils;
import com.finanzas.views.components.PanelRedondeado;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class VistaLogin extends JPanel {

    private JTextField txtCorreo;
    private JPasswordField txtContrasena;
    private JCheckBox chkMostrarContrasena;
    private JButton btnIniciarSesion;
    private JButton btnCrearCuenta;
    private JButton btnVolver;
    private AuthController authController;
    private AppNavigator navigator;

    public VistaLogin(AppNavigator navigator) {
        this.navigator = navigator;
        this.authController = new AuthController();
        setBackground(UIConfig.COLOR_FONDO);
        setLayout(new BorderLayout());
        configurarVentana();
    }

    public void limpiarCampos() {
        txtCorreo.setText("");
        txtContrasena.setText("");
        chkMostrarContrasena.setSelected(false);
        txtContrasena.setEchoChar('●');
    }

    // ==========================================
    // CONSTRUCCIÓN DE INTERFAZ
    // ==========================================

    private void configurarVentana() {
        PanelRedondeado panelSesion = new PanelRedondeado(20);
        panelSesion.setLayout(new BoxLayout(panelSesion, BoxLayout.Y_AXIS));
        panelSesion.setBorder(BorderFactory.createEmptyBorder(30, 36, 30, 36));

        JLabel lblTitulo = new JLabel("Iniciar Sesión");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelSesion.add(lblTitulo);
        panelSesion.add(Box.createRigidArea(new Dimension(0, 24)));

        JLabel lblCorreo = new JLabel("Correo Electrónico");
        lblCorreo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblCorreo.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        lblCorreo.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtCorreo = crearInputGrande();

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

        panelSesion.add(lblCorreo);
        panelSesion.add(Box.createRigidArea(new Dimension(0, 8)));
        panelSesion.add(txtCorreo);
        panelSesion.add(Box.createRigidArea(new Dimension(0, 16)));
        panelSesion.add(lblContrasena);
        panelSesion.add(Box.createRigidArea(new Dimension(0, 8)));
        panelSesion.add(txtContrasena);
        panelSesion.add(Box.createRigidArea(new Dimension(0, 8)));
        panelSesion.add(chkMostrarContrasena);
        panelSesion.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel botones = new JPanel();
        botones.setOpaque(false);
        botones.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 8));

        btnIniciarSesion = crearBotonEstilizado("Iniciar Sesión", UIConfig.COLOR_PRIMARIO, Color.WHITE);
        btnCrearCuenta = crearBotonEstilizado("Crear Cuenta", UIConfig.COLOR_TARJETA, UIConfig.COLOR_TEXTO_OSCURO);

        botones.add(btnIniciarSesion);
        botones.add(btnCrearCuenta);
        botones.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelSesion.add(botones);

        JPanel contenedor = new JPanel(new GridBagLayout());
        contenedor.setBackground(UIConfig.COLOR_FONDO);
        contenedor.add(panelSesion);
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

        btnIniciarSesion.addActionListener(e -> {
            String correo = txtCorreo.getText().trim();
            String contrasena = new String(txtContrasena.getPassword());

            if (correo.isEmpty() || contrasena.isEmpty()) {
                UIUtils.showError(this, "Complete todos los campos");
                return;
            }

            boolean exito = authController.iniciarSesion(correo, contrasena);

            if (exito) {
                int rol = authController.getRolUsuarioLogueado();
                int idUsuario = authController.getIdUsuarioLogueado();

                if (rol == 1) {
                    UIUtils.showInfo(this, "Bienvenido Administrador", "Accediendo al panel de control", UIConfig.COLOR_PRIMARIO);
                    navigator.navigateToAdmin();
                } else {
                    UIUtils.showSuccess(this, "¡Bienvenido!");
                    navigator.navigateToPrincipal(idUsuario);
                }
            } else {
                UIUtils.showError(this, "Credenciales incorrectas");
            }
        });

        btnCrearCuenta.addActionListener(e -> navigator.navigateTo(AppNavigator.REGISTRO));

        txtContrasena.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) btnIniciarSesion.doClick();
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
        btn.setPreferredSize(new Dimension(150, 44));
        return btn;
    }
}