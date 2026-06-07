package com.finanzas.models;

public class Usuario {

    private int id;
    private String nombreUsuario;
    private String contrasenaCifrada;
    private String rol;

    public Usuario(int id, String nombreUsuario, String contrasenaCifrada, String rol) {
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.contrasenaCifrada = contrasenaCifrada;
        this.rol = rol;
    }

    public String getNombreUsuario() { return nombreUsuario; }
    public String getContrasenaCifrada() { return contrasenaCifrada; }
    public String getRol() { return rol; }
}