package com.cine.controller;

import com.cine.model.Funcion;
import com.cine.model.Pelicula;
import com.cine.model.Sala;
import com.cine.service.FuncionService;
import com.cine.service.PeliculaService;
import com.cine.service.SalaService;
import com.cine.view.FuncionView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador para la gestión de funciones.
 */
public class FuncionController {
    private FuncionView view;
    private FuncionService funcionService;
    private PeliculaService peliculaService;
    private SalaService salaService;

    public FuncionController(FuncionView view, FuncionService funcionService) {
        this.view = view;
        this.funcionService = funcionService;
        this.peliculaService = new PeliculaService();
        this.salaService = new SalaService();

        cargarFunciones();
        setupEventListeners();
        view.setVisible(true);
    }

    private void cargarFunciones() {
        List<Funcion> funciones = funcionService.obtenerTodasLasFunciones();
        view.actualizarTablaFunciones(funciones);
    }

    private void setupEventListeners() {
        view.getBtnAgregar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregarFuncion();
            }
        });

        view.getBtnEditar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editarFuncion();
            }
        });

        view.getBtnEliminar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarFuncion();
            }
        });

        view.getBtnActualizar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aplicarFiltro();
            }
        });

        view.getBtnVolver().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.dispose();
            }
        });

        view.getCmbFiltroFecha().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aplicarFiltro();
            }
        });
    }

    private void aplicarFiltro() {
        String filtro = (String) view.getCmbFiltroFecha().getSelectedItem();
        List<Funcion> funcionesFiltradas;

        switch (filtro) {
            case "Hoy":
                funcionesFiltradas = funcionService.obtenerFuncionesPorFecha(LocalDate.now());
                break;
            case "Mañana":
                funcionesFiltradas = funcionService.obtenerFuncionesPorFecha(LocalDate.now().plusDays(1));
                break;
            case "Esta semana":
                funcionesFiltradas = funcionService.obtenerFuncionesFuturas().stream()
                        .filter(f -> f.getFechaHora().isBefore(LocalDateTime.now().plusWeeks(1)))
                        .toList();
                break;
            case "Próximas":
                funcionesFiltradas = funcionService.obtenerFuncionesFuturas();
                break;
            default:
                funcionesFiltradas = funcionService.obtenerTodasLasFunciones();
        }

        view.actualizarTablaFunciones(funcionesFiltradas);
    }

    private void agregarFuncion() {
        List<Pelicula> peliculas = peliculaService.obtenerTodasLasPeliculas();
        List<Sala> salas = salaService.obtenerTodasLasSalas();

        if (peliculas.isEmpty() || salas.isEmpty()) {
            view.mostrarError("No hay películas o salas disponibles. Debe crear al menos una película y una sala.");
            return;
        }

        Funcion nuevaFuncion = view.mostrarFormularioFuncion(null, peliculas, salas);
        if (nuevaFuncion != null) {
            boolean exito = funcionService.crearFuncion(nuevaFuncion);
            if (exito) {
                view.mostrarMensaje("Función agregada exitosamente.");
                cargarFunciones();
            } else {
                view.mostrarError("Error al agregar la función. Verifique que no haya conflictos de horario.");
            }
        }
    }

    private void editarFuncion() {
        int selectedRow = view.getTablaFunciones().getSelectedRow();
        if (selectedRow == -1) {
            view.mostrarError("Por favor, seleccione una función para editar.");
            return;
        }

        int id = (int) view.getTablaFunciones().getValueAt(selectedRow, 0);
        Funcion funcion = funcionService.obtenerFuncionPorId(id);
        if (funcion == null) {
            view.mostrarError("No se pudo cargar la función seleccionada.");
            return;
        }

        List<Pelicula> peliculas = peliculaService.obtenerTodasLasPeliculas();
        List<Sala> salas = salaService.obtenerTodasLasSalas();

        Funcion funcionEditada = view.mostrarFormularioFuncion(funcion, peliculas, salas);
        if (funcionEditada != null) {
            boolean exito = funcionService.actualizarFuncion(funcionEditada);
            if (exito) {
                view.mostrarMensaje("Función actualizada exitosamente.");
                cargarFunciones();
            } else {
                view.mostrarError("Error al actualizar la función. Verifique que no haya conflictos de horario.");
            }
        }
    }

    private void eliminarFuncion() {
        int selectedRow = view.getTablaFunciones().getSelectedRow();
        if (selectedRow == -1) {
            view.mostrarError("Por favor, seleccione una función para eliminar.");
            return;
        }

        if (!view.confirmarEliminacion()) {
            return;
        }

        int id = (int) view.getTablaFunciones().getValueAt(selectedRow, 0);
        boolean exito = funcionService.eliminarFuncion(id);
        if (exito) {
            view.mostrarMensaje("Función eliminada exitosamente.");
            cargarFunciones();
        } else {
            view.mostrarError("Error al eliminar la función.");
        }
    }
}