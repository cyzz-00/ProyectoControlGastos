package com.finanzas.controllers;

import com.finanzas.database.ConexionDB;
import com.finanzas.utils.SeguridadUtil;

public class AuthController {

    private int idUsuarioLogueado = -1;
    private int rolUsuarioLogueado = -1;

    // ==========================================
    // AUTENTICACIÓN
    // ==========================================

    public boolean iniciarSesion(String correo, String contrasena) {
        String hashContrasena = SeguridadUtil.hashSHA256(contrasena);
        boolean acceso = ConexionDB.validarInicioSesion(correo, hashContrasena);

        if (acceso) {
            this.idUsuarioLogueado = ConexionDB.obtenerIdUsuario(correo, hashContrasena);
            this.rolUsuarioLogueado = ConexionDB.obtenerRolUsuario(correo, hashContrasena);
        }
        return acceso;
    }

    // ==========================================
    // REGISTRO
    // ==========================================

    public boolean registrarUsuario(String usuario, String gmail, String contrasena) {
        if (ConexionDB.existeUsuarioOGmail(usuario, gmail)) {
            System.out.println("Validación: El usuario o correo ya existen en el sistema.");
            return false;
        }
        String hashContrasena = SeguridadUtil.hashSHA256(contrasena);
        return ConexionDB.registrarUsuario(usuario, gmail, hashContrasena);
    }

    // ==========================================
    // GETTERS DE SESIÓN
    // ==========================================

    public int getIdUsuarioLogueado() { return idUsuarioLogueado; }
    public int getRolUsuarioLogueado() { return rolUsuarioLogueado; }
}