package com.mycompany.pizzaexpresstycoon.dao;

import com.mycompany.pizzaexpresstycoon.basedatos.Conexion;
import java.sql.*;

/**
 * DAO responsable de la creacion y gestion de pedidos durante el juego.
 * Contiene la logica transaccional mas critica del sistema: el cambio de estado
 * con registro de historial, que usa transacciones SQL para garantizar consistencia.
 */
public class PedidoDAO {

    /**
     * Crea un nuevo pedido en la base de datos al momento de generarse automaticamente
     * durante la partida. Retorna el ID generado para poder agregar su detalle.
     * Usa RETURN_GENERATED_KEYS para obtener el ID asignado por MySQL.
     * @param idPartida    ID de la partida activa a la que pertenece el pedido.
     * @param idUsuario    ID del jugador que esta jugando la partida.
     * @param estado       Estado inicial del pedido (siempre "RECIBIDA").
     * @param tiempoLimite Segundos disponibles para completar el pedido segun el nivel actual.
     * @return ID del pedido recien creado, o -1 si ocurrio un error.
     */
    public int crearPedido(int idPartida, int idUsuario, String estado, int tiempoLimite) throws SQLException {
        String sql = "INSERT INTO pedidos (id_partida, id_usuario, estado, tiempo_limite) VALUES (?,?,?,?)";
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idPartida);
            ps.setInt(2, idUsuario);
            ps.setString(3, estado);
            ps.setInt(4, tiempoLimite);
            ps.executeUpdate();
            // Recuperamos el ID autogenerado para asociar el detalle del pedido
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Registra el detalle del pedido: que producto contiene, cantidad y precio.
     * Se ejecuta inmediatamente despues de crearPedido usando el ID retornado.
     * @param idPedido       ID del pedido al que pertenece este detalle.
     * @param idProducto     ID del producto asignado aleatoriamente al pedido.
     * @param cantidad       Cantidad del producto (siempre 1 en este sistema).
     * @param precioUnitario Precio del producto al momento de crear el pedido.
     */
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

    /**
     * Actualiza el estado de un pedido Y registra el cambio en historial_estados
     * dentro de una misma transaccion SQL.
     *
     * Se usa setAutoCommit(false) para que ambas operaciones (UPDATE + INSERT)
     * se ejecuten de forma atomica: si cualquiera falla, se hace rollback y
     * ninguna de las dos queda registrada, manteniendo consistencia en la BD.
     *
     * Este metodo es el mas critico del sistema ya que se ejecuta cada vez que
     * el jugador avanza un pedido o cuando expira el tiempo limite.
     *
     * @param idPedido    ID del pedido cuyo estado se va a cambiar.
     * @param nuevoEstado Nuevo estado a asignar (PREPARANDO, EN_HORNO, ENTREGADA, etc).
     * @return true si ambas operaciones fueron exitosas y se hizo commit.
     * @throws SQLException si ocurre un error, se hace rollback automaticamente.
     */
    public boolean actualizarEstadoConHistorial(int idPedido, String nuevoEstado) throws SQLException {
        String updateSql = "UPDATE pedidos SET estado = ? WHERE id_pedido = ?";
        String insertHist = "INSERT INTO historial_estados (id_pedido, estado) VALUES (?, ?)";
        try (Connection conn = Conexion.getConexion()) {
            // Desactivamos autocommit para manejar la transaccion manualmente
            conn.setAutoCommit(false);
            try (PreparedStatement psUpd  = conn.prepareStatement(updateSql);
                 PreparedStatement psHist = conn.prepareStatement(insertHist)) {
                // Operacion 1: actualizar estado actual del pedido
                psUpd.setString(1, nuevoEstado);
                psUpd.setInt(2, idPedido);
                psUpd.executeUpdate();
                // Operacion 2: registrar el cambio en el historial
                psHist.setInt(1, idPedido);
                psHist.setString(2, nuevoEstado);
                psHist.executeUpdate();
                // Si ambas operaciones fueron exitosas, confirmamos la transaccion
                conn.commit();
                return true;
            } catch (SQLException ex) {
                // Si cualquiera falla, revertimos ambas operaciones
                conn.rollback();
                throw ex;
            } finally {
                // Restauramos el modo autocommit para no afectar otras operaciones
                conn.setAutoCommit(true);
            }
        }
    }
}