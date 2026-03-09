package com.mycompany.pizzaexpresstycoon.dao;

import com.mycompany.pizzaexpresstycoon.basedatos.Conexion;
import com.mycompany.pizzaexpresstycoon.modelos.Partida;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO responsable de gestionar el ciclo de vida de las partidas en la base de datos.
 * Permite crear, finalizar y consultar partidas de cada jugador.
 */
public class PartidaDAO {

    /**
     * Inserta una nueva partida en la base de datos al momento de iniciar el juego.
     * Utiliza RETURN_GENERATED_KEYS para obtener el ID autogenerado por MySQL
     * y devolverlo al llamador, quien lo usara para asociar pedidos a esta partida.
     * @param p Objeto Partida con los datos del jugador y sucursal seleccionada.
     * @return ID de la partida recien creada, o -1 si ocurrio un error.
     */
    public int insertar(Partida p) {
        String sql = "INSERT INTO partidas (id_usuario, id_sucursal, nivel_alcanzado) VALUES (?, ?, ?)";
        try {
            Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, p.getIdUsuario());
            ps.setInt(2, p.getIdSucursal());
            ps.setInt(3, p.getNivelAlcanzado());
            ps.executeUpdate();
            // Recuperamos el ID generado automaticamente por la base de datos
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("Error insertando partida: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Marca una partida como finalizada registrando la fecha actual como fecha_fin
     * y actualizando el nivel maximo alcanzado por el jugador durante la partida.
     * Se ejecuta cuando el temporizador general llega a cero.
     * @param idPartida      ID de la partida a finalizar.
     * @param nivelAlcanzado Nivel maximo que alcanzo el jugador (1, 2 o 3).
     * @return true si la actualizacion fue exitosa, false si ocurrio un error.
     */
    public boolean finalizar(int idPartida, int nivelAlcanzado) {
        // NOW() registra automaticamente la fecha y hora exacta de finalizacion
        String sql = "UPDATE partidas SET fecha_fin = NOW(), nivel_alcanzado = ? WHERE id_partida = ?";
        try {
            Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, nivelAlcanzado);
            ps.setInt(2, idPartida);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error finalizando partida: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene el historial de partidas de un jugador especifico,
     * ordenadas de la mas reciente a la mas antigua.
     * Se usa para mostrar el historial personal del jugador.
     * @param idUsuario ID del jugador cuyas partidas se quieren consultar.
     * @return Lista de partidas del jugador, vacia si no tiene partidas registradas.
     */
    public List<Partida> obtenerPorUsuario(int idUsuario) {
        List<Partida> lista = new ArrayList<>();
        // ORDER BY fecha_inicio DESC para mostrar primero las partidas mas recientes
        String sql = "SELECT * FROM partidas WHERE id_usuario = ? ORDER BY fecha_inicio DESC";
        try {
            Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Partida p = new Partida();
                p.setIdPartida(rs.getInt("id_partida"));
                p.setIdUsuario(rs.getInt("id_usuario"));
                p.setIdSucursal(rs.getInt("id_sucursal"));
                p.setNivelAlcanzado(rs.getInt("nivel_alcanzado"));
                lista.add(p);
            }
        } catch (SQLException e) {
            System.out.println("Error obteniendo partidas: " + e.getMessage());
        }
        return lista;
    }
}