package com.cine.service;

import com.cine.dao.UsuarioDAO;
import com.cine.model.Usuario;

public class AuthService {
    private UsuarioDAO usuarioDAO;


    public AuthService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public Usuario autenticar(String username, String password) {
        // Buscar usuario por username
        Usuario usuario = usuarioDAO.buscarPorUsername(username);

        if (usuario != null &&
                usuario.getPassword().equals(password) &&
                usuario.isActivo()) {
            return usuario;
        }
        return null; // Autenticación fallida
    }

    public boolean usuarioExiste(String username) {
        return usuarioDAO.buscarPorUsername(username) != null;
    }

    /**
     * Registra un nuevo cliente en el sistema
     */
    public boolean registrarCliente(String username, String password, String nombreCompleto, String email, String telefono) {
        // Verificar si el usuario ya existe
        if (usuarioExiste(username)) {
            return false;
        }

        // Crear nuevo usuario
        Usuario nuevoUsuario = new Usuario(username, password, "CLIENTE");
        boolean usuarioCreado = usuarioDAO.insertar(nuevoUsuario);


        return false;
    }

    /**
     * Obtiene todos los usuarios del sistema
     */
    public java.util.List<Usuario> obtenerTodosLosUsuarios() {
        return usuarioDAO.obtenerTodos();
    }

    /**
     * Obtiene usuarios por tipo
     */
    public java.util.List<Usuario> obtenerUsuariosPorTipo(String tipoUsuario) {
        return usuarioDAO.obtenerPorTipo(tipoUsuario);
    }
}