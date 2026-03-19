package com.cine.service;

import com.cine.dao.UsuarioDAO;
import com.cine.model.Usuario;

import java.util.List;

/**
 * Servicio para la gestión de usuarios (solo para administradores)
 */
public class UsuarioService {
    private UsuarioDAO usuarioDAO;

    public UsuarioService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    /**
     * Obtiene todos los usuarios para administración
     */
    public List<Usuario> obtenerTodosLosUsuarios() {
        return usuarioDAO.obtenerTodosParaAdmin();
    }

    /**
     * Crea un nuevo usuario
     */
    public boolean crearUsuario(Usuario usuario) {
        if (validarUsuario(usuario) && !usuarioDAO.existeUsername(usuario.getUsername(), null)) {
            return usuarioDAO.crearUsuario(usuario);
        }
        return false;
    }

    /**
     * Actualiza un usuario existente
     */
    public boolean actualizarUsuario(Usuario usuario) {
        if (validarUsuario(usuario) && !usuarioDAO.existeUsername(usuario.getUsername(), usuario.getId())) {
            return usuarioDAO.actualizarUsuario(usuario);
        }
        return false;
    }

    /**
     * Cambia la contraseña de un usuario
     */
    public boolean cambiarPassword(int usuarioId, String nuevaPassword) {
        if (nuevaPassword == null || nuevaPassword.trim().length() < 4) {
            return false;
        }
        return usuarioDAO.cambiarPassword(usuarioId, nuevaPassword.trim());
    }

    /**
     * Activa/desactiva un usuario
     */
    public boolean toggleActivo(int usuarioId) {
        Usuario usuario = usuarioDAO.obtenerPorId(usuarioId);
        if (usuario != null) {
            usuario.setActivo(!usuario.isActivo());
            return usuarioDAO.actualizarUsuario(usuario);
        }
        return false;
    }

    /**
     * Valida los datos de un usuario
     */
    private boolean validarUsuario(Usuario usuario) {
        if (usuario.getUsername() == null || usuario.getUsername().trim().isEmpty()) {
            return false;
        }

        if (usuario.getTipoUsuario() == null || usuario.getTipoUsuario().trim().isEmpty()) {
            return false;
        }

        if (usuario.getUsername().length() < 3 || usuario.getUsername().length() > 50) {
            return false;
        }

        // Validar que el tipo de usuario sea válido
        String tipo = usuario.getTipoUsuario().toUpperCase();
        if (!tipo.equals("ADMIN") && !tipo.equals("EMPLEADO") && !tipo.equals("CLIENTE")) {
            return false;
        }

        return true;
    }

    /**
     * Obtiene usuarios por tipo
     */
    public List<Usuario> obtenerUsuariosPorTipo(String tipoUsuario) {
        List<Usuario> todos = obtenerTodosLosUsuarios();
        return todos.stream()
                .filter(u -> u.getTipoUsuario().equalsIgnoreCase(tipoUsuario))
                .toList();
    }

    /**
     * Obtiene usuarios activos/inactivos
     */
    public List<Usuario> obtenerUsuariosPorEstado(boolean activo) {
        List<Usuario> todos = obtenerTodosLosUsuarios();
        return todos.stream()
                .filter(u -> u.isActivo() == activo)
                .toList();
    }
}