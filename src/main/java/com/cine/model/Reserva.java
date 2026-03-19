package com.cine.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa una reserva de entradas en el sistema de cine.
 */
public class Reserva {
    private int id;
    private Cliente cliente;
    private Funcion funcion;
    private int cantidadEntradas;
    private double total;
    private LocalDateTime fechaReserva;
    private String estado; // CONFIRMADA, CANCELADA, PENDIENTE
    private String codigoReserva; // Código único para la reserva

    // Constructores
    public Reserva() {}

    public Reserva(Cliente cliente, Funcion funcion, int cantidadEntradas) {
        this.cliente = cliente;
        this.funcion = funcion;
        this.cantidadEntradas = cantidadEntradas;
        this.total = funcion.getPrecio() * cantidadEntradas;
        this.fechaReserva = LocalDateTime.now();
        this.estado = "CONFIRMADA";
        this.codigoReserva = generarCodigoReserva();
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Funcion getFuncion() { return funcion; }
    public void setFuncion(Funcion funcion) { this.funcion = funcion; }

    public int getCantidadEntradas() { return cantidadEntradas; }
    public void setCantidadEntradas(int cantidadEntradas) {
        this.cantidadEntradas = cantidadEntradas;
        // Recalcular el total si cambia la cantidad
        if (funcion != null) {
            this.total = funcion.getPrecio() * cantidadEntradas;
        }
    }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public LocalDateTime getFechaReserva() { return fechaReserva; }
    public void setFechaReserva(LocalDateTime fechaReserva) { this.fechaReserva = fechaReserva; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getCodigoReserva() { return codigoReserva; }
    public void setCodigoReserva(String codigoReserva) { this.codigoReserva = codigoReserva; }

    // Métodos utilitarios
    public String getTotalFormateado() {
        return String.format("$%.2f", total);
    }

    public String getFechaReservaFormateada() {
        return fechaReserva.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    /**
     * Genera un código único para la reserva
     */
    private String generarCodigoReserva() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.valueOf((int)(Math.random() * 1000));
        return "RES" + timestamp.substring(timestamp.length() - 6) + random;
    }

    /**
     * Verifica si la reserva puede ser cancelada
     */
    public boolean puedeSerCancelada() {
        return "CONFIRMADA".equals(estado) &&
                funcion != null &&
                funcion.getFechaHora().isAfter(LocalDateTime.now());
    }

    /**
     * Cancela la reserva
     */
    public void cancelar() {
        this.estado = "CANCELADA";
    }


    @Override
    public String toString() {
        return String.format("Reserva{id=%d, codigo='%s', cliente='%s', pelicula='%s', entradas=%d, total=%.2f, estado='%s'}",
                id, codigoReserva,
                cliente != null ? cliente.getNombreCompleto() : "null",
                funcion != null && funcion.getPelicula() != null ? funcion.getPelicula().getTitulo() : "null",
                cantidadEntradas, total, estado);
    }
}