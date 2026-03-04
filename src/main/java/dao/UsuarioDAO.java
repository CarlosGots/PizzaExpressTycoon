package com.mycompany.pizzaexpresstycoon.dao;

import com.mycompany.pizzaexpresstycoon.basedatos.Conexion;
import com.mycompany.pizzaexpresstycoon.modelos.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public Usuario findByUsername(String username) throws SQLException {
        String sql = "SELECT u.id_usuario, u.nombre, u.username, u.password, r.nombre_rol, u.id_sucursal " +
                     "FROM usuarios u JOIN roles r ON u.id_rol = r.id_rol WHERE u.username = ?";
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("id_usuario"));
                    u.setNombre(rs.getString("nombre"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setNombreRol(rs.getString("nombre_rol"));
                    u.setIdSucursal(rs.getInt("id_sucursal"));
                    return u;
                }
            }
        }
        return null;
    }

    public Usuario login(String username, String password) throws SQLException {
        Usuario u = findByUsername(username);
        if (u != null && u.getPassword().equals(password)) {
            return u;
        }
        return null;
    }

    public boolean insertar(Usuario u, int idRol) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, username, password, id_rol, id_sucursal) VALUES (?,?,?,?,?)";
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getPassword());
            ps.setInt(4, idRol);
            ps.setInt(5, u.getIdSucursal());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Usuario> findAll() throws SQLException {
        List<Usuario> list = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.nombre, u.username, r.nombre_rol, u.id_sucursal " +
                     "FROM usuarios u JOIN roles r ON u.id_rol = r.id_rol";
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("id_usuario"));
                u.setNombre(rs.getString("nombre"));
                u.setUsername(rs.getString("username"));
                u.setNombreRol(rs.getString("nombre_rol"));
                u.setIdSucursal(rs.getInt("id_sucursal"));
                list.add(u);
            }
        }
        return list;
    }
}