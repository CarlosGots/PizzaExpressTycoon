package com.mycompany.pizzaexpresstycoon.modelos;

import java.time.LocalDateTime;

public class Partida {
    private int idPartida;
    private int idUsuario;
    private int idSucursal;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private int nivelAlcanzado;

    public Partida() {}

    public Partida(int idPartida, int idUsuario, int idSucursal, LocalDateTime fechaInicio, LocalDateTime fechaFin, int nivelAlcanzado) {
        this.idPartida = idPartida;
        this.idUsuario = idUsuario;
        this.idSucursal = idSucursal;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.nivelAlcanzado = nivelAlcanzado;
    }

    public int getIdPartida() { return idPartida; }
    public void setIdPartida(int idPartida) { this.idPartida = idPartida; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getIdSucursal() { return idSucursal; }
    public void setIdSucursal(int idSucursal) { this.idSucursal = idSucursal; }

    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDateTime fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDateTime getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDateTime fechaFin) { this.fechaFin = fechaFin; }

    public int getNivelAlcanzado() { return nivelAlcanzado; }
    public void setNivelAlcanzado(int nivelAlcanzado) { this.nivelAlcanzado = nivelAlcanzado; }
}