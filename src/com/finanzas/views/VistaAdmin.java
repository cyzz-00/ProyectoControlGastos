package com.finanzas.views;

import com.finanzas.database.UsuarioDB;
import com.finanzas.utils.UIConfig;
import com.finanzas.utils.UIUtils;
import com.finanzas.views.components.PanelRedondeado;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class VistaAdmin extends JPanel {

    private AppNavigator navigator;
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;

    public VistaAdmin(AppNavigator navigator) {
        this.navigator = navigator;
        setBackground(UIConfig.COLOR_FONDO);
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        construirHeader();
        construirContenido();
    }

    // ==========================================
    // HEADER
    // ==========================================

    private void construirHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel titulo = new JLabel("Panel de Administrador");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        header.add(titulo, BorderLayout.WEST);

        JButton btnCerrarSesion = crearBotonEstilizado("Cerrar Sesión", UIConfig.COLOR_GASTO, Color.WHITE);
        btnCerrarSesion.addActionListener(e -> {
            int res = UIUtils.showConfirm(this, "Cerrar Sesión", "¿Estás seguro?");
            if (res == 0) navigator.navigateTo(AppNavigator.LOGIN);
        });

        JPanel botonesDer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botonesDer.setOpaque(false);
        botonesDer.add(btnCerrarSesion);
        header.add(botonesDer, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    // ==========================================
    // CONTENIDO PRINCIPAL
    // ==========================================

    private void construirContenido() {
        PanelRedondeado resumenCard = new PanelRedondeado(14);
        resumenCard.setBackground(UIConfig.COLOR_PRIMARIO);
        resumenCard.setLayout(new GridLayout(1, 3, 20, 0));
        resumenCard.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel lblTotalUsuarios = crearLabelResumen("0", "Usuarios Totales");
        JLabel lblTotalCuentas = crearLabelResumen("0", "Cuentas Registradas");
        JLabel lblTotalTrans = crearLabelResumen("0", "Transacciones");

        resumenCard.add(lblTotalUsuarios);
        resumenCard.add(lblTotalCuentas);
        resumenCard.add(lblTotalTrans);

        String[] columnas = {"ID", "Usuario", "Gmail", "Rol", "Cuentas", "Transacciones"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaUsuarios = new JTable(modeloTabla);
        tablaUsuarios.setRowHeight(36);
        tablaUsuarios.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaUsuarios.getTableHeader().setReorderingAllowed(false);
        tablaUsuarios.setSelectionBackground(new Color(74, 144, 226, 60));
        tablaUsuarios.setGridColor(new Color(230, 230, 230));
        tablaUsuarios.setShowHorizontalLines(true);
        tablaUsuarios.setShowVerticalLines(false);

        JTableHeader headerTabla = tablaUsuarios.getTableHeader();
        headerTabla.setFont(new Font("Segoe UI", Font.BOLD, 13));
        headerTabla.setBackground(UIConfig.COLOR_TARJETA);
        headerTabla.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        headerTabla.setPreferredSize(new Dimension(headerTabla.getWidth(), 42));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tablaUsuarios.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tablaUsuarios.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        tablaUsuarios.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        tablaUsuarios.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        JScrollPane scroll = new JScrollPane(tablaUsuarios);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UIConfig.COLOR_TARJETA);

        PanelRedondeado tablaCard = new PanelRedondeado(14);
        tablaCard.setBackground(UIConfig.COLOR_TARJETA);
        tablaCard.setLayout(new BorderLayout());
        tablaCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tablaCard.add(scroll, BorderLayout.CENTER);

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);
        resumenCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        centro.add(resumenCard);
        centro.add(Box.createRigidArea(new Dimension(0, 12)));
        centro.add(tablaCard);

        add(centro, BorderLayout.CENTER);

        cargarDatos(lblTotalUsuarios, lblTotalCuentas, lblTotalTrans);
    }

    // ==========================================
    // CARGA DE DATOS
    // ==========================================

    private void cargarDatos(JLabel lblTotalUsuarios, JLabel lblTotalCuentas, JLabel lblTotalTrans) {
        modeloTabla.setRowCount(0);
        List<UsuarioDB.InfoUsuario> usuarios = UsuarioDB.obtenerTodosUsuarios();

        int totalCuentas = 0, totalTrans = 0;
        for (UsuarioDB.InfoUsuario u : usuarios) {
            modeloTabla.addRow(new Object[]{
                    u.id,
                    u.usuario,
                    u.gmail,
                    u.rol == 1 ? "Administrador" : "Usuario",
                    u.totalCuentas,
                    u.totalTransacciones
            });
            totalCuentas += u.totalCuentas;
            totalTrans += u.totalTransacciones;
        }

        JLabel lblValorUsuarios = (JLabel) lblTotalUsuarios.getClientProperty("valorLabel");
        JLabel lblValorCuentas = (JLabel) lblTotalCuentas.getClientProperty("valorLabel");
        JLabel lblValorTrans = (JLabel) lblTotalTrans.getClientProperty("valorLabel");

        if (lblValorUsuarios != null) lblValorUsuarios.setText(String.valueOf(usuarios.size()));
        if (lblValorCuentas != null) lblValorCuentas.setText(String.valueOf(totalCuentas));
        if (lblValorTrans != null) lblValorTrans.setText(String.valueOf(totalTrans));
    }

    // ==========================================
    // COMPONENTES AUXILIARES
    // ==========================================

    private JLabel crearLabelResumen(String valor, String etiqueta) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblValor.setForeground(Color.WHITE);
        lblValor.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblEtiqueta = new JLabel(etiqueta);
        lblEtiqueta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblEtiqueta.setForeground(new Color(255, 255, 255, 200));
        lblEtiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(lblValor);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(lblEtiqueta);

        JLabel wrapper = new JLabel();
        wrapper.setLayout(new BorderLayout());
        wrapper.add(panel, BorderLayout.CENTER);
        wrapper.setOpaque(false);
        wrapper.putClientProperty("valorLabel", lblValor);
        return wrapper;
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