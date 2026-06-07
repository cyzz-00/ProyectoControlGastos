package com.finanzas.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ConexionDB {

    private static final String URL = "jdbc:mysql://localhost:3306/inicio_registro";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "crxz2601";

    // ==========================================
    // GESTIÓN DE CONEXIÓN
    // ==========================================

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("Driver no encontrado");
        }
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    // ==========================================
    // OPERACIONES DE AUTENTICACIÓN
    // ==========================================

    public static boolean existeUsuarioOGmail(String usuario, String gmail) {
        String sql = "SELECT id_usuario FROM usuarios WHERE usuario = ? OR gmail = ?";
        try (Connection conexion = getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, gmail);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean registrarUsuario(String usuario, String gmail, String contrasenaHash) {
        String sql = "INSERT INTO usuarios (usuario, gmail, contraseña, rol) VALUES(?, ?, ?, ?)";
        try (Connection conexion = getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, gmail);
            ps.setString(3, contrasenaHash);
            ps.setInt(4, 2);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean validarInicioSesion(String gmail, String contrasenaHash) {
        String sql = "SELECT id_usuario FROM usuarios WHERE gmail = ? AND contraseña = ?";
        try (Connection conexion = getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, gmail);
            ps.setString(2, contrasenaHash);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static int obtenerIdUsuario(String gmail, String contrasenaHash) {
        String sql = "SELECT id_usuario FROM usuarios WHERE gmail = ? AND contraseña = ?";
        try (Connection conexion = getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, gmail);
            ps.setString(2, contrasenaHash);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id_usuario");
            return -1;
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public static int obtenerRolUsuario(String gmail, String contrasenaHash) {
        String sql = "SELECT rol FROM usuarios WHERE gmail = ? AND contraseña = ?";
        try (Connection conexion = getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, gmail);
            ps.setString(2, contrasenaHash);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("rol");
            return -1;
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }
}