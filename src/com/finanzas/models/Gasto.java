package com.finanzas.models;

import java.util.Date;

public class Gasto {

    private int idGasto;
    private int idCuenta;
    private String categoria;
    private double monto;
    private Date fecha;
    private String descripcion;

    public Gasto(int idGasto, int idCuenta, String categoria, double monto, Date fecha, String descripcion) {
        this.idGasto = idGasto;
        this.idCuenta = idCuenta;
        this.categoria = categoria;
        this.monto = monto;
        this.fecha = fecha;
        this.descripcion = descripcion;
    }
}