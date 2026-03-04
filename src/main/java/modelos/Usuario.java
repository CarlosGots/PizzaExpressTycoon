package com.mycompany.pizzaexpresstycoon.modelos;

public class Usuario {
    private int idUsuario;
    private String nombre;
    private String username;
    private String password;
    private String nombreRol;
    private Integer idSucursal;

    public Usuario() {}

    public Usuario(int idUsuario, String nombre, String username, String nombreRol, Integer idSucursal) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.username = username;
        this.nombreRol = nombreRol;
        this.idSucursal = idSucursal;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNombreRol() { return nombreRol; }
    public void setNombreRol(String nombreRol) { this.nombreRol = nombreRol; }

    public Integer getIdSucursal() { return idSucursal; }
    public void setIdSucursal(Integer idSucursal) { this.idSucursal = idSucursal; }
}