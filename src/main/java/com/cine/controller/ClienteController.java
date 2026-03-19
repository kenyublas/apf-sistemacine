package com.cine.controller;

import com.cine.model.Cliente;
import com.cine.service.ClienteService;
import com.cine.service.ReservaService;
import com.cine.view.ClienteView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controlador para la gestión de clientes (solo para administradores)
 */
public class ClienteController {
    private ClienteView view;
    private ClienteService clienteService;
    private ReservaService reservaService;

    public ClienteController(ClienteView view, ClienteService clienteService) {
        this.view = view;
        this.clienteService = clienteService;
        this.reservaService = new ReservaService();

        cargarClientes();
        setupEventListeners();
        view.setVisible(true);
    }

    private void cargarClientes() {
        List<Cliente> clientes = clienteService.obtenerTodosLosClientes();
        view.actualizarTablaClientes(clientes);
    }

    private void setupEventListeners() {
        // Botón Actualizar
        view.getBtnActualizar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarClientes();
            }
        });

        // Botón Estadísticas
        view.getBtnVerEstadisticas().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarEstadisticas();
            }
        });

        // Botón Editar
        view.getBtnEditar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editarCliente();
            }
        });

        // Botón Ver Reservas
        view.getBtnVerReservas().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                verHistorialReservas();
            }
        });

        // Botón Volver
        view.getBtnVolver().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.dispose();
            }
        });

        // Búsqueda
        view.getTxtBuscar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscarClientes();
            }
        });

        // Filtro por fecha
        view.getCmbFiltroFecha().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aplicarFiltroFecha();
            }
        });
    }

    private void buscarClientes() {
        String textoBusqueda = view.getTextoBusqueda();
        if (textoBusqueda.isEmpty()) {
            cargarClientes();
        } else {
            List<Cliente> clientes = clienteService.buscarClientesPorNombre(textoBusqueda);
            view.actualizarTablaClientes(clientes);
        }
    }

    private void aplicarFiltroFecha() {
        String filtro = view.getFiltroFecha();
        List<Cliente> clientesFiltrados;

        switch (filtro) {
            case "Hoy":
                clientesFiltrados = clienteService.obtenerClientesPorFechaRegistro(LocalDate.now());
                break;
            case "Esta semana":
                LocalDate unaSemanaAtras = LocalDate.now().minusWeeks(1);
                clientesFiltrados = clienteService.obtenerTodosLosClientes().stream()
                        .filter(c -> !c.getFechaRegistro().isBefore(unaSemanaAtras))
                        .toList();
                break;
            case "Este mes":
                LocalDate unMesAtras = LocalDate.now().minusMonths(1);
                clientesFiltrados = clienteService.obtenerTodosLosClientes().stream()
                        .filter(c -> !c.getFechaRegistro().isBefore(unMesAtras))
                        .toList();
                break;
            default:
                clientesFiltrados = clienteService.obtenerTodosLosClientes();
        }

        view.actualizarTablaClientes(clientesFiltrados);
    }

    private void mostrarEstadisticas() {
        Map<String, Object> estadisticas = clienteService.obtenerEstadisticasClientes();
        view.mostrarEstadisticas(estadisticas);
    }

    private void editarCliente() {
        int clienteId = view.getClienteSeleccionadoId();
        if (clienteId == -1) {
            view.mostrarError("Por favor, seleccione un cliente para editar.");
            return;
        }

        Cliente cliente = clienteService.obtenerClientePorId(clienteId);
        if (cliente == null) {
            view.mostrarError("No se pudo cargar el cliente seleccionado.");
            return;
        }

        Cliente clienteEditado = view.mostrarFormularioEdicion(cliente);
        if (clienteEditado != null) {
            boolean exito = clienteService.actualizarCliente(clienteEditado);
            if (exito) {
                view.mostrarMensaje("Información del cliente actualizada exitosamente.");
                cargarClientes();
            } else {
                view.mostrarError("Error al actualizar la información del cliente.");
            }
        }
    }

    private void verHistorialReservas() {
        int clienteId = view.getClienteSeleccionadoId();
        if (clienteId == -1) {
            view.mostrarError("Por favor, seleccione un cliente para ver su historial de reservas.");
            return;
        }

        Cliente cliente = clienteService.obtenerClientePorId(clienteId);
        if (cliente == null) {
            view.mostrarError("No se pudo cargar el cliente seleccionado.");
            return;
        }

        // Datos de ejemplo para el historial de reservas
        // En un sistema real, esto vendría de la base de datos
        List<Object[]> reservasEjemplo = List.of(
                new Object[]{"RESABC123", "Avengers: Endgame", "Sala 1", "15/01/2024", "2", "$240.00", "CONFIRMADA"},
                new Object[]{"RESDEF456", "Toy Story 4", "Sala 2", "10/01/2024", "4", "$320.00", "CONFIRMADA"},
                new Object[]{"RESGHI789", "John Wick 4", "Sala 1", "05/01/2024", "1", "$120.00", "CANCELADA"}
        );

        view.mostrarHistorialReservas(cliente, reservasEjemplo);
    }
}