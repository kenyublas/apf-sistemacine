package com.cine.dao;

import com.cine.model.Cliente;
import com.cine.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public Cliente obtenerPorId(int id) {
        String sql = "SELECT id, usuario_id, nombre_completo, email, telefono, fecha_registro FROM clientes WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCliente(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener cliente por ID: " + e.getMessage());
        }
        return null;
    }

    public Cliente obtenerPorUsuarioId(int usuarioId) {
        String sql = "SELECT id, usuario_id, nombre_completo, email, telefono, fecha_registro FROM clientes WHERE usuario_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCliente(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener cliente por usuario ID: " + e.getMessage());
        }
        return null;
    }

    public boolean insertar(Cliente cliente) {
        String sql = "INSERT INTO clientes (usuario_id, nombre_completo, email, telefono, fecha_registro) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, cliente.getUsuario().getId());
            stmt.setString(2, cliente.getNombreCompleto());
            stmt.setString(3, cliente.getEmail());
            stmt.setString(4, cliente.getTelefono());
            stmt.setDate(5, Date.valueOf(cliente.getFechaRegistro()));

            int filasAfectadas = stmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        cliente.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al insertar cliente: " + e.getMessage());
        }
        return false;
    }

    private Cliente mapResultSetToCliente(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setId(rs.getInt("id"));

        // Obtener usuario
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        Usuario usuario = usuarioDAO.obtenerPorId(rs.getInt("usuario_id"));
        cliente.setUsuario(usuario);

        cliente.setNombreCompleto(rs.getString("nombre_completo"));
        cliente.setEmail(rs.getString("email"));
        cliente.setTelefono(rs.getString("telefono"));
        cliente.setFechaRegistro(rs.getDate("fecha_registro").toLocalDate());

        return cliente;
    }

    public List<Cliente> obtenerTodos() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id, usuario_id, nombre_completo, email, telefono, fecha_registro FROM clientes ORDER BY fecha_registro DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = mapResultSetToCliente(rs);
                clientes.add(cliente);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener clientes: " + e.getMessage());
        }
        return clientes;
    }

    /**
     * Actualiza la información de un cliente
     */
    public boolean actualizar(Cliente cliente) {
        String sql = "UPDATE clientes SET nombre_completo = ?, email = ?, telefono = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cliente.getNombreCompleto());
            stmt.setString(2, cliente.getEmail());
            stmt.setString(3, cliente.getTelefono());
            stmt.setInt(4, cliente.getId());

            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar cliente: " + e.getMessage());
        }
        return false;
    }

    /**
     * Obtiene clientes por nombre (búsqueda)
     */
    public List<Cliente> buscarPorNombre(String nombre) {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id, usuario_id, nombre_completo, email, telefono, fecha_registro FROM clientes WHERE nombre_completo LIKE ? ORDER BY nombre_completo";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nombre + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Cliente cliente = mapResultSetToCliente(rs);
                    clientes.add(cliente);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al buscar clientes por nombre: " + e.getMessage());
        }
        return clientes;
    }

}
