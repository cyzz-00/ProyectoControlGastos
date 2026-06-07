package com.finanzas.models;

public class Cuenta {

    private int idCuenta;
    private int idUsuario;
    private String nombreCuenta;
    private String tipo;
    private String saldo;

    public Cuenta(int idCuenta, int idUsuario, String nombreCuenta, String tipo, String saldo) {
        this.idCuenta = idCuenta;
        this.idUsuario = idUsuario;
        this.nombreCuenta = nombreCuenta;
        this.tipo = tipo;
        this.saldo = saldo;
    }

    public void actualizarSaldo(double monto) {
        this.saldo += monto;
    }
}