package com.mycompany.pizzaexpresstycoon.dao;

import com.mycompany.pizzaexpresstycoon.basedatos.Conexion;
import com.mycompany.pizzaexpresstycoon.modelos.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO responsable de todas las operaciones relacionadas con usuarios:
 * autenticacion, consulta, registro y listado.
 */
public class UsuarioDAO {

    /**
     * Busca un usuario por su nombre de usuario haciendo un JOIN con la tabla roles
     * para obtener el nombre del rol en una sola consulta.
     * Se usa como base para el login y para validar duplicados antes de registrar.
     * @param username Nombre de usuario a buscar.
     * @return Objeto Usuario con todos sus datos, o null si no existe.
     */
    public Usuario findByUsername(String username) throws SQLException {
        // JOIN con roles para obtener el nombre del rol sin hacer una segunda consulta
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

    /**
     * Autentica al usuario verificando username y password.
     * Reutiliza findByUsername para no duplicar la consulta SQL,
     * y valida la contrasena en Java comparando el valor almacenado.
     * @param username Nombre de usuario ingresado en el login.
     * @param password Contrasena ingresada en el login.
     * @return Objeto Usuario autenticado, o null si las credenciales son incorrectas.
     */
    public Usuario login(String username, String password) throws SQLException {
        Usuario u = findByUsername(username);
        // Validacion de contrasena en capa Java tras recuperar el usuario
        if (u != null && u.getPassword().equals(password)) {
            return u;
        }
        return null;
    }

    /**
     * Registra un nuevo usuario en la base de datos.
     * Antes de llamar este metodo se debe verificar que el username no exista
     * usando findByUsername para evitar duplicados (restriccion UNIQUE en BD).
     * @param u     Objeto Usuario con nombre, username, password e id_sucursal.
     * @param idRol ID del rol a asignar (1=jugador, 2=admin_tienda).
     * @return true si el usuario fue insertado correctamente.
     */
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

    /**
     * Retorna la lista completa de usuarios del sistema con su rol asignado.
     * Usado por el Superadministrador para visualizar y gestionar todos los usuarios.
     * El JOIN con roles permite mostrar el nombre del rol en lugar del ID numerico.
     * @return Lista de todos los usuarios registrados en el sistema.
     */
    public List<Usuario> findAll() throws SQLException {
        List<Usuario> list = new ArrayList<>();
        // JOIN con roles para mostrar nombre de rol legible en la tabla de administracion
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