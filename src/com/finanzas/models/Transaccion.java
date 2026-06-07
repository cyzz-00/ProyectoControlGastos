package com.finanzas.models;

public class Transaccion {

    private int id;
    private int idUsuario;
    private String tipo;
    private float monto;
    private String categoria;
    private String cuentaOrigen;
    private String cuentaDestino;
    private String fecha;
    private String nota;

    public Transaccion(int id, int idUsuario, String tipo, float monto, String categoria,
                       String cuentaOrigen, String cuentaDestino, String fecha, String nota) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.tipo = tipo;
        this.monto = monto;
        this.categoria = categoria;
        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;
        this.fecha = fecha;
        this.nota = nota;
    }

    public int getId() { return id; }
    public int getIdUsuario() { return idUsuario; }
    public String getTipo() { return tipo; }
    public float getMonto() { return monto; }
    public String getCategoria() { return categoria; }
    public String getCuentaOrigen() { return cuentaOrigen; }
    public String getCuentaDestino() { return cuentaDestino; }
    public String getFecha() { return fecha; }
    public String getNota() { return nota; }
}