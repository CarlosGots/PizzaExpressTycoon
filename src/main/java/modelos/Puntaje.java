package com.mycompany.pizzaexpresstycoon.modelos;

public class Puntaje {
    private int idPuntaje;
    private int idPartida;
    private int puntajeTotal;

    public Puntaje() {}

    public Puntaje(int idPuntaje, int idPartida, int puntajeTotal) {
        this.idPuntaje = idPuntaje;
        this.idPartida = idPartida;
        this.puntajeTotal = puntajeTotal;
    }

    public int getIdPuntaje() { return idPuntaje; }
    public void setIdPuntaje(int idPuntaje) { this.idPuntaje = idPuntaje; }

    public int getIdPartida() { return idPartida; }
    public void setIdPartida(int idPartida) { this.idPartida = idPartida; }

    public int getPuntajeTotal() { return puntajeTotal; }
    public void setPuntajeTotal(int puntajeTotal) { this.puntajeTotal = puntajeTotal; }
}