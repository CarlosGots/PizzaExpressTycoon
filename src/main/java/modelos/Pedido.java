package com.mycompany.pizzaexpresstycoon.modelos;

public class Pedido {
    private int idPedido;
    private int idPartida;
    private int idUsuario;
    private String estado;
    private int tiempoLimite;

    private String fechaCreacion;
    private String fechaEntrega;

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

     public String getFechaEntrega() { return fechaEntrega; }
     public void setFechaEntrega(String fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    
    public Pedido() {}

    public Pedido(int idPedido, int idPartida, int idUsuario, String estado, int tiempoLimite) {
        this.idPedido = idPedido;
        this.idPartida = idPartida;
        this.idUsuario = idUsuario;
        this.estado = estado;
        this.tiempoLimite = tiempoLimite;
    }

    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }

    public int getIdPartida() { return idPartida; }
    public void setIdPartida(int idPartida) { this.idPartida = idPartida; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public int getTiempoLimite() { return tiempoLimite; }
    public void setTiempoLimite(int tiempoLimite) { this.tiempoLimite = tiempoLimite; }
}