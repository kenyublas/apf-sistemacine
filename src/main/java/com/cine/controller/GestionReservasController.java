package com.cine.controller;

import com.cine.service.ReservaService;
import com.cine.view.GestionReservasView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controlador para gestión de reservas por empleados
 */
public class GestionReservasController {
    private GestionReservasView view;
    private ReservaService reservaService;

    public GestionReservasController(GestionReservasView view, ReservaService reservaService) {
        this.view = view;
        this.reservaService = reservaService;

        cargarTodasLasReservas();
        setupEventListeners();
        view.setVisible(true);
    }

    private void cargarTodasLasReservas() {
        // Datos de ejemplo - en un sistema real esto vendría de la base de datos
        Object[][] datosReservas = {
                {"RESABC123", "Juan Pérez", "Avengers: Endgame", "Sala 1", "15/01/2024", "18:00", "2", "$240.00", "CONFIRMADA"},
                {"RESDEF456", "María García", "Toy Story 4", "Sala 2", "15/01/2024", "16:00", "4", "$320.00", "CONFIRMADA"},
                {"RESGHI789", "Carlos López", "John Wick 4", "Sala 1", "16/01/2024", "20:00", "1", "$120.00", "PENDIENTE"}
        };

        view.actualizarTablaReservas(java.util.Arrays.asList(datosReservas));
    }

    private void setupEventListeners() {
        view.getBtnActualizar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarTodasLasReservas();
            }
        });

        view.getBtnCancelarReserva().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelarReserva();
            }
        });

        view.getBtnVolver().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.dispose();
            }
        });

        view.getCmbFiltroEstado().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aplicarFiltroEstado();
            }
        });
    }

    private void aplicarFiltroEstado() {
        // En un sistema real, filtraríamos las reservas por estado
        cargarTodasLasReservas();
    }

    private void cancelarReserva() {
        String codigoReserva = view.getReservaSeleccionadaCodigo();
        if (codigoReserva == null) {
            view.mostrarError("Por favor, seleccione una reserva para cancelar.");
            return;
        }

        if (view.confirmarCancelacion()) {
            // En un sistema real, aquí cancelaríamos la reserva en la base de datos
            view.mostrarMensaje("Reserva " + codigoReserva + " cancelada exitosamente.");
            cargarTodasLasReservas();
        }
    }
}