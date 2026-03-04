package com.mycompany.pizzaexpresstycoon.dao;

import com.mycompany.pizzaexpresstycoon.basedatos.Conexion;
import java.sql.*;

public class PedidoDAO {

    public int crearPedido(int idPartida, int idUsuario, String estado, int tiempoLimite) throws SQLException {
        String sql = "INSERT INTO pedidos (id_partida, id_usuario, estado, tiempo_limite) VALUES (?,?,?,?)";
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idPartida);
            ps.setInt(2, idUsuario);
            ps.setString(3, estado);
            ps.setInt(4, tiempoLimite);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public void agregarDetalle(int idPedido, int idProducto, int cantidad, double precioUnitario) throws SQLException {
        String sql = "INSERT INTO detalle_pedidos (id_pedido, id_producto, cantidad, precio_unitario) VALUES (?,?,?,?)";
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad);
            ps.setDouble(4, precioUnitario);
            ps.executeUpdate();
        }
    }

    public boolean actualizarEstadoConHistorial(int idPedido, String nuevoEstado) throws SQLException {
        String updateSql = "UPDATE pedidos SET estado = ? WHERE id_pedido = ?";
        String insertHist = "INSERT INTO historial_estados (id_pedido, estado) VALUES (?, ?)";
        try (Connection conn = Conexion.getConexion()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUpd = conn.prepareStatement(updateSql);
                 PreparedStatement psHist = conn.prepareStatement(insertHist)) {
                psUpd.setString(1, nuevoEstado);
                psUpd.setInt(2, idPedido);
                psUpd.executeUpdate();
                psHist.setInt(1, idPedido);
                psHist.setString(2, nuevoEstado);
                psHist.executeUpdate();
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}