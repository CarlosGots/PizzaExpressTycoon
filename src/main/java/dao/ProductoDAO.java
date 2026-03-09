package com.mycompany.pizzaexpresstycoon.dao;

import com.mycompany.pizzaexpresstycoon.basedatos.Conexion;
import com.mycompany.pizzaexpresstycoon.modelos.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO responsable de gestionar el catalogo de productos por sucursal.
 * Permite consultar, insertar y cambiar el estado activo/inactivo de productos.
 */
public class ProductoDAO {

    /**
     * Retorna unicamente los productos activos de una sucursal especifica.
     * Esta consulta es la que usa el juego para generar pedidos aleatorios,
     * garantizando que solo se ofrezcan productos disponibles en la sucursal elegida.
     * @param idSucursal ID de la sucursal cuyos productos activos se quieren obtener.
     * @return Lista de productos activos de la sucursal.
     */
    public List<Producto> obtenerActivosPorSucursal(int idSucursal) {
        List<Producto> lista = new ArrayList<>();
        // Filtro activo = 1 para excluir productos desactivados por el administrador
        String sql = "SELECT * FROM productos WHERE activo = 1 AND id_sucursal = ?";
        try {
            Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idSucursal);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Producto p = new Producto();
                p.setIdProducto(rs.getInt("id_producto"));
                p.setNombreProducto(rs.getString("nombre_producto"));
                p.setPrecio(rs.getDouble("precio"));
                p.setActivo(rs.getBoolean("activo"));
                p.setIdSucursal(rs.getInt("id_sucursal"));
                lista.add(p);
            }
        } catch (SQLException e) {
            System.out.println("Error obteniendo productos: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Inserta un nuevo producto en el catalogo de una sucursal.
     * El producto se crea como activo por defecto (activo = true).
     * Usado por el Administrador de Tienda desde el panel de gestion de productos.
     * @param p Objeto Producto con nombre, precio, estado y sucursal asignada.
     * @return true si el producto fue insertado correctamente.
     */
    public boolean insertar(Producto p) {
        String sql = "INSERT INTO productos (nombre_producto, precio, activo, id_sucursal) VALUES (?, ?, ?, ?)";
        try {
            Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, p.getNombreProducto());
            ps.setDouble(2, p.getPrecio());
            ps.setBoolean(3, p.isActivo());
            ps.setInt(4, p.getIdSucursal());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error insertando producto: " + e.getMessage());
            return false;
        }
    }

    /**
     * Activa o desactiva un producto sin eliminarlo de la base de datos.
     * Los productos inactivos no aparecen en el juego pero se conservan
     * para mantener la integridad referencial con los pedidos historicos.
     * @param idProducto ID del producto a modificar.
     * @param activo     true para activar, false para desactivar.
     * @return true si la actualizacion fue exitosa.
     */
    public boolean actualizarEstado(int idProducto, boolean activo) {
        // Solo se modifica el campo activo, no se elimina el registro
        String sql = "UPDATE productos SET activo = ? WHERE id_producto = ?";
        try {
            Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setBoolean(1, activo);
            ps.setInt(2, idProducto);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error actualizando producto: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retorna todos los productos de una sucursal, incluyendo activos e inactivos.
     * Usado por el Administrador de Tienda para ver y gestionar el catalogo completo,
     * a diferencia de obtenerActivosPorSucursal que solo muestra los disponibles en juego.
     * @param idSucursal ID de la sucursal cuyos productos se quieren listar.
     * @return Lista completa de productos de la sucursal.
     */
    public List<Producto> obtenerTodosPorSucursal(int idSucursal) {
        List<Producto> lista = new ArrayList<>();
        // Sin filtro de activo para mostrar todos los productos en el panel de administracion
        String sql = "SELECT * FROM productos WHERE id_sucursal = ?";
        try {
            Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idSucursal);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Producto p = new Producto();
                p.setIdProducto(rs.getInt("id_producto"));
                p.setNombreProducto(rs.getString("nombre_producto"));
                p.setPrecio(rs.getDouble("precio"));
                p.setActivo(rs.getBoolean("activo"));
                p.setIdSucursal(rs.getInt("id_sucursal"));
                lista.add(p);
            }
        } catch (SQLException e) {
            System.out.println("Error obteniendo productos: " + e.getMessage());
        }
        return lista;
    }
}