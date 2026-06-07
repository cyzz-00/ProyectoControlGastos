package com.finanzas.views;

import com.finanzas.database.CuentaDB;
import com.finanzas.database.TransaccionDB;
import com.finanzas.utils.UIConfig;
import com.finanzas.utils.UIUtils;
import com.finanzas.views.components.DonutChart;
import com.finanzas.views.components.PanelRedondeado;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class VistaPrincipal extends JPanel {

    private int idUsuarioActivo;
    private AppNavigator navigator;
    private JTabbedPane panelPestanas;

    public VistaPrincipal(AppNavigator navigator, int idUsuario) {
        this.navigator = navigator;
        this.idUsuarioActivo = idUsuario;
        setBackground(UIConfig.COLOR_FONDO);
        setLayout(new BorderLayout());

        panelPestanas = new JTabbedPane(JTabbedPane.TOP);
        panelPestanas.setFont(new Font("Segoe UI", Font.BOLD, 15));
        panelPestanas.setBackground(UIConfig.COLOR_FONDO);

        panelPestanas.add("Inicio", crearPanelInicio());
        panelPestanas.add("Transacciones", crearPanelTransacciones());
        panelPestanas.add("Cuentas", crearPanelCuentas());
        panelPestanas.add("Ajustes", crearPanelAjustes());

        add(panelPestanas, BorderLayout.CENTER);
    }

    // ==========================================
    // REFRESCO INTELIGENTE (CONSERVA PESTAÑA ACTIVA)
    // ==========================================

    public void refreshAll() {
        int pestanaActiva = panelPestanas.getSelectedIndex();
        String tituloActivo = panelPestanas.getTitleAt(pestanaActiva);

        panelPestanas.removeAll();
        panelPestanas.add("Inicio", crearPanelInicio());
        panelPestanas.add("Transacciones", crearPanelTransacciones());
        panelPestanas.add("Cuentas", crearPanelCuentas());
        panelPestanas.add("Ajustes", crearPanelAjustes());

        for (int i = 0; i < panelPestanas.getTabCount(); i++) {
            if (panelPestanas.getTitleAt(i).equals(tituloActivo)) {
                panelPestanas.setSelectedIndex(i);
                break;
            }
        }
        revalidate();
        repaint();
    }

    // ==========================================
    // PANEL INICIO - BALANCE Y GRÁFICA
    // ==========================================

    private JPanel crearPanelInicio() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBackground(UIConfig.COLOR_FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel lblBalance = new JLabel("Balance Total: $0.00");
        lblBalance.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblBalance.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        header.add(lblBalance, BorderLayout.WEST);

        JPanel selector = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        selector.setOpaque(false);
        selector.add(new JLabel("Periodo:"));
        JComboBox<String> cbPeriodo = new JComboBox<>(new String[]{"Mes actual", "Año actual"});
        cbPeriodo.setFont(UIConfig.FUENTE_NORMAL);
        selector.add(cbPeriodo);
        header.add(selector, BorderLayout.EAST);

        p.add(header, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setOpaque(false);
        split.setBorder(null);
        split.setDividerLocation(420);
        split.setResizeWeight(0.45);

        PanelRedondeado izquierda = crearPanelGrafica();
        PanelRedondeado derecha = crearPanelMovimientosHoy();

        split.setLeftComponent(izquierda);
        split.setRightComponent(derecha);
        p.add(split, BorderLayout.CENTER);

        Runnable refresh = () -> refrescarDatosInicio(lblBalance, izquierda, derecha, cbPeriodo);
        cbPeriodo.addActionListener(e -> refresh.run());
        SwingUtilities.invokeLater(refresh);

        return p;
    }

    private PanelRedondeado crearPanelGrafica() {
        PanelRedondeado izquierda = new PanelRedondeado(14);
        izquierda.setBackground(UIConfig.COLOR_TARJETA);
        izquierda.setLayout(new BorderLayout(8, 8));
        izquierda.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        izquierda.setName("panelGrafica");

        JLabel tituloGrafica = new JLabel("Distribución de Gastos");
        tituloGrafica.setFont(UIConfig.FUENTE_SUBTITULO);
        tituloGrafica.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        tituloGrafica.setName("tituloGrafica");
        izquierda.add(tituloGrafica, BorderLayout.NORTH);

        JPanel cuerpoGrafica = new JPanel(new BorderLayout());
        cuerpoGrafica.setOpaque(false);

        DonutChart donut = new DonutChart(new java.util.ArrayList<>());
        donut.setName("donut");
        JPanel wrapDonut = new JPanel(new GridBagLayout());
        wrapDonut.setOpaque(false);
        wrapDonut.add(donut);
        cuerpoGrafica.add(wrapDonut, BorderLayout.NORTH);

        JPanel leyenda = new JPanel();
        leyenda.setLayout(new BoxLayout(leyenda, BoxLayout.Y_AXIS));
        leyenda.setOpaque(false);
        leyenda.setName("leyenda");
        JScrollPane spLeyenda = new JScrollPane(leyenda);
        spLeyenda.setBorder(null);
        spLeyenda.setOpaque(false);
        spLeyenda.getViewport().setOpaque(false);
        cuerpoGrafica.add(spLeyenda, BorderLayout.CENTER);

        izquierda.add(cuerpoGrafica, BorderLayout.CENTER);
        return izquierda;
    }

    private PanelRedondeado crearPanelMovimientosHoy() {
        PanelRedondeado derecha = new PanelRedondeado(14);
        derecha.setBackground(UIConfig.COLOR_TARJETA);
        derecha.setLayout(new BorderLayout(8, 8));
        derecha.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel tituloHoy = new JLabel("Movimientos de Hoy");
        tituloHoy.setFont(UIConfig.FUENTE_SUBTITULO);
        tituloHoy.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        derecha.add(tituloHoy, BorderLayout.NORTH);

        JPanel resumenDia = new JPanel(new GridLayout(1, 2, 10, 0));
        resumenDia.setOpaque(false);
        JLabel lblIngHoy = new JLabel("Ingresos: $0.00");
        lblIngHoy.setForeground(UIConfig.COLOR_INGRESO);
        lblIngHoy.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblIngHoy.setName("ingHoy");
        JLabel lblGasHoy = new JLabel("Gastos: $0.00");
        lblGasHoy.setForeground(UIConfig.COLOR_GASTO);
        lblGasHoy.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblGasHoy.setName("gasHoy");
        resumenDia.add(lblIngHoy);
        resumenDia.add(lblGasHoy);

        JPanel listaHoy = new JPanel();
        listaHoy.setLayout(new BoxLayout(listaHoy, BoxLayout.Y_AXIS));
        listaHoy.setOpaque(false);
        listaHoy.setName("listaHoy");
        JScrollPane spHoy = new JScrollPane(listaHoy);
        spHoy.setBorder(null);
        spHoy.getViewport().setOpaque(false);

        JPanel cuerpoDer = new JPanel(new BorderLayout(8, 10));
        cuerpoDer.setOpaque(false);
        cuerpoDer.add(resumenDia, BorderLayout.NORTH);
        cuerpoDer.add(spHoy, BorderLayout.CENTER);
        derecha.add(cuerpoDer, BorderLayout.CENTER);

        return derecha;
    }

    private void refrescarDatosInicio(JLabel lblBalance, PanelRedondeado izquierda, PanelRedondeado derecha, JComboBox<String> cbPeriodo) {
        String periodo = cbPeriodo.getSelectedIndex() == 0 ? "MES" : "ANIO";

        List<String> cuentas = CuentaDB.obtenerCuentasUsuario(idUsuarioActivo);
        double balance = 0;
        for (String c : cuentas) {
            String[] parts = c.split("\\|");
            if (parts.length >= 3) {
                String saldoStr = parts[2].replaceAll("[^\\d.-]", "");
                try { balance += Double.parseDouble(saldoStr); } catch (Exception ignored) {}
            }
        }
        lblBalance.setText("Balance Total: $" + String.format("%,.2f", balance));

        JLabel tituloGrafica = (JLabel) buscarPorNombre(izquierda, "tituloGrafica");
        if (tituloGrafica != null) {
            tituloGrafica.setText("Distribución de Gastos · " + ("MES".equals(periodo) ? "este mes" : "este año"));
        }

        List<TransaccionDB.GastoCategoria> gastos = TransaccionDB.gastosPorCategoria(idUsuarioActivo, periodo);
        Color[] paleta = {
                new Color(74, 144, 226), new Color(231, 76, 60), new Color(46, 204, 113),
                new Color(241, 196, 15), new Color(155, 89, 182), new Color(230, 126, 34),
                new Color(52, 152, 219), new Color(26, 188, 156)
        };
        List<DonutChart.Slice> slices = new java.util.ArrayList<>();
        for (int i = 0; i < gastos.size(); i++) {
            slices.add(new DonutChart.Slice(gastos.get(i).categoria, gastos.get(i).total, paleta[i % paleta.length]));
        }

        DonutChart donut = (DonutChart) buscarPorNombre(izquierda, "donut");
        if (donut != null) {
            donut.updateSlices(slices);
            donut.revalidate();
            donut.repaint();
        }

        JPanel leyenda = (JPanel) buscarPorNombre(izquierda, "leyenda");
        if (leyenda != null) {
            leyenda.removeAll();
            double totalGastos = gastos.stream().mapToDouble(g -> g.total).sum();
            for (int i = 0; i < gastos.size(); i++) {
                TransaccionDB.GastoCategoria g = gastos.get(i);
                double pct = totalGastos > 0 ? (g.total / totalGastos) * 100 : 0;
                JPanel fila = new JPanel(new BorderLayout(8, 0));
                fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
                fila.setOpaque(false);
                JPanel colorBox = new JPanel();
                colorBox.setBackground(paleta[i % paleta.length]);
                colorBox.setPreferredSize(new Dimension(14, 14));
                fila.add(colorBox, BorderLayout.WEST);
                JLabel txt = new JLabel(String.format("%s   %.1f%%   $%,.2f", g.categoria, pct, g.total));
                txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                txt.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
                fila.add(txt, BorderLayout.CENTER);
                leyenda.add(fila);
                leyenda.add(Box.createRigidArea(new Dimension(0, 4)));
            }
            if (gastos.isEmpty()) {
                JLabel vacio = new JLabel("Sin gastos en este periodo.");
                vacio.setForeground(UIConfig.COLOR_TEXTO_CLARO);
                vacio.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                leyenda.add(vacio);
            }
            leyenda.revalidate();
            leyenda.repaint();
        }

        String hoy = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
        List<com.finanzas.models.Transaccion> transHoy = new java.util.ArrayList<>();
        double ingHoy = 0, gasHoy = 0;
        for (com.finanzas.models.Transaccion t : TransaccionDB.obtenerTransaccionesUsuario(idUsuarioActivo)) {
            if (t.getFecha() != null && t.getFecha().startsWith(hoy)) {
                transHoy.add(t);
                if ("Ingreso".equalsIgnoreCase(t.getTipo())) ingHoy += t.getMonto();
                else if ("Gasto".equalsIgnoreCase(t.getTipo())) gasHoy += t.getMonto();
            }
        }

        transHoy.sort((t1, t2) -> {
            String f1 = t1.getFecha() != null ? t1.getFecha() : "";
            String f2 = t2.getFecha() != null ? t2.getFecha() : "";
            return f2.compareTo(f1);
        });

        JLabel lblIngHoy = (JLabel) buscarPorNombre(derecha, "ingHoy");
        JLabel lblGasHoy = (JLabel) buscarPorNombre(derecha, "gasHoy");
        if (lblIngHoy != null) lblIngHoy.setText("Ingresos: $" + String.format("%,.2f", ingHoy));
        if (lblGasHoy != null) lblGasHoy.setText("Gastos: $" + String.format("%,.2f", gasHoy));

        JPanel listaHoy = (JPanel) buscarPorNombre(derecha, "listaHoy");
        if (listaHoy != null) {
            listaHoy.removeAll();
            if (transHoy.isEmpty()) {
                JLabel vacio = new JLabel("  No hay movimientos hoy.");
                vacio.setForeground(UIConfig.COLOR_TEXTO_CLARO);
                vacio.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                listaHoy.add(vacio);
            } else {
                for (com.finanzas.models.Transaccion t : transHoy) {
                    listaHoy.add(crearFilaTransaccion(t));
                }
            }
            listaHoy.revalidate();
            listaHoy.repaint();
        }
    }

    private Component buscarPorNombre(Component root, String name) {
        if (name.equals(root.getName())) return root;
        if (root instanceof Container) {
            for (Component c : ((Container) root).getComponents()) {
                Component found = buscarPorNombre(c, name);
                if (found != null) return found;
            }
        }
        return null;
    }

    // ==========================================
    // PANEL TRANSACCIONES
    // ==========================================

    private JPanel crearPanelTransacciones() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBackground(UIConfig.COLOR_FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel lista = new JPanel();
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setOpaque(false);

        JScrollPane sp = new JScrollPane(lista);
        sp.setBorder(null);
        sp.getViewport().setOpaque(false);
        p.add(sp, BorderLayout.CENTER);

        JButton btnAgregar = crearBotonCircular("+");
        btnAgregar.addActionListener(e -> new NewTransactionDialog(navigator, idUsuarioActivo).setVisible(true));
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sur.setOpaque(false);
        sur.add(btnAgregar);
        p.add(sur, BorderLayout.SOUTH);

        renderTransaccionesAgrupadas(lista);
        return p;
    }

    private void renderTransaccionesAgrupadas(JPanel contenedor) {
        contenedor.removeAll();
        List<com.finanzas.models.Transaccion> todas = TransaccionDB.obtenerTransaccionesUsuario(idUsuarioActivo);

        if (todas.isEmpty()) {
            JLabel vacio = new JLabel("No hay transacciones registradas.");
            vacio.setForeground(UIConfig.COLOR_TEXTO_CLARO);
            vacio.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            contenedor.add(vacio);
            return;
        }

        java.util.Map<String, List<com.finanzas.models.Transaccion>> porDia = new java.util.LinkedHashMap<>();
        for (com.finanzas.models.Transaccion t : todas) {
            String dia = (t.getFecha() != null && t.getFecha().length() >= 10) ? t.getFecha().substring(0, 10) : "Sin fecha";
            porDia.computeIfAbsent(dia, k -> new java.util.ArrayList<>()).add(t);
        }

        for (String dia : porDia.keySet()) {
            List<com.finanzas.models.Transaccion> delDia = porDia.get(dia);
            double ingDia = 0, gasDia = 0;
            for (com.finanzas.models.Transaccion t : delDia) {
                if ("Ingreso".equalsIgnoreCase(t.getTipo())) ingDia += t.getMonto();
                else if ("Gasto".equalsIgnoreCase(t.getTipo())) gasDia += t.getMonto();
            }

            PanelRedondeado card = new PanelRedondeado(12);
            card.setBackground(UIConfig.COLOR_TARJETA);
            card.setLayout(new BorderLayout(8, 8));
            card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

            JPanel head = new JPanel(new BorderLayout());
            head.setOpaque(false);
            JLabel lblFecha = new JLabel(formatearFechaBonita(dia));
            lblFecha.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblFecha.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
            head.add(lblFecha, BorderLayout.WEST);

            JPanel totales = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
            totales.setOpaque(false);
            if (ingDia > 0) {
                JLabel li = new JLabel("+$" + String.format("%,.2f", ingDia));
                li.setForeground(UIConfig.COLOR_INGRESO);
                li.setFont(new Font("Segoe UI", Font.BOLD, 14));
                totales.add(li);
            }
            if (gasDia > 0) {
                JLabel lg = new JLabel("-$" + String.format("%,.2f", gasDia));
                lg.setForeground(UIConfig.COLOR_GASTO);
                lg.setFont(new Font("Segoe UI", Font.BOLD, 14));
                totales.add(lg);
            }
            head.add(totales, BorderLayout.EAST);

            card.add(head, BorderLayout.NORTH);

            JPanel movimientos = new JPanel();
            movimientos.setLayout(new BoxLayout(movimientos, BoxLayout.Y_AXIS));
            movimientos.setOpaque(false);
            for (int i = 0; i < delDia.size(); i++) {
                movimientos.add(crearFilaTransaccion(delDia.get(i)));
                if (i < delDia.size() - 1) {
                    JSeparator sep = new JSeparator();
                    sep.setForeground(new Color(230, 235, 240));
                    sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                    JPanel sepWrap = new JPanel(new BorderLayout());
                    sepWrap.setOpaque(false);
                    sepWrap.setBorder(BorderFactory.createEmptyBorder(4, 60, 4, 60));
                    sepWrap.add(sep, BorderLayout.CENTER);
                    sepWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 9));
                    movimientos.add(sepWrap);
                }
            }
            card.add(movimientos, BorderLayout.SOUTH);

            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height + 40));
            contenedor.add(card);
            contenedor.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        contenedor.revalidate();
        contenedor.repaint();
    }

    private JPanel crearFilaTransaccion(com.finanzas.models.Transaccion t) {
        JPanel fila = new JPanel(new BorderLayout(10, 0));
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        fila.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        acciones.setOpaque(false);

        JButton btnEditar = crearBotonAccion("✎", new Color(52, 152, 219), "Editar transacción");
        btnEditar.addActionListener(e -> new EditTransactionDialog(navigator, t).setVisible(true));

        JButton btnEliminar = crearBotonAccion("✕", UIConfig.COLOR_GASTO, "Eliminar transacción");
        btnEliminar.addActionListener(e -> {
            int res = UIUtils.showConfirm(this, "Eliminar Transacción",
                    "¿Estás seguro de eliminar esta transacción de $" + String.format("%,.2f", t.getMonto()) + "?");
            if (res == 0) {
                boolean ok = TransaccionDB.eliminarTransaccion(t.getId(), t.getTipo());
                if (ok) {
                    UIUtils.showSuccess(this, "Transacción eliminada");
                    navigator.reloadPrincipal();
                } else {
                    UIUtils.showError(this, "Error al eliminar la transacción");
                }
            }
        });

        acciones.add(btnEditar);
        acciones.add(btnEliminar);
        fila.add(acciones, BorderLayout.WEST);

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JLabel tipo = new JLabel(t.getTipo() + (t.getCategoria() != null && !t.getCategoria().isEmpty() ? " · " + t.getCategoria() : ""));
        tipo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tipo.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
        tipo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel cuenta = new JLabel(t.getCuentaOrigen() != null ? t.getCuentaOrigen() : "");
        cuenta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cuenta.setForeground(UIConfig.COLOR_TEXTO_CLARO);
        cuenta.setAlignmentX(Component.LEFT_ALIGNMENT);

        centro.add(tipo);
        centro.add(Box.createRigidArea(new Dimension(0, 4)));
        centro.add(cuenta);
        fila.add(centro, BorderLayout.CENTER);

        JLabel monto = new JLabel((("Gasto".equalsIgnoreCase(t.getTipo())) ? "-" : "+") + "$" + String.format("%,.2f", t.getMonto()));
        monto.setFont(new Font("Segoe UI", Font.BOLD, 16));
        monto.setForeground("Gasto".equalsIgnoreCase(t.getTipo()) ? UIConfig.COLOR_GASTO : UIConfig.COLOR_INGRESO);
        monto.setVerticalAlignment(SwingConstants.CENTER);
        fila.add(monto, BorderLayout.EAST);

        return fila;
    }

    private String formatearFechaBonita(String yyyyMMdd) {
        try {
            java.util.Date d = new java.text.SimpleDateFormat("yyyy-MM-dd").parse(yyyyMMdd);
            String hoy = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
            if (hoy.equals(yyyyMMdd)) return "Hoy — " + yyyyMMdd;
            return new java.text.SimpleDateFormat("EEEE dd 'de' MMMM, yyyy", new java.util.Locale("es", "ES")).format(d);
        } catch (Exception e) { return yyyyMMdd; }
    }

    // ==========================================
    // PANEL CUENTAS
    // ==========================================

    private JPanel crearPanelCuentas() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBackground(UIConfig.COLOR_FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        PanelRedondeado balanceCard = new PanelRedondeado(14);
        balanceCard.setBackground(new Color(74, 144, 226));
        balanceCard.setLayout(new BorderLayout());
        balanceCard.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblTituloBal = new JLabel("Balance General");
        lblTituloBal.setForeground(new Color(255, 255, 255, 200));
        lblTituloBal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        balanceCard.add(lblTituloBal, BorderLayout.NORTH);

        JLabel lblBalance = new JLabel("$0.00");
        lblBalance.setForeground(Color.WHITE);
        lblBalance.setFont(new Font("Segoe UI", Font.BOLD, 32));
        balanceCard.add(lblBalance, BorderLayout.CENTER);

        p.add(balanceCard, BorderLayout.NORTH);

        List<String> cuentas = CuentaDB.obtenerCuentasUsuario(idUsuarioActivo);
        JPanel lista = new JPanel();
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setOpaque(false);

        double totalBalance = 0;
        if (cuentas.isEmpty()) {
            JLabel vacio = new JLabel("No hay cuentas registradas.");
            vacio.setForeground(UIConfig.COLOR_TEXTO_CLARO);
            lista.add(vacio);
        } else {
            for (String c : cuentas) {
                String[] parts = c.split("\\|");
                String nombre = parts[0].trim();
                String tipo = parts.length > 1 ? parts[1].trim() : "";
                double saldo = 0;
                if (parts.length >= 3) {
                    try { saldo = Double.parseDouble(parts[2].replaceAll("[^\\d.-]", "")); } catch (Exception ignored) {}
                }
                totalBalance += saldo;

                final double saldoFinal = saldo;
                final String nombreFinal = nombre;

                PanelRedondeado tarjeta = new PanelRedondeado(10);
                tarjeta.setBackground(UIConfig.COLOR_TARJETA);
                tarjeta.setLayout(new BorderLayout(8, 0));
                tarjeta.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
                tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

                JPanel info = new JPanel();
                info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
                info.setOpaque(false);
                JLabel lblNom = new JLabel(nombreFinal);
                lblNom.setFont(new Font("Segoe UI", Font.BOLD, 16));
                lblNom.setForeground(UIConfig.COLOR_TEXTO_OSCURO);
                lblNom.setAlignmentX(Component.LEFT_ALIGNMENT);
                JLabel lblTipo = new JLabel(tipo);
                lblTipo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                lblTipo.setForeground(UIConfig.COLOR_TEXTO_CLARO);
                lblTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
                info.add(lblNom);
                info.add(Box.createRigidArea(new Dimension(0, 3)));
                info.add(lblTipo);

                JLabel lblSaldo = new JLabel("$" + String.format("%,.2f", saldoFinal));
                lblSaldo.setFont(new Font("Segoe UI", Font.BOLD, 18));
                lblSaldo.setForeground(saldoFinal >= 0 ? UIConfig.COLOR_INGRESO : UIConfig.COLOR_GASTO);

                JButton btnEditar = crearBotonIcono("✎", UIConfig.COLOR_PRIMARIO);
                btnEditar.addActionListener(e -> abrirDialogoEditarMonto(nombreFinal, saldoFinal));

                JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
                derecha.setOpaque(false);
                derecha.add(lblSaldo);
                derecha.add(btnEditar);

                tarjeta.add(info, BorderLayout.WEST);
                tarjeta.add(derecha, BorderLayout.EAST);

                lista.add(tarjeta);
                lista.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        }
        lblBalance.setText("$" + String.format("%,.2f", totalBalance));

        JScrollPane sp = new JScrollPane(lista);
        sp.setBorder(null);
        sp.getViewport().setOpaque(false);
        p.add(sp, BorderLayout.CENTER);

        JButton btnAgregarCuenta = crearBotonEstilizado("+ Agregar Cuenta", UIConfig.COLOR_PRIMARIO, Color.WHITE);
        btnAgregarCuenta.addActionListener(e -> {
            Object[] result = UIUtils.showAccountDialog(this, "Nueva Cuenta");
            if (result != null) {
                String nombre = (String) result[0];
                float saldo = (Float) result[1];
                if (!nombre.isEmpty()) {
                    boolean exito = CuentaDB.agregarCuenta(idUsuarioActivo, nombre, "Otro", saldo);
                    if (exito) {
                        if (saldo > 0) {
                            TransaccionDB.agregarTransaccion(idUsuarioActivo, "Ingreso", saldo, "Ajuste", nombre, null,
                                    new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()), "Saldo inicial");
                        }
                        UIUtils.showSuccess(this, "Cuenta '" + nombre + "' agregada correctamente");
                        navigator.reloadPrincipal();
                    } else {
                        UIUtils.showError(this, "Error al agregar la cuenta. Verifica que no exista ya.");
                    }
                }
            }
        });

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sur.setOpaque(false);
        sur.add(btnAgregarCuenta);
        p.add(sur, BorderLayout.SOUTH);

        return p;
    }

    private void abrirDialogoEditarMonto(String nombreCuenta, double saldoActual) {
        Object[] result = UIUtils.showEditAmountDialog(this, "Editar: " + nombreCuenta, saldoActual);
        if (result != null) {
            float delta = (Float) result[0];
            if (delta != 0) {
                boolean ok = CuentaDB.modificarSaldoPorNombre(idUsuarioActivo, nombreCuenta, delta);
                if (ok) {
                    String tipo = delta >= 0 ? "Ingreso" : "Gasto";
                    TransaccionDB.agregarTransaccion(idUsuarioActivo, tipo, Math.abs(delta), "Ajuste", nombreCuenta, null,
                            new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()), "Ajuste manual");
                    UIUtils.showSuccess(this, "Saldo actualizado correctamente");
                    navigator.reloadPrincipal();
                } else {
                    UIUtils.showError(this, "Error al actualizar el saldo");
                }
            }
        }
    }

    // ==========================================
    // PANEL AJUSTES
    // ==========================================

    private JPanel crearPanelAjustes() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UIConfig.COLOR_FONDO);

        JButton btnCerrarSesion = crearBotonEstilizado("Cerrar Sesión", UIConfig.COLOR_GASTO, Color.WHITE);
        btnCerrarSesion.addActionListener(e -> {
            int res = UIUtils.showConfirm(this, "Cerrar Sesión", "¿Estás seguro que deseas cerrar sesión?");
            if (res == 0) navigator.navigateTo(AppNavigator.LOGIN);
        });

        p.add(btnCerrarSesion);
        return p;
    }

    // ==========================================
    // FÁBRICAS DE BOTONES
    // ==========================================

    private JButton crearBotonCircular(String texto) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(getBackground().darker());
                else if (getModel().isRollover()) g2.setColor(getBackground().brighter());
                else g2.setColor(getBackground());
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 26));
        btn.setBackground(UIConfig.COLOR_PRIMARIO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(60, 60));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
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
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 40));
        return btn;
    }

    private JButton crearBotonIcono(String icono, Color bg) {
        JButton btn = new JButton(icono) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(getBackground().darker());
                else if (getModel().isRollover()) g2.setColor(getBackground().brighter());
                else g2.setColor(getBackground());
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(36, 36));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("Editar saldo");
        return btn;
    }

    private JButton crearBotonAccion(String icono, Color bg, String tooltip) {
        JButton btn = new JButton(icono) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(getBackground().darker());
                else if (getModel().isRollover()) g2.setColor(getBackground().brighter());
                else g2.setColor(getBackground());
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(32, 32));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tooltip);
        return btn;
    }
}