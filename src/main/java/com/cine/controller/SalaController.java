package com.cine.controller;

import com.cine.model.Sala;
import com.cine.service.SalaService;
import com.cine.view.SalaView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Controlador para la gestión de salas.
 */
public class SalaController {
    private SalaView view;
    private SalaService service;

    public SalaController(SalaView view, SalaService service) {
        this.view = view;
        this.service = service;

        cargarSalas();
        setupEventListeners();
        view.setVisible(true);
    }

    private void cargarSalas() {
        List<Sala> salas = service.obtenerTodasLasSalas();
        view.actualizarTablaSalas(salas);
    }

    private void setupEventListeners() {
        view.getBtnAgregar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregarSala();
            }
        });

        view.getBtnEditar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editarSala();
            }
        });

        view.getBtnEliminar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarSala();
            }
        });

        view.getBtnActualizar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarSalas();
            }
        });

        view.getBtnVolver().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.dispose();
            }
        });
    }

    private void agregarSala() {
        Sala nuevaSala = view.mostrarFormularioSala(null);
        if (nuevaSala != null) {
            boolean exito = service.crearSala(nuevaSala);
            if (exito) {
                view.mostrarMensaje("Sala agregada exitosamente.");
                cargarSalas();
            } else {
                view.mostrarError("Error al agregar la sala.");
            }
        }
    }

    private void editarSala() {
        int selectedRow = view.getTablaSalas().getSelectedRow();
        if (selectedRow == -1) {
            view.mostrarError("Por favor, seleccione una sala para editar.");
            return;
        }

        int id = (int) view.getTablaSalas().getValueAt(selectedRow, 0);
        Sala sala = service.obtenerSalaPorId(id);
        if (sala == null) {
            view.mostrarError("No se pudo cargar la sala seleccionada.");
            return;
        }

        Sala salaEditada = view.mostrarFormularioSala(sala);
        if (salaEditada != null) {
            boolean exito = service.actualizarSala(salaEditada);
            if (exito) {
                view.mostrarMensaje("Sala actualizada exitosamente.");
                cargarSalas();
            } else {
                view.mostrarError("Error al actualizar la sala.");
            }
        }
    }

    private void eliminarSala() {
        int selectedRow = view.getTablaSalas().getSelectedRow();
        if (selectedRow == -1) {
            view.mostrarError("Por favor, seleccione una sala para eliminar.");
            return;
        }

        if (!view.confirmarEliminacion()) {
            return;
        }

        int id = (int) view.getTablaSalas().getValueAt(selectedRow, 0);
        boolean exito = service.eliminarSala(id);
        if (exito) {
            view.mostrarMensaje("Sala eliminada exitosamente.");
            cargarSalas();
        } else {
            view.mostrarError("Error al eliminar la sala.");
        }
    }
}
