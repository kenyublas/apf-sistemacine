package com.cine.controller;

import com.cine.model.Pelicula;
import com.cine.service.PeliculaService;
import com.cine.view.PeliculaView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Controlador para la gestión de películas.
 * Maneja las interacciones entre la vista y el servicio.
 */
public class PeliculaController {
    private PeliculaView view;
    private PeliculaService service;

    /**
     * Constructor del controlador
     */
    public PeliculaController(PeliculaView view, PeliculaService service) {
        this.view = view;
        this.service = service;

        // Cargar datos iniciales
        cargarPeliculas();

        // Configurar event listeners
        setupEventListeners();

        // Mostrar la vista
        view.setVisible(true);
    }

    /**
     * Configura los event listeners para los botones de la vista
     */
    private void setupEventListeners() {
        // Botón Agregar
        view.getBtnAgregar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregarPelicula();
            }
        });

        // Botón Editar
        view.getBtnEditar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editarPelicula();
            }
        });

        // Botón Eliminar
        view.getBtnEliminar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarPelicula();
            }
        });

        // Botón Actualizar
        view.getBtnActualizar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarPeliculas();
            }
        });

        // Botón Volver
        view.getBtnVolver().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.dispose(); // Cierra la ventana de gestión de películas
            }
        });
    }

    /**
     * Carga las películas desde el servicio y actualiza la vista
     */
    private void cargarPeliculas() {
        List<Pelicula> peliculas = service.obtenerTodasLasPeliculas();
        view.actualizarTablaPeliculas(peliculas);
    }

    /**
     * Maneja la acción de agregar una nueva película
     */
    private void agregarPelicula() {
        // Mostrar formulario de película (con null para indicar que es nueva)
        Pelicula nuevaPelicula = view.mostrarFormularioPelicula(null);

        if (nuevaPelicula != null) {
            boolean exito = service.crearPelicula(nuevaPelicula);
            if (exito) {
                view.mostrarMensaje("Película agregada exitosamente.");
                cargarPeliculas(); // Recargar la lista
            } else {
                view.mostrarError("Error al agregar la película.");
            }
        }
    }

    /**
     * Maneja la acción de editar una película existente
     */
    private void editarPelicula() {
        // Obtener la fila seleccionada en la tabla
        int selectedRow = view.getTablaPeliculas().getSelectedRow();

        if (selectedRow == -1) {
            view.mostrarError("Por favor, seleccione una película para editar.");
            return;
        }

        // Obtener el ID de la película seleccionada (primera columna)
        int id = (int) view.getTablaPeliculas().getValueAt(selectedRow, 0);

        // Obtener la película desde la base de datos
        Pelicula pelicula = service.obtenerPeliculaPorId(id);
        if (pelicula == null) {
            view.mostrarError("No se pudo cargar la película seleccionada.");
            return;
        }

        // Mostrar formulario de edición
        Pelicula peliculaEditada = view.mostrarFormularioPelicula(pelicula);

        if (peliculaEditada != null) {
            boolean exito = service.actualizarPelicula(peliculaEditada);
            if (exito) {
                view.mostrarMensaje("Película actualizada exitosamente.");
                cargarPeliculas(); // Recargar la lista
            } else {
                view.mostrarError("Error al actualizar la película.");
            }
        }
    }

    /**
     * Maneja la acción de eliminar una película
     */
    private void eliminarPelicula() {
        // Obtener la fila seleccionada en la tabla
        int selectedRow = view.getTablaPeliculas().getSelectedRow();

        if (selectedRow == -1) {
            view.mostrarError("Por favor, seleccione una película para eliminar.");
            return;
        }

        // Pedir confirmación
        if (!view.confirmarEliminacion()) {
            return; // El usuario canceló la eliminación
        }

        // Obtener el ID de la película seleccionada (primera columna)
        int id = (int) view.getTablaPeliculas().getValueAt(selectedRow, 0);

        // Eliminar la película
        boolean exito = service.eliminarPelicula(id);
        if (exito) {
            view.mostrarMensaje("Película eliminada exitosamente.");
            cargarPeliculas(); // Recargar la lista
        } else {
            view.mostrarError("Error al eliminar la película.");
        }
    }
}
