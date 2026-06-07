package com.finanzas.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CuentaDB {

    // ==========================================
    // CREAR CUENTA
    // ==========================================

    public static boolean agregarCuenta(int idUsuario, String nombreCuenta, String tipo, float saldoInicial) {
        String sql = "INSERT INTO cuentas (id_usuario, nombre_cuenta, saldo, tipo) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUsuario);
            stmt.setString(2, nombreCuenta);
            stmt.setFloat(3, saldoInicial);
            stmt.setString(4, tipo);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ==========================================
    // ACTUALIZAR SALDO
    // ==========================================

    public static boolean modificarSaldoPorNombre(int idUsuario, String nombreCuenta, float delta) {
        String sql = "UPDATE cuentas SET saldo = saldo + ? WHERE id_usuario = ? AND nombre_cuenta = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setFloat(1, delta);
            stmt.setInt(2, idUsuario);
            stmt.setString(3, nombreCuenta);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ==========================================
    // CONSULTAS
    // ==========================================

    public static Float obtenerSaldoCuenta(int idUsuario, String nombreCuenta) {
        String sql = "SELECT saldo FROM cuentas WHERE id_usuario = ? AND nombre_cuenta = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUsuario);
            stmt.setString(2, nombreCuenta);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getFloat("saldo");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static List<String> obtenerCuentasUsuario(int idUsuario) {
        List<String> cuentas = new ArrayList<>();
        String sql = "SELECT nombre_cuenta, tipo, saldo FROM cuentas WHERE id_usuario = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUsuario);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String nombre = rs.getString("nombre_cuenta");
                String tipo = rs.getString("tipo");
                float saldo = rs.getFloat("saldo");
                cuentas.add(nombre + " | Categoría: " + tipo + " | Saldo: $" + saldo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cuentas;
    }

    public static Integer obtenerIdCuentaPorNombre(int idUsuario, String nombreCuenta) {
        String sql = "SELECT id_cuenta FROM cuentas WHERE id_usuario = ? AND nombre_cuenta = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUsuario);
            stmt.setString(2, nombreCuenta);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("id_cuenta");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}