package com.finanzas.controllers;

import com.finanzas.database.CuentaDB;
import java.util.List;

public class CuentaControlador {

    private int idUsuario;

    public CuentaControlador(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public boolean registrarNuevaCuenta(String nombre, String categoria, float saldo) {
        return CuentaDB.agregarCuenta(idUsuario, nombre, categoria, saldo);
    }

    public List<String> obtenerListaCuentas() {
        return CuentaDB.obtenerCuentasUsuario(idUsuario);
    }
}