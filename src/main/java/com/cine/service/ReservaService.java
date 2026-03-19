package com.cine.service;

import com.cine.dao.ReservaDAO;
import com.cine.model.Cliente;
import com.cine.model.Funcion;
import com.cine.model.Reserva;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class ReservaService {
    private ReservaDAO reservaDAO;
    private FuncionService funcionService;

    public ReservaService() {
        this.reservaDAO = new ReservaDAO();
        this.funcionService = new FuncionService();
    }

    public Reserva realizarReserva(Cliente cliente, Funcion funcion, int cantidadEntradas) {
        // Verificar disponibilidad
        if (!funcionService.hayAsientosDisponibles(funcion.getId(), cantidadEntradas)) {
            return null;
        }

        // Crear reserva
        Reserva reserva = new Reserva();
        reserva.setCliente(cliente);
        reserva.setFuncion(funcion);
        reserva.setCantidadEntradas(cantidadEntradas);
        reserva.setTotal(funcion.getPrecio() * cantidadEntradas);
        reserva.setFechaReserva(LocalDateTime.now());
        reserva.setEstado("CONFIRMADA");
        reserva.setCodigoReserva(generarCodigoReserva());

        // Guardar reserva
        if (reservaDAO.insertar(reserva)) {
            // Actualizar asientos disponibles
            funcionService.reservarAsientos(funcion.getId(), cantidadEntradas);
            return reserva;
        }

        return null;
    }

    public List<Reserva> obtenerReservasPorCliente(int clienteId) {
        return reservaDAO.obtenerPorCliente(clienteId);
    }

    public Reserva obtenerReservaPorCodigo(String codigoReserva) {
        return reservaDAO.obtenerPorCodigo(codigoReserva);
    }

    public boolean cancelarReserva(int reservaId) {
        Reserva reserva = obtenerReservaPorId(reservaId);
        if (reserva != null && reserva.puedeSerCancelada()) {
            reserva.setEstado("CANCELADA");

            // Liberar asientos
            funcionService.liberarAsientos(
                    reserva.getFuncion().getId(),
                    reserva.getCantidadEntradas()
            );

            return reservaDAO.actualizar(reserva);
        }
        return false;
    }

    private Reserva obtenerReservaPorId(int reservaId) {
        // Este método necesitaría ser implementado en ReservaDAO
        // Por ahora, usaremos una aproximación simple
        return null;
    }

    private String generarCodigoReserva() {
        return "RES" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}