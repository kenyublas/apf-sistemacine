package com.cine.controller;

import com.cine.model.Usuario;
import com.cine.service.UsuarioService;
import com.cine.view.UsuarioView;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Controlador para la gestión de usuarios (solo para administradores)
 */
public class UsuarioController {
    private UsuarioView view;
    private UsuarioService service;

    public UsuarioController(UsuarioView view, UsuarioService service) {
        this.view = view;
        this.service = service;

        cargarUsuarios();
        setupEventListeners();
        view.setVisible(true);
    }

    private void cargarUsuarios() {
        List<Usuario> usuarios = service.obtenerTodosLosUsuarios();
        view.actualizarTablaUsuarios(usuarios);
    }

    private void setupEventListeners() {
        view.getBtnAgregar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregarUsuario();
            }
        });

        view.getBtnEditar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editarUsuario();
            }
        });

        view.getBtnEliminar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleActivoUsuario();
            }
        });

        view.getBtnCambiarPassword().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarPassword();
            }
        });

        view.getBtnActualizar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aplicarFiltros();
            }
        });

        view.getBtnVolver().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.dispose();
            }
        });

        // Filtros
        view.getCmbFiltroTipo().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aplicarFiltros();
            }
        });

        view.getCmbFiltroEstado().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aplicarFiltros();
            }
        });
    }

    private void aplicarFiltros() {
        String filtroTipo = (String) view.getCmbFiltroTipo().getSelectedItem();
        String filtroEstado = (String) view.getCmbFiltroEstado().getSelectedItem();

        List<Usuario> usuarios = service.obtenerTodosLosUsuarios();

        // Aplicar filtro por tipo
        if (!"Todos".equals(filtroTipo)) {
            usuarios = service.obtenerUsuariosPorTipo(filtroTipo);
        }

        // Aplicar filtro por estado
        if (!"Todos".equals(filtroEstado)) {
            boolean activo = "Activos".equals(filtroEstado);
            usuarios = usuarios.stream()
                    .filter(u -> u.isActivo() == activo)
                    .toList();
        }

        view.actualizarTablaUsuarios(usuarios);
    }

    private void agregarUsuario() {
        Usuario nuevoUsuario = view.mostrarFormularioUsuario(null);
        if (nuevoUsuario != null) {
            boolean exito = service.crearUsuario(nuevoUsuario);
            if (exito) {
                view.mostrarMensaje("Usuario creado exitosamente.\nContraseña por defecto: 123456");
                cargarUsuarios();
            } else {
                view.mostrarError("Error al crear el usuario. El username ya existe o los datos son inválidos.");
            }
        }
    }

    private void editarUsuario() {
        int usuarioId = view.getUsuarioSeleccionadoId();
        if (usuarioId == -1) {
            view.mostrarError("Por favor, seleccione un usuario para editar.");
            return;
        }

        Usuario usuario = service.obtenerTodosLosUsuarios().stream()
                .filter(u -> u.getId() == usuarioId)
                .findFirst()
                .orElse(null);

        if (usuario == null) {
            view.mostrarError("No se pudo cargar el usuario seleccionado.");
            return;
        }

        Usuario usuarioEditado = view.mostrarFormularioUsuario(usuario);
        if (usuarioEditado != null) {
            boolean exito = service.actualizarUsuario(usuarioEditado);
            if (exito) {
                view.mostrarMensaje("Usuario actualizado exitosamente.");
                cargarUsuarios();
            } else {
                view.mostrarError("Error al actualizar el usuario. El username ya existe o los datos son inválidos.");
            }
        }
    }

    private void toggleActivoUsuario() {
        int usuarioId = view.getUsuarioSeleccionadoId();
        if (usuarioId == -1) {
            view.mostrarError("Por favor, seleccione un usuario para activar/desactivar.");
            return;
        }

        String username = view.getUsuarioSeleccionadoUsername();
        boolean actualmenteActivo = view.getUsuarioSeleccionadoActivo();
        String accion = actualmenteActivo ? "desactivar" : "activar";

        if (view.confirmarAccion("¿Está seguro de que desea " + accion + " al usuario '" + username + "'?")) {
            boolean exito = service.toggleActivo(usuarioId);
            if (exito) {
                view.mostrarMensaje("Usuario " + (actualmenteActivo ? "desactivado" : "activado") + " exitosamente.");
                cargarUsuarios();
            } else {
                view.mostrarError("Error al " + accion + " el usuario.");
            }
        }
    }

    private void cambiarPassword() {
        int usuarioId = view.getUsuarioSeleccionadoId();
        if (usuarioId == -1) {
            view.mostrarError("Por favor, seleccione un usuario para cambiar la contraseña.");
            return;
        }

        String username = view.getUsuarioSeleccionadoUsername();

        if (view.confirmarAccion("¿Está seguro de que desea cambiar la contraseña de '" + username + "'?")) {
            String nuevaPassword = view.mostrarFormularioPassword();
            if (nuevaPassword != null) {
                boolean exito = service.cambiarPassword(usuarioId, nuevaPassword);
                if (exito) {
                    view.mostrarMensaje("Contraseña cambiada exitosamente para el usuario '" + username + "'.");
                } else {
                    view.mostrarError("Error al cambiar la contraseña.");
                }
            }
        }
    }
}