package com.cine.controller;

import com.cine.model.Cliente;
import com.cine.model.Funcion;
import com.cine.model.Reserva;
import com.cine.service.ClienteService;
import com.cine.service.FuncionService;
import com.cine.service.ReservaService;
import com.cine.view.ReservaView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador para la gestión de reservas.
 */
public class ReservaController {
    private ReservaView view;
    private ReservaService reservaService;
    private FuncionService funcionService;
    private ClienteService clienteService;
    private Cliente clienteActual;

    public ReservaController(ReservaView view, ReservaService reservaService, Cliente clienteActual) {
        this.view = view;
        this.reservaService = reservaService;
        this.funcionService = new FuncionService();
        this.clienteService = new ClienteService();
        this.clienteActual = clienteActual;

        cargarFuncionesDisponibles();
        setupEventListeners();
        view.setVisible(true);
    }

    private void cargarFuncionesDisponibles() {
        List<Funcion> funciones = funcionService.obtenerCartelera();
        view.actualizarTablaFunciones(funciones);
    }

    private void setupEventListeners() {
        // Botón Reservar
        view.getBtnReservar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                realizarReserva();
            }
        });

        // Botón Ver Detalles
        view.getBtnVerDetalles().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                verDetallesPelicula();
            }
        });

        // Botón Volver
        view.getBtnVolver().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.dispose();
            }
        });

        // Filtros
        view.getCmbFiltroFecha().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aplicarFiltros();
            }
        });

        view.getCmbFiltroGenero().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aplicarFiltros();
            }
        });

        // Cuando se selecciona una función, actualizar el precio
        view.getTablaFunciones().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                view.actualizarPrecio();
            }
        });
    }

    private void aplicarFiltros() {
        String filtroFecha = (String) view.getCmbFiltroFecha().getSelectedItem();
        String filtroGenero = (String) view.getCmbFiltroGenero().getSelectedItem();

        List<Funcion> funcionesFiltradas = funcionService.obtenerCartelera();

        // Aplicar filtro de fecha
        if (!"Todas".equals(filtroFecha)) {
            switch (filtroFecha) {
                case "Hoy":
                    funcionesFiltradas = funcionesFiltradas.stream()
                            .filter(f -> f.getFechaHora().toLocalDate().equals(LocalDate.now()))
                            .toList();
                    break;
                case "Mañana":
                    funcionesFiltradas = funcionesFiltradas.stream()
                            .filter(f -> f.getFechaHora().toLocalDate().equals(LocalDate.now().plusDays(1)))
                            .toList();
                    break;
                case "Esta semana":
                    LocalDateTime unaSemanaDespues = LocalDateTime.now().plusWeeks(1);
                    funcionesFiltradas = funcionesFiltradas.stream()
                            .filter(f -> f.getFechaHora().isBefore(unaSemanaDespues))
                            .toList();
                    break;
            }
        }

        // Aplicar filtro de género
        if (!"Todos".equals(filtroGenero)) {
            funcionesFiltradas = funcionesFiltradas.stream()
                    .filter(f -> f.getPelicula().getGenero().equals(filtroGenero))
                    .toList();
        }

        view.actualizarTablaFunciones(funcionesFiltradas);
    }

    private void realizarReserva() {
        int funcionId = view.getFuncionSeleccionadaId();
        int cantidad = view.getCantidadEntradas();

        if (funcionId == -1) {
            view.mostrarError("Por favor, seleccione una función.");
            return;
        }

        if (cantidad <= 0) {
            view.mostrarError("La cantidad de entradas debe ser mayor a 0.");
            return;
        }

        Funcion funcion = funcionService.obtenerFuncionPorId(funcionId);
        if (funcion == null) {
            view.mostrarError("No se pudo cargar la función seleccionada.");
            return;
        }

        // Verificar disponibilidad
        if (!funcionService.hayAsientosDisponibles(funcionId, cantidad)) {
            view.mostrarError("No hay suficientes asientos disponibles para esta función.");
            return;
        }

        double total = funcion.getPrecio() * cantidad;

        // Mostrar confirmación
        if (view.mostrarConfirmacionReserva(funcion, cantidad, total)) {
            // Realizar la reserva
            Reserva reserva = reservaService.realizarReserva(clienteActual, funcion, cantidad);
            if (reserva != null) {
                view.mostrarComprobanteReserva(reserva);
                cargarFuncionesDisponibles(); // Actualizar disponibilidad
            } else {
                view.mostrarError("Error al realizar la reserva. Por favor, intente nuevamente.");
            }
        }
    }

    private void verDetallesPelicula() {
        int funcionId = view.getFuncionSeleccionadaId();
        if (funcionId == -1) {
            view.mostrarError("Por favor, seleccione una función para ver los detalles.");
            return;
        }

        Funcion funcion = funcionService.obtenerFuncionPorId(funcionId);
        if (funcion != null) {
            view.mostrarDetallesPelicula(funcion);
        } else {
            view.mostrarError("No se pudo cargar la información de la película.");
        }
    }
}
