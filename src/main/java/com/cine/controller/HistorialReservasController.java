package com.cine.controller;

import com.cine.model.Cliente;
import com.cine.model.Reserva;
import com.cine.service.ReservaService;
import com.cine.view.HistorialReservasView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Controlador para el historial de reservas de clientes.
 */
public class HistorialReservasController {
    private HistorialReservasView view;
    private ReservaService reservaService;
    private Cliente clienteActual;

    public HistorialReservasController(HistorialReservasView view, ReservaService reservaService, Cliente clienteActual) {
        this.view = view;
        this.reservaService = reservaService;
        this.clienteActual = clienteActual;

        cargarReservasCliente();
        setupEventListeners();
        view.setVisible(true);
    }

    private void cargarReservasCliente() {
        List<Reserva> reservas = reservaService.obtenerReservasPorCliente(clienteActual.getId());
        view.actualizarTablaReservas(reservas);
    }

    private void setupEventListeners() {
        // Botón Actualizar
        view.getBtnActualizar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aplicarFiltros();
            }
        });

        // Botón Ver Comprobante
        view.getBtnVerComprobante().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                verComprobante();
            }
        });

        // Botón Cancelar Reserva
        view.getBtnCancelar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelarReserva();
            }
        });

        // Botón Volver
        view.getBtnVolver().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.dispose();
            }
        });

        // Filtro de estado
        view.getCmbFiltroEstado().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aplicarFiltros();
            }
        });
    }

    private void aplicarFiltros() {
        String filtroEstado = (String) view.getCmbFiltroEstado().getSelectedItem();
        List<Reserva> reservas = reservaService.obtenerReservasPorCliente(clienteActual.getId());

        if (!"Todas".equals(filtroEstado)) {
            reservas = reservas.stream()
                    .filter(r -> r.getEstado().equals(filtroEstado))
                    .toList();
        }

        view.actualizarTablaReservas(reservas);
    }

    private void verComprobante() {
        String codigoReserva = view.getReservaSeleccionadaCodigo();
        if (codigoReserva == null) {
            view.mostrarError("Por favor, seleccione una reserva.");
            return;
        }

        Reserva reserva = reservaService.obtenerReservaPorCodigo(codigoReserva);
        if (reserva != null) {
            view.mostrarComprobanteReserva(reserva);
        } else {
            view.mostrarError("No se pudo cargar la información de la reserva.");
        }
    }

    private void cancelarReserva() {
        String codigoReserva = view.getReservaSeleccionadaCodigo();
        if (codigoReserva == null) {
            view.mostrarError("Por favor, seleccione una reserva para cancelar.");
            return;
        }

        Reserva reserva = reservaService.obtenerReservaPorCodigo(codigoReserva);
        if (reserva == null) {
            view.mostrarError("No se pudo cargar la información de la reserva.");
            return;
        }

        if (!reserva.puedeSerCancelada()) {
            view.mostrarError("Esta reserva no puede ser cancelada. Solo se pueden cancelar reservas futuras que no estén ya canceladas.");
            return;
        }

        if (view.confirmarCancelacion()) {
            boolean exito = reservaService.cancelarReserva(reserva.getId());
            if (exito) {
                view.mostrarMensaje("Reserva cancelada exitosamente.");
                cargarReservasCliente();
            } else {
                view.mostrarError("Error al cancelar la reserva.");
            }
        }
    }
}
