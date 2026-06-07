package com.finanzas.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDB {

    // ==========================================
    // CLASE INTERNA DE DATOS
    // ==========================================

    public static class InfoUsuario {
        public int id;
        public String usuario;
        public String gmail;
        public int rol;
        public int totalCuentas;
        public int totalTransacciones;

        public InfoUsuario(int id, String usuario, String gmail, int rol, int totalCuentas, int totalTransacciones) {
            this.id = id;
            this.usuario = usuario;
            this.gmail = gmail;
            this.rol = rol;
            this.totalCuentas = totalCuentas;
            this.totalTransacciones = totalTransacciones;
        }
    }

    // ==========================================
    // CONSULTAS ADMINISTRATIVAS
    // ==========================================

    public static List<InfoUsuario> obtenerTodosUsuarios() {
        List<InfoUsuario> lista = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.usuario, u.gmail, u.rol, " +
                "(SELECT COUNT(*) FROM cuentas c WHERE c.id_usuario = u.id_usuario) as totalCuentas, " +
                "(SELECT COUNT(*) FROM (" +
                "  SELECT id_usuario FROM movimientos m WHERE m.id_usuario = u.id_usuario " +
                "  UNION ALL " +
                "  SELECT id_usuario FROM transferencias t WHERE t.id_usuario = u.id_usuario" +
                ") tmp) as totalTrans " +
                "FROM usuarios u ORDER BY u.id_usuario ASC";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new InfoUsuario(
                        rs.getInt("id_usuario"),
                        rs.getString("usuario"),
                        rs.getString("gmail"),
                        rs.getInt("rol"),
                        rs.getInt("totalCuentas"),
                        rs.getInt("totalTrans")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public static int obtenerRolPorGmail(String gmail) {
        String sql = "SELECT rol FROM usuarios WHERE gmail = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, gmail);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("rol");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}