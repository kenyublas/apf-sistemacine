package com.cine.dao;

import com.cine.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public List<Usuario> obtenerTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT id, username, password, tipo_usuario, activo FROM usuarios";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setId(rs.getInt("id"));
                usuario.setUsername(rs.getString("username"));
                usuario.setPassword(rs.getString("password"));
                usuario.setTipoUsuario(rs.getString("tipo_usuario"));
                usuario.setActivo(rs.getBoolean("activo"));

                usuarios.add(usuario);
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo usuarios: " + e.getMessage());
        }
        return usuarios;
    }

    public Usuario buscarPorUsername(String username) {
        String sql = "SELECT id, username, password, tipo_usuario, activo FROM usuarios WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Usuario usuario = new Usuario();
                    usuario.setId(rs.getInt("id"));
                    usuario.setUsername(rs.getString("username"));
                    usuario.setPassword(rs.getString("password"));
                    usuario.setTipoUsuario(rs.getString("tipo_usuario"));
                    usuario.setActivo(rs.getBoolean("activo"));
                    return usuario;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error buscando usuario: " + e.getMessage());
        }
        return null;
    }
    public boolean insertar(Usuario usuario) {
        String sql = "INSERT INTO usuarios (username, password, tipo_usuario) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, usuario.getUsername());
            stmt.setString(2, usuario.getPassword());
            stmt.setString(3, usuario.getTipoUsuario());

            int filasAfectadas = stmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        usuario.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al insertar usuario: " + e.getMessage());
        }
        return false;
    }

    /**
     * Actualiza un usuario existente
     */
    public boolean actualizar(Usuario usuario) {
        String sql = "UPDATE usuarios SET username = ?, password = ?, tipo_usuario = ?, activo = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getUsername());
            stmt.setString(2, usuario.getPassword());
            stmt.setString(3, usuario.getTipoUsuario());
            stmt.setBoolean(4, usuario.isActivo());
            stmt.setInt(5, usuario.getId());

            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar usuario: " + e.getMessage());
        }
        return false;
    }

    /**
     * Elimina un usuario (borrado lógico)
     */
    public boolean eliminar(int id) {
        String sql = "UPDATE usuarios SET activo = false WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar usuario: " + e.getMessage());
        }
        return false;
    }

    /**
     * Obtiene usuarios por tipo
     */
    public List<Usuario> obtenerPorTipo(String tipoUsuario) {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT id, username, password, tipo_usuario, activo FROM usuarios WHERE tipo_usuario = ? AND activo = true";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tipoUsuario);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Usuario usuario = mapResultSetToUsuario(rs);
                    usuarios.add(usuario);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener usuarios por tipo: " + e.getMessage());
        }
        return usuarios;
    }

    private Usuario mapResultSetToUsuario(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setUsername(rs.getString("username"));
        usuario.setPassword(rs.getString("password"));
        usuario.setTipoUsuario(rs.getString("tipo_usuario"));
        usuario.setActivo(rs.getBoolean("activo"));
        return usuario;
    }
    public Usuario obtenerPorId(int id) {
        String sql = "SELECT id, username, password, tipo_usuario, activo FROM usuarios WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Usuario usuario = new Usuario();
                    usuario.setId(rs.getInt("id"));
                    usuario.setUsername(rs.getString("username"));
                    usuario.setPassword(rs.getString("password"));
                    usuario.setTipoUsuario(rs.getString("tipo_usuario"));
                    usuario.setActivo(rs.getBoolean("activo"));
                    return usuario;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo usuario por ID: " + e.getMessage());
        }
        return null;
    }
    public List<Usuario> obtenerTodosParaAdmin() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT id, username, password, tipo_usuario, activo FROM usuarios ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setId(rs.getInt("id"));
                usuario.setUsername(rs.getString("username"));
                usuario.setPassword(rs.getString("password"));
                usuario.setTipoUsuario(rs.getString("tipo_usuario"));
                usuario.setActivo(rs.getBoolean("activo"));
                usuarios.add(usuario);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener usuarios para admin: " + e.getMessage());
        }
        return usuarios;
    }

    /**
     * Crea un nuevo usuario
     */
    public boolean crearUsuario(Usuario usuario) {
        String sql = "INSERT INTO usuarios (username, password, tipo_usuario, activo) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, usuario.getUsername());
            stmt.setString(2, usuario.getPassword());
            stmt.setString(3, usuario.getTipoUsuario());
            stmt.setBoolean(4, usuario.isActivo());

            int filasAfectadas = stmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        usuario.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al crear usuario: " + e.getMessage());
        }
        return false;
    }

    /**
     * Actualiza un usuario existente
     */
    public boolean actualizarUsuario(Usuario usuario) {
        String sql = "UPDATE usuarios SET username = ?, tipo_usuario = ?, activo = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getUsername());
            stmt.setString(2, usuario.getTipoUsuario());
            stmt.setBoolean(3, usuario.isActivo());
            stmt.setInt(4, usuario.getId());

            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar usuario: " + e.getMessage());
        }
        return false;
    }

    /**
     * Cambia la contraseña de un usuario
     */
    public boolean cambiarPassword(int usuarioId, String nuevaPassword) {
        String sql = "UPDATE usuarios SET password = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nuevaPassword);
            stmt.setInt(2, usuarioId);

            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al cambiar contraseña: " + e.getMessage());
        }
        return false;
    }

    /**
     * Verifica si un username ya existe (para evitar duplicados)
     */
    public boolean existeUsername(String username, Integer usuarioIdExcluir) {
        String sql = "SELECT COUNT(*) as count FROM usuarios WHERE username = ? AND id != ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setInt(2, usuarioIdExcluir != null ? usuarioIdExcluir : -1);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al verificar username: " + e.getMessage());
        }
        return false;
    }
}
