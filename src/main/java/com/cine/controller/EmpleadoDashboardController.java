package com.cine.controller;

import com.cine.service.PeliculaService;
import com.cine.service.FuncionService;
import com.cine.service.ReservaService;
import com.cine.view.*;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class EmpleadoDashboardController {
    private EmpleadoDashboardView view;

    public EmpleadoDashboardController(EmpleadoDashboardView view) {
        this.view = view;
        this.view.setVisible(true);
        setupEventListeners();
    }

    private void setupEventListeners() {
        // Gestión de Películas (vista limitada)
        view.getBtnGestionPeliculas().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gestionarPeliculas();
            }
        });

        // Gestión de Funciones (vista limitada)
        view.getBtnGestionFunciones().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gestionarFunciones();
            }
        });

        // Gestión de Reservas
        view.getBtnGestionReservas().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gestionarReservas();
            }
        });

        // Cartelera
        view.getBtnCartelera().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                verCartelera();
            }
        });
    }

    private void gestionarPeliculas() {
        // Usar la vista normal pero con permisos limitados
        PeliculaView peliculaView = new PeliculaView();
        PeliculaService peliculaService = new PeliculaService();

        // Deshabilitar eliminación en la vista
        peliculaView.getBtnEliminar().setEnabled(false);
        peliculaView.getBtnEliminar().setText("Eliminar (No permitido)");

        new PeliculaController(peliculaView, peliculaService);
    }

    private void gestionarFunciones() {
        // Usar la vista normal pero con permisos limitados
        FuncionView funcionView = new FuncionView();
        FuncionService funcionService = new FuncionService();

        // Deshabilitar eliminación en la vista
        funcionView.getBtnEliminar().setEnabled(false);
        funcionView.getBtnEliminar().setText("Eliminar (No permitido)");

        new FuncionController(funcionView, funcionService);
    }

    private void gestionarReservas() {
        // Vista especial para gestión de reservas por empleados
        GestionReservasView reservasView = new GestionReservasView();
        ReservaService reservaService = new ReservaService();
        new GestionReservasController(reservasView, reservaService);
    }

    private void verCartelera() {
        PeliculaCardView cardView = new PeliculaCardView();
        PeliculaService peliculaService = new PeliculaService();
        new PeliculaCardController(cardView, peliculaService);
    }
}
