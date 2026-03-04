package com.mycompany.pizzaexpresstycoon.modelos;

public class Nivel {
    private int idNivel;
    private String descripcion;
    private int tiempoBase;

    public Nivel() {}

    public Nivel(int idNivel, String descripcion, int tiempoBase) {
        this.idNivel = idNivel;
        this.descripcion = descripcion;
        this.tiempoBase = tiempoBase;
    }

    public int getIdNivel() { return idNivel; }
    public void setIdNivel(int idNivel) { this.idNivel = idNivel; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getTiempoBase() { return tiempoBase; }
    public void setTiempoBase(int tiempoBase) { this.tiempoBase = tiempoBase; }
    
}