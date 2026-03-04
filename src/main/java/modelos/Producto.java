package com.mycompany.pizzaexpresstycoon.modelos;

public class Producto {
    private int idProducto;
    private String nombreProducto;
    private double precio;
    private boolean activo;
    private int idSucursal;

    public Producto() {}

    public Producto(int idProducto, String nombreProducto, double precio, boolean activo, int idSucursal) {
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.precio = precio;
        this.activo = activo;
        this.idSucursal = idSucursal;
    }

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public int getIdSucursal() { return idSucursal; }
    public void setIdSucursal(int idSucursal) { this.idSucursal = idSucursal; }
}