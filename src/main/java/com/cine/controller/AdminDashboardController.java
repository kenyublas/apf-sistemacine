package com.cine.controller;

import com.cine.service.*;
import com.cine.view.*;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AdminDashboardController {
    private AdminDashboardView view;

    public AdminDashboardController(AdminDashboardView view) {
        this.view = view;
        this.view.setVisible(true);
        setupEventListeners();
    }

    /**
     * Configura los listeners para todos los botones del dashboard
     */
    private void setupEventListeners() {
        // Botón de Gestión de Usuarios
        view.getBtnGestionUsuarios().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gestionarUsuarios();
            }
        });

        // Botón de Gestión de Películas
        view.getBtnGestionPeliculas().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gestionarPeliculas();
            }
        });

        // NUEVO LISTENER: Botón de Gestión de Salas
        view.getBtnGestionSalas().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gestionarSalas();
            }
        });

        // Botón de Gestión de Funciones
        view.getBtnGestionFunciones().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gestionarFunciones();
            }
        });

        // Botón de Gestión de Clientes
        view.getBtnGestionClientes().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gestionarClientes();
            }
        });

        // Botón de Reportes
        view.getBtnReportes().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generarReportes();
            }
        });
    }

    // ===== MÉTODOS PARA MANEJAR LAS ACCIONES DE LOS BOTONES =====

    /**
     * Maneja la acción del botón Gestión de Usuarios
     */
    private void gestionarUsuarios() {
        UsuarioView usuarioView = new UsuarioView();
        UsuarioService usuarioService = new UsuarioService();
        new UsuarioController(usuarioView, usuarioService);
    }

    /**
     * Maneja la acción del botón Gestión de Películas
     */
    private void gestionarPeliculas() {
        // Diálogo para elegir tipo de vista
        String[] opciones = {"Vista Taquilla (Imágenes)", "Vista Tabla (Gestión)"};
        int eleccion = JOptionPane.showOptionDialog(view,
                "¿Cómo desea ver las películas?",
                "Seleccionar Vista",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]);

        if (eleccion == 0) {
            // Vista taquilla con imágenes
            PeliculaCardView cardView = new PeliculaCardView();
            PeliculaService peliculaService = new PeliculaService();
            new PeliculaCardController(cardView, peliculaService);
        } else if (eleccion == 1) {
            // Vista tabla tradicional
            PeliculaView peliculaView = new PeliculaView();
            PeliculaService peliculaService = new PeliculaService();
            new PeliculaController(peliculaView, peliculaService);
        }
    }

    /**
     * NUEVO MÉTODO: Maneja la acción del botón Gestión de Salas
     */
    private void gestionarSalas() {
        SalaView salaView = new SalaView();
        SalaService salaService = new SalaService();
        new SalaController(salaView, salaService);
    }

    /**
     * Maneja la acción del botón Gestión de Funciones
     */
    private void gestionarFunciones() {
        FuncionView funcionView = new FuncionView();
        FuncionService funcionService = new FuncionService();
        new FuncionController(funcionView, funcionService);
    }

    /**
     * Maneja la acción del botón Gestión de Clientes
     */
    private void gestionarClientes() {
        ClienteView clienteView = new ClienteView();
        ClienteService clienteService = new ClienteService();
        new ClienteController(clienteView, clienteService);
    }

    /**
     * Maneja la acción del botón Generar Reportes
     */

    private void generarReportes() {
        ReportesView reportesView = new ReportesView();
        ReportesService reportesService = new ReportesService();
        new ReportesController(reportesView, reportesService);
        reportesView.setVisible(true);
    }
}